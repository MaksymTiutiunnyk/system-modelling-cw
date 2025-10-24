package org.example;

public class Create extends Element {
    public Create(String name, double delayMean) {
        super(name, delayMean);
    }

    @Override
    public void outAct() {
        tNext = tCurrent + getExponentialDelay();

        final Process nextProcess = getNextProcess();
        if (nextProcess != null) {
            nextProcess.inAct();
        }

        super.outAct();
    }

    private Process getNextProcess() {
        if (transitions.isEmpty()) {
            return null;
        }

        Process bestProcess = transitions.getFirst().process();
        int minQueue = bestProcess.getCurrentQueueLength();
        int bestPriority = transitions.getFirst().priority();

        for (Transition transition : transitions) {
            int queue = transition.process().getCurrentQueueLength();
            int priority = transition.priority();
            if (queue < minQueue || (queue == minQueue && priority > bestPriority)) {
                minQueue = queue;
                bestPriority = priority;
                bestProcess = transition.process();
            }
        }
        return bestProcess;
    }

}
