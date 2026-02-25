package lab.secure.backend;

import lab.secure.backend.service.Lab1Service;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Lab1ServiceTest {

    private final Lab1Service service = new Lab1Service();

    // ===============================
    // generatePseudoRandomSequence
    // ===============================

    @Test
    void shouldGenerateCorrectSequence() {
        // Known LCG parameters -> deterministic sequence
        List<Long> seq = service.generatePseudoRandomSequence(
                5, 5, 1, 16, 3L);

        // manually calculated values
        // x1 = (5*3+1) % 16 = 0
        // x2 = (5*0+1) % 16 = 1
        // x3 = (5*1+1) % 16 = 6
        // x4 = (5*6+1) % 16 = 15
        // x5 = (5*15+1)%16 = 12

        assertEquals(List.of(0L,1L,6L,15L,12L), seq);
    }

    @Test
    void sequenceSizeShouldMatchN() {
        List<Long> seq = service.generatePseudoRandomSequence(100, 7, 3, 31, 1L);
        assertEquals(100, seq.size());
    }

    // ===============================
    // gcd
    // ===============================

    @Test
    void gcdShouldWorkForBasicNumbers() {
        assertEquals(1, service.gcd(17L, 4L));
        assertEquals(6, service.gcd(54L, 24L));
        assertEquals(5, service.gcd(5L, 10L));
    }

    @Test
    void gcdShouldWorkWhenArgumentsSwapped() {
        assertEquals(6, service.gcd(24L, 54L));
    }

    @Test
    void gcdOfSameNumberShouldBeNumber() {
        assertEquals(7, service.gcd(7L, 7L));
    }

    // ===============================
    // writeLongListToFile
    // ===============================

    @Test
    void shouldWriteNumbersToFile() throws Exception {
        List<Long> data = List.of(1L, 2L, 3L, 4L);
        String filename = "test_numbers.txt";

        service.writeLongListToFile(data, filename);

        File file = new File(filename);
        assertTrue(file.exists());

        List<String> lines = Files.readAllLines(file.toPath());
        assertEquals(List.of("1","2","3","4"), lines);

        file.delete();
    }

    // ===============================
    // calculatePeriodOfPseudoRandomSequenceGenerator
    // ===============================

    @Test
    void shouldCalculateCorrectPeriodForSimpleLCG() {
        Long period = service.calculatePeriodOfPseudoRandomSequenceGenerator(
                5, 1, 16, 3L);

        // For these parameters period = 16
        assertEquals(16L, period);
    }

    @Test
    void periodShouldNotExceedLimit() {
        Long period = service.calculatePeriodOfPseudoRandomSequenceGenerator(
                3, 3, Integer.MAX_VALUE, 1L);

        assertTrue(period <= 1_000_000);
    }

    // ===============================
    // estimatePiUsingCesaro
    // ===============================

    @Test
    void piEstimationShouldBeReasonable() {
        Double pi = service.estimatePiUsingCesaro(
                5000, 16807, 0, 2147483647, 31L);

        assertTrue(pi > 2.8 && pi < 3.5);
    }

    @Test
    void piEstimationImprovesWithMoreSamples() {
        Double piSmall = service.estimatePiUsingCesaro(
                1000, 16807, 0, 2147483647, 31L);

        Double piLarge = service.estimatePiUsingCesaro(
                100000, 16807, 0, 2147483647, 31L);

        double errorSmall = Math.abs(Math.PI - piSmall);
        double errorLarge = Math.abs(Math.PI - piLarge);

        assertTrue(errorLarge <= errorSmall || errorLarge < 0.2);
    }
}
