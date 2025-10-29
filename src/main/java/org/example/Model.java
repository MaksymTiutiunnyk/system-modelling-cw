package org.example;

import java.util.List;

public class Model {
    private double tNext, tCurrent;
    private final List<Element> elements;

    public Model(List<Element> elements) {
        this.elements = elements;
    }

    public void simulate(double tSimulation, boolean withWarmup, Integer tWarmup, LoggingLevel loggingLevel) {
        while (tCurrent < tSimulation) {
            findNearestEvent();
            if (withWarmup) {
                if (tSimulation > tWarmup) {
                    gatherStatistics();
                }
            } else {
                gatherStatistics();
            }
            advanceTime();
            if (loggingLevel == LoggingLevel.debug) {
                printInfo();
            }
            changeModelState();
        }
        if (loggingLevel != null) {
            displayStatistics();
        }
    }

    private void findNearestEvent() {
        tNext = Double.MAX_VALUE;
        for (Element element : elements) {
            if (element.getTNext() < tNext) {
                tNext = element.getTNext();
            }
        }
    }

    private void gatherStatistics() {
        elements.forEach(element -> element.gatherStatistics(tNext - tCurrent));
    }

    private void advanceTime() {
        tCurrent = tNext;
        elements.forEach(element -> element.setTCurrent(tCurrent));
    }

    private void changeModelState() {
        elements.stream()
                .filter(element -> element.getTNext() == tCurrent)
                .forEach(Element::outAct);
    }

    private void displayStatistics() {
        double averageQueueLength = 0;
        double averageBankTime = 0;
        int numProcessors = 0;
        for (Element element : elements) {
            element.printResult();
            if (element instanceof Processor p) {
                numProcessors++;
                averageQueueLength += p.getAverageQueueLength();
                averageBankTime += p.getAverageBankTime();
            }
        }
        averageQueueLength /= numProcessors;
        averageBankTime /= numProcessors;
        System.out.println("======================\n");
        System.out.println("Average Queue Length: " + averageQueueLength);
        System.out.println("Average Bank Time: " + averageBankTime);
    }

    private void printInfo() {
        for (Element element : elements) {
            element.printInfo();
        }
    }
}
