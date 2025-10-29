package org.example;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.ui.ApplicationFrame;
import org.jfree.chart.ui.Layer;
import org.jfree.chart.ui.RectangleAnchor;
import org.jfree.chart.ui.TextAnchor;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.awt.*;
import java.util.*;
import java.util.List;

public class WarmupEstimator extends ApplicationFrame {
    private static final int NUM_RUNS = 5;
    private static final double T_SIMULATION = 500_000;
    private static final double DELTA_T = 1000;
    private static final double EPSILON = 0.05;

    public WarmupEstimator(String title) {
        super(title);
    }

    public static void main(String[] args) {
        List<List<Double>> allRuns = new ArrayList<>();

        for (int run = 0; run < NUM_RUNS; ++run) {
            Random.setSeed(run + 1);
            List<Double> trajectory = runLongSimulationAndCollect();
            allRuns.add(trajectory);
        }

        double tWarmup = findWarmupTime(allRuns);

        int m = allRuns.getFirst().size();
        double[] averageTrajectory = new double[m];
        for (int i = 0; i < m; ++i) {
            double sum = 0.0;
            for (List<Double> run : allRuns) sum += run.get(i);
            averageTrajectory[i] = sum / NUM_RUNS;
        }

        System.out.printf("\nEstimated warm-up duration: %.2f time units (ε = %.2f)\n", tWarmup, EPSILON);

        WarmupEstimator chart = new WarmupEstimator("Warm-up Detection (Average Bank Time)");
        chart.plot(averageTrajectory, tWarmup);
    }

    private static List<Double> runLongSimulationAndCollect() {
        Creator creator = new Creator("GENERATOR", 1);
        Processor p1 = new Processor("CASHIER1", 4.5);
        Processor p2 = new Processor("CASHIER2", 4.5);
        Processor p3 = new Processor("CASHIER3", 4.5);
        Processor p4 = new Processor("CASHIER4", 4.5);
        Processor p5 = new Processor("CASHIER5", 4.5);

        creator.addTransitions(new Transition(5, p1), new Transition(4, p2),
                new Transition(3, p3), new Transition(2, p4), new Transition(1, p5));

        Model model = new Model(Arrays.asList(creator, p1, p2, p3, p4, p5));

        List<Double> trajectory = new ArrayList<>();
        double tCurrent = 0.0;
        while (tCurrent < T_SIMULATION) {
            model.simulate(tCurrent + DELTA_T, false, null, false);
            double averageBankTime = (p1.getAverageBankTime() + p2.getAverageBankTime() +
                    p3.getAverageBankTime() + p4.getAverageBankTime() + p5.getAverageBankTime()) / 5.0;
            trajectory.add(averageBankTime);
            tCurrent += DELTA_T;
        }
        return trajectory;
    }

    private static double findWarmupTime(List<List<Double>> allRuns) {
        int m = allRuns.getFirst().size();

        for (int k = 0; k < m; ++k) {
            boolean stable = true;

            for (int i = 0; i < allRuns.size(); ++i) {
                for (int j = i + 1; j < allRuns.size(); ++j) {
                    double r1 = allRuns.get(i).get(k);
                    double r2 = allRuns.get(j).get(k);
                    if (Math.abs(r1 - r2) / Math.max(r1, r2) > EPSILON) {
                        stable = false;
                        break;
                    }
                }
                if (!stable) break;
            }

            if (stable) {
                return k * DELTA_T;
            }
        }
        return T_SIMULATION;
    }

    private void plot(double[] averageBankTime, double tWarmup) {
        XYSeries series = new XYSeries("Average Bank Time");
        for (int i = 0; i < averageBankTime.length; ++i) {
            series.add(i * DELTA_T, averageBankTime[i]);
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(series);

        JFreeChart chart = ChartFactory.createXYLineChart(
                "Average Bank Time vs Simulation Time",
                "Simulation Time (minutes)",
                "Average Bank Time (minutes)",
                dataset
        );

        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(Color.white);
        plot.setRangeGridlinePaint(Color.gray);

        ValueMarker marker = new ValueMarker(tWarmup, Color.RED, new BasicStroke(2.0f));
        marker.setLabel("tWarmup = " + String.format("%.0f", tWarmup));
        marker.setLabelFont(new Font("SansSerif", Font.BOLD, 12));
        marker.setLabelAnchor(RectangleAnchor.TOP_RIGHT);
        marker.setLabelTextAnchor(TextAnchor.BOTTOM_RIGHT);
        plot.addDomainMarker(marker, Layer.FOREGROUND);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(900, 600));
        setContentPane(chartPanel);
        pack();
        setVisible(true);
    }
}
