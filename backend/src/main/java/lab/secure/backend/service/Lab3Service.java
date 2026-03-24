package lab.secure.backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

@Service
public class Lab3Service {

    private static final int WORD_SIZE_BYTES = 8;
    private static final int BLOCK_SIZE_BYTES = 16;
    private static final int ROUNDS = 20;
    private static final int SUBKEYS_COUNT = 2 * (ROUNDS + 1);

    private static final long P64 = 0xB7E151628AED2A6BL;
    private static final long Q64 = 0x9E3779B97F4A7C15L;
    private static final Logger log = LoggerFactory.getLogger(Lab3Service.class);

    private final Lab1Service lab1Service;
    private final Lab2Service lab2Service;

    Lab3Service(Lab1Service lab1Service, Lab2Service lab2Service) {
        this.lab1Service = lab1Service;
        this.lab2Service = lab2Service;
    }

    public record GeneratedFile(Path path, String downloadFilename) {
    }

    public GeneratedFile encryptFile(MultipartFile multipartFile, String passphrase) throws IOException {
        byte[] key = deriveKey(passphrase);
        Rc5Cipher cipher = new Rc5Cipher(key);

        String originalName = safeFileName(multipartFile.getOriginalFilename());
        String outputName = originalName + ".rc5";
        Path outputPath = Files.createTempFile("lab3-encrypted-", ".rc5");

        byte[] iv = generateIv();
        byte[] encryptedIv = cipher.encryptBlock(iv);

        try (InputStream input = multipartFile.getInputStream();
             OutputStream output = Files.newOutputStream(outputPath)) {

            output.write(encryptedIv);

            byte[] previousCipher = iv;

            byte[] currentBlock = input.readNBytes(BLOCK_SIZE_BYTES);
            if (currentBlock.length == 0) {
                byte[] padded = new byte[BLOCK_SIZE_BYTES];
                Arrays.fill(padded, (byte) BLOCK_SIZE_BYTES);
                byte[] encrypted = cipher.encryptBlock(xorBlocks(padded, previousCipher));
                output.write(encrypted);
                return new GeneratedFile(outputPath, outputName);
            }

            while (true) {
                byte[] nextBlock = input.readNBytes(BLOCK_SIZE_BYTES);

                if (nextBlock.length == BLOCK_SIZE_BYTES) {
                    byte[] encrypted = cipher.encryptBlock(xorBlocks(currentBlock, previousCipher));
                    output.write(encrypted);
                    previousCipher = encrypted;
                    currentBlock = nextBlock;
                } else {
                    byte[] encryptedCurrent = cipher.encryptBlock(xorBlocks(currentBlock, previousCipher));
                    output.write(encryptedCurrent);
                    previousCipher = encryptedCurrent;

                    byte[] finalPlain = new byte[BLOCK_SIZE_BYTES];
                    System.arraycopy(nextBlock, 0, finalPlain, 0, nextBlock.length);
                    int padValue = BLOCK_SIZE_BYTES - nextBlock.length;
                    Arrays.fill(finalPlain, nextBlock.length, BLOCK_SIZE_BYTES, (byte) padValue);

                    byte[] encryptedFinal = cipher.encryptBlock(xorBlocks(finalPlain, previousCipher));
                    output.write(encryptedFinal);
                    break;
                }
            }
        }

        return new GeneratedFile(outputPath, outputName);
    }

    public GeneratedFile decryptFile(MultipartFile multipartFile, String passphrase) throws IOException {
        byte[] key = deriveKey(passphrase);
        Rc5Cipher cipher = new Rc5Cipher(key);

        String originalName = safeFileName(multipartFile.getOriginalFilename());
        String outputName = stripRc5Suffix(originalName);
        Path outputPath = Files.createTempFile("lab3-decrypted-", ".bin");

        try (InputStream input = multipartFile.getInputStream();
             OutputStream output = Files.newOutputStream(outputPath)) {

            byte[] encryptedIv = input.readNBytes(BLOCK_SIZE_BYTES);
            if (encryptedIv.length != BLOCK_SIZE_BYTES) {
                throw new IOException("Invalid encrypted file: missing IV block");
            }

            byte[] previousCipher = cipher.decryptBlock(encryptedIv);
            byte[] previousPlain = null;

            while (true) {
                byte[] cipherBlock = input.readNBytes(BLOCK_SIZE_BYTES);

                if (cipherBlock.length == 0) {
                    break;
                }

                if (cipherBlock.length != BLOCK_SIZE_BYTES) {
                    throw new IOException("Invalid encrypted file: block size mismatch");
                }

                byte[] plainBlock = cipher.decryptBlock(cipherBlock);
                plainBlock = xorBlocks(plainBlock, previousCipher);

                if (previousPlain != null) {
                    output.write(previousPlain);
                }

                previousPlain = plainBlock;
                previousCipher = cipherBlock;
            }

            if (previousPlain == null) {
                throw new IOException("Invalid encrypted file: no ciphertext blocks");
            }

            int padValue = previousPlain[BLOCK_SIZE_BYTES - 1] & 0xFF;
            if (padValue < 1 || padValue > BLOCK_SIZE_BYTES) {
                throw new IOException("Invalid padding");
            }

            for (int i = BLOCK_SIZE_BYTES - padValue; i < BLOCK_SIZE_BYTES; i++) {
                if ((previousPlain[i] & 0xFF) != padValue) {
                    throw new IOException("Invalid padding");
                }
            }

            output.write(previousPlain, 0, BLOCK_SIZE_BYTES - padValue);
        }

        return new GeneratedFile(outputPath, outputName);
    }

    private byte[] deriveKey(String passphrase) {
        String hashHex = lab2Service.md5(passphrase == null ? "" : passphrase);
        return hexToBytes(hashHex);
    }

    private byte[] generateIv() {
        int a = 1664525;
        int c = 1013904223;
        int m = Integer.MAX_VALUE;
        long seed = System.currentTimeMillis();
        var nums = lab1Service.generatePseudoRandomSequence(2, a, c, m, seed);
        ByteBuffer buffer = ByteBuffer.allocate(16);
        buffer.putLong(nums.get(0));
        buffer.putLong(nums.get(1));
        return buffer.array();
    }

    private static String safeFileName(String name) {
        if (name == null || name.isBlank()) {
            return "file";
        }
        return Path.of(name).getFileName().toString();
    }

    private static String stripRc5Suffix(String name) {
        if (name.endsWith(".rc5")) {
            return name.substring(0, name.length() - 4);
        }
        return name + ".dec";
    }

    private static byte[] hexToBytes(String hex) {
        if (hex == null || (hex.length() & 1) != 0) {
            throw new IllegalArgumentException("Invalid hex string");
        }

        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < hex.length(); i += 2) {
            bytes[i / 2] = (byte) Integer.parseInt(hex.substring(i, i + 2), 16);
        }
        return bytes;
    }

    private static byte[] xorBlocks(byte[] left, byte[] right) {
        byte[] result = new byte[BLOCK_SIZE_BYTES];
        for (int i = 0; i < BLOCK_SIZE_BYTES; i++) {
            result[i] = (byte) (left[i] ^ right[i]);
        }
        return result;
    }

    private static final class Rc5Cipher {
        private final long[] S;

        private Rc5Cipher(byte[] key) {
            this.S = keySchedule(key);
        }

        private byte[] encryptBlock(byte[] block) {
            ByteBuffer buffer = ByteBuffer.wrap(block).order(ByteOrder.LITTLE_ENDIAN);
            long A = buffer.getLong();
            long B = buffer.getLong();

            A += S[0];
            B += S[1];

            for (int i = 1; i <= ROUNDS; i++) {
                A = Long.rotateLeft(A ^ B, (int) (B & 63)) + S[2 * i];
                B = Long.rotateLeft(B ^ A, (int) (A & 63)) + S[2 * i + 1];
            }

            ByteBuffer result = ByteBuffer.allocate(BLOCK_SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN);
            result.putLong(A);
            result.putLong(B);
            return result.array();
        }

        private byte[] decryptBlock(byte[] block) {
            ByteBuffer buffer = ByteBuffer.wrap(block).order(ByteOrder.LITTLE_ENDIAN);
            long A = buffer.getLong();
            long B = buffer.getLong();

            for (int i = ROUNDS; i >= 1; i--) {
                B = Long.rotateRight(B - S[2 * i + 1], (int) (A & 63)) ^ A;
                A = Long.rotateRight(A - S[2 * i], (int) (B & 63)) ^ B;
            }

            B -= S[1];
            A -= S[0];

            ByteBuffer result = ByteBuffer.allocate(BLOCK_SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN);
            result.putLong(A);
            result.putLong(B);
            return result.array();
        }

        private static long[] keySchedule(byte[] key) {
            if (key.length != 16) {
                throw new IllegalArgumentException("RC5-64/20/16 requires 16-byte key");
            }

            int c = key.length / WORD_SIZE_BYTES;

            long[] L = new long[c];
            ByteBuffer keyBuffer = ByteBuffer.wrap(key).order(ByteOrder.LITTLE_ENDIAN);
            for (int i = 0; i < c; i++) {
                L[i] = keyBuffer.getLong();
            }

            long[] S = new long[SUBKEYS_COUNT];
            S[0] = P64;
            for (int i = 1; i < SUBKEYS_COUNT; i++) {
                S[i] = S[i - 1] + Q64;
            }

            long A = 0;
            long B = 0;
            int i = 0;
            int j = 0;
            int iterations = 3 * SUBKEYS_COUNT;

            for (int k = 0; k < iterations; k++) {
                A = S[i] = Long.rotateLeft(S[i] + A + B, 3);
                B = L[j] = Long.rotateLeft(L[j] + A + B, (int) ((A + B) & 63));
                i = (i + 1) % SUBKEYS_COUNT;
                j = (j + 1) % c;
            }

            return S;
        }
    }
}