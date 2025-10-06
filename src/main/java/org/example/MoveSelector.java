package org.example;

import java.util.Optional;

@FunctionalInterface
public interface MoveSelector {
    Optional<Process> getNextProcess();
}
