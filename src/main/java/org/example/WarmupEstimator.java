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
    private static final double T_SIMULATION = 100_000;
    private static final double DELTA_T = 1000;
    private static final double EPSILON = 0.02;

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

        int m = allRuns.getFirst().size();
        double[] averageBankTimes = new double[m];
        for (int i = 0; i < m; ++i) {
            double sumOnCheckpoint = 0.0;
            for (List<Double> run : allRuns) {
                sumOnCheckpoint += run.get(i);
            }
            averageBankTimes[i] = sumOnCheckpoint / NUM_RUNS;
        }

        double[] suffixMax = new double[m];
        double[] suffixMin = new double[m];
        suffixMax[m - 1] = averageBankTimes[m - 1];
        suffixMin[m - 1] = averageBankTimes[m - 1];
        for (int i = m - 2; i >= 0; --i) {
            suffixMax[i] = Math.max(averageBankTimes[i], suffixMax[i + 1]);
            suffixMin[i] = Math.min(averageBankTimes[i], suffixMin[i + 1]);
        }

        int warmupIndex = -1;
        for (int k = 0; k < m; ++k) {
            if ((suffixMax[k] - suffixMin[k]) / suffixMax[k] <= EPSILON) {
                warmupIndex = k;
                break;
            }
        }

        double tWarmup = (warmupIndex >= 0) ? warmupIndex * DELTA_T : T_SIMULATION;
        System.out.printf("\nEstimated warm-up duration: %.2f time units (ε = %.2f)\n", tWarmup, EPSILON);

        WarmupEstimator chart = new WarmupEstimator("Warm-up Detection (Average Bank Time)");
        chart.plot(averageBankTimes, tWarmup);
    }

    private static List<Double> runLongSimulationAndCollect() {
        Creator creator = new Creator("GENERATOR", 1);

        Processor processor1 = new Processor("CASHIER1", 4.5);
        Processor processor2 = new Processor("CASHIER2", 4.5);
        Processor processor3 = new Processor("CASHIER3", 4.5);
        Processor processor4 = new Processor("CASHIER4", 4.5);
        Processor processor5 = new Processor("CASHIER5", 4.5);

        creator.addTransitions(new Transition(5, processor1), new Transition(4, processor2),
                new Transition(3, processor3), new Transition(2, processor4), new Transition(1, processor5));

        Model model = new Model(Arrays.asList(creator, processor1, processor2, processor3, processor4, processor5));

        List<Double> trajectory = new ArrayList<>();
        double tCurrent = 0.0;
        while (tCurrent < T_SIMULATION) {
            model.simulate(tCurrent + DELTA_T);
            double averageBankTime = (processor1.getAverageBankTime() + processor2.getAverageBankTime() +
                    processor3.getAverageBankTime() + processor4.getAverageBankTime() + processor5.getAverageBankTime()) / 5.0;
            trajectory.add(averageBankTime);
            tCurrent += DELTA_T;
        }
        return trajectory;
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
        marker.setLabel("tWarmup = " + String.format(Locale.US, "%.0f", tWarmup));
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
