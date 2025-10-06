package org.example;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class ProbabilityMoveSelector implements MoveSelector {
    private final List<ProbabilityMove> moves;

    public ProbabilityMoveSelector(ProbabilityMove... moves) {
        this.moves = Arrays.asList(moves);
    }

    public record ProbabilityMove(double probability, Process process) {}

    @Override
    public Optional<Process> getNextProcess() {
        if (moves != null && !moves.isEmpty()) {
            double probability = RandomGenerator.getUniform(0, 1);
            for (ProbabilityMove move : moves) {
                probability -= move.probability;
                if (probability <= 0) {
                    return Optional.ofNullable(move.process);
                }
            }
        }
        return Optional.empty();
    }
}
