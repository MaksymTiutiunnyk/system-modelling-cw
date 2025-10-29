package org.example;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class Element {
    public enum State {
        IDLE, BUSY
    }

    protected final String name;
    protected State state;
    protected double tCurrent, tNext;
    protected double delayMean;
    protected int numProcessed;
    protected final List<Transition> transitions = new ArrayList<>();

    public Element(String name, double delayMean) {
        this.name = name;
        this.delayMean = delayMean;
        state = State.IDLE;
    }

    protected final double getExponentialDelay() {
        return Random.nextExponential(delayMean);
    }

    public void outAct() {
        ++numProcessed;
    }

    public void gatherStatistics(double delta) {
    }

    public void printResult() {
        System.out.println("\n======================");
        System.out.println(name + ": processed = " + numProcessed);
    }

    public void printInfo() {
        System.out.printf("\nIt's time for element %s at time = %.2f with parameters: state = %s; numProcessed = %d; tNext = %.2f",
                name, tCurrent, state, numProcessed, tNext);
    }

    public double getTNext() {
        return tNext;
    }

    public void setTCurrent(double tCurrent) {
        this.tCurrent = tCurrent;
    }

    public int getNumProcessed() {
        return numProcessed;
    }

    public void addTransitions(Transition... transitions) {
        this.transitions.addAll(Arrays.asList(transitions));
        this.transitions.sort((m1, m2) -> m2.priority() - m1.priority());
    }
}
