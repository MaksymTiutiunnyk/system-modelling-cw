package org.example;

import java.util.*;

public class Processor extends Element {
    private int currentQueueLength;
    private double sumQueueLength, sumWorkload;

    private final Queue<Double> enqueueTimes = new LinkedList<>();
    private int numLongWaitingClients = 0;
    private final double longWaitingThreshold = 10.0;

    private int numArrived = 0;

    public Processor(String name, double delayMean) {
        super(name, delayMean);
        tNext = Double.MAX_VALUE;
    }

    public void inAct() {
        ++numArrived;

        if (state == State.IDLE) {
            state = State.BUSY;
            tNext = tCurrent + getExponentialDelay();
        } else {
            ++currentQueueLength;
            enqueueTimes.add(tCurrent);
        }
    }

    @Override
    public void outAct() {
        if (currentQueueLength > 0) {
            --currentQueueLength;
            tNext = tCurrent + getExponentialDelay();

            Double enqueueTime = enqueueTimes.poll();
            if (enqueueTime != null) {
                double waitingTime = tCurrent - enqueueTime;
                if (waitingTime > longWaitingThreshold) {
                    ++numLongWaitingClients;
                }
            }
        } else {
            tNext = Double.MAX_VALUE;
            state = State.IDLE;
        }

        super.outAct();
    }

    @Override
    public void printResult() {
        super.printResult();

        double averageQueueLength = (tCurrent > 0) ? sumQueueLength / tCurrent : 0.0;
        double averageWaitingTime = (numArrived > 0) ? sumQueueLength / numArrived : 0.0;
        double averageBankTime = (numArrived > 0) ? (sumQueueLength + sumWorkload) / numArrived : 0.0;
        double averageWorkload = (tCurrent > 0) ? sumWorkload / tCurrent : 0.0;
        double percentLongWaiting = (numArrived > 0) ? 100.0 * numLongWaitingClients / numArrived : 0.0;

        System.out.println("Average length of queue = " + averageQueueLength);
        System.out.println("Average waiting time = " + averageWaitingTime);
        System.out.println("Average bank time = " + averageBankTime);
        System.out.println("Average workload = " + averageWorkload);
        System.out.println("Percent of clients who waited more than " + longWaitingThreshold + " minutes = " + percentLongWaiting + "%");
    }

    @Override
    public void printInfo() {
        super.printInfo();
        System.out.println("; currentQueueLength = " + currentQueueLength);
    }

    @Override
    public void gatherStatistics(double delta) {
        sumQueueLength += currentQueueLength * delta;
        sumWorkload += (state == State.BUSY ? 1.0 : 0.0) * delta;
    }

    public int getCurrentQueueLength() {
        return currentQueueLength;
    }

    public double getAverageQueueLength() {
        return sumQueueLength / tCurrent;
    }

    public double getAverageBankTime() {
        return (sumQueueLength + sumWorkload) / numArrived;
    }
}
