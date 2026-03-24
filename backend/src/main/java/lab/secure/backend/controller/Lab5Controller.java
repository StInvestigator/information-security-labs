package lab.secure.backend.controller;

import lab.secure.backend.service.Lab5Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.KeyPair;
import java.security.SignatureException;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/lab5")
public class Lab5Controller {

    @Autowired
    private Lab5Service dsaService;

    @GetMapping("/generate-keys")
    public ResponseEntity<Map<String, String>> generateKeys() throws Exception {
        KeyPair keyPair = dsaService.generateKeyPair();

        Map<String, String> keys = new HashMap<>();
        keys.put("publicKey", Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded()));
        keys.put("privateKey", Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded()));

        return ResponseEntity.ok(keys);
    }

    @PostMapping("/sign")
    public ResponseEntity<?> signFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("privateKey") MultipartFile privateKeyFile) {

        try {
            String keyString = new String(privateKeyFile.getBytes()).replaceAll("\\s+", "");
            byte[] privKeyBytes = Base64.getDecoder().decode(keyString);

            byte[] signatureData = dsaService.sign(file.getBytes(), privKeyBytes);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getOriginalFilename() + ".sig\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(signatureData);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid key format. Ensure the file contains a valid Base64 string.");
        } catch (InvalidKeySpecException e) {
            return ResponseEntity.badRequest().body("Key structure error. Are you sure you uploaded a PRIVATE key?");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error during signing: " + e.getMessage());
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("signature") MultipartFile signatureFile,
            @RequestParam("publicKey") MultipartFile publicKeyFile) {

        try {
            String keyString = new String(publicKeyFile.getBytes()).replaceAll("\\s+", "");
            byte[] pubKeyBytes = Base64.getDecoder().decode(keyString);

            boolean isValid = dsaService.verify(file.getBytes(), signatureFile.getBytes(), pubKeyBytes);

            Map<String, Boolean> response = new HashMap<>();
            response.put("valid", isValid);

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid public key format. Expected a Base64 string.");
        } catch (InvalidKeySpecException e) {
            return ResponseEntity.badRequest().body("Key structure error. Are you sure you uploaded a PUBLIC key?");
        } catch (SignatureException e) {
            return ResponseEntity.badRequest().body("The signature file is corrupted or has an invalid format.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error during verification: " + e.getMessage());
        }
    }
}