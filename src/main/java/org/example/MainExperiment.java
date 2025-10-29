package org.example;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainExperiment {
    private static final int NUM_RUNS = 25;
    private static final int T_SIMULATION = 1600_000;
    private static final int T_WARMUP = 237_000;

    public static void main(String[] args) {
        List<Double> results = new ArrayList<>();

        for (int i = 0; i < NUM_RUNS; ++i) {
            Random.setSeed(i + 1);
            double result = simulateOneRun();
            results.add(result);
            System.out.printf("Run %d: averageBankTime = %.4f\n", i + 1, result);
        }

        double averageBankTime = results.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        System.out.println("\n========== RESULTS ==========");
        System.out.printf("Simulation time = %d\n", T_SIMULATION);
        System.out.printf("Total AverageBankTime = %.2f\n", averageBankTime);
    }

    private static double simulateOneRun() {
        Creator creator = new Creator("GENERATOR", 1);
        Processor p1 = new Processor("CASHIER1", 4.5);
        Processor p2 = new Processor("CASHIER2", 4.5);
        Processor p3 = new Processor("CASHIER3", 4.5);
        Processor p4 = new Processor("CASHIER4", 4.5);
        Processor p5 = new Processor("CASHIER5", 4.5);

        creator.addTransitions(new Transition(5, p1), new Transition(4, p2),
                new Transition(3, p3), new Transition(2, p4), new Transition(1, p5));

        Model model = new Model(Arrays.asList(creator, p1, p2, p3, p4, p5));
        model.simulate(T_SIMULATION + T_WARMUP, true, T_WARMUP, false);

        return (p1.getAverageBankTime() + p2.getAverageBankTime() + p3.getAverageBankTime() +
                p4.getAverageBankTime() + p5.getAverageBankTime()) / 5.0;
    }
}
