package org.example;

import java.util.Random;

public class RandomGenerator {
    public static double getRandomByDistribution(Distribution distribution, double mean, Double deviation) {
        if (distribution == null) return mean;

        return switch (distribution) {
            case Distribution.EXPONENTIAL -> getExponential(mean);
            case Distribution.NORMAL -> getNormal(mean, deviation);
            case Distribution.UNIFORM -> getUniform(mean, deviation);
        };
    }

    public static double getExponential(double mean) {
        return -mean * Math.log(getNonZeroRandomNumber());
    }

    public static double getUniform(double min, double max) {
        return min + (max - min) * getNonZeroRandomNumber();
    }

    public static double getNormal(double mean, double deviation) {
        return mean + deviation * new Random().nextGaussian();
    }

    private static double getNonZeroRandomNumber() {
        double number;
        do {
            number = Math.random();
        } while (number == 0);
        return number;
    }
}
