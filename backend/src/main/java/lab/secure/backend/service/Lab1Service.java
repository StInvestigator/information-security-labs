package lab.secure.backend.service;

import org.springframework.stereotype.Service;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class Lab1Service {

    public List<Long> generatePseudoRandomSequence(Integer n, Integer a, Integer c, Integer m, Long x0) {
        List<Long> result = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            x0 = ((a * x0) % m + c) % m;
            result.add(x0);
        }

        return result;
    }

    public Long gcd(Long a, Long b) {
        if (a < b) {
            return gcd(b, a);
        }
        long r = a % b;
        if (r == 0) return b;
        return gcd(b, r);
    }

    public void writeLongListToFile(List<Long> list, String filename) {
        try (PrintWriter writer = new PrintWriter(filename)) {
            list.forEach(writer::println);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    public Long calculatePeriodOfPseudoRandomSequenceGenerator(Integer a, Integer c, Integer m, Long x0) {
        long cnt = 0L;
        Long next = x0;
        do {
            next = generatePseudoRandomSequence(1, a, c, m, next).get(0);
            cnt++;
        } while (!Objects.equals(next, x0) && cnt < 1_000_000);
        return cnt;
    }

    public Double estimatePiUsingCesaro(Integer pairsCount, Integer a, Integer c, Integer m, Long x0) {
        List<Long> numbers = generatePseudoRandomSequence(pairsCount * 2, a, c, m, x0);
        long cnt = 0;
        for (int i = 0; i < numbers.size(); i += 2) {
            long x = numbers.get(i);
            long y = numbers.get(i + 1);
            if (gcd(x, y) == 1) {
                cnt++;
            }
        }
        double probability = (double) cnt / pairsCount;
        return Math.sqrt(6.0 / probability);
    }
}
