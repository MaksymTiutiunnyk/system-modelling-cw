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
        if (moves.isEmpty()) {
            return null;
        }

        Process bestProcess = moves.getFirst().process();
        int minQueue = bestProcess.getCurrentQueueLength();
        int bestPriority = moves.getFirst().priority();

        for (Move move : moves) {
            int queue = move.process().getCurrentQueueLength();
            int priority = move.priority();
            if (queue < minQueue || (queue == minQueue && priority > bestPriority)) {
                minQueue = queue;
                bestPriority = priority;
                bestProcess = move.process();
            }
        }
        return bestProcess;
    }

}
