package lab.secure.backend;

import lab.secure.backend.service.Lab1Service;
import lab.secure.backend.service.Lab2Service;
import lab.secure.backend.service.Lab3Service;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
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

    @BeforeEach
    void setUp() {
        when(lab2Service.md5(anyString())).thenReturn("0123456789ABCDEF0123456789ABCDEF");
    }

    private void mockIvGeneration() {
        when(lab1Service.generatePseudoRandomSequence(eq(2), anyInt(), anyInt(), anyInt(), anyLong()))
                .thenReturn(List.of(123456789L, 987654321L));
    }

    @Test
    void encryptAndDecrypt_ValidFile_ShouldRestoreOriginalContent() throws Exception {
        mockIvGeneration();

        String originalContent = "This is test data for RC5 algorithm padding test.";
        MockMultipartFile inputFile = new MockMultipartFile(
                "file", "test.txt", "text/plain", originalContent.getBytes()
        );

        Lab3Service.GeneratedFile encryptedFile = lab3Service.encryptFile(inputFile, "password123");

        assertNotNull(encryptedFile.bytes());
        assertTrue(encryptedFile.bytes().length > 0);

        MockMultipartFile encryptedInput = new MockMultipartFile(
                "file",
                encryptedFile.downloadFilename(),
                "application/octet-stream",
                encryptedFile.bytes()
        );

        Lab3Service.GeneratedFile decryptedFile = lab3Service.decryptFile(encryptedInput, "password123");

        assertEquals(originalContent, new String(decryptedFile.bytes()));
    }

    @Test
    void encryptAndDecrypt_EmptyFile_ShouldProcessSuccessfully() throws Exception {
        mockIvGeneration();

        MockMultipartFile emptyInputFile = new MockMultipartFile(
                "file", "empty.txt", "text/plain", new byte[0]
        );

        Lab3Service.GeneratedFile encryptedFile = lab3Service.encryptFile(emptyInputFile, "pass");

        MockMultipartFile encryptedInput = new MockMultipartFile(
                "file",
                encryptedFile.downloadFilename(),
                "application/octet-stream",
                encryptedFile.bytes()
        );

        Lab3Service.GeneratedFile decryptedFile = lab3Service.decryptFile(encryptedInput, "pass");

        assertEquals(0, decryptedFile.bytes().length, "Расшифрованный пустой файл должен иметь размер 0 байт");
    }

    @Test
    void decrypt_WithMissingIvBlock_ShouldThrowException() {
        byte[] invalidEncryptedData = "TooShort".getBytes();
        MockMultipartFile invalidInput = new MockMultipartFile(
                "file", "corrupt.rc5", "application/octet-stream", invalidEncryptedData
        );

        IOException exception = assertThrows(IOException.class, () ->
                lab3Service.decryptFile(invalidInput, "password123")
        );

        assertTrue(exception.getMessage().contains("missing IV block"));
    }

    @Test
    void encryptFile_WithNullOrEmptyFilename_ShouldUseDefaultName() throws Exception {
        when(lab2Service.md5(anyString())).thenReturn("AABBCCDDEEFF00112233445566778899");
        when(lab1Service.generatePseudoRandomSequence(eq(2), anyInt(), anyInt(), anyInt(), anyLong()))
                .thenReturn(Arrays.asList(1L, 2L));

        MockMultipartFile inputFile = new MockMultipartFile(
                "file", "", "text/plain", "Data".getBytes()
        );

        Lab3Service.GeneratedFile encryptedFile = lab3Service.encryptFile(inputFile, "pass");

        assertEquals("file.rc5", encryptedFile.downloadFilename());
        assertNotNull(encryptedFile.bytes());
    }

    @Test
    void decryptFile_WithInvalidPadding_ShouldThrowException() throws Exception {
        when(lab2Service.md5(anyString())).thenReturn("00112233445566778899AABBCCDDEEFF");
        when(lab1Service.generatePseudoRandomSequence(eq(2), anyInt(), anyInt(), anyInt(), anyLong()))
                .thenReturn(List.of(99L, 88L));

        MockMultipartFile inputFile = new MockMultipartFile(
                "file", "test.txt", "text/plain", "Data".getBytes()
        );

        Lab3Service.GeneratedFile encryptedFile = lab3Service.encryptFile(inputFile, "pass");

        byte[] encryptedBytes = encryptedFile.bytes().clone();
        encryptedBytes[encryptedBytes.length - 1] ^= (byte) 0xFF;

        MockMultipartFile corruptedFile = new MockMultipartFile(
                "file",
                encryptedFile.downloadFilename(),
                "application/octet-stream",
                encryptedBytes
        );

        IOException exception = assertThrows(IOException.class, () ->
                lab3Service.decryptFile(corruptedFile, "pass")
        );

        assertTrue(exception.getMessage().contains("Invalid padding"));
    }
}