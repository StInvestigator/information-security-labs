package lab.secure.backend.controller;

import lab.secure.backend.dto.lab2.Lab2Response;
import lab.secure.backend.service.Lab2Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<Lab2Response> hashString(@RequestBody String message) throws IOException {
        return ResponseEntity.ok(
                new Lab2Response(lab2Service.hashMessageAndSave(message.trim(), Path.of("lab2\\message.md5")),
                        "Hash of your message was successfully created"));
    }

    @PostMapping("hash-file")
    public ResponseEntity<Lab2Response> hashFile(@RequestBody String path) {
        try {
            return ResponseEntity.ok(
                    new Lab2Response(lab2Service.hashFileAndSave(Path.of(path.trim())),
                            "File`s hash was successfully created"));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("verify-file")
    public ResponseEntity<Lab2Response> verifyFile(@RequestBody String path) {
        try{
            return ResponseEntity.ok(lab2Service.verifyFile(Path.of(path.trim())));
        }
        catch (Exception e){
            return ResponseEntity.notFound().build();
        }
    }
}
