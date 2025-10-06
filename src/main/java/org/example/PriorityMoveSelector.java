package org.example;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class PriorityMoveSelector implements MoveSelector {
    private final List<PriorityMove> moves;

    public PriorityMoveSelector(PriorityMove... moves) {
        this.moves = Arrays.asList(moves);
        this.moves.sort((t1, t2) -> t2.priority - t1.priority);
    }

    public record PriorityMove(int priority, Process process) {}

    @Override
    public Optional<Process> getNextProcess() {
        if (moves != null) {
            for (PriorityMove move : moves) {
                if (!move.process.isQueueFull()) {
                    return Optional.of(move.process);
                }
            }
        }
        return Optional.empty();
    }
}
