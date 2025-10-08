package org.example;

@FunctionalInterface
public interface MoveSelector {
    Process getNextProcess();
}
