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
        System.out.println("======================");
        System.out.println("\nProcess " + name);
        super.printResult();

        double meanQueueLength = (tCurrent > 0) ? sumQueueLength / tCurrent : 0.0;
        double meanWaitingTime = (numArrived > 0) ? sumQueueLength / numArrived : 0.0;
        double meanBankTime = (numArrived > 0) ? (sumQueueLength + sumWorkload) / numArrived : 0.0;
        double meanWorkload = (tCurrent > 0) ? sumWorkload / tCurrent : 0.0;
        double percentLongWaiting = (numArrived > 0) ? 100.0 * numLongWaitingClients / numArrived : 0.0;

        System.out.println("Mean length of queue = " + meanQueueLength);
        System.out.println("Mean waiting time = " + meanWaitingTime);
        System.out.println("Mean bank time = " + meanBankTime);
        System.out.println("Mean workload = " + meanWorkload);
        System.out.println("Percent of clients who waited more than " + longWaitingThreshold + " minutes = " + percentLongWaiting + "%");
    }

    @Override
    public void gatherStatistics(double delta) {
        sumQueueLength += currentQueueLength * delta;
        sumWorkload += (state == State.BUSY ? 1.0 : 0.0) * delta;
    }

    public int getCurrentQueueLength() {
        return currentQueueLength;
    }
}
