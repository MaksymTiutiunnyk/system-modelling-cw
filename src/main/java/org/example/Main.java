package org.example;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        Create create = new Create("CREATE", Distribution.EXPONENTIAL, 2, null);

        Process process1 = new Process("PROCESS1", Distribution.EXPONENTIAL, 0.6, null, Integer.MAX_VALUE, 1);
        Process process2 = new Process("PROCESS2", Distribution.EXPONENTIAL, 0.3, null, Integer.MAX_VALUE, 1);
        Process process3 = new Process("PROCESS3", Distribution.EXPONENTIAL, 0.4, null, Integer.MAX_VALUE, 1);
        Process process4 = new Process("PROCESS4", Distribution.EXPONENTIAL, 0.1, null, Integer.MAX_VALUE, 2);

        MoveSelector determinateMoveSelector = new ProbabilityMoveSelector(new ProbabilityMoveSelector.ProbabilityMove(1, process1));
        create.setMoveSelector(determinateMoveSelector);
        process1.setMoveSelector(new ProbabilityMoveSelector(new ProbabilityMoveSelector.ProbabilityMove(0.15, process2), new ProbabilityMoveSelector.ProbabilityMove(0.13, process3), new ProbabilityMoveSelector.ProbabilityMove(0.3, process4)));
        process2.setMoveSelector(determinateMoveSelector);
        process3.setMoveSelector(determinateMoveSelector);
        process4.setMoveSelector(determinateMoveSelector);

        Model model = new Model(Arrays.asList(create, process1, process2, process3, process4));
        model.simulate(100000);
    }
}