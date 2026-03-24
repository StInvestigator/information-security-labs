package lab.secure.backend;

import lab.secure.backend.dto.lab2.Lab2Response;
import lab.secure.backend.service.Lab2Service;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class Lab2ServiceTest {

    private final Lab2Service service = new Lab2Service();

    @Test
    void md5_shouldReturnCorrectHash_forEmptyString() {
        String hash = service.md5("");
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", hash);
    }

    @Test
    void md5_shouldReturnCorrectHash_forSimpleString() {
        String hash = service.md5("abc");
        assertEquals("900150983cd24fb0d6963f7d28e17f72", hash);
    }

    @Test
    void md5_shouldReturnCorrectHash_forLongMessage() {
        String message = "The quick brown fox jumps over the lazy dog";
        String hash = service.md5(message);
        assertEquals("9e107d9d372bb6826bd81d3542a419d6", hash);
    }

    @Test
    void streamingAndRegularMd5_shouldProduceSameResult() {
        String message = "Streaming test message";

        String normal = service.md5(message);

        Lab2Service.StreamingMD5 streaming = service.new StreamingMD5();
        byte[] bytes = message.getBytes();
        streaming.update(bytes, bytes.length);
        String streamed = streaming.finish();

        assertEquals(normal, streamed);
    }

    @Test
    void shouldCalculateCorrectMD5ForFile() throws Exception {
        String content = "hello world";
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                content.getBytes(StandardCharsets.UTF_8)
        );

        String hash = service.hashFile(file);

        // MD5("hello world")
        assertEquals("5eb63bbbe01eeed093cb22bb8f5acdc3", hash);
    }

    @Test
    void shouldReturnDifferentHashesForDifferentFiles() throws Exception {
        MockMultipartFile file1 = new MockMultipartFile(
                "file",
                "a.txt",
                "text/plain",
                "abc".getBytes(StandardCharsets.UTF_8)
        );

        MockMultipartFile file2 = new MockMultipartFile(
                "file",
                "b.txt",
                "text/plain",
                "abcd".getBytes(StandardCharsets.UTF_8)
        );

        String hash1 = service.hashFile(file1);
        String hash2 = service.hashFile(file2);

        assertNotEquals(hash1, hash2);
    }

    @Test
    void shouldVerifyFileWhenHashMatches() throws Exception {
        String content = "secure data";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "data.txt",
                "text/plain",
                content.getBytes(StandardCharsets.UTF_8)
        );

        String correctHash = service.hashFile(file);

        MockMultipartFile hashFile = new MockMultipartFile(
                "hashFile",
                "hash.md5",
                "text/plain",
                correctHash.getBytes(StandardCharsets.UTF_8)
        );

        Lab2Response response = service.verifyFile(file, hashFile);

        assertEquals(correctHash, response.hash);
        assertEquals("File is good", response.text);
    }

    @Test
    void shouldDetectModifiedFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "data.txt",
                "text/plain",
                "original content".getBytes(StandardCharsets.UTF_8)
        );

        MockMultipartFile wrongHashFile = new MockMultipartFile(
                "hashFile",
                "hash.md5",
                "text/plain",
                "0000000000000000".getBytes(StandardCharsets.UTF_8)
        );

        Lab2Response response = service.verifyFile(file, wrongHashFile);

        assertEquals("0000000000000000", response.hash);
        assertEquals("File is damaged or modified", response.text);
    }

    @Test
    void verifyShouldBeCaseInsensitive() throws Exception {
        String content = "case test";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "data.txt",
                "text/plain",
                content.getBytes(StandardCharsets.UTF_8)
        );

        String correctHash = service.hashFile(file).toUpperCase();

        MockMultipartFile hashFile = new MockMultipartFile(
                "hashFile",
                "hash.md5",
                "text/plain",
                correctHash.getBytes(StandardCharsets.UTF_8)
        );

        Lab2Response response = service.verifyFile(file, hashFile);

        assertEquals("File is good", response.text);
    }
}