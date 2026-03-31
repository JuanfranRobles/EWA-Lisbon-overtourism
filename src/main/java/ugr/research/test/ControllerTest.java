package ugr.research.test;

import java.io.PrintWriter;

import ugr.research.controller.Controller;
import ugr.research.model.ModelParameters;
import ugr.research.statistics.Statistics;

public class ControllerTest {
    public static void main(String[] args) {
        ModelParameters modelParameters = new ModelParameters();
        modelParameters.readParameters(args[0]);
        PrintWriter out = new PrintWriter(System.out, true);
        modelParameters.printParameters(out);
        Controller controller = new Controller(modelParameters, "none");
        Statistics stats = controller.runModel();
        stats.computeStatistics();
        if (modelParameters.getMetricsActive()) {
            stats.computeMetricsStatistics();
        }
        stats.printSummaryStats(out, false);
        stats.printSummaryStatsByDistricts(out, false);
        if (modelParameters.getMetricsActive()) {
            stats.printSummaryStatsMetrics(out, false);
            stats.printSummaryStatsMetricsByDistricts(out, false);
        }
    }
    
}
