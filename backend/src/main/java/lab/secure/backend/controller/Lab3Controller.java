package lab.secure.backend.controller;

import lab.secure.backend.service.Lab3Service;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.IOException;
import java.nio.file.Files;

@RestController
@RequestMapping("/api/lab3")
public class Lab3Controller {

    private final Lab3Service lab3Service;

    public Lab3Controller(Lab3Service lab3Service) {
        this.lab3Service = lab3Service;
    }

    @PostMapping("/encrypt")
    public ResponseEntity<StreamingResponseBody> encrypt(
            @RequestParam("file") MultipartFile file,
            @RequestParam("password") String password
    ) throws IOException {

        Lab3Service.GeneratedFile result = lab3Service.encryptFile(file, password);

        StreamingResponseBody stream = out -> {
            try (var in = Files.newInputStream(result.path())) {
                in.transferTo(out);
            }
        };

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + result.downloadFilename() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(Files.size(result.path()))
                .body(stream);
    }

    @PostMapping("/decrypt")
    public ResponseEntity<StreamingResponseBody> decrypt(
            @RequestParam("file") MultipartFile file,
            @RequestParam("password") String password
    ) throws IOException {

        Lab3Service.GeneratedFile result = lab3Service.decryptFile(file, password);

        StreamingResponseBody stream = out -> {
            try (var in = Files.newInputStream(result.path())) {
                in.transferTo(out);
            }
        };

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + result.downloadFilename() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(Files.size(result.path()))
                .body(stream);
    }
}