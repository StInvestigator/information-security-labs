package lab.secure.backend.dto.lab1;

import java.util.List;

public class Lab1Response {
    public List<Long> sequence;
    public Long period;
    public Double estimatedPi;

    public Lab1Response(List<Long> sequence, Long period, Double estimatedPi) {
        this.sequence = sequence;
        this.period = period;
        this.estimatedPi = estimatedPi;
    }
}