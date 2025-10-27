package org.example;

public class Creator extends Element {
    public Creator(String name, double delayMean) {
        super(name, delayMean);
        tNext = 0;
    }

    @Override
    public void outAct() {
        tNext = tCurrent + getExponentialDelay();

        final Processor nextProcessor = getNextProcessor();
        if (nextProcessor != null) {
            nextProcessor.inAct();
        }

        super.outAct();
    }

    private Processor getNextProcessor() {
        if (transitions.isEmpty()) {
            return null;
        }

        Processor bestProcessor = transitions.getFirst().processor();
        int minQueue = bestProcessor.getCurrentQueueLength();
        int bestPriority = transitions.getFirst().priority();

        for (Transition transition : transitions) {
            int queue = transition.processor().getCurrentQueueLength();
            int priority = transition.priority();
            if (queue < minQueue || (queue == minQueue && priority > bestPriority)) {
                minQueue = queue;
                bestPriority = priority;
                bestProcessor = transition.processor();
            }
        }
        return bestProcessor;
    }
}
