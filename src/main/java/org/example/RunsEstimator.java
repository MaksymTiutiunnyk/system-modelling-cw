package org.example;

import java.util.*;

public class RunsEstimator {
    private static final int NUM_RUNS = 5;
    private static final int T_SIMULATION = 1_000_000;
    private static final int T_WARMUP = 237_000;
    private static final double EPSILON = 0.05;
    private static final double BETA = 0.95;

    public static void main(String[] args) {
        List<Double> results = new ArrayList<>();

        for (int i = 0; i < NUM_RUNS; ++i) {
            Random.setSeed(i + 1);
            double result = simulateOneRun();
            results.add(result);
            System.out.printf("Run %d: averageBankTime = %.2f\n", i + 1, result);
        }

        double mean = results.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double variance = results.stream()
                .mapToDouble(x -> Math.pow(x - mean, 2))
                .sum() / (results.size() - 1);
        double sigma = Math.sqrt(variance);

        double numRuns = variance / (Math.pow(EPSILON, 2) * (1 - BETA));
        System.out.println("\n========== RESULTS ==========");
        System.out.printf("Mean = %.2f\nStd. deviation σ = %.2f\nDesired precision ε = %.2f\nConfidence β = %.2f\n",
                mean, sigma, EPSILON, BETA);
        System.out.printf("Required numRuns ≥ %.2f\n", numRuns);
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
        model.simulate(T_SIMULATION, true, T_WARMUP, false);

        return (p1.getAverageBankTime() + p2.getAverageBankTime() + p3.getAverageBankTime() +
                p4.getAverageBankTime() + p5.getAverageBankTime()) / 5.0;
    }
}
