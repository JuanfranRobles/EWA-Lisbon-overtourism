package ugr.research.view;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

import ugr.research.beans.ModelData;
import ugr.research.controller.Controller;
import ugr.research.model.Model;
import ugr.research.model.ModelParameters;
import ugr.research.statistics.Statistics;
import ugr.research.util.Functions;

/**
 * SA class to run and save results when running the MC model with different
 * parameter configuration from a config base
 * 
 * @author mchica
 * @date 2021/04/15
 * @place Las Palmas GC
 */

public class SensitivityAnalysis {

	// LOGGING
	private static final Logger log = Logger.getLogger(Model.class.getName());

	/**
	 * Static function to run a SA for the alpha parameter (weight of the economic
	 * and social pressure)
	 * 
	 */
	public static void runSA_Alpha(ModelParameters _params, String _paramsFile, File fileAllMC, File fileSummaryMCRuns,
			File fileAllMCLQ, File fileSummaryMCRunsLQ, File fileTimeSeries, File fileMetricsMC) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileAllMC.exists() && !fileAllMC.isDirectory()) {
			fileAllMC.delete();
		}

		if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory()) {
			fileSummaryMCRuns.delete();
		}

		if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory()) {
			fileAllMCLQ.delete();
		}

		if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory()) {
			fileSummaryMCRunsLQ.delete();
		}

		if (fileTimeSeries.exists() && !fileTimeSeries.isDirectory()) {
			fileTimeSeries.delete();
		}

		if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory()) {
			fileMetricsMC.delete();
		}

		// ********************* Array with the alpha values

		// create the arrays with the alpha values
		ArrayList<Double> alphaValues = new ArrayList<Double>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.2"); // step value for the SA

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {

			alphaValues.add(k, valueParam.doubleValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		for (int i = 0; i < alphaValues.size(); i++) {

			// save the current alpha value
			_params.setAlpha(alphaValues.get(i).floatValue());

			File fileTimeSeriesParams = new File(
					fileTimeSeries.getPath().split(".txt")[0] + "_alpha_" + _params.getAlpha() + ".txt");

			if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory()) {
				fileTimeSeriesParams.delete();
			}

			System.out.println("-> OAT for parameter alpha " + alphaValues.get(i));

			log.log(Level.FINE, "\n****** Running Monte-Carlo simulation for OAT configuration: alpha = "
					+ _params.getAlpha() + " \n");

			Statistics stats;

			long time1 = System.currentTimeMillis();

			// running the model with the MC simulations
			stats = controller.runModel();

			long time2 = System.currentTimeMillis();
			System.out
					.println("\n****** " + (double) (time2 - time1) / 1000 + "s spent during the alpha SA simulation");

			// calculate the stats for this run and set the name of this experiment
			stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_" + _params.getPhi()
					+ "_M_" + _params.getNumMigrationAlternatives() + "_MutProb_" + _params.getSTmutProb());
			stats.computeStatistics();
			stats.computeMetricsStatistics();

			PrintWriter out = new PrintWriter(System.out, true);
			_params.printParameters(out);

			// print the stats in the screen
			System.out.println("\n****** Stats of this OAT configuration ******\n");
			stats.printSummaryStatsByDistricts(out, false);
			stats.printSummaryStatsByDistrictByAveragingLastQuartile(out, false);

			// print the stats into a file
			System.out.println("\n****** Stats of this alpha OAT onfiguration also saved into a file ******\n");

			PrintWriter printWriter;

			try {

				// print all the runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileAllMC, true));

				if (fileAllMC.exists() && !fileAllMC.isDirectory())
					stats.printAllStatsByDistrict(printWriter, true);
				else
					stats.printAllStatsByDistrict(printWriter, false);

				printWriter.close();

				// print the summarized MC runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRuns, true));

				if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory())
					stats.printSummaryStatsByDistricts(printWriter, true);
				else
					stats.printSummaryStatsByDistricts(printWriter, false);

				printWriter.close();

				// print all the runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileAllMCLQ, true));

				if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory())
					stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, true);
				else
					stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, false);

				printWriter.close();

				// print the summarized MC runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRunsLQ, true));

				if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory())
					stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, true);
				else
					stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, false);

				printWriter.close();

				// print the time series in a file
				printWriter = new PrintWriter(new FileOutputStream(fileTimeSeriesParams, true));

				if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory())
					stats.printTimeSeriesStats(printWriter, true);
				else
					stats.printTimeSeriesStats(printWriter, false);

				printWriter.close();

				// print the metrics in a file
				printWriter = new PrintWriter(new FileOutputStream(fileMetricsMC, true));

				if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
					stats.printSummaryLTDispersionByDistricts(printWriter, true);
				else
					stats.printSummaryLTDispersionByDistricts(printWriter, false);

				printWriter.close();

			} catch (FileNotFoundException e) {
				e.printStackTrace();

				log.log(Level.SEVERE, e.toString(), e);
			}

		}

	}

	/**
	 * Static function to run a SA for the delta parameter (defined to punish the
	 * migration to new properties)
	 * 
	 */
	public static void runSA_Delta(ModelParameters _params, String _paramsFile, File fileAllMC, File fileSummaryMCRuns,
			File fileAllMCLQ, File fileSummaryMCRunsLQ, File fileTimeSeries, File fileMetricsMC) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileAllMC.exists() && !fileAllMC.isDirectory()) {
			fileAllMC.delete();
		}

		if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory()) {
			fileSummaryMCRuns.delete();
		}

		if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory()) {
			fileAllMCLQ.delete();
		}

		if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory()) {
			fileSummaryMCRunsLQ.delete();
		}

		if (fileTimeSeries.exists() && !fileTimeSeries.isDirectory()) {
			fileTimeSeries.delete();
		}

		if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory()) {
			fileMetricsMC.delete();
		}

		// ********************* Array with the delta values

		// create the arrays with the delta values
		ArrayList<Double> deltaValues = new ArrayList<Double>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.2"); // step value for the SA

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {

			deltaValues.add(k, valueParam.doubleValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		for (int i = 0; i < deltaValues.size(); i++) {

			// save the current delta value
			_params.setDelta(deltaValues.get(i).floatValue());

			File fileTimeSeriesParams = new File(
					fileTimeSeries.getPath().split(".txt")[0] + "_delta_" + _params.getDelta() + ".txt");

			if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory()) {
				fileTimeSeriesParams.delete();
			}

			System.out.println("-> OAT for parameter delta " + deltaValues.get(i));

			log.log(Level.FINE, "\n****** Running Monte-Carlo simulation for OAT configuration: delta = "
					+ _params.getDelta() + " \n");

			Statistics stats;

			long time1 = System.currentTimeMillis();

			// running the model with the MC simulations
			stats = controller.runModel();

			long time2 = System.currentTimeMillis();
			System.out
					.println("\n****** " + (double) (time2 - time1) / 1000 + "s spent during the delta SA simulation");

			// calculate the stats for this run and set the name of this experiment
			stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_" + _params.getPhi()
					+ "_M_" + _params.getNumMigrationAlternatives() + "_MutationProb_" + _params.getSTmutProb());
			stats.computeStatistics();
			stats.computeMetricsStatistics();

			PrintWriter out = new PrintWriter(System.out, true);
			_params.printParameters(out);

			// print the stats in the screen
			System.out.println("\n****** Stats of this OAT configuration ******\n");
			stats.printSummaryStatsByDistricts(out, false);
			stats.printSummaryStatsByDistrictByAveragingLastQuartile(out, false);

			// print the stats into a file
			System.out.println("\n****** Stats of this alpha OAT onfiguration also saved into a file ******\n");

			PrintWriter printWriter;

			try {

				// print all the runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileAllMC, true));

				if (fileAllMC.exists() && !fileAllMC.isDirectory())
					stats.printAllStatsByDistrict(printWriter, true);
				else
					stats.printAllStatsByDistrict(printWriter, false);

				printWriter.close();

				// print the summarized MC runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRuns, true));

				if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory())
					stats.printSummaryStatsByDistricts(printWriter, true);
				else
					stats.printSummaryStatsByDistricts(printWriter, false);

				printWriter.close();

				// print all the runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileAllMCLQ, true));

				if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory())
					stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, true);
				else
					stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, false);

				printWriter.close();

				// print the summarized MC runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRunsLQ, true));

				if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory())
					stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, true);
				else
					stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, false);

				printWriter.close();

				// print the time series in a file
				printWriter = new PrintWriter(new FileOutputStream(fileTimeSeriesParams, true));

				if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory())
					stats.printTimeSeriesStats(printWriter, true);
				else
					stats.printTimeSeriesStats(printWriter, false);

				printWriter.close();

				// print the metrics in a file
				printWriter = new PrintWriter(new FileOutputStream(fileMetricsMC, true));

				if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
					stats.printSummaryLTDispersionByDistricts(printWriter, true);
				else
					stats.printSummaryLTDispersionByDistricts(printWriter, false);

				printWriter.close();

			} catch (FileNotFoundException e) {
				e.printStackTrace();

				log.log(Level.SEVERE, e.toString(), e);
			}
		}

	}

	/**
	 * Static function to run a SA for the phi parameter (defined to depreciate past
	 * migrations)
	 * 
	 */
	public static void runSA_Phi(ModelParameters _params, String _paramsFile, File fileAllMC, File fileSummaryMCRuns,
			File fileAllMCLQ, File fileSummaryMCRunsLQ, File fileTimeSeries, File fileMetricsMC) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileAllMC.exists() && !fileAllMC.isDirectory()) {
			fileAllMC.delete();
		}

		if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory()) {
			fileSummaryMCRuns.delete();
		}

		if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory()) {
			fileAllMCLQ.delete();
		}

		if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory()) {
			fileSummaryMCRunsLQ.delete();
		}

		if (fileTimeSeries.exists() && !fileTimeSeries.isDirectory()) {
			fileTimeSeries.delete();
		}

		if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory()) {
			fileMetricsMC.delete();
		}

		// ********************* Array with the phi values

		// create the arrays with the phi values
		ArrayList<Double> phiValues = new ArrayList<Double>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.2"); // step value for the SA

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {

			phiValues.add(k, valueParam.doubleValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		for (int i = 0; i < phiValues.size(); i++) {

			// save the current phi value
			_params.setPhi(phiValues.get(i).floatValue());

			File fileTimeSeriesParams = new File(
					fileTimeSeries.getPath().split(".txt")[0] + "_phi_" + _params.getPhi() + ".txt");

			if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory()) {
				fileTimeSeriesParams.delete();
			}

			System.out.println("-> OAT for parameter phi " + phiValues.get(i));

			log.log(Level.FINE,
					"\n****** Running Monte-Carlo simulation for OAT configuration: phi = " + _params.getPhi() + " \n");

			Statistics stats;

			long time1 = System.currentTimeMillis();

			// running the model with the MC simulations
			stats = controller.runModel();

			long time2 = System.currentTimeMillis();
			System.out.println("\n****** " + (double) (time2 - time1) / 1000 + "s spent during the phi SA simulation");

			// calculate the stats for this run and set the name of this experiment
			stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_" + _params.getPhi()
					+ "_M_" + _params.getNumMigrationAlternatives() + "_MutationProb_" + _params.getSTmutProb());
			stats.computeStatistics();
			stats.computeMetricsStatistics();

			PrintWriter out = new PrintWriter(System.out, true);
			_params.printParameters(out);

			// print the stats in the screen
			System.out.println("\n****** Stats of this OAT configuration ******\n");
			stats.printSummaryStatsByDistricts(out, false);
			stats.printSummaryStatsByDistrictByAveragingLastQuartile(out, false);

			// print the stats into a file
			System.out.println("\n****** Stats of this alpha OAT onfiguration also saved into a file ******\n");

			PrintWriter printWriter;

			try {

				// print all the runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileAllMC, true));

				if (fileAllMC.exists() && !fileAllMC.isDirectory())
					stats.printAllStatsByDistrict(printWriter, true);
				else
					stats.printAllStatsByDistrict(printWriter, false);

				printWriter.close();

				// print the summarized MC runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRuns, true));

				if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory())
					stats.printSummaryStatsByDistricts(printWriter, true);
				else
					stats.printSummaryStatsByDistricts(printWriter, false);

				printWriter.close();

				// print all the runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileAllMCLQ, true));

				if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory())
					stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, true);
				else
					stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, false);

				printWriter.close();

				// print the summarized MC runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRunsLQ, true));

				if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory())
					stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, true);
				else
					stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, false);

				printWriter.close();

				// print the time series in a file
				printWriter = new PrintWriter(new FileOutputStream(fileTimeSeriesParams, true));

				if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory())
					stats.printTimeSeriesStats(printWriter, true);
				else
					stats.printTimeSeriesStats(printWriter, false);

				printWriter.close();

				// print the metrics in a file
				printWriter = new PrintWriter(new FileOutputStream(fileMetricsMC, true));

				if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
					stats.printSummaryLTDispersionByDistricts(printWriter, true);
				else
					stats.printSummaryLTDispersionByDistricts(printWriter, false);

				printWriter.close();

			} catch (FileNotFoundException e) {
				e.printStackTrace();

				log.log(Level.SEVERE, e.toString(), e);
			}
		}

	}

	/**
	 * Static function to run a SA for the migration alternatives parameter (the
	 * number of vacant cell to consider for the migration)
	 * 
	 */
	public static void runSA_MigrationAlternatives(ModelParameters _params, String _paramsFile, File fileAllMC,
			File fileSummaryMCRuns, File fileAllMCLQ, File fileSummaryMCRunsLQ, File fileTimeSeries,
			File fileMetricsMC) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileAllMC.exists() && !fileAllMC.isDirectory()) {
			fileAllMC.delete();
		}

		if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory()) {
			fileSummaryMCRuns.delete();
		}

		if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory()) {
			fileAllMCLQ.delete();
		}

		if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory()) {
			fileSummaryMCRunsLQ.delete();
		}

		if (fileTimeSeries.exists() && !fileTimeSeries.isDirectory()) {
			fileTimeSeries.delete();
		}

		if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory()) {
			fileMetricsMC.delete();
		}

		// ********************* Array with the migration alternatives (M) values

		// create the arrays with the delta values
		byte[] migrationAlternativesArray = new byte[] { 5, 10, 15, 20, 30, 40 };
		ArrayList<Byte> migrationAlternativesValues = new ArrayList<Byte>();
		// Fill the array with the values
		for (int i = 0; i < migrationAlternativesArray.length; i++) {
			migrationAlternativesValues.add(migrationAlternativesArray[i]);
		}

		Controller controller = new Controller(_params, _paramsFile);

		for (int i = 0; i < migrationAlternativesValues.size(); i++) {

			// save the current delta value
			_params.setNumMigrationAlternatives(migrationAlternativesValues.get(i));

			File fileTimeSeriesParams = new File(
					fileTimeSeries.getPath().split(".txt")[0] + "_M_" + _params.getNumMigrationAlternatives() + ".txt");

			if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory()) {
				fileTimeSeriesParams.delete();
			}

			System.out.println("-> OAT for parameter migration alternatives " + migrationAlternativesValues.get(i));

			log.log(Level.FINE,
					"\n****** Running Monte-Carlo simulation for OAT configuration: migration alternatives = "
							+ _params.getNumMigrationAlternatives() + " \n");

			Statistics stats;

			long time1 = System.currentTimeMillis();

			// running the model with the MC simulations
			stats = controller.runModel();

			long time2 = System.currentTimeMillis();
			System.out.println("\n****** " + (double) (time2 - time1) / 1000
					+ "s spent during the migration alternatives SA simulation");

			// calculate the stats for this run and set the name of this experiment
			stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_" + _params.getPhi()
					+ "_M_" + _params.getNumMigrationAlternatives() + "_MutationProb_" + _params.getSTmutProb());
			stats.computeStatistics();
			stats.computeMetricsStatistics();

			PrintWriter out = new PrintWriter(System.out, true);
			_params.printParameters(out);

			// print the stats in the screen
			System.out.println("\n****** Stats of this OAT configuration ******\n");
			stats.printSummaryStatsByDistricts(out, false);
			stats.printSummaryStatsByDistrictByAveragingLastQuartile(out, false);

			// print the stats into a file
			System.out.println("\n****** Stats of this alpha OAT onfiguration also saved into a file ******\n");

			PrintWriter printWriter;

			try {

				// print all the runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileAllMC, true));

				if (fileAllMC.exists() && !fileAllMC.isDirectory())
					stats.printAllStatsByDistrict(printWriter, true);
				else
					stats.printAllStatsByDistrict(printWriter, false);

				printWriter.close();

				// print the summarized MC runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRuns, true));

				if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory())
					stats.printSummaryStatsByDistricts(printWriter, true);
				else
					stats.printSummaryStatsByDistricts(printWriter, false);

				printWriter.close();

				// print all the runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileAllMCLQ, true));

				if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory())
					stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, true);
				else
					stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, false);

				printWriter.close();

				// print the summarized MC runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRunsLQ, true));

				if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory())
					stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, true);
				else
					stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, false);

				printWriter.close();

				// print the time series in a file
				printWriter = new PrintWriter(new FileOutputStream(fileTimeSeriesParams, true));

				if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory())
					stats.printTimeSeriesStats(printWriter, true);
				else
					stats.printTimeSeriesStats(printWriter, false);

				printWriter.close();

				// print the metrics in a file
				printWriter = new PrintWriter(new FileOutputStream(fileMetricsMC, true));

				if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
					stats.printSummaryLTDispersionByDistricts(printWriter, true);
				else
					stats.printSummaryLTDispersionByDistricts(printWriter, false);

				printWriter.close();

			} catch (FileNotFoundException e) {
				e.printStackTrace();

				log.log(Level.SEVERE, e.toString(), e);
			}
		}

	}

	/**
	 * Static function to run a SA for the ST mutation probability parameter
	 * (defined to flip ST and vacant cells in the same district)
	 * 
	 */
	public static void runSA_MutationProb(ModelParameters _params, String _paramsFile, File fileAllMC,
			File fileSummaryMCRuns, File fileAllMCLQ, File fileSummaryMCRunsLQ, File fileTimeSeries,
			File fileMetricsMC) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileAllMC.exists() && !fileAllMC.isDirectory()) {
			fileAllMC.delete();
		}

		if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory()) {
			fileSummaryMCRuns.delete();
		}

		if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory()) {
			fileAllMCLQ.delete();
		}

		if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory()) {
			fileSummaryMCRunsLQ.delete();
		}

		if (fileTimeSeries.exists() && !fileTimeSeries.isDirectory()) {
			fileTimeSeries.delete();
		}

		if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory()) {
			fileMetricsMC.delete();
		}

		// ********************* Array with the mutation probability values

		// create the arrays with the mutation probability values
		ArrayList<Double> mutationValues = new ArrayList<Double>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("0.1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.02"); // step value for the SA

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {

			mutationValues.add(k, valueParam.doubleValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		for (int i = 0; i < mutationValues.size(); i++) {

			// save the current phi value
			_params.setSTmutProb(mutationValues.get(i).floatValue());
			File fileTimeSeriesParams = new File(
					fileTimeSeries.getPath().split(".txt")[0] + "_STmutPrb_" + _params.getSTmutProb() + ".txt");

			if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory()) {
				fileTimeSeriesParams.delete();
			}

			System.out.println("-> OAT for parameter ST mutation probability " + mutationValues.get(i));

			log.log(Level.FINE,
					"\n****** Running Monte-Carlo simulation for OAT configuration: ST mutation probability = "
							+ _params.getSTmutProb() + " \n");

			Statistics stats;

			long time1 = System.currentTimeMillis();

			// running the model with the MC simulations
			stats = controller.runModel();

			long time2 = System.currentTimeMillis();
			System.out.println("\n****** " + (double) (time2 - time1) / 1000
					+ "s spent during the ST mutation probability SA simulation");

			// calculate the stats for this run and set the name of this experiment
			stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_" + _params.getPhi()
					+ "_M_" + _params.getNumMigrationAlternatives() + "_MutationProb_" + _params.getSTmutProb());
			stats.computeStatistics();
			stats.computeMetricsStatistics();

			PrintWriter out = new PrintWriter(System.out, true);
			_params.printParameters(out);

			// print the stats in the screen
			System.out.println("\n****** Stats of this OAT configuration ******\n");
			stats.printSummaryStatsByDistricts(out, false);
			stats.printSummaryStatsByDistrictByAveragingLastQuartile(out, false);

			// print the stats into a file
			System.out.println("\n****** Stats of this alpha OAT onfiguration also saved into a file ******\n");

			PrintWriter printWriter;

			try {

				// print all the runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileAllMC, true));

				if (fileAllMC.exists() && !fileAllMC.isDirectory())
					stats.printAllStatsByDistrict(printWriter, true);
				else
					stats.printAllStatsByDistrict(printWriter, false);

				printWriter.close();

				// print the summarized MC runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRuns, true));

				if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory())
					stats.printSummaryStatsByDistricts(printWriter, true);
				else
					stats.printSummaryStatsByDistricts(printWriter, false);

				printWriter.close();

				// print all the runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileAllMCLQ, true));

				if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory())
					stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, true);
				else
					stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, false);

				printWriter.close();

				// print the summarized MC runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRunsLQ, true));

				if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory())
					stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, true);
				else
					stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, false);

				printWriter.close();

				// print the time series in a file
				printWriter = new PrintWriter(new FileOutputStream(fileTimeSeriesParams, true));

				if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory())
					stats.printTimeSeriesStats(printWriter, true);
				else
					stats.printTimeSeriesStats(printWriter, false);

				printWriter.close();

				// print the metrics in a file
				printWriter = new PrintWriter(new FileOutputStream(fileMetricsMC, true));

				if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
					stats.printSummaryLTDispersionByDistricts(printWriter, true);
				else
					stats.printSummaryLTDispersionByDistricts(printWriter, false);

				printWriter.close();

			} catch (FileNotFoundException e) {
				e.printStackTrace();

				log.log(Level.SEVERE, e.toString(), e);
			}
		}

	}

	/**
	 * Static function to run a SA for the T (satisfaction threshold) parameter
	 * 
	 */
	public static void runSA_T(ModelParameters _params, String _paramsFile, File fileAllMC, File fileSummaryMCRuns,
			File fileAllMCLQ, File fileSummaryMCRunsLQ, File fileTimeSeries, File fileMetricsMC) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileAllMC.exists() && !fileAllMC.isDirectory()) {
			fileAllMC.delete();
		}

		if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory()) {
			fileSummaryMCRuns.delete();
		}

		if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory()) {
			fileAllMCLQ.delete();
		}

		if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory()) {
			fileSummaryMCRunsLQ.delete();
		}

		if (fileTimeSeries.exists() && !fileTimeSeries.isDirectory()) {
			fileTimeSeries.delete();
		}

		if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory()) {
			fileMetricsMC.delete();
		}

		// ********************* Array with the satisfaction threshold (T) values

		// create the arrays with the satisfaction threshold values
		ArrayList<Byte> tValues = new ArrayList<Byte>();

		// save the values to the array of ratios
		byte minimumValue = 0; // minimum value for the SA
		byte valueParam = 8; // maximum value for the SA
		byte step = 1; // step value for the SA

		int k = 0;
		while (valueParam >= minimumValue) {

			tValues.add(k, valueParam);
			valueParam -= step;
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		for (int i = 0; i < tValues.size(); i++) {

			// save the current satisfaction threshold value
			_params.setSatisfactionThreshold(tValues.get(i));

			File fileTimeSeriesParams = new File(
					fileTimeSeries.getPath().split(".txt")[0] + "_T_" + _params.getSatisfactionThreshold() + ".txt");

			if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory()) {
				fileTimeSeriesParams.delete();
			}

			System.out.println("-> OAT for parameter T " + tValues.get(i));

			log.log(Level.FINE, "\n****** Running Monte-Carlo simulation for OAT configuration: T = "
					+ _params.getSatisfactionThreshold() + " \n");

			Statistics stats;

			long time1 = System.currentTimeMillis();

			// running the model with the MC simulations
			stats = controller.runModel();

			long time2 = System.currentTimeMillis();
			System.out.println("\n****** " + (double) (time2 - time1) / 1000
					+ "s spent during the satisfaction threshold SA simulation");

			// calculate the stats for this run and set the name of this experiment
			stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_" + _params.getPhi()
					+ "_M_" + _params.getNumMigrationAlternatives() + "_MutProb_" + _params.getSTmutProb() + "_T_"
					+ _params.getSatisfactionThreshold());
			stats.computeStatistics();
			stats.computeMetricsStatistics();

			PrintWriter out = new PrintWriter(System.out, true);
			_params.printParameters(out);

			// print the stats in the screen
			System.out.println("\n****** Stats of this OAT configuration ******\n");
			stats.printSummaryStatsByDistricts(out, false);
			stats.printSummaryStatsByDistrictByAveragingLastQuartile(out, false);

			// print the stats into a file
			System.out.println(
					"\n****** Stats of this satisfaction threshold OAT configuration also saved into a file ******\n");

			PrintWriter printWriter;

			try {

				// print all the runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileAllMC, true));

				if (fileAllMC.exists() && !fileAllMC.isDirectory())
					stats.printAllStatsByDistrict(printWriter, true);
				else
					stats.printAllStatsByDistrict(printWriter, false);

				printWriter.close();

				// print the summarized MC runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRuns, true));

				if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory())
					stats.printSummaryStatsByDistricts(printWriter, true);
				else
					stats.printSummaryStatsByDistricts(printWriter, false);

				printWriter.close();

				// print all the runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileAllMCLQ, true));

				if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory())
					stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, true);
				else
					stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, false);

				printWriter.close();

				// print the summarized MC runs in a file
				printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRunsLQ, true));

				if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory())
					stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, true);
				else
					stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, false);

				printWriter.close();

				// print the time series in a file
				printWriter = new PrintWriter(new FileOutputStream(fileTimeSeriesParams, true));

				if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory())
					stats.printTimeSeriesStats(printWriter, true);
				else
					stats.printTimeSeriesStats(printWriter, false);

				printWriter.close();

				// print the metrics in a file
				printWriter = new PrintWriter(new FileOutputStream(fileMetricsMC, true));

				if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
					stats.printSummaryLTDispersionByDistricts(printWriter, true);
				else
					stats.printSummaryLTDispersionByDistricts(printWriter, false);

				printWriter.close();

			} catch (FileNotFoundException e) {
				e.printStackTrace();

				log.log(Level.SEVERE, e.toString(), e);
			}

		}

	}

	/**
	 * Static function to run a SA (OAT) for alpha and delta parameters
	 * 
	 */
	public static void runSA_Alpha_Delta(ModelParameters _params, String _paramsFile, File fileAllMC,
			File fileSummaryMCRuns, File fileAllMCLQ, File fileSummaryMCRunsLQ, File fileTimeSeries,
			File fileMetricsMC) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileAllMC.exists() && !fileAllMC.isDirectory()) {
			fileAllMC.delete();
		}

		if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory()) {
			fileSummaryMCRuns.delete();
		}

		if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory()) {
			fileAllMCLQ.delete();
		}

		if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory()) {
			fileSummaryMCRunsLQ.delete();
		}

		if (fileTimeSeries.exists() && !fileTimeSeries.isDirectory())
			fileTimeSeries.delete();

		if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
			fileMetricsMC.delete();

		// ********************* Arrays

		// create the arrays with the alpha values
		ArrayList<Float> alphaValues = new ArrayList<Float>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.05"); // step value for the SA

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			alphaValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		// ********************* Array with the delta values

		// create the arrays with the delta values
		ArrayList<Float> deltaValues = new ArrayList<Float>();

		// save the values to the array of ratios
		minimumValue = 0; // minimum value for the SA
		valueParam = new BigDecimal("1"); // maximum value for the SA
		step = new BigDecimal("0.05"); // step value for the SA

		k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			deltaValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		for (int i = 0; i < alphaValues.size(); i++) {

			for (int j = 0; j < deltaValues.size(); j++) {

				// set the values to the params for the SA
				_params.setAlpha(alphaValues.get(i));
				_params.setDelta(deltaValues.get(j));

				File fileTimeSeriesParams = new File(fileTimeSeries.getPath().split(".txt")[0] + "_alpha_"
						+ _params.getAlpha() + "_delta_" + _params.getDelta() + ".txt");

				if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory()) {
					fileTimeSeriesParams.delete();
				}

				System.out.println("-> OAT for alpha = " + _params.getAlpha() + " delta = " + _params.getDelta());

				log.log(Level.FINE, "\n****** Running Monte-Carlo simulation for OAT configuration: alpha = "
						+ _params.getAlpha() + " delta = " + _params.getDelta() + " \n");

				Statistics stats;

				long time1 = System.currentTimeMillis();

				// running the model with the MC simulations
				stats = controller.runModel();

				long time2 = System.currentTimeMillis();
				System.out.println("\n****** " + (double) (time2 - time1) / 1000 + "s spent during the OAT simulation");

				// calculate the stats for this run and set the name of this experiment
				stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_"
						+ _params.getPhi() + "_M_" + _params.getNumMigrationAlternatives() + "_MutationProb_"
						+ _params.getSTmutProb());
				stats.computeStatistics();
				stats.computeMetricsStatistics();

				PrintWriter out = new PrintWriter(System.out, true);
				_params.printParameters(out);

				// print the stats in the screen
				System.out.println("\n****** Stats of this OAT configuration ******\n");
				stats.printSummaryStats(out, false);
				stats.printSummaryStatsByAveragingLastQuartile(out, false);

				// print the stats into a file
				System.out.println("\n****** Stats of this OAT configuration also saved into a file ******\n");

				PrintWriter printWriter;

				try {

					// print all the runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileAllMC, true));

					if (fileAllMC.exists() && !fileAllMC.isDirectory())
						stats.printAllStatsByDistrict(printWriter, true);
					else
						stats.printAllStatsByDistrict(printWriter, false);

					printWriter.close();

					// print the summarized MC runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRuns, true));

					if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory())
						stats.printSummaryStatsByDistricts(printWriter, true);
					else
						stats.printSummaryStatsByDistricts(printWriter, false);

					printWriter.close();

					// print all the runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileAllMCLQ, true));

					if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory())
						stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, true);
					else
						stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, false);

					printWriter.close();

					// print the summarized MC runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRunsLQ, true));

					if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory())
						stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, true);
					else
						stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, false);

					printWriter.close();

					// print the time series in a file
					printWriter = new PrintWriter(new FileOutputStream(fileTimeSeriesParams, true));

					if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory())
						stats.printTimeSeriesStats(printWriter, true);
					else
						stats.printTimeSeriesStats(printWriter, false);

					printWriter.close();

					// print the metrics in a file
					printWriter = new PrintWriter(new FileOutputStream(fileMetricsMC, true));

					if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
						stats.printSummaryLTDispersionByDistricts(printWriter, true);
					else
						stats.printSummaryLTDispersionByDistricts(printWriter, false);

					printWriter.close();

				} catch (FileNotFoundException e) {
					e.printStackTrace();

					log.log(Level.SEVERE, e.toString(), e);
				}

			}
		}
	}

	/**
	 * Static function to run a SA (OAT) for alpha and phi parameters
	 * 
	 */
	public static void runSA_Alpha_Phi(ModelParameters _params, String _paramsFile, File fileAllMC,
			File fileSummaryMCRuns, File fileAllMCLQ, File fileSummaryMCRunsLQ, File fileTimeSeries,
			File fileMetricsMC) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileAllMC.exists() && !fileAllMC.isDirectory()) {
			fileAllMC.delete();
		}

		if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory()) {
			fileSummaryMCRuns.delete();
		}

		if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory()) {
			fileAllMCLQ.delete();
		}

		if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory()) {
			fileSummaryMCRunsLQ.delete();
		}

		if (fileTimeSeries.exists() && !fileTimeSeries.isDirectory()) {
			fileTimeSeries.delete();
		}

		if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory()) {
			fileMetricsMC.delete();
		}

		// ********************* Arrays

		// create the arrays with the alpha values
		ArrayList<Float> alphaValues = new ArrayList<Float>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.2"); // step value for the SA

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			alphaValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		// ********************* Array with the phi values

		// create the arrays with the phi values
		ArrayList<Float> phiValues = new ArrayList<Float>();

		// save the values to the array of ratios
		minimumValue = 0; // minimum value for the SA
		valueParam = new BigDecimal("1"); // maximum value for the SA
		step = new BigDecimal("0.2"); // step value for the SA

		k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			phiValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		for (int i = 0; i < alphaValues.size(); i++) {

			for (int j = 0; j < phiValues.size(); j++) {

				// set the values to the params for the SA
				_params.setAlpha(alphaValues.get(i));
				_params.setPhi(phiValues.get(j));

				File fileTimeSeriesParams = new File(fileTimeSeries.getPath().split(".txt")[0] + "_alpha_"
						+ _params.getAlpha() + "_delta_" + _params.getPhi() + ".txt");

				if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory()) {
					fileTimeSeriesParams.delete();
				}

				System.out.println("-> OAT for alpha = " + _params.getAlpha() + " phi = " + _params.getPhi());

				log.log(Level.FINE, "\n****** Running Monte-Carlo simulation for OAT configuration: alpha = "
						+ _params.getAlpha() + " phi = " + _params.getPhi() + " \n");

				Statistics stats;

				long time1 = System.currentTimeMillis();

				// running the model with the MC simulations
				stats = controller.runModel();

				long time2 = System.currentTimeMillis();
				System.out.println("\n****** " + (double) (time2 - time1) / 1000 + "s spent during the OAT simulation");

				// calculate the stats for this run and set the name of this experiment
				stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_"
						+ _params.getPhi() + "_M_" + _params.getNumMigrationAlternatives() + "_MutationProb_"
						+ _params.getSTmutProb());
				stats.computeStatistics();
				stats.computeMetricsStatistics();

				PrintWriter out = new PrintWriter(System.out, true);
				_params.printParameters(out);

				// print the stats in the screen
				System.out.println("\n****** Stats of this OAT configuration ******\n");
				stats.printSummaryStats(out, false);
				stats.printSummaryStatsByAveragingLastQuartile(out, false);

				// print the stats into a file
				System.out.println("\n****** Stats of this OAT configuration also saved into a file ******\n");

				PrintWriter printWriter;

				try {

					// print all the runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileAllMC, true));

					if (fileAllMC.exists() && !fileAllMC.isDirectory())
						stats.printAllStatsByDistrict(printWriter, true);
					else
						stats.printAllStatsByDistrict(printWriter, false);

					printWriter.close();

					// print the summarized MC runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRuns, true));

					if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory())
						stats.printSummaryStatsByDistricts(printWriter, true);
					else
						stats.printSummaryStatsByDistricts(printWriter, false);

					printWriter.close();

					// print all the runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileAllMCLQ, true));

					if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory())
						stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, true);
					else
						stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, false);

					printWriter.close();

					// print the summarized MC runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRunsLQ, true));

					if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory())
						stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, true);
					else
						stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, false);

					printWriter.close();

					// print the time series in a file
					printWriter = new PrintWriter(new FileOutputStream(fileTimeSeriesParams, true));

					if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory())
						stats.printTimeSeriesStats(printWriter, true);
					else
						stats.printTimeSeriesStats(printWriter, false);

					printWriter.close();

					// print the metrics in a file
					printWriter = new PrintWriter(new FileOutputStream(fileMetricsMC, true));

					if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
						stats.printSummaryLTDispersionByDistricts(printWriter, true);
					else
						stats.printSummaryLTDispersionByDistricts(printWriter, false);

					printWriter.close();

				} catch (FileNotFoundException e) {
					e.printStackTrace();

					log.log(Level.SEVERE, e.toString(), e);
				}

			}
		}

	}

	/**
	 * Static function to run a SA (OAT) for alpha and T parameters
	 * 
	 */
	public static void runSA_Alpha_T(ModelParameters _params, String _paramsFile, File fileAllMC,
			File fileSummaryMCRuns, File fileAllMCLQ, File fileSummaryMCRunsLQ, File fileTimeSeries,
			File fileMetricsMC) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileAllMC.exists() && !fileAllMC.isDirectory()) {
			fileAllMC.delete();
		}

		if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory()) {
			fileSummaryMCRuns.delete();
		}

		if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory()) {
			fileAllMCLQ.delete();
		}

		if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory()) {
			fileSummaryMCRunsLQ.delete();
		}

		if (fileTimeSeries.exists() && !fileTimeSeries.isDirectory())
			fileTimeSeries.delete();

		if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
			fileMetricsMC.delete();

		// ********************* Arrays

		// create the arrays with the alpha values
		ArrayList<Float> alphaValues = new ArrayList<Float>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.2"); // step value for the SA

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			alphaValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		// ********************* Array with the T values

		// create the arrays with the satisfaction threshold values
		ArrayList<Byte> tValues = new ArrayList<Byte>();

		// save the values to the array of ratios
		byte tMinimumValue = 0; // minimum value for the SA
		byte tValueParam = 8; // maximum value for the SA
		byte tStep = 1; // step value for the SA

		k = 0;
		while (tValueParam >= tMinimumValue) {
			tValues.add(k, tValueParam);
			tValueParam -= tStep;
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		for (int i = 0; i < alphaValues.size(); i++) {

			for (int j = 0; j < tValues.size(); j++) {

				// set the values to the params for the SA
				_params.setAlpha(alphaValues.get(i));
				_params.setSatisfactionThreshold(tValues.get(j));

				File fileTimeSeriesParams = new File(fileTimeSeries.getPath().split(".txt")[0] + "_alpha_"
						+ _params.getAlpha() + "_T_" + _params.getSatisfactionThreshold() + ".txt");

				if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory()) {
					fileTimeSeriesParams.delete();
				}

				System.out.println(
						"-> OAT for alpha = " + _params.getAlpha() + " T = " + _params.getSatisfactionThreshold());

				log.log(Level.FINE, "\n****** Running Monte-Carlo simulation for OAT configuration: alpha = "
						+ _params.getAlpha() + " T = " + _params.getSatisfactionThreshold() + " \n");

				Statistics stats;

				long time1 = System.currentTimeMillis();

				// running the model with the MC simulations
				stats = controller.runModel();

				long time2 = System.currentTimeMillis();
				System.out.println("\n****** " + (double) (time2 - time1) / 1000 + "s spent during the OAT simulation");

				// calculate the stats for this run and set the name of this experiment
				stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_"
						+ _params.getPhi() + "_M_" + _params.getNumMigrationAlternatives() + "_MutationProb_"
						+ _params.getSTmutProb() + "_T_" + _params.getSatisfactionThreshold());
				stats.computeStatistics();
				stats.computeMetricsStatistics();

				PrintWriter out = new PrintWriter(System.out, true);
				_params.printParameters(out);

				// print the stats in the screen
				System.out.println("\n****** Stats of this OAT configuration ******\n");
				stats.printSummaryStats(out, false);
				stats.printSummaryStatsByAveragingLastQuartile(out, false);

				// print the stats into a file
				System.out.println("\n****** Stats of this OAT configuration also saved into a file ******\n");

				PrintWriter printWriter;

				try {

					// print all the runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileAllMC, true));

					if (fileAllMC.exists() && !fileAllMC.isDirectory())
						stats.printAllStatsByDistrict(printWriter, true);
					else
						stats.printAllStatsByDistrict(printWriter, false);

					printWriter.close();

					// print the summarized MC runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRuns, true));

					if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory())
						stats.printSummaryStatsByDistricts(printWriter, true);
					else
						stats.printSummaryStatsByDistricts(printWriter, false);

					printWriter.close();

					// print all the runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileAllMCLQ, true));

					if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory())
						stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, true);
					else
						stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, false);

					printWriter.close();

					// print the summarized MC runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRunsLQ, true));

					if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory())
						stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, true);
					else
						stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, false);

					printWriter.close();

					// print the time series in a file
					printWriter = new PrintWriter(new FileOutputStream(fileTimeSeriesParams, true));

					if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory())
						stats.printTimeSeriesStats(printWriter, true);
					else
						stats.printTimeSeriesStats(printWriter, false);

					printWriter.close();

					// print the metrics in a file
					printWriter = new PrintWriter(new FileOutputStream(fileMetricsMC, true));

					if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
						stats.printSummaryLTDispersionByDistricts(printWriter, true);
					else
						stats.printSummaryLTDispersionByDistricts(printWriter, false);

					printWriter.close();

				} catch (FileNotFoundException e) {
					e.printStackTrace();

					log.log(Level.SEVERE, e.toString(), e);
				}

			}
		}
	}

	/**
	 * Static function to run a SA (OAT) for delta and phi parameters
	 * 
	 */
	public static void runSA_Delta_Phi(ModelParameters _params, String _paramsFile, File fileAllMC,
			File fileSummaryMCRuns, File fileAllMCLQ, File fileSummaryMCRunsLQ, File fileTimeSeries,
			File fileMetricsMC) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileAllMC.exists() && !fileAllMC.isDirectory()) {
			fileAllMC.delete();
		}

		if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory()) {
			fileSummaryMCRuns.delete();
		}

		if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory()) {
			fileAllMCLQ.delete();
		}

		if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory()) {
			fileSummaryMCRunsLQ.delete();
		}

		if (fileTimeSeries.exists() && !fileTimeSeries.isDirectory()) {
			fileTimeSeries.delete();
		}

		if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory()) {
			fileMetricsMC.delete();
		}

		// ********************* Arrays

		// create the arrays with the delta values
		ArrayList<Float> deltaValues = new ArrayList<Float>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.2"); // step value for the SA

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			deltaValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		// ********************* Array with the delta values

		// create the arrays with the delta values
		ArrayList<Float> phiValues = new ArrayList<Float>();

		// save the values to the array of ratios
		minimumValue = 0; // minimum value for the SA
		valueParam = new BigDecimal("1"); // maximum value for the SA
		step = new BigDecimal("0.2"); // step value for the SA

		k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			phiValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		for (int i = 0; i < deltaValues.size(); i++) {

			for (int j = 0; j < phiValues.size(); j++) {

				// set the values to the params for the SA
				_params.setDelta(deltaValues.get(i));
				_params.setPhi(phiValues.get(j));

				File fileTimeSeriesParams = new File(fileTimeSeries.getPath().split(".txt")[0] + "_delta_"
						+ _params.getDelta() + "_phi_" + _params.getPhi() + ".txt");

				if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory()) {
					fileTimeSeriesParams.delete();
				}

				System.out.println("-> OAT for delta = " + _params.getDelta() + " phi = " + _params.getPhi());

				log.log(Level.FINE, "\n****** Running Monte-Carlo simulation for OAT configuration: delta = "
						+ _params.getDelta() + " phi = " + _params.getPhi() + " \n");

				Statistics stats;

				long time1 = System.currentTimeMillis();

				// running the model with the MC simulations
				stats = controller.runModel();

				long time2 = System.currentTimeMillis();
				System.out.println("\n****** " + (double) (time2 - time1) / 1000 + "s spent during the OAT simulation");

				// calculate the stats for this run and set the name of this experiment
				stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_"
						+ _params.getPhi() + "_M_" + _params.getNumMigrationAlternatives() + "_MutationProb_"
						+ _params.getSTmutProb());
				stats.computeStatistics();
				stats.computeMetricsStatistics();

				PrintWriter out = new PrintWriter(System.out, true);
				_params.printParameters(out);

				// print the stats in the screen
				System.out.println("\n****** Stats of this OAT configuration ******\n");
				stats.printSummaryStats(out, false);
				stats.printSummaryStatsByAveragingLastQuartile(out, false);

				// print the stats into a file
				System.out.println("\n****** Stats of this OAT configuration also saved into a file ******\n");

				PrintWriter printWriter;

				try {

					// print all the runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileAllMC, true));

					if (fileAllMC.exists() && !fileAllMC.isDirectory())
						stats.printAllStatsByDistrict(printWriter, true);
					else
						stats.printAllStatsByDistrict(printWriter, false);

					printWriter.close();

					// print the summarized MC runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRuns, true));

					if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory())
						stats.printSummaryStatsByDistricts(printWriter, true);
					else
						stats.printSummaryStatsByDistricts(printWriter, false);

					printWriter.close();

					// print all the runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileAllMCLQ, true));

					if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory())
						stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, true);
					else
						stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, false);

					printWriter.close();

					// print the summarized MC runs in a file
					printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRunsLQ, true));

					if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory())
						stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, true);
					else
						stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, false);

					printWriter.close();

					// print the time series in a file
					printWriter = new PrintWriter(new FileOutputStream(fileTimeSeriesParams, true));

					if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory())
						stats.printTimeSeriesStats(printWriter, true);
					else
						stats.printTimeSeriesStats(printWriter, false);

					printWriter.close();

					// print the metrics in a file
					printWriter = new PrintWriter(new FileOutputStream(fileMetricsMC, true));

					if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
						stats.printSummaryLTDispersionByDistricts(printWriter, true);
					else
						stats.printSummaryLTDispersionByDistricts(printWriter, false);

					printWriter.close();

				} catch (FileNotFoundException e) {
					e.printStackTrace();

					log.log(Level.SEVERE, e.toString(), e);
				}

			}
		}
	}

	/**
	 * Static function to run a SA (OAT) for T, delta and phi parameters
	 * 
	 */
	public static void runSA_T_Delta_Phi(ModelParameters _params, String _paramsFile, File fileAllMC,
			File fileSummaryMCRuns, File fileAllMCLQ, File fileSummaryMCRunsLQ, File fileTimeSeries,
			File fileMetricsMC) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileAllMC.exists() && !fileAllMC.isDirectory()) {
			fileAllMC.delete();
		}

		if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory()) {
			fileSummaryMCRuns.delete();
		}

		if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory()) {
			fileAllMCLQ.delete();
		}

		if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory()) {
			fileSummaryMCRunsLQ.delete();
		}

		if (fileTimeSeries.exists() && !fileTimeSeries.isDirectory()) {
			fileTimeSeries.delete();
		}

		if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory()) {
			fileMetricsMC.delete();
		}

		// ********************* Arrays

		// ********************* Array with the T values

		// create the arrays with the satisfaction threshold values
		ArrayList<Byte> tValues = new ArrayList<Byte>();

		// save the values to the array of ratios
		byte tMinimumValue = 2; // minimum value for the SA
		byte tValueParam = 6; // maximum value for the SA
		byte tStep = 1; // step value for the SA

		int k = 0;
		while (tValueParam >= tMinimumValue) {
			tValues.add(k, tValueParam);
			tValueParam -= tStep;
			k++;
		}

		// create the arrays with the delta values
		ArrayList<Float> deltaValues = new ArrayList<Float>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.05"); // step value for the SA

		k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			deltaValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		// ********************* Array with the delta values

		// create the arrays with the delta values
		ArrayList<Float> phiValues = new ArrayList<Float>();

		// save the values to the array of ratios
		minimumValue = 0; // minimum value for the SA
		valueParam = new BigDecimal("1"); // maximum value for the SA
		step = new BigDecimal("0.05"); // step value for the SA

		k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			phiValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		for (int t = 0; t < tValues.size(); t++) {
			_params.setSatisfactionThreshold(tValues.get(t));
			for (int i = 0; i < deltaValues.size(); i++) {
				_params.setDelta(deltaValues.get(i));
				for (int j = 0; j < phiValues.size(); j++) {
					_params.setPhi(phiValues.get(j));
					File fileTimeSeriesParams = new File(
							fileTimeSeries.getPath().split(".txt")[0] + "_T_" + _params.getSatisfactionThreshold()
									+ "_delta_" + _params.getDelta() + "_phi_" + _params.getPhi() + ".txt");

					if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory()) {
						fileTimeSeriesParams.delete();
					}

					System.out.println("-> OAT for T = " + _params.getSatisfactionThreshold() + " delta = "
							+ _params.getDelta() + " phi = " + _params.getPhi());

					log.log(Level.FINE,
							"\n****** Running Monte-Carlo simulation for OAT configuration: T = "
									+ _params.getSatisfactionThreshold() + " delta = " + _params.getDelta() + " phi = "
									+ _params.getPhi() + " \n");

					Statistics stats;

					long time1 = System.currentTimeMillis();

					// running the model with the MC simulations
					stats = controller.runModel();

					long time2 = System.currentTimeMillis();
					System.out.println(
							"\n****** " + (double) (time2 - time1) / 1000 + "s spent during the OAT simulation");

					// calculate the stats for this run and set the name of this experiment
					stats.setExpName("T_" + _params.getSatisfactionThreshold() + "_delta_" + _params.getDelta()
							+ "_phi_" + _params.getPhi() + "_M_" + _params.getNumMigrationAlternatives()
							+ "_MutationProb_" + _params.getSTmutProb());
					stats.computeStatistics();
					stats.computeMetricsStatistics();

					PrintWriter out = new PrintWriter(System.out, true);
					_params.printParameters(out);

					// print the stats in the screen
					System.out.println("\n****** Stats of this OAT configuration ******\n");
					stats.printSummaryStats(out, false);
					stats.printSummaryStatsByAveragingLastQuartile(out, false);

					// print the stats into a file
					System.out.println("\n****** Stats of this OAT configuration also saved into a file ******\n");

					PrintWriter printWriter;

					try {

						// print all the runs in a file
						printWriter = new PrintWriter(new FileOutputStream(fileAllMC, true));

						if (fileAllMC.exists() && !fileAllMC.isDirectory())
							stats.printAllStatsByDistrict(printWriter, true);
						else
							stats.printAllStatsByDistrict(printWriter, false);

						printWriter.close();

						// print the summarized MC runs in a file
						printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRuns, true));

						if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory())
							stats.printSummaryStatsByDistricts(printWriter, true);
						else
							stats.printSummaryStatsByDistricts(printWriter, false);

						printWriter.close();

						// print all the runs in a file
						printWriter = new PrintWriter(new FileOutputStream(fileAllMCLQ, true));

						if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory())
							stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, true);
						else
							stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, false);

						printWriter.close();

						// print the summarized MC runs in a file
						printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRunsLQ, true));

						if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory())
							stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, true);
						else
							stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, false);

						printWriter.close();

						// print the time series in a file
						printWriter = new PrintWriter(new FileOutputStream(fileTimeSeriesParams, true));

						if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory())
							stats.printTimeSeriesStats(printWriter, true);
						else
							stats.printTimeSeriesStats(printWriter, false);

						printWriter.close();

						// print the metrics in a file
						printWriter = new PrintWriter(new FileOutputStream(fileMetricsMC, true));

						if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
							stats.printSummaryLTDispersionByDistricts(printWriter, true);
						else
							stats.printSummaryLTDispersionByDistricts(printWriter, false);

						printWriter.close();

					} catch (FileNotFoundException e) {
						e.printStackTrace();

						log.log(Level.SEVERE, e.toString(), e);
					}

				}
			}
		}
	}

	/**
	 * Static function to run a SA (OAT) for T, delta and phi parameters
	 * 
	 */
	public static void runSA_T_Alpha_Delta(ModelParameters _params, String _paramsFile, File fileAllMC,
			File fileSummaryMCRuns, File fileAllMCLQ, File fileSummaryMCRunsLQ, File fileTimeSeries,
			File fileMetricsMC) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileAllMC.exists() && !fileAllMC.isDirectory()) {
			fileAllMC.delete();
		}

		if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory()) {
			fileSummaryMCRuns.delete();
		}

		if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory()) {
			fileAllMCLQ.delete();
		}

		if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory()) {
			fileSummaryMCRunsLQ.delete();
		}

		if (fileTimeSeries.exists() && !fileTimeSeries.isDirectory()) {
			fileTimeSeries.delete();
		}

		if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory()) {
			fileMetricsMC.delete();
		}

		// ********************* Arrays

		// ********************* Array with the T values

		// create the arrays with the satisfaction threshold values
		ArrayList<Byte> tValues = new ArrayList<Byte>();

		// save the values to the array of ratios
		byte tMinimumValue = 2; // minimum value for the SA
		byte tValueParam = 6; // maximum value for the SA
		byte tStep = 1; // step value for the SA

		int k = 0;
		while (tValueParam >= tMinimumValue) {
			tValues.add(k, tValueParam);
			tValueParam -= tStep;
			k++;
		}

		// ********************* Array with the T values

		// create the arrays with the alpha values
		ArrayList<Float> alphaValues = new ArrayList<Float>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.05"); // step value for the SA

		k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			alphaValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		// create the arrays with the delta values
		ArrayList<Float> deltaValues = new ArrayList<Float>();

		// save the values to the array of ratios
		minimumValue = 0; // minimum value for the SA
		valueParam = new BigDecimal("1"); // maximum value for the SA
		step = new BigDecimal("0.05"); // step value for the SA

		k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			deltaValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		for (int t = 0; t < tValues.size(); t++) {
			_params.setSatisfactionThreshold(tValues.get(t));
			for (int j = 0; j < alphaValues.size(); j++) {
				_params.setAlpha(alphaValues.get(j));
				for (int i = 0; i < deltaValues.size(); i++) {
					_params.setDelta(deltaValues.get(i));

					File fileTimeSeriesParams = new File(
							fileTimeSeries.getPath().split(".txt")[0] + "_T_" + _params.getSatisfactionThreshold()
									+ "_alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + ".txt");

					if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory()) {
						fileTimeSeriesParams.delete();
					}

					System.out.println("-> OAT for T = " + _params.getSatisfactionThreshold() + " alpha = "
							+ _params.getAlpha() + " delta = " + _params.getDelta());

					log.log(Level.FINE,
							"\n****** Running Monte-Carlo simulation for OAT configuration: T = "
									+ _params.getSatisfactionThreshold() + " alpha = " + _params.getAlpha()
									+ " delta = " + _params.getDelta() + " \n");

					Statistics stats;

					long time1 = System.currentTimeMillis();

					// running the model with the MC simulations
					stats = controller.runModel();

					long time2 = System.currentTimeMillis();
					System.out.println(
							"\n****** " + (double) (time2 - time1) / 1000 + "s spent during the OAT simulation");

					// calculate the stats for this run and set the name of this experiment
					stats.setExpName("T_" + _params.getSatisfactionThreshold() + "_alpha_" + _params.getAlpha()
							+ "_delta_" + _params.getDelta() + "_M_" + _params.getNumMigrationAlternatives()
							+ "_MutationProb_" + _params.getSTmutProb());
					stats.computeStatistics();
					stats.computeMetricsStatistics();

					PrintWriter out = new PrintWriter(System.out, true);
					_params.printParameters(out);

					// print the stats in the screen
					System.out.println("\n****** Stats of this OAT configuration ******\n");
					stats.printSummaryStats(out, false);
					stats.printSummaryStatsByAveragingLastQuartile(out, false);

					// print the stats into a file
					System.out.println("\n****** Stats of this OAT configuration also saved into a file ******\n");

					PrintWriter printWriter;

					try {

						// print all the runs in a file
						printWriter = new PrintWriter(new FileOutputStream(fileAllMC, true));

						if (fileAllMC.exists() && !fileAllMC.isDirectory())
							stats.printAllStatsByDistrict(printWriter, true);
						else
							stats.printAllStatsByDistrict(printWriter, false);

						printWriter.close();

						// print the summarized MC runs in a file
						printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRuns, true));

						if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory())
							stats.printSummaryStatsByDistricts(printWriter, true);
						else
							stats.printSummaryStatsByDistricts(printWriter, false);

						printWriter.close();

						// print all the runs in a file
						printWriter = new PrintWriter(new FileOutputStream(fileAllMCLQ, true));

						if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory())
							stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, true);
						else
							stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, false);

						printWriter.close();

						// print the summarized MC runs in a file
						printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRunsLQ, true));

						if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory())
							stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, true);
						else
							stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, false);

						printWriter.close();

						// print the time series in a file
						printWriter = new PrintWriter(new FileOutputStream(fileTimeSeriesParams, true));

						if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory())
							stats.printTimeSeriesStats(printWriter, true);
						else
							stats.printTimeSeriesStats(printWriter, false);

						printWriter.close();

						// print the metrics in a file
						printWriter = new PrintWriter(new FileOutputStream(fileMetricsMC, true));

						if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
							stats.printSummaryLTDispersionByDistricts(printWriter, true);
						else
							stats.printSummaryLTDispersionByDistricts(printWriter, false);

						printWriter.close();

					} catch (FileNotFoundException e) {
						e.printStackTrace();

						log.log(Level.SEVERE, e.toString(), e);
					}

				}
			}
		}
	}

	/**
	 * Static function to run a SA (OAT) for alpha, delta and phi parameters
	 * 
	 */
	public static void runSA_Alpha_Delta_Phi(ModelParameters _params, String _paramsFile, File fileAllMC,
			File fileSummaryMCRuns, File fileAllMCLQ, File fileSummaryMCRunsLQ, File fileTimeSeries,
			File fileMetricsMC) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileAllMC.exists() && !fileAllMC.isDirectory()) {
			fileAllMC.delete();
		}

		if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory()) {
			fileSummaryMCRuns.delete();
		}

		if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory()) {
			fileAllMCLQ.delete();
		}

		if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory()) {
			fileSummaryMCRunsLQ.delete();
		}

		if (fileTimeSeries.exists() && !fileTimeSeries.isDirectory()) {
			fileTimeSeries.delete();
		}

		if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory()) {
			fileMetricsMC.delete();
		}

		// ********************* Arrays

		// ********************* Array with the T values

		// create the arrays with the satisfaction threshold values
		ArrayList<Float> alphaValues = new ArrayList<Float>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.2"); // step value for the SA

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			alphaValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		// ********************* Array with the T values

		// create the arrays with the delta values
		ArrayList<Float> deltaValues = new ArrayList<Float>();

		// save the values to the array of ratios
		minimumValue = 0; // minimum value for the SA
		valueParam = new BigDecimal("1"); // maximum value for the SA
		step = new BigDecimal("0.05"); // step value for the SA

		k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			deltaValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		// create the arrays with the phi values
		ArrayList<Float> phiValues = new ArrayList<Float>();

		// save the values to the array of ratios
		minimumValue = 0; // minimum value for the SA
		valueParam = new BigDecimal("1"); // maximum value for the SA
		step = new BigDecimal("0.05"); // step value for the SA

		k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			phiValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		for (int t = 0; t < alphaValues.size(); t++) {
			_params.setAlpha(alphaValues.get(t));
			for (int j = 0; j < deltaValues.size(); j++) {
				_params.setDelta(deltaValues.get(j));
				for (int i = 0; i < phiValues.size(); i++) {
					_params.setPhi(phiValues.get(i));

					File fileTimeSeriesParams = new File(
							fileTimeSeries.getPath().split(".txt")[0] + "_alpha_" + _params.getAlpha()
									+ "_delta_" + _params.getDelta() + "_phi_" + _params.getPhi() + ".txt");

					if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory()) {
						fileTimeSeriesParams.delete();
					}

					System.out.println("-> OAT for alpha = " + _params.getAlpha() + " delta = " + _params.getDelta()
							+ " phi = " + _params.getPhi());

					log.log(Level.FINE,
							"\n****** Running Monte-Carlo simulation for OAT configuration: alpha = "
									+ _params.getAlpha() + " delta = " + _params.getDelta() + " phi = "
									+ _params.getPhi() + " \n");

					Statistics stats;

					long time1 = System.currentTimeMillis();

					// running the model with the MC simulations
					stats = controller.runModel();

					long time2 = System.currentTimeMillis();
					System.out.println(
							"\n****** " + (double) (time2 - time1) / 1000 + "s spent during the OAT simulation");

					// calculate the stats for this run and set the name of this experiment
					stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_"
							+ _params.getPhi() + "_M_" + _params.getNumMigrationAlternatives() + "_MutationProb_"
							+ _params.getSTmutProb());
					stats.computeStatistics();
					stats.computeMetricsStatistics();

					PrintWriter out = new PrintWriter(System.out, true);
					_params.printParameters(out);

					// print the stats in the screen
					System.out.println("\n****** Stats of this OAT configuration ******\n");
					stats.printSummaryStats(out, false);
					stats.printSummaryStatsByAveragingLastQuartile(out, false);

					// print the stats into a file
					System.out.println("\n****** Stats of this OAT configuration also saved into a file ******\n");

					PrintWriter printWriter;

					try {

						// print all the runs in a file
						printWriter = new PrintWriter(new FileOutputStream(fileAllMC, true));

						if (fileAllMC.exists() && !fileAllMC.isDirectory())
							stats.printAllStatsByDistrict(printWriter, true);
						else
							stats.printAllStatsByDistrict(printWriter, false);

						printWriter.close();

						// print the summarized MC runs in a file
						printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRuns, true));

						if (fileSummaryMCRuns.exists() && !fileSummaryMCRuns.isDirectory())
							stats.printSummaryStatsByDistricts(printWriter, true);
						else
							stats.printSummaryStatsByDistricts(printWriter, false);

						printWriter.close();

						// print all the runs in a file
						printWriter = new PrintWriter(new FileOutputStream(fileAllMCLQ, true));

						if (fileAllMCLQ.exists() && !fileAllMCLQ.isDirectory())
							stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, true);
						else
							stats.printAllStatsByDistrictByAveragingLastQuartile(printWriter, false);

						printWriter.close();

						// print the summarized MC runs in a file
						printWriter = new PrintWriter(new FileOutputStream(fileSummaryMCRunsLQ, true));

						if (fileSummaryMCRunsLQ.exists() && !fileSummaryMCRunsLQ.isDirectory())
							stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, true);
						else
							stats.printSummaryStatsByDistrictByAveragingLastQuartile(printWriter, false);

						printWriter.close();

						// print the time series in a file
						printWriter = new PrintWriter(new FileOutputStream(fileTimeSeriesParams, true));

						if (fileTimeSeriesParams.exists() && !fileTimeSeriesParams.isDirectory())
							stats.printTimeSeriesStats(printWriter, true);
						else
							stats.printTimeSeriesStats(printWriter, false);

						printWriter.close();

						// print the metrics in a file
						printWriter = new PrintWriter(new FileOutputStream(fileMetricsMC, true));

						if (fileMetricsMC.exists() && !fileMetricsMC.isDirectory())
							stats.printSummaryLTDispersionByDistricts(printWriter, true);
						else
							stats.printSummaryLTDispersionByDistricts(printWriter, false);

						printWriter.close();

					} catch (FileNotFoundException e) {
						e.printStackTrace();

						log.log(Level.SEVERE, e.toString(), e);
					}

				}
			}
		}
	}

	/**
	 * Static function to run a SA for the calibration parameter alpha (weight of
	 * the economic and social pressure)
	 * 
	 */
	@SuppressWarnings("null")
	public static void runSA_Calibration_Alpha(ModelParameters _params, String _paramsFile, File fileFitness) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileFitness.exists() && !fileFitness.isDirectory()) {
			fileFitness.delete();
		}

		// ********************* Array with the alpha values

		// create the arrays with the alpha values
		ArrayList<Double> alphaValues = new ArrayList<Double>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.25"); // step value for the SA

		// Read the historical data to calculate the fitness and set the calibration
		// weights
		ModelData mD = null;
		try {
			mD = Functions.readModelData(_params.getModelDataFile());
		} catch (IOException e) {
			e.printStackTrace();
		}

		float[][] historicalData = mD.getLTPercentageForAllDistricts();
		int numRows = historicalData.length;
		int numColumns = historicalData[0].length;

		float[][] historicalDataTrimmed = new float[numRows][numColumns - 1];

		// Copy discarding the first column
		for (int j = 1; j < numColumns; j++) {
			int targetCol = j - 1;
			for (int l = 0; l < numRows; l++) {
				historicalDataTrimmed[l][targetCol] = historicalData[l][j];
			}
		}

		// Calibration weights
		float[] weights = new float[] { 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.04347825f, 0.02631579f,
				0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f,
				0.02631579f, 0.13354038f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631545f, 0.18944101f, 0.08074535f,
				0.02631579f, 0.052795034f };

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {

			alphaValues.add(k, valueParam.doubleValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		// Initialize the print writer
		PrintWriter printWriter;
		try {
			printWriter = new PrintWriter(new FileOutputStream(fileFitness, true));
		} catch (FileNotFoundException e) {
			e.printStackTrace();
			return;
		}

		// Print the header to the file
		String toPrint = "keyNameExp;Fitness;\n";
		if (fileFitness.exists() && !fileFitness.isDirectory()) {
			printWriter.append(toPrint);
			printWriter.append("\n");
		} else {
			printWriter.println(toPrint);
		}

		for (int i = 0; i < alphaValues.size(); i++) {

			// save the current alpha value
			_params.setAlpha(alphaValues.get(i).floatValue());

			System.out.println("-> OAT for parameter alpha over the calibrated model " + alphaValues.get(i));

			log.log(Level.FINE, "\n****** Running Monte-Carlo simulation for OAT configuration: alpha = "
					+ _params.getAlpha() + " \n");

			Statistics stats;

			long time1 = System.currentTimeMillis();

			// running the model with the MC simulations
			stats = controller.runModel();
			stats.computeStatistics();

			if (_params.isModelEvaluation()) {
				// Stores the LT percentage simulated values. It is only used in a evaluation
				// process
				float[][] LTPercentageSimulatedValues;
				int evaluationCheckcoutStep = _params.getCheckpointFromPeriodicity();
				LTPercentageSimulatedValues = stats.getLTPercentageAtEvaluationSteps(
						controller.getModelEvaluationSteps(), evaluationCheckcoutStep);

				float mape = Functions.calculateMAPE(historicalDataTrimmed, LTPercentageSimulatedValues, weights);
				stats.setFitness(mape);
			}

			long time2 = System.currentTimeMillis();
			System.out
					.println("\n****** " + (double) (time2 - time1) / 1000 + "s spent during the alpha SA simulation");

			// calculate the stats for this run and set the name of this experiment
			stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_" + _params.getPhi()
					+ "_M_" + _params.getNumMigrationAlternatives() + "_MutProb_" + _params.getSTmutProb() + "_T_"
					+ _params.getSatisfactionThreshold());

			PrintWriter out = new PrintWriter(System.out, true);
			_params.printParameters(out);

			// print the stats in the screen
			System.out.println("\n****** Stats of this OAT configuration ******\n");
			stats.printFitnessStats(out, false);

			// print the stats into a file
			System.out.println("\n****** Stats of this alpha OAT onfiguration also saved into a file ******\n");

			if (fileFitness.exists() && !fileFitness.isDirectory())
				stats.printFitnessStats(printWriter, true);
			else
				stats.printFitnessStats(printWriter, false);

		}

		printWriter.close();

	}

	/**
	 * Static function to run a SA for the calibration parameter delta (weight for
	 * considering other cells attraction)
	 * 
	 */
	@SuppressWarnings("null")
	public static void runSA_Calibration_Delta(ModelParameters _params, String _paramsFile, File fileFitness) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileFitness.exists() && !fileFitness.isDirectory()) {
			fileFitness.delete();
		}

		// ********************* Array with the delta values

		// create the arrays with the delta values
		ArrayList<Double> deltaValues = new ArrayList<Double>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.25"); // step value for the SA

		// Read the historical data to calculate the fitness and set the calibration
		// weights
		ModelData mD = null;
		try {
			mD = Functions.readModelData(_params.getModelDataFile());
		} catch (IOException e) {
			e.printStackTrace();
		}

		float[][] historicalData = mD.getLTPercentageForAllDistricts();
		int numRows = historicalData.length;
		int numColumns = historicalData[0].length;

		float[][] historicalDataTrimmed = new float[numRows][numColumns - 1];

		// Copy discarding the first column
		for (int j = 1; j < numColumns; j++) {
			int targetCol = j - 1;
			for (int l = 0; l < numRows; l++) {
				historicalDataTrimmed[l][targetCol] = historicalData[l][j];
			}
		}

		// Calibration weights
		float[] weights = new float[] { 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.04347825f, 0.02631579f,
				0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f,
				0.02631579f, 0.13354038f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631545f, 0.18944101f, 0.08074535f,
				0.02631579f, 0.052795034f };

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {

			deltaValues.add(k, valueParam.doubleValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		// Initialize the print writer
		PrintWriter printWriter;
		try {
			printWriter = new PrintWriter(new FileOutputStream(fileFitness, true));
		} catch (FileNotFoundException e) {
			e.printStackTrace();
			return;
		}

		// Print the header to the file
		String toPrint = "keyNameExp;Fitness;\n";
		if (fileFitness.exists() && !fileFitness.isDirectory()) {
			printWriter.append(toPrint);
			printWriter.append("\n");
		} else {
			printWriter.println(toPrint);
		}

		for (int i = 0; i < deltaValues.size(); i++) {

			// save the current delta value
			_params.setDelta(deltaValues.get(i).floatValue());

			System.out.println("-> OAT for parameter delta over the calibrated model " + deltaValues.get(i));

			log.log(Level.FINE, "\n****** Running Monte-Carlo simulation for OAT configuration: delta = "
					+ _params.getDelta() + " \n");

			Statistics stats;

			long time1 = System.currentTimeMillis();

			// running the model with the MC simulations
			stats = controller.runModel();
			stats.computeStatistics();

			if (_params.isModelEvaluation()) {
				// Stores the LT percentage simulated values. It is only used in a evaluation
				// process
				float[][] LTPercentageSimulatedValues;
				int evaluationCheckcoutStep = _params.getCheckpointFromPeriodicity();
				LTPercentageSimulatedValues = stats.getLTPercentageAtEvaluationSteps(
						controller.getModelEvaluationSteps(), evaluationCheckcoutStep);

				float mape = Functions.calculateMAPE(historicalDataTrimmed, LTPercentageSimulatedValues, weights);
				stats.setFitness(mape);
			}

			long time2 = System.currentTimeMillis();
			System.out
					.println("\n****** " + (double) (time2 - time1) / 1000 + "s spent during the delta SA simulation");

			// calculate the stats for this run and set the name of this experiment
			stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_" + _params.getPhi()
					+ "_M_" + _params.getNumMigrationAlternatives() + "_MutProb_" + _params.getSTmutProb() + "_T_"
					+ _params.getSatisfactionThreshold());

			PrintWriter out = new PrintWriter(System.out, true);
			_params.printParameters(out);

			// print the stats in the screen
			System.out.println("\n****** Stats of this OAT configuration ******\n");
			stats.printFitnessStats(out, false);

			// print the stats into a file
			System.out.println("\n****** Stats of this delta OAT onfiguration also saved into a file ******\n");

			if (fileFitness.exists() && !fileFitness.isDirectory())
				stats.printFitnessStats(printWriter, true);
			else
				stats.printFitnessStats(printWriter, false);

		}
		printWriter.close();
	}

	/**
	 * Static function to run a SA for the calibration parameter phi (weight for
	 * considering past decisions)
	 * 
	 */
	@SuppressWarnings("null")
	public static void runSA_Calibration_Phi(ModelParameters _params, String _paramsFile, File fileFitness) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileFitness.exists() && !fileFitness.isDirectory()) {
			fileFitness.delete();
		}

		// ********************* Array with the phi values

		// create the arrays with the phi values
		ArrayList<Double> phiValues = new ArrayList<Double>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.25"); // step value for the SA

		// Read the historical data to calculate the fitness and set the calibration
		// weights
		ModelData mD = null;
		try {
			mD = Functions.readModelData(_params.getModelDataFile());
		} catch (IOException e) {
			e.printStackTrace();
		}

		float[][] historicalData = mD.getLTPercentageForAllDistricts();
		int numRows = historicalData.length;
		int numColumns = historicalData[0].length;

		float[][] historicalDataTrimmed = new float[numRows][numColumns - 1];

		// Copy discarding the first column
		for (int j = 1; j < numColumns; j++) {
			int targetCol = j - 1;
			for (int l = 0; l < numRows; l++) {
				historicalDataTrimmed[l][targetCol] = historicalData[l][j];
			}
		}

		// Calibration weights
		float[] weights = new float[] { 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.04347825f, 0.02631579f,
				0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f,
				0.02631579f, 0.13354038f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631545f, 0.18944101f, 0.08074535f,
				0.02631579f, 0.052795034f };

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {

			phiValues.add(k, valueParam.doubleValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		// Initialize the print writer
		PrintWriter printWriter;
		try {
			printWriter = new PrintWriter(new FileOutputStream(fileFitness, true));
		} catch (FileNotFoundException e) {
			e.printStackTrace();
			return;
		}

		// Print the header to the file
		String toPrint = "keyNameExp;Fitness;\n";
		if (fileFitness.exists() && !fileFitness.isDirectory()) {
			printWriter.append(toPrint);
			printWriter.append("\n");
		} else {
			printWriter.println(toPrint);
		}

		for (int i = 0; i < phiValues.size(); i++) {

			// save the current phi value
			_params.setPhi(phiValues.get(i).floatValue());

			System.out.println("-> OAT for parameter phi over the calibrated model " + phiValues.get(i));

			log.log(Level.FINE,
					"\n****** Running Monte-Carlo simulation for OAT configuration: phi = " + _params.getPhi() + " \n");

			Statistics stats;

			long time1 = System.currentTimeMillis();

			// running the model with the MC simulations
			stats = controller.runModel();
			stats.computeStatistics();

			if (_params.isModelEvaluation()) {
				// Stores the LT percentage simulated values. It is only used in a evaluation
				// process
				float[][] LTPercentageSimulatedValues;
				int evaluationCheckcoutStep = _params.getCheckpointFromPeriodicity();
				LTPercentageSimulatedValues = stats.getLTPercentageAtEvaluationSteps(
						controller.getModelEvaluationSteps(), evaluationCheckcoutStep);

				float mape = Functions.calculateMAPE(historicalDataTrimmed, LTPercentageSimulatedValues, weights);
				stats.setFitness(mape);
			}

			long time2 = System.currentTimeMillis();
			System.out.println("\n****** " + (double) (time2 - time1) / 1000 + "s spent during the phi SA simulation");

			// calculate the stats for this run and set the name of this experiment
			stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_" + _params.getPhi()
					+ "_M_" + _params.getNumMigrationAlternatives() + "_MutProb_" + _params.getSTmutProb() + "_T_"
					+ _params.getSatisfactionThreshold());

			PrintWriter out = new PrintWriter(System.out, true);
			_params.printParameters(out);

			// print the stats in the screen
			System.out.println("\n****** Stats of this OAT configuration ******\n");
			stats.printFitnessStats(out, false);

			// print the stats into a file
			System.out.println("\n****** Stats of this phi OAT onfiguration also saved into a file ******\n");

			if (fileFitness.exists() && !fileFitness.isDirectory())
				stats.printFitnessStats(printWriter, true);
			else
				stats.printFitnessStats(printWriter, false);

		}
		printWriter.close();
	}

	/**
	 * Static function to run a SA for the calibration parameter T (satisfaction
	 * threshold)
	 * 
	 */
	@SuppressWarnings("null")
	public static void runSA_Calibration_T(ModelParameters _params, String _paramsFile, File fileFitness) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileFitness.exists() && !fileFitness.isDirectory()) {
			fileFitness.delete();
		}

		// ********************* Array with the T values

		// create the arrays with the T values
		ArrayList<Byte> tValues = new ArrayList<Byte>();

		// save the values to the array of ratios
		byte minimumValue = 1; // minimum value for the SA
		byte valueParam = 8; // maximum value for the SA
		byte step = 2; // step value for the SA

		// Read the historical data to calculate the fitness and set the calibration
		// weights
		ModelData mD = null;
		try {
			mD = Functions.readModelData(_params.getModelDataFile());
		} catch (IOException e) {
			e.printStackTrace();
		}

		float[][] historicalData = mD.getLTPercentageForAllDistricts();
		int numRows = historicalData.length;
		int numColumns = historicalData[0].length;

		float[][] historicalDataTrimmed = new float[numRows][numColumns - 1];

		// Copy discarding the first column
		for (int j = 1; j < numColumns; j++) {
			int targetCol = j - 1;
			for (int l = 0; l < numRows; l++) {
				historicalDataTrimmed[l][targetCol] = historicalData[l][j];
			}
		}

		// Calibration weights
		float[] weights = new float[] { 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.04347825f, 0.02631579f,
				0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f,
				0.02631579f, 0.13354038f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631545f, 0.18944101f, 0.08074535f,
				0.02631579f, 0.052795034f };

		int k = 0;
		while (valueParam >= minimumValue) {
			tValues.add(k, valueParam);
			valueParam -= step;
			k++;
		}

		Controller controller = new Controller(_params, _paramsFile);

		// Initialize the print writer
		PrintWriter printWriter;
		try {
			printWriter = new PrintWriter(new FileOutputStream(fileFitness, true));
		} catch (FileNotFoundException e) {
			e.printStackTrace();
			return;
		}

		// Print the header to the file
		String toPrint = "keyNameExp;Fitness;\n";
		if (fileFitness.exists() && !fileFitness.isDirectory()) {
			printWriter.append(toPrint);
			printWriter.append("\n");
		} else {
			printWriter.println(toPrint);
		}

		for (int i = 0; i < tValues.size(); i++) {

			// save the current phi value
			_params.setSatisfactionThreshold(tValues.get(i));

			System.out.println("-> OAT for parameter phi over the calibrated model " + tValues.get(i));

			log.log(Level.FINE, "\n****** Running Monte-Carlo simulation for OAT configuration: T = "
					+ _params.getSatisfactionThreshold() + " \n");

			Statistics stats;

			long time1 = System.currentTimeMillis();

			// running the model with the MC simulations
			stats = controller.runModel();
			stats.computeStatistics();

			if (_params.isModelEvaluation()) {
				// Stores the LT percentage simulated values. It is only used in a evaluation
				// process
				float[][] LTPercentageSimulatedValues;
				int evaluationCheckcoutStep = _params.getCheckpointFromPeriodicity();
				LTPercentageSimulatedValues = stats.getLTPercentageAtEvaluationSteps(
						controller.getModelEvaluationSteps(), evaluationCheckcoutStep);

				float mape = Functions.calculateMAPE(historicalDataTrimmed, LTPercentageSimulatedValues, weights);
				stats.setFitness(mape);
			}

			long time2 = System.currentTimeMillis();
			System.out.println("\n****** " + (double) (time2 - time1) / 1000 + "s spent during the T SA simulation");

			// calculate the stats for this run and set the name of this experiment
			stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_" + _params.getPhi()
					+ "_M_" + _params.getNumMigrationAlternatives() + "_MutProb_" + _params.getSTmutProb() + "_T_"
					+ _params.getSatisfactionThreshold());

			PrintWriter out = new PrintWriter(System.out, true);
			_params.printParameters(out);

			// print the stats in the screen
			System.out.println("\n****** Stats of this OAT configuration ******\n");
			stats.printFitnessStats(out, false);

			// print the stats into a file
			System.out.println("\n****** Stats of this T OAT configuration also saved into a file ******\n");

			if (fileFitness.exists() && !fileFitness.isDirectory())
				stats.printFitnessStats(printWriter, true);
			else
				stats.printFitnessStats(printWriter, false);

		}
		printWriter.close();
	}

	/**
	 * Static function to run a SA for the calibration parameter alpha and delta
	 * 
	 */
	@SuppressWarnings("null")
	public static void runSA_Calibration_Alpha_Delta(ModelParameters _params, String _paramsFile, File fileFitness) {
		// create output files in case they exist as we will append the simulation
		// contents
		if (fileFitness.exists() && !fileFitness.isDirectory()) {
			fileFitness.delete();
		}

		// ********************* Arrays

		// create the arrays with the alpha values
		ArrayList<Float> alphaValues = new ArrayList<Float>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.25"); // step value for the SA

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			alphaValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		// ********************* Array with the delta values

		// create the arrays with the delta values
		ArrayList<Float> deltaValues = new ArrayList<Float>();

		// save the values to the array of ratios
		minimumValue = 0; // minimum value for the SA
		valueParam = new BigDecimal("1"); // maximum value for the SA
		step = new BigDecimal("0.25"); // step value for the SA

		k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			deltaValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		// Read the historical data to calculate the fitness and set the calibration
		// weights
		ModelData mD = null;
		try {
			mD = Functions.readModelData(_params.getModelDataFile());
		} catch (IOException e) {
			e.printStackTrace();
		}

		float[][] historicalData = mD.getLTPercentageForAllDistricts();
		int numRows = historicalData.length;
		int numColumns = historicalData[0].length;

		float[][] historicalDataTrimmed = new float[numRows][numColumns - 1];

		// Copy discarding the first column
		for (int j = 1; j < numColumns; j++) {
			int targetCol = j - 1;
			for (int l = 0; l < numRows; l++) {
				historicalDataTrimmed[l][targetCol] = historicalData[l][j];
			}
		}

		// Calibration weights
		float[] weights = new float[] { 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.04347825f, 0.02631579f,
				0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f,
				0.02631579f, 0.13354038f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631545f, 0.18944101f, 0.08074535f,
				0.02631579f, 0.052795034f };

		Controller controller = new Controller(_params, _paramsFile);

		// Initialize the print writer
		PrintWriter printWriter;
		try {
			printWriter = new PrintWriter(new FileOutputStream(fileFitness, true));
		} catch (FileNotFoundException e) {
			e.printStackTrace();
			return;
		}

		// Print the header to the file
		String toPrint = "keyNameExp;Fitness;\n";
		if (fileFitness.exists() && !fileFitness.isDirectory()) {
			printWriter.append(toPrint);
			printWriter.append("\n");
		} else {
			printWriter.println(toPrint);
		}

		for (int i = 0; i < alphaValues.size(); i++) {

			for (int j = 0; j < deltaValues.size(); j++) {

				// set the values to the params for the SA
				_params.setAlpha(alphaValues.get(i));
				_params.setDelta(deltaValues.get(j));

				System.out.println("-> OAT for parameter alpha and delta over the calibrated model "
						+ alphaValues.get(i) + " and " + deltaValues.get(j));

				log.log(Level.FINE, "\n****** Running Monte-Carlo simulation for OAT configuration: alpha = "
						+ _params.getAlpha() + " and delta = " + _params.getDelta() + " \n");

				Statistics stats;

				long time1 = System.currentTimeMillis();

				// running the model with the MC simulations
				stats = controller.runModel();
				stats.computeStatistics();

				if (_params.isModelEvaluation()) {
					// Stores the LT percentage simulated values. It is only used in a evaluation
					// process
					float[][] LTPercentageSimulatedValues;
					int evaluationCheckcoutStep = _params.getCheckpointFromPeriodicity();
					LTPercentageSimulatedValues = stats.getLTPercentageAtEvaluationSteps(
							controller.getModelEvaluationSteps(), evaluationCheckcoutStep);

					float mape = Functions.calculateMAPE(historicalDataTrimmed, LTPercentageSimulatedValues, weights);
					stats.setFitness(mape);
				}

				long time2 = System.currentTimeMillis();
				System.out.println(
						"\n****** " + (double) (time2 - time1) / 1000 + "s spent during the alpha SA simulation");

				// calculate the stats for this run and set the name of this experiment
				stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_"
						+ _params.getPhi() + "_M_" + _params.getNumMigrationAlternatives() + "_MutProb_"
						+ _params.getSTmutProb() + "_T_" + _params.getSatisfactionThreshold());

				PrintWriter out = new PrintWriter(System.out, true);
				_params.printParameters(out);

				// print the stats in the screen
				System.out.println("\n****** Stats of this OAT configuration ******\n");
				stats.printFitnessStats(out, false);

				// print the stats into a file
				System.out.println(
						"\n****** Stats of this alpha and delta OAT configuration also saved into a file ******\n");

				if (fileFitness.exists() && !fileFitness.isDirectory())
					stats.printFitnessStats(printWriter, true);
				else
					stats.printFitnessStats(printWriter, false);

			}
		}
		printWriter.close();
	}

	/**
	 * Static function to run a SA for the calibration parameter alpha and T
	 * 
	 */
	@SuppressWarnings("null")
	public static void runSA_Calibration_Alpha_T(ModelParameters _params, String _paramsFile, File fileFitness) {
		// create output files in case they exist as we will append the simulation
		// contents
		if (fileFitness.exists() && !fileFitness.isDirectory()) {
			fileFitness.delete();
		}

		// ********************* Arrays

		// create the arrays with the alpha values
		ArrayList<Float> alphaValues = new ArrayList<Float>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.25"); // step value for the SA

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			alphaValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		// ********************* Array with the T values

		// create the arrays with the satisfaction threshold values
		ArrayList<Byte> tValues = new ArrayList<Byte>();

		// save the values to the array of ratios
		byte tMinimumValue = 0; // minimum value for the SA
		byte tValueParam = 8; // maximum value for the SA
		byte tStep = 2; // step value for the SA

		int a = 0;
		while (tValueParam >= tMinimumValue) {
			tValues.add(a, tValueParam);
			tValueParam -= tStep;
			a++;
		}

		// Read the historical data to calculate the fitness and set the calibration
		// weights
		ModelData mD = null;
		try {
			mD = Functions.readModelData(_params.getModelDataFile());
		} catch (IOException e) {
			e.printStackTrace();
		}

		float[][] historicalData = mD.getLTPercentageForAllDistricts();
		int numRows = historicalData.length;
		int numColumns = historicalData[0].length;

		float[][] historicalDataTrimmed = new float[numRows][numColumns - 1];

		// Copy discarding the first column
		for (int j = 1; j < numColumns; j++) {
			int targetCol = j - 1;
			for (int l = 0; l < numRows; l++) {
				historicalDataTrimmed[l][targetCol] = historicalData[l][j];
			}
		}

		// Calibration weights
		float[] weights = new float[] { 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.04347825f, 0.02631579f,
				0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f,
				0.02631579f, 0.13354038f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631545f, 0.18944101f, 0.08074535f,
				0.02631579f, 0.052795034f };

		Controller controller = new Controller(_params, _paramsFile);

		// Initialize the print writer
		PrintWriter printWriter;
		try {
			printWriter = new PrintWriter(new FileOutputStream(fileFitness, true));
		} catch (FileNotFoundException e) {
			e.printStackTrace();
			return;
		}

		// Print the header to the file
		String toPrint = "keyNameExp;Fitness;\n";
		if (fileFitness.exists() && !fileFitness.isDirectory()) {
			printWriter.append(toPrint);
			printWriter.append("\n");
		} else {
			printWriter.println(toPrint);
		}

		for (int i = 0; i < alphaValues.size(); i++) {

			for (int j = 0; j < tValues.size(); j++) {

				// set the values to the params for the SA
				_params.setAlpha(alphaValues.get(i));
				_params.setSatisfactionThreshold(tValues.get(j));

				System.out.println("-> OAT for parameter alpha and T over the calibrated model " + alphaValues.get(i)
						+ " and " + tValues.get(j));

				log.log(Level.FINE, "\n****** Running Monte-Carlo simulation for OAT configuration: alpha = "
						+ _params.getAlpha() + " and T = " + _params.getSatisfactionThreshold() + " \n");

				Statistics stats;

				long time1 = System.currentTimeMillis();

				// running the model with the MC simulations
				stats = controller.runModel();
				stats.computeStatistics();

				if (_params.isModelEvaluation()) {
					// Stores the LT percentage simulated values. It is only used in a evaluation
					// process
					float[][] LTPercentageSimulatedValues;
					int evaluationCheckcoutStep = _params.getCheckpointFromPeriodicity();
					LTPercentageSimulatedValues = stats.getLTPercentageAtEvaluationSteps(
							controller.getModelEvaluationSteps(), evaluationCheckcoutStep);

					float mape = Functions.calculateMAPE(historicalDataTrimmed, LTPercentageSimulatedValues, weights);
					stats.setFitness(mape);
				}

				long time2 = System.currentTimeMillis();
				System.out.println(
						"\n****** " + (double) (time2 - time1) / 1000 + "s spent during the alpha and T SA simulation");

				// calculate the stats for this run and set the name of this experiment
				stats.setExpName("alpha_" + _params.getAlpha() + "_delta_" + _params.getDelta() + "_phi_"
						+ _params.getPhi() + "_M_" + _params.getNumMigrationAlternatives() + "_MutProb_"
						+ _params.getSTmutProb() + "_T_" + _params.getSatisfactionThreshold());

				PrintWriter out = new PrintWriter(System.out, true);
				_params.printParameters(out);

				// print the stats in the screen
				System.out.println("\n****** Stats of this OAT configuration ******\n");
				stats.printFitnessStats(out, false);

				// print the stats into a file
				System.out.println(
						"\n****** Stats of this alpha and T OAT configuration also saved into a file ******\n");

				if (fileFitness.exists() && !fileFitness.isDirectory())
					stats.printFitnessStats(printWriter, true);
				else
					stats.printFitnessStats(printWriter, false);

			}
		}
		printWriter.close();
	}

	/**
	 * Static function to run a SA for the calibration parameter delta and phi
	 * 
	 */
	@SuppressWarnings("null")
	public static void runSA_Calibration_Delta_Phi(ModelParameters _params, String _paramsFile, File fileFitness) {

		// create output files in case they exist as we will append the simulation
		// contents
		if (fileFitness.exists() && !fileFitness.isDirectory()) {
			fileFitness.delete();
		}

		// ********************* Arrays

		// create the arrays with the delta values
		ArrayList<Float> deltaValues = new ArrayList<Float>();

		// save the values to the array of ratios
		int minimumValue = 0; // minimum value for the SA
		BigDecimal valueParam = new BigDecimal("1"); // maximum value for the SA
		BigDecimal step = new BigDecimal("0.25"); // step value for the SA

		int k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			deltaValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		// ********************* Array with the delta values

		// create the arrays with the phi values
		ArrayList<Float> phiValues = new ArrayList<Float>();

		// save the values to the array of ratios
		minimumValue = 0; // minimum value for the SA
		valueParam = new BigDecimal("1"); // maximum value for the SA
		step = new BigDecimal("0.25"); // step value for the SA

		k = 0;
		while (valueParam.compareTo(new BigDecimal(minimumValue)) > -1) {
			phiValues.add(k, valueParam.floatValue());
			valueParam = valueParam.subtract(step);
			k++;
		}

		// Read the historical data to calculate the fitness and set the calibration
		// weights
		ModelData mD = null;
		try {
			mD = Functions.readModelData(_params.getModelDataFile());
		} catch (IOException e) {
			e.printStackTrace();
		}

		float[][] historicalData = mD.getLTPercentageForAllDistricts();
		int numRows = historicalData.length;
		int numColumns = historicalData[0].length;

		float[][] historicalDataTrimmed = new float[numRows][numColumns - 1];

		// Copy discarding the first column
		for (int j = 1; j < numColumns; j++) {
			int targetCol = j - 1;
			for (int l = 0; l < numRows; l++) {
				historicalDataTrimmed[l][targetCol] = historicalData[l][j];
			}
		}

		// Calibration weights
		float[] weights = new float[] { 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.04347825f, 0.02631579f,
				0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f,
				0.02631579f, 0.13354038f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631545f, 0.18944101f, 0.08074535f,
				0.02631579f, 0.052795034f };

		Controller controller = new Controller(_params, _paramsFile);

		// Initialize the print writer
		PrintWriter printWriter;
		try {
			printWriter = new PrintWriter(new FileOutputStream(fileFitness, true));
		} catch (FileNotFoundException e) {
			e.printStackTrace();
			return;
		}

		// Print the header to the file
		String toPrint = "keyNameExp;Fitness;\n";
		if (fileFitness.exists() && !fileFitness.isDirectory()) {
			printWriter.append(toPrint);
			printWriter.append("\n");
		} else {
			printWriter.println(toPrint);
		}

		for (int i = 0; i < deltaValues.size(); i++) {

			for (int j = 0; j < phiValues.size(); j++) {

				// set the values to the params for the SA
				_params.setDelta(deltaValues.get(i));
				_params.setPhi(phiValues.get(j));

				System.out.println("-> OAT for parameter delta and phi over the calibrated model " + deltaValues.get(i)
						+ " and " + phiValues.get(j));

				log.log(Level.FINE, "\n****** Running Monte-Carlo simulation for OAT configuration: delta = "
						+ _params.getDelta() + " and phi = " + _params.getPhi() + " \n");

				Statistics stats;

				long time1 = System.currentTimeMillis();

				// running the model with the MC simulations
				stats = controller.runModel();
				stats.computeStatistics();

				if (_params.isModelEvaluation()) {
					// Stores the LT percentage simulated values. It is only used in a evaluation
					// process
					float[][] LTPercentageSimulatedValues;
					int evaluationCheckcoutStep = _params.getCheckpointFromPeriodicity();
					LTPercentageSimulatedValues = stats.getLTPercentageAtEvaluationSteps(
							controller.getModelEvaluationSteps(), evaluationCheckcoutStep);

					float mape = Functions.calculateMAPE(historicalDataTrimmed, LTPercentageSimulatedValues, weights);
					stats.setFitness(mape);
				}

				long time2 = System.currentTimeMillis();
				System.out.println(
						"\n****** " + (double) (time2 - time1) / 1000 + "s spent during the delta SA simulation");

				// calculate the stats for this run and set the name of this experiment
				stats.setExpName("delta_" + _params.getDelta() + "_phi_" + _params.getPhi() + "_M_"
						+ _params.getNumMigrationAlternatives() + "_MutProb_" + _params.getSTmutProb() + "_T_"
						+ _params.getSatisfactionThreshold());

				PrintWriter out = new PrintWriter(System.out, true);
				_params.printParameters(out);

				// print the stats in the screen
				System.out.println("\n****** Stats of this OAT configuration ******\n");
				stats.printFitnessStats(out, false);

				// print the stats into a file
				System.out.println(
						"\n****** Stats of this alpha and delta OAT configuration also saved into a file ******\n");

				if (fileFitness.exists() && !fileFitness.isDirectory())
					stats.printFitnessStats(printWriter, true);
				else
					stats.printFitnessStats(printWriter, false);

			}
		}
		printWriter.close();
	}
}
