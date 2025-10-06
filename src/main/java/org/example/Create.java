package org.example;

public class Create extends Element {
    private double nextEventTime;

    public Create(String name, Distribution distribution, double delayMean, Double delayDeviation) {
        super(name, distribution, delayMean, delayDeviation);
    }

    @Override
    public void outAct() {
        nextEventTime = currentTime + getDelay();
        super.outAct();
    }

    @Override
    public void printInfo() {
        super.printInfo();
        System.out.println("======================");
    }

    @Override
    public double getNextEventTime() {
        return nextEventTime;
    }
}
