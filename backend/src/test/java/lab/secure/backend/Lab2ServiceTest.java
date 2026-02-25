package lab.secure.backend;

import lab.secure.backend.dto.lab2.Lab2Response;
import lab.secure.backend.service.Lab2Service;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class Lab2ServiceTest {

    private final Lab2Service service = new Lab2Service();

    @TempDir
    Path tempDir;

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
    void hashFile_shouldReturnCorrectHash() throws IOException {
        Path file = tempDir.resolve("test.txt");
        Files.writeString(file, "abc");

        String hash = service.hashFile(file);

        assertEquals("900150983cd24fb0d6963f7d28e17f72", hash);
    }

    @Test
    void hashMessageAndSave_shouldCreateFileAndSaveHash() throws IOException {
        Path output = tempDir.resolve("subdir/hash.txt");

        String hash = service.hashMessageAndSave("abc", output);

        assertTrue(Files.exists(output));
        assertEquals("900150983cd24fb0d6963f7d28e17f72", hash);
        assertEquals(hash, Files.readString(output));
    }

    @Test
    void hashFileAndSave_shouldCreateMd5File() throws IOException {
        Path file = tempDir.resolve("file.txt");
        Files.writeString(file, "abc");

        String hash = service.hashFileAndSave(file);

        Path md5File = Path.of(file + ".md5");

        assertTrue(Files.exists(md5File));
        assertEquals("900150983cd24fb0d6963f7d28e17f72", hash);
        assertEquals(hash, Files.readString(md5File));
    }

    @Test
    void verifyFile_shouldReturnGood_whenHashMatches() throws IOException {
        Path file = tempDir.resolve("file.txt");
        Files.writeString(file, "abc");

        service.hashFileAndSave(file);

        Lab2Response response = service.verifyFile(file);

        assertEquals("900150983cd24fb0d6963f7d28e17f72", response.hash);
        assertEquals("File is good", response.text);
    }

    @Test
    void verifyFile_shouldReturnDamaged_whenHashDoesNotMatch() throws IOException {
        Path file = tempDir.resolve("file.txt");
        Files.writeString(file, "abc");

        service.hashFileAndSave(file);

        Files.writeString(file, "modified");

        Lab2Response response = service.verifyFile(file);

        assertEquals("900150983cd24fb0d6963f7d28e17f72", response.hash);
        assertEquals("File is damaged or modified", response.text);
    }

    @Test
    void verifyFile_shouldReturnError_whenHashFileMissing() throws IOException {
        Path file = tempDir.resolve("file.txt");
        Files.writeString(file, "abc");

        Lab2Response response = service.verifyFile(file);

        assertEquals("-", response.hash);
        assertEquals("There is no hash for this path", response.text);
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
}