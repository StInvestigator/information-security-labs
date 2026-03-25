package lab.secure.backend;

import lab.secure.backend.service.Lab5Service;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.security.SignatureException;

import static org.junit.jupiter.api.Assertions.*;

class Lab5ServiceTest {

    private Lab5Service lab5Service;
    private KeyPair keyPair;

    @BeforeEach
    void setUp() throws Exception {
        lab5Service = new Lab5Service();
        keyPair = lab5Service.generateKeyPair();
    }

    @Test
    void generateKeyPair_ShouldReturnValidKeys() {
        assertNotNull(keyPair);
        assertEquals("DSA", keyPair.getPublic().getAlgorithm());
    }

    @Test
    void sign_ShouldGenerateNonEmptySignature() throws Exception {
        byte[] data = "Document to sign".getBytes();
        byte[] signature = lab5Service.sign(data, keyPair.getPrivate().getEncoded());

        assertNotNull(signature);
        assertTrue(signature.length > 0);
    }

    @Test
    void verify_WithValidSignatureAndOriginalData_ShouldReturnTrue() throws Exception {
        byte[] data = "Important Contract".getBytes();
        byte[] signature = lab5Service.sign(data, keyPair.getPrivate().getEncoded());

        boolean isValid = lab5Service.verify(data, signature, keyPair.getPublic().getEncoded());
        assertTrue(isValid, "Подпись должна быть валидной для оригинальных данных");
    }

    @Test
    void verify_WithTamperedData_ShouldReturnFalse() throws Exception {
        byte[] originalData = "Pay $100".getBytes();
        byte[] tamperedData = "Pay $900".getBytes();

        byte[] signature = lab5Service.sign(originalData, keyPair.getPrivate().getEncoded());

        boolean isValid = lab5Service.verify(tamperedData, signature, keyPair.getPublic().getEncoded());
        assertFalse(isValid, "Подпись не должна подходить к измененным данным");
    }

    @Test
    void verify_WithDifferentPublicKey_ShouldReturnFalse() throws Exception {
        byte[] data = "Hello World".getBytes();
        byte[] signature = lab5Service.sign(data, keyPair.getPrivate().getEncoded());

        KeyPair maliciousKeyPair = lab5Service.generateKeyPair();

        boolean isValid = lab5Service.verify(data, signature, maliciousKeyPair.getPublic().getEncoded());
        assertFalse(isValid, "Подпись не должна пройти проверку чужим публичным ключом");
    }

    @Test
    void signAndVerify_EmptyData_ShouldWork() throws Exception {
        byte[] emptyData = new byte[0];

        byte[] signature = lab5Service.sign(emptyData, keyPair.getPrivate().getEncoded());
        assertNotNull(signature);

        boolean isValid = lab5Service.verify(emptyData, signature, keyPair.getPublic().getEncoded());
        assertTrue(isValid, "Signature of empty data should be valid");
    }

    @Test
    void verify_WithGarbageSignature_ShouldThrowSignatureException() {
        byte[] data = "Valid Data".getBytes();
        byte[] garbageSignature = "Random bytes not forming a valid ASN.1 DSA signature".getBytes();

        assertThrows(SignatureException.class, () -> {
            lab5Service.verify(data, garbageSignature, keyPair.getPublic().getEncoded());
        });
    }

    @Test
    void verify_WithValidSignatureButEmptyData_ShouldReturnFalse() throws Exception {
        byte[] data = "Data".getBytes();
        byte[] signature = lab5Service.sign(data, keyPair.getPrivate().getEncoded());

        boolean isValid = lab5Service.verify(new byte[0], signature, keyPair.getPublic().getEncoded());
        assertFalse(isValid, "Signature from non-empty data should not validate empty data");
    }
}