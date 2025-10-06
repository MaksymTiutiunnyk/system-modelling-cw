package org.example;

import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Queue;

public class Process extends Element {
    private int currentQueueLength, numFailed;
    private final int maxQueueLength, numServers;
    private double averageQueueLength, averageWorkload;
    private final Queue<Double> nextEventTimes;

    public Process(String name, Distribution distribution, double delayMean, Double delayDeviation, int maxQueueLength, int numServers) {
        super(name, distribution, delayMean, delayDeviation);
        this.maxQueueLength = maxQueueLength;
        this.numServers = numServers;
        nextEventTimes = new PriorityQueue<>(numServers, Double::compare);
    }

    @Override
    public void inAct(double tStart) {
        if (nextEventTimes.size() < numServers) {
            state = State.BUSY;
            nextEventTimes.add(tStart + getDelay());
        } else {
            if (currentQueueLength < maxQueueLength) {
                ++currentQueueLength;
            } else {
                ++numFailed;
            }
        }
    }

    @Override
    public void outAct() {
        nextEventTimes.poll();
        if (currentQueueLength > 0) {
            --currentQueueLength;
            nextEventTimes.add(currentTime + getDelay());
        } else if (nextEventTimes.isEmpty()) {
            state = State.IDLE;
        }
        super.outAct();
    }

    @Override
    public void printInfo() {
        super.printInfo();
        System.out.println("processing = " + nextEventTimes.size() + "; queue = " + currentQueueLength + "; failure = " + numFailed);
        System.out.println("======================");
    }

    @Override
    public double getNextEventTime() {
        return Optional.ofNullable(nextEventTimes.peek()).orElse(Double.MAX_VALUE);
    }

    @Override
    public void printResult() {
        System.out.println("======================");
        System.out.println("\nProcess " + name);
        super.printResult();
        System.out.println("Failures = " + numFailed);
        System.out.println("Mean length of queue = " + averageQueueLength / currentTime);
        System.out.println("Mean waiting time = " + averageQueueLength / (numProcessed + numFailed));
        System.out.println("Mean workload = " + averageWorkload / currentTime);
        System.out.println("Failure probability = " + (double) numFailed / (numProcessed + numFailed));
    }

    @Override
    public void doStatistics(double delta) {
        averageQueueLength += currentQueueLength * delta;
        averageWorkload += nextEventTimes.size() * delta;
    }

    public int getNumFailed() {
        return numFailed;
    }

    public int getCurrentQueueLength() {
        return currentQueueLength;
    }

    public int getMaxQueueLength() {
        return maxQueueLength;
    }

    public boolean isQueueFull() {
        return currentQueueLength >= maxQueueLength;
    }
}
