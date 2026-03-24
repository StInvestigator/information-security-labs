package lab.secure.backend.controller;

import lab.secure.backend.dto.lab2.Lab2Response;
import lab.secure.backend.service.Lab2Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

@RestController
@RequestMapping("/api/lab2")
public class Lab2Controller {

    @Autowired
    private Lab2Service lab2Service;

    @GetMapping("run")
    public ResponseEntity<String> runLab2(String message) {
        return ResponseEntity.ok(lab2Service.md5(message));
    }

    @PostMapping("hash-string")
    public ResponseEntity<Lab2Response> hashString(@RequestBody String message) {
        return ResponseEntity.ok(
                new Lab2Response(lab2Service.md5(message.trim()),
                        "Hash of your message was successfully created"));
    }

    @PostMapping("hash-file")
    public ResponseEntity<Lab2Response> hashFile(@RequestParam("file") MultipartFile file) {
        try {
            return ResponseEntity.ok(
                    new Lab2Response(lab2Service.hashFile(file),
                            "File`s hash was successfully created"));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("verify-file")
    public ResponseEntity<Lab2Response> verifyFile(@RequestParam("file") MultipartFile file,
                                                   @RequestParam("hashFile") MultipartFile hashFile) {
        try{
            return ResponseEntity.ok(lab2Service.verifyFile(file,hashFile));
        }
        catch (Exception e){
            return ResponseEntity.notFound().build();
        }
    }
}
