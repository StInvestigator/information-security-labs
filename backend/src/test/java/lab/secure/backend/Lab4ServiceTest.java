package lab.secure.backend;

import lab.secure.backend.service.Lab4Service;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class Lab4ServiceTest {

    private Lab4Service lab4Service;

    @BeforeEach
    void setUp() {
        lab4Service = new Lab4Service();
    }

    @Test
    void generateKeyPair_ShouldReturnValidKeys() throws Exception {
        KeyPair keyPair = lab4Service.generateKeyPair();

        assertNotNull(keyPair);
        assertNotNull(keyPair.getPublic());
        assertNotNull(keyPair.getPrivate());
        assertEquals("RSA", keyPair.getPublic().getAlgorithm());
    }

    @Test
    void encryptAndDecrypt_ShortMessage_ShouldReturnOriginalString() throws Exception {
        KeyPair keyPair = lab4Service.generateKeyPair();
        byte[] publicKey = keyPair.getPublic().getEncoded();
        byte[] privateKey = keyPair.getPrivate().getEncoded();

        byte[] originalData = "Hello RSA!".getBytes();

        byte[] encryptedData = lab4Service.encrypt(originalData, publicKey);
        assertNotNull(encryptedData);
        assertFalse(Arrays.equals(originalData, encryptedData));

        byte[] decryptedData = lab4Service.decrypt(encryptedData, privateKey);
        assertArrayEquals(originalData, decryptedData);
    }

    @Test
    void encryptAndDecrypt_LargeMessage_ShouldProcessInBlocksSuccessfully() throws Exception {
        KeyPair keyPair = lab4Service.generateKeyPair();
        byte[] publicKey = keyPair.getPublic().getEncoded();
        byte[] privateKey = keyPair.getPrivate().getEncoded();

        byte[] largeData = new byte[500];
        Arrays.fill(largeData, (byte) 'A');

        byte[] encryptedData = lab4Service.encrypt(largeData, publicKey);
        assertTrue(encryptedData.length > largeData.length);

        byte[] decryptedData = lab4Service.decrypt(encryptedData, privateKey);
        assertArrayEquals(largeData, decryptedData);
    }

    @Test
    void decrypt_WithWrongPrivateKey_ShouldThrowException() throws Exception {
        KeyPair keyPair1 = lab4Service.generateKeyPair();
        KeyPair keyPair2 = lab4Service.generateKeyPair();

        byte[] originalData = "Top Secret".getBytes();
        byte[] encryptedData = lab4Service.encrypt(originalData, keyPair1.getPublic().getEncoded());

        Exception exception = assertThrows(Exception.class, () -> {
            lab4Service.decrypt(encryptedData, keyPair2.getPrivate().getEncoded());
        });

        assertNotNull(exception);
    }

    @Test
    void encrypt_SameDataTwice_ShouldProduceDifferentCiphertext() throws Exception {
        KeyPair keyPair = lab4Service.generateKeyPair();
        byte[] data = "Secret Message".getBytes();

        byte[] encrypted1 = lab4Service.encrypt(data, keyPair.getPublic().getEncoded());
        byte[] encrypted2 = lab4Service.encrypt(data, keyPair.getPublic().getEncoded());

        assertFalse(Arrays.equals(encrypted1, encrypted2), "Ciphertexts should differ due to PKCS1 padding");

        assertArrayEquals(data, lab4Service.decrypt(encrypted1, keyPair.getPrivate().getEncoded()));
        assertArrayEquals(data, lab4Service.decrypt(encrypted2, keyPair.getPrivate().getEncoded()));
    }

    @Test
    void encryptAndDecrypt_EmptyArray_ShouldProcessSuccessfully() throws Exception {
        KeyPair keyPair = lab4Service.generateKeyPair();
        byte[] emptyData = new byte[0];

        byte[] encryptedData = lab4Service.encrypt(emptyData, keyPair.getPublic().getEncoded());
        assertNotNull(encryptedData);

        byte[] decryptedData = lab4Service.decrypt(encryptedData, keyPair.getPrivate().getEncoded());
        assertEquals(0, decryptedData.length, "Decrypted empty data should have length 0");
    }

    @Test
    void encrypt_WithCorruptedPublicKey_ShouldThrowException() {
        byte[] invalidKey = "This is not a valid RSA key format".getBytes();
        byte[] data = "Data".getBytes();

        assertThrows(InvalidKeySpecException.class, () -> {
            lab4Service.encrypt(data, invalidKey);
        });
    }
}