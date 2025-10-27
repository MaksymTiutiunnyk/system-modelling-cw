package org.example;

public class Random {
    private final static java.util.Random random = new java.util.Random(1);

    public static double nextExponential(double mean) {
        double number;
        do {
            number = random.nextDouble();
        } while (number == 0);
        return -mean * Math.log(number);
    }

    public static void setSeed(long seed) {
        random.setSeed(seed);
    }
}
