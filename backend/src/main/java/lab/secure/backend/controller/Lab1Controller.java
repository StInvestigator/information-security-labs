package lab.secure.backend.controller;

import lab.secure.backend.dto.lab1.Lab1Request;
import lab.secure.backend.dto.lab1.Lab1Response;
import lab.secure.backend.service.Lab1Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lab1")
public class Lab1Controller {

    @Autowired
    private Lab1Service lab1Service;

    @PostMapping("run")
    public ResponseEntity<Lab1Response> runLab1(@RequestBody Lab1Request request) {
        var sequence = lab1Service.generatePseudoRandomSequence(
                request.numbersCount,
                request.a,
                request.c,
                request.m,
                request.x0
        );

//        lab1Service.writeLongListToFile(sequence, "lab1\\pseudo_random_numbers.txt");

        var period = lab1Service.calculatePeriodOfPseudoRandomSequenceGenerator(
                request.a,
                request.c,
                request.m,
                request.x0
        );

        var pi = lab1Service.estimatePiUsingCesaro(
                100000,
                request.a,
                request.c,
                request.m,
                request.x0
        );

        return ResponseEntity.ok(new Lab1Response(sequence, period, pi));
    }
}
