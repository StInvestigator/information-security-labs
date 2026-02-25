package lab.secure.backend.service;

import lab.secure.backend.dto.lab2.Lab2Response;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class Lab2Service {
    private static final int[] S = {
            7, 12, 17, 22, 7, 12, 17, 22, 7, 12, 17, 22, 7, 12, 17, 22,
            5, 9, 14, 20, 5, 9, 14, 20, 5, 9, 14, 20, 5, 9, 14, 20,
            4, 11, 16, 23, 4, 11, 16, 23, 4, 11, 16, 23, 4, 11, 16, 23,
            6, 10, 15, 21, 6, 10, 15, 21, 6, 10, 15, 21, 6, 10, 15, 21
    };

    private static final int[] T = new int[64];

    static {
        for (int i = 0; i < 64; i++) {
            T[i] = (int) (long) ((1L << 32) * Math.abs(Math.sin(i + 1)));
        }
    }

    public String md5(String message) {

        byte[] msgBytes = message.getBytes(StandardCharsets.UTF_8);
        int originalLength = msgBytes.length * 8;

        int paddingLength = (56 - (msgBytes.length + 1) % 64 + 64) % 64;

        ByteBuffer buffer = ByteBuffer.allocate(msgBytes.length + 1 + paddingLength + 8);
        buffer.order(ByteOrder.LITTLE_ENDIAN);

        buffer.put(msgBytes);
        buffer.put((byte) 0x80);

        for (int i = 0; i < paddingLength; i++) {
            buffer.put((byte) 0);
        }

        buffer.putLong(originalLength);

        byte[] paddedMessage = buffer.array();

        int A = 0x67452301;
        int B = 0xefcdab89;
        int C = 0x98badcfe;
        int D = 0x10325476;

        for (int i = 0; i < paddedMessage.length / 64; i++) {

            int[] inc = processBlock(ByteBuffer.wrap(paddedMessage, 64 * i, 64), A, B, C, D);

            A += inc[0];
            B += inc[1];
            C += inc[2];
            D += inc[3];
        }

        return ABCDToString(A, B, C, D);
    }

    /**
     * method calculates increment array for A, B, C, D
     * by taking 64-byte block and starting values
     */
    private int[] processBlock(ByteBuffer blockBuff, int A, int B, int C, int D) {

        blockBuff.order(ByteOrder.LITTLE_ENDIAN);

        int[] X = new int[16];

        for (int j = 0; j < 16; j++) {
            X[j] = blockBuff.getInt();
        }

        int a = A, b = B, c = C, d = D;

        for (int j = 0; j < 64; j++) {

            int F, k;

            if (j < 16) {
                F = (b & c) | (~b & d);
                k = j;
            } else if (j < 32) {
                F = (b & d) | (c & ~d);
                k = (5 * j + 1) % 16;
            } else if (j < 48) {
                F = b ^ c ^ d;
                k = (3 * j + 5) % 16;
            } else {
                F = c ^ (b | ~d);
                k = (7 * j) % 16;
            }

            F = F + a + X[k] + T[j];

            a = d;
            d = c;
            c = b;
            b = b + Integer.rotateLeft(F, S[j]);
        }

        int[] result = new int[4];
        result[0] = a;
        result[1] = b;
        result[2] = c;
        result[3] = d;
        return result;
    }

    private String ABCDToString(int A, int B, int C, int D) {
        ByteBuffer result = ByteBuffer.allocate(16);
        result.order(ByteOrder.LITTLE_ENDIAN);
        result.putInt(A);
        result.putInt(B);
        result.putInt(C);
        result.putInt(D);

        byte[] digest = result.array();

        StringBuilder hex = new StringBuilder();
        for (byte b : digest) {
            hex.append(String.format("%02x", b));
        }

        return hex.toString();
    }

    public String hashFile(Path filePath) throws IOException {
        StreamingMD5 md5 = new StreamingMD5();

        try (InputStream is = Files.newInputStream(filePath)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = is.read(buffer)) != -1) {
                md5.update(buffer, read);
            }
        }

        return md5.finish();
    }

    public String hashMessageAndSave(String message, Path outputFile) throws IOException {
        String hash = md5(message);
        Path parent = outputFile.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        Files.writeString(outputFile, hash);
        return hash;
    }

    public String hashFileAndSave(Path filePath) throws IOException {
        String hash = hashFile(filePath);
        Path hashFile = Path.of(filePath + ".md5");
        Files.writeString(hashFile, hash);
        return hash;
    }

    public Lab2Response verifyFile(Path filePath) throws IOException {
        Path hashFile = Path.of(filePath.toString() + ".md5");

        if (!Files.exists(hashFile)) {
            return new Lab2Response("-","There is no hash for this path");
        } else {
            String expected = Files.readString(hashFile).trim();
            String actual = hashFile(filePath);
            if (expected.equalsIgnoreCase(actual)) {
                return new Lab2Response(expected,"File is good");
            } else {
                return new Lab2Response(expected,"File is damaged or modified");
            }
        }
    }

    public class StreamingMD5 {

        private int A = 0x67452301;
        private int B = 0xefcdab89;
        private int C = 0x98badcfe;
        private int D = 0x10325476;

        private long totalBytes = 0;
        private byte[] buffer = new byte[64];
        private int bufferOffset = 0;

        private void processPart(byte[] part) {
            int[] inc = processBlock(ByteBuffer.wrap(part), A, B, C, D);

            A += inc[0];
            B += inc[1];
            C += inc[2];
            D += inc[3];
        }

        public void update(byte[] data, int length) {
            int i = 0;
            totalBytes += length;

            while (length > 0) {
                int toCopy = Math.min(length, 64 - bufferOffset);
                System.arraycopy(data, i, buffer, bufferOffset, toCopy);

                bufferOffset += toCopy;
                i += toCopy;
                length -= toCopy;

                if (bufferOffset == 64) {
                    processPart(buffer);

                    bufferOffset = 0;
                }
            }
        }

        public String finish() {
            long bitLength = totalBytes * 8;

            buffer[bufferOffset++] = (byte) 0x80;

            if (bufferOffset > 56) {
                while (bufferOffset < 64) buffer[bufferOffset++] = 0;
                processPart(buffer);

                bufferOffset = 0;
            }

            while (bufferOffset < 56) buffer[bufferOffset++] = 0;

            ByteBuffer bb = ByteBuffer.wrap(buffer);
            bb.order(ByteOrder.LITTLE_ENDIAN);
            bb.position(56);
            bb.putLong(bitLength);

            processPart(buffer);

            String res = ABCDToString(A, B, C, D);

            reset();

            return res;
        }

        public void reset() {
            A = 0x67452301;
            B = 0xefcdab89;
            C = 0x98badcfe;
            D = 0x10325476;

            totalBytes = 0;
            buffer = new byte[64];
            bufferOffset = 0;
        }
    }
}
