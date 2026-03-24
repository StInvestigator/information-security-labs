package lab.secure.backend.controller;

import lab.secure.backend.service.Lab4Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import java.security.KeyPair;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/lab4")
public class Lab4Controller {

    @Autowired
    private Lab4Service rsaService;

    @GetMapping("/generate-keys")
    public ResponseEntity<Map<String, String>> generateKeys() throws Exception {
        KeyPair keyPair = rsaService.generateKeyPair();

        String publicKeyBase64 = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
        String privateKeyBase64 = Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded());

        Map<String, String> keys = new HashMap<>();
        keys.put("publicKey", publicKeyBase64);
        keys.put("privateKey", privateKeyBase64);

        return ResponseEntity.ok(keys);
    }

    @PostMapping("/encrypt")
    public ResponseEntity<?> encryptFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("publicKey") MultipartFile publicKeyFile) {

        try {
            String keyString = new String(publicKeyFile.getBytes()).replaceAll("\\s+", "");
            byte[] pubKeyBytes = Base64.getDecoder().decode(keyString);

            byte[] encryptedData = rsaService.encrypt(file.getBytes(), pubKeyBytes);

            return buildFileResponse(encryptedData, file.getOriginalFilename() + ".rsa");

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid public key format. Ensure the file contains a valid Base64 string.");
        } catch (InvalidKeySpecException e) {
            return ResponseEntity.badRequest().body("Key structure error. Are you sure you uploaded a PUBLIC key?");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error during encryption: " + e.getMessage());
        }
    }

    @PostMapping("/decrypt")
    public ResponseEntity<?> decryptFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("privateKey") MultipartFile privateKeyFile) {

        try {
            String keyString = new String(privateKeyFile.getBytes()).replaceAll("\\s+", "");
            byte[] privKeyBytes = Base64.getDecoder().decode(keyString);

            byte[] decryptedData = rsaService.decrypt(file.getBytes(), privKeyBytes);

            String originalName = file.getOriginalFilename() != null ?
                    file.getOriginalFilename().replace(".rsa","") : "decrypted_file";

            return buildFileResponse(decryptedData, originalName);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid private key format. Expected a Base64 string.");
        } catch (InvalidKeySpecException e) {
            return ResponseEntity.badRequest().body("Key structure error. Are you sure you uploaded a PRIVATE key?");
        } catch (BadPaddingException | IllegalBlockSizeException e) {
            return ResponseEntity.badRequest().body("Decryption failed. You might be using the wrong private key, or the file is corrupted.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error during decryption: " + e.getMessage());
        }
    }

    private ResponseEntity<byte[]> buildFileResponse(byte[] data, String filename) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(data.length)
                .body(data);
    }
}