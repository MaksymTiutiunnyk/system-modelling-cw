package org.example;

import java.util.Arrays;

public class ModelVerification {
    public static void main(String[] args) {
        Creator creator = new Creator("GENERATOR", 1);

        Processor processor1 = new Processor("CASHIER1", 4.5);
        Processor processor2 = new Processor("CASHIER2", 4.5);
        Processor processor3 = new Processor("CASHIER3", 4.5);
        Processor processor4 = new Processor("CASHIER4", 4.5);
        Processor processor5 = new Processor("CASHIER5", 4.5);

        creator.addTransitions(new Transition(5, processor1), new Transition(4, processor2),
                new Transition(3, processor3), new Transition(2, processor4), new Transition(1, processor5));

        Model model = new Model(Arrays.asList(creator, processor1, processor2, processor3, processor4, processor5));
        model.simulate(100000, false, null, LoggingLevel.debug);
    }
}