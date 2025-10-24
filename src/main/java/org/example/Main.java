package org.example;

import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        Create create = new Create("GENERATOR", 1);

        Process process1 = new Process("CASHIER1", 4.5);
        Process process2 = new Process("CASHIER2", 4.5);
        Process process3 = new Process("CASHIER3", 4.5);
        Process process4 = new Process("CASHIER4", 4.5);
        Process process5 = new Process("CASHIER5", 4.5);

        create.addTransitions(new Transition(5, process1), new Transition(4, process2),
                new Transition(3, process3), new Transition(2, process4), new Transition(1, process5));

        Model model = new Model(Arrays.asList(create, process1, process2, process3, process4, process5));
        model.simulate(100000);
    }
}