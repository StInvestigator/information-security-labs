package lab.secure.backend.service;

import org.springframework.stereotype.Service;
import javax.crypto.Cipher;
import java.io.ByteArrayOutputStream;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

@Service
public class Lab4Service {

    private static final String ALGORITHM = "RSA";
    private static final String TRANSFORMATION = "RSA/ECB/PKCS1Padding";
    private static final int KEY_SIZE = 2048;

    // Для RSA 2048 біт (256 байт) з PKCS1Padding максимальний розмір блоку для шифрування = 256 - 11 = 245 байт
    private static final int MAX_ENCRYPT_BLOCK = 245;
    private static final int MAX_DECRYPT_BLOCK = 256;

    public KeyPair generateKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(ALGORITHM);
        keyPairGenerator.initialize(KEY_SIZE);
        return keyPairGenerator.generateKeyPair();
    }

    public byte[] encrypt(byte[] data, byte[] publicKeyBytes) throws Exception {
        PublicKey publicKey = KeyFactory.getInstance(ALGORITHM)
                .generatePublic(new X509EncodedKeySpec(publicKeyBytes));

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);

        return processInBlocks(data, cipher, MAX_ENCRYPT_BLOCK);
    }

    public byte[] decrypt(byte[] data, byte[] privateKeyBytes) throws Exception {
        PrivateKey privateKey = KeyFactory.getInstance(ALGORITHM)
                .generatePrivate(new PKCS8EncodedKeySpec(privateKeyBytes));

        Cipher cipher = Cipher.getInstance(TRANSFORMATION);
        cipher.init(Cipher.DECRYPT_MODE, privateKey);

        return processInBlocks(data, cipher, MAX_DECRYPT_BLOCK);
    }

    private byte[] processInBlocks(byte[] data, Cipher cipher, int maxBlockSize) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int offset = 0;

        while (offset < data.length) {
            int length = Math.min(data.length - offset, maxBlockSize);
            byte[] block = cipher.doFinal(data, offset, length);
            out.write(block);
            offset += length;
        }

        return out.toByteArray();
    }
}