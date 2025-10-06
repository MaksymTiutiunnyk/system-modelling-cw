package org.example;

public abstract class Element {
    protected final String name;
    protected double currentTime, delayMean;
    private final Double delayDeviation;
    protected int numProcessed;
    private final Distribution distribution;
    protected State state;
    protected MoveSelector moveSelector;

    public Element(String name, Distribution distribution, double delayMean, Double delayDeviation) {
        this.name = name;
        this.distribution = distribution;
        this.delayMean = delayMean;
        this.delayDeviation = delayDeviation;
        state = State.IDLE;
    }

    protected final double getDelay() {
        return RandomGenerator.getRandomByDistribution(distribution, delayMean, delayDeviation);
    }

    public void inAct(double tStart) {
        throw new UnsupportedOperationException("Unimplemented");
    }

    public void outAct() {
        ++numProcessed;
        if (moveSelector != null) {
            moveSelector.getNextProcess().ifPresent(p -> p.inAct(currentTime));
        }
    }

    public void doStatistics(double delta) {}

    public void printResult() {
        System.out.println(name + ": processed = " + numProcessed);
    }

    public void printInfo() {
        System.out.println("Name: " + name + ": state = " + state + "; processed = " + numProcessed + "; tNext = " + (getNextEventTime() == Double.MAX_VALUE ? "-" : getNextEventTime()));
    }

    public abstract double getNextEventTime();

    public String getName() {
        return name;
    }

    public void setCurrentTime(double currentTime) {
        this.currentTime = currentTime;
    }

    public int getNumProcessed() {
        return numProcessed;
    }

    public void setMoveSelector(MoveSelector moveSelector) {
        this.moveSelector = moveSelector;
    }
}
