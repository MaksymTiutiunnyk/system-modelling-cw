package org.example;

import java.util.Arrays;
import java.util.List;

public class ProbabilityMoveSelector implements MoveSelector {
    private final List<ProbabilityMove> moves;

    public ProbabilityMoveSelector(ProbabilityMove... moves) {
        this.moves = Arrays.asList(moves);
    }

    public record ProbabilityMove(double probability, Process process) {}

    @Override
    public Process getNextProcess() {
        if (moves != null && !moves.isEmpty()) {
            double probability = RandomGenerator.getUniform(0, 1);
            for (ProbabilityMove move : moves) {
                probability -= move.probability;
                if (probability <= 0) {
                    return move.process;
                }
            }
        }
        return null;
    }
}
