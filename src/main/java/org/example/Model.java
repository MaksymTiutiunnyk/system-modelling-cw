package org.example;

import java.util.List;

public class Model {
    private double tNext, tCurrent;
    private final List<Element> elements;
    private Element nextElement;

    public Model(List<Element> elements) {
        this.elements = elements;
    }

    public void simulate(double tSimulation) {
        while (tCurrent < tSimulation) {
            chooseNextElement();
            doStatistics();
            advanceTime();
            act();
            displayInfo();
        }
        displayStatistics();
    }

    private void chooseNextElement() {
        tNext = Double.MAX_VALUE;
        for (Element element : elements) {
            if (element.getNextEventTime() < tNext) {
                tNext = element.getNextEventTime();
                nextElement = element;
            }
        }
        System.out.println("\nIt's time for event in " + nextElement.getName() + ", time = " + tNext);
    }

    private void doStatistics() {
        elements.forEach(element -> element.doStatistics(tNext - tCurrent));
    }

    private void advanceTime() {
        tCurrent = tNext;
        elements.forEach(element -> element.setCurrentTime(tCurrent));
    }

    private void act() {
        nextElement.outAct();
        elements.stream()
                .filter(element -> element.getNextEventTime() == tCurrent)
                .forEach(Element::outAct);
    }

    private void displayInfo() {
        elements.forEach(Element::printInfo);
        System.out.println();
    }

    private void displayStatistics() {
        int numProcessed = 0;
        int numFailed = 0;

        for (Element element : elements) {
            element.printResult();
            if (element instanceof Create) {
                numProcessed = element.getNumProcessed();
            } else {
                numFailed += ((Process) element).getNumFailed();
            }
        }

        System.out.println("Total failed: " + numFailed);
        System.out.println("Total failure probability: " + (double) numFailed / (numProcessed + numFailed));
    }
}
