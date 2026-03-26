package lab.secure.backend.controller;

import lab.secure.backend.service.Lab3Service;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@RestController
@RequestMapping("/api/lab3")
public class Lab3Controller {

    private final Lab3Service lab3Service;

    public Lab3Controller(Lab3Service lab3Service) {
        this.lab3Service = lab3Service;
    }

    @PostMapping("/encrypt")
    public ResponseEntity<?> encrypt(
            @RequestParam("file") MultipartFile file,
            @RequestParam("password") String password
    ) {
        try {
            Lab3Service.GeneratedFile result = lab3Service.encryptFile(file, password);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + result.downloadFilename() + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(new InputStreamResource(new ByteArrayInputStream(result.bytes())));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PostMapping("/decrypt")
    public ResponseEntity<?> decrypt(
            @RequestParam("file") MultipartFile file,
            @RequestParam("password") String password
    ) {
        try {
            Lab3Service.GeneratedFile result = lab3Service.decryptFile(file, password);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + result.downloadFilename() + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(new InputStreamResource(new ByteArrayInputStream(result.bytes())));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }
}