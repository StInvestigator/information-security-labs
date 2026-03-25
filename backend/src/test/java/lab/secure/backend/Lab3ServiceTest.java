package lab.secure.backend;

import lab.secure.backend.service.Lab1Service;
import lab.secure.backend.service.Lab2Service;
import lab.secure.backend.service.Lab3Service;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class Lab3ServiceTest {

    @Mock
    private Lab1Service lab1Service;

    @Mock
    private Lab2Service lab2Service;

    @InjectMocks
    private Lab3Service lab3Service;

    private List<Path> tempFilesToClean;

    @BeforeEach
    void setUp() {
        tempFilesToClean = new ArrayList<>();
        when(lab2Service.md5(anyString())).thenReturn("0123456789ABCDEF0123456789ABCDEF");
    }

    @AfterEach
    void tearDown() {
        for (Path path : tempFilesToClean) {
            try { Files.deleteIfExists(path); } catch (IOException ignored) {}
        }
    }

    private void mockIvGeneration() {
        when(lab1Service.generatePseudoRandomSequence(eq(2), anyInt(), anyInt(), anyInt(), anyLong()))
                .thenReturn(Arrays.asList(123456789L, 987654321L));
    }

    @Test
    void encryptAndDecrypt_ValidFile_ShouldRestoreOriginalContent() throws Exception {
        mockIvGeneration();
        String originalContent = "This is test data for RC5 algorithm padding test.";
        MockMultipartFile inputFile = new MockMultipartFile("file", "test.txt", "text/plain", originalContent.getBytes());

        Lab3Service.GeneratedFile encryptedFile = lab3Service.encryptFile(inputFile, "password123");
        tempFilesToClean.add(encryptedFile.path());

        assertTrue(Files.exists(encryptedFile.path()));
        assertTrue(Files.size(encryptedFile.path()) > 0);

        byte[] encryptedBytes = Files.readAllBytes(encryptedFile.path());
        MockMultipartFile encryptedInput = new MockMultipartFile("file", encryptedFile.downloadFilename(), "application/octet-stream", encryptedBytes);

        Lab3Service.GeneratedFile decryptedFile = lab3Service.decryptFile(encryptedInput, "password123");
        tempFilesToClean.add(decryptedFile.path());

        byte[] decryptedBytes = Files.readAllBytes(decryptedFile.path());
        assertEquals(originalContent, new String(decryptedBytes));
    }

    @Test
    void encryptAndDecrypt_EmptyFile_ShouldProcessSuccessfully() throws Exception {
        mockIvGeneration();
        MockMultipartFile emptyInputFile = new MockMultipartFile("file", "empty.txt", "text/plain", new byte[0]);

        Lab3Service.GeneratedFile encryptedFile = lab3Service.encryptFile(emptyInputFile, "pass");
        tempFilesToClean.add(encryptedFile.path());

        byte[] encryptedBytes = Files.readAllBytes(encryptedFile.path());
        MockMultipartFile encryptedInput = new MockMultipartFile("file", encryptedFile.downloadFilename(), "application/octet-stream", encryptedBytes);

        Lab3Service.GeneratedFile decryptedFile = lab3Service.decryptFile(encryptedInput, "pass");
        tempFilesToClean.add(decryptedFile.path());

        byte[] decryptedBytes = Files.readAllBytes(decryptedFile.path());
        assertEquals(0, decryptedBytes.length, "Расшифрованный пустой файл должен иметь размер 0 байт");
    }

    @Test
    void decrypt_WithMissingIvBlock_ShouldThrowException() {
        byte[] invalidEncryptedData = "TooShort".getBytes();
        MockMultipartFile invalidInput = new MockMultipartFile("file", "corrupt.rc5", "application/octet-stream", invalidEncryptedData);

        IOException exception = assertThrows(IOException.class, () -> {
            lab3Service.decryptFile(invalidInput, "password123");
        });

        assertTrue(exception.getMessage().contains("missing IV block"));
    }

    @Test
    void encryptFile_WithNullOrEmptyFilename_ShouldUseDefaultName() throws Exception {
        when(lab2Service.md5(anyString())).thenReturn("AABBCCDDEEFF00112233445566778899");
        when(lab1Service.generatePseudoRandomSequence(eq(2), anyInt(), anyInt(), anyInt(), anyLong()))
                .thenReturn(Arrays.asList(1L, 2L));

        MockMultipartFile inputFile = new MockMultipartFile("file", "", "text/plain", "Data".getBytes());

        Lab3Service.GeneratedFile encryptedFile = lab3Service.encryptFile(inputFile, "pass");
        tempFilesToClean.add(encryptedFile.path());

        assertEquals("file.rc5", encryptedFile.downloadFilename());
    }

    @Test
    void decryptFile_WithInvalidPadding_ShouldThrowException() throws Exception {
        when(lab2Service.md5(anyString())).thenReturn("00112233445566778899AABBCCDDEEFF");
        when(lab1Service.generatePseudoRandomSequence(eq(2), anyInt(), anyInt(), anyInt(), anyLong()))
                .thenReturn(Arrays.asList(99L, 88L));

        MockMultipartFile inputFile = new MockMultipartFile("file", "test.txt", "text/plain", "Data".getBytes());
        Lab3Service.GeneratedFile encryptedFile = lab3Service.encryptFile(inputFile, "pass");
        tempFilesToClean.add(encryptedFile.path());

        byte[] encryptedBytes = Files.readAllBytes(encryptedFile.path());
        encryptedBytes[encryptedBytes.length - 1] = (byte) (encryptedBytes[encryptedBytes.length - 1] ^ 0xFF);

        MockMultipartFile corruptedFile = new MockMultipartFile("file", encryptedFile.downloadFilename(), "application/octet-stream", encryptedBytes);

        IOException exception = assertThrows(IOException.class, () -> {
            lab3Service.decryptFile(corruptedFile, "pass");
        });

        assertTrue(exception.getMessage().contains("Invalid padding"));
    }
}