package ugr.research.view;

import java.io.IOException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

import ugr.research.beans.ModelData;
import ugr.research.controller.Controller;
import ugr.research.model.Model;
import ugr.research.model.ModelParameters;
import ugr.research.statistics.Statistics;
import ugr.research.util.Functions;

//----------------------------- MAIN FUNCTION -----------------------------//

/**
 * Main function for overtourism agent-based model for social segregation
 * 
 * @author mchica, jfrobles
 * @date 2021/04/15, 2025/11/25
 * @place Las Palmas GC, Granada
 */

public class ConsoleSimulation {

	// constants to get different options for simple or SA runs
	public final static int NO_SA = 0;
	public final static int SA_ALPHA = 1;
	public final static int SA_DELTA = 2;
	public final static int SA_PHI = 3;
	public final static int SA_MIGRATION_ALTERNATIVES = 5;
	public final static int SA_ST_MUTATION_PROBABILITY = 6;
	public final static int SA_SATISFACTION_THRESHOLD = 7;
	public final static int SA_ALPHA_DELTA = 8;
	public final static int SA_ALPHA_PHI = 9;
	public final static int SA_ALPHA_SATISFACTION_THRESHOLD = 10;
	public final static int SA_DELTA_PHI = 11;
	public final static int SA_T_DELTA_PHI = 12;
	public final static int SA_ALPHA_DELTA_PHI = 13;
	public final static int SA_CAL_ALPHA = 14;
	public final static int SA_CAL_DELTA = 15;
	public final static int SA_CAL_PHI = 16;
	public final static int SA_CAL_SATISFACTION_THRESHOLD = 17;
	public final static int SA_CAL_ALPHA_DELTA = 18;
	public final static int SA_CAL_ALPHA_T = 19;
	public final static int SA_CAL_DELTA_PHI = 20;

	// Model evaluation weights
	private static final float[] MODEL_EVAL_WEIGHTS = new float[] { 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f,
			0.04347825f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631579f,
			0.02631579f, 0.02631579f, 0.02631579f, 0.13354038f, 0.02631579f, 0.02631579f, 0.02631579f, 0.02631545f,
			0.18944101f, 0.08074535f, 0.02631579f, 0.052795034f };

	// LOGGING
	private static final Logger log = Logger.getLogger(Model.class.getName());

	private static final String EXPERIMENTS_DIR = "./experiments"; // Experiments directory in the project folder

	/**
	 * Create an options class to store all the arguments of the command-line call
	 * of the program
	 * 
	 * @param options the class containing the options, when returned. It has to be
	 *                created before calling
	 */
	private static void createArguments(Options options) {

		options.addOption("paramsFile", true, "Pathfile with the parameters file");
		options.getOption("paramsFile").setRequired(true);

		options.addOption("SNFile", true, "File with the SN to run");

		options.addOption("outputFile", true, "File to store all the information about the simulation");
		options.getOption("outputFile").setRequired(true);
		options.addOption("modelDataFile", true, "Model data file");
		options.addOption("STmutProb", true, "ST mutation probability");
		options.addOption("densityHousing", true, "Housing density");
		options.addOption("rateSTProperties", true, "ST properties ratio");
		options.addOption("rateBlockedCells", true, "Blocked cells ratio");

		options.addOption("speedOfMigration", true, "Speed of migration");
		options.addOption("speedOfMigration", true, "Speed for players to migrate. 0 is no migration");
		options.addOption("numMigrationAlternatives", true, "Number of migration alternatives");
		options.addOption("migrationStep", true, "Step in which the migration is performed");

		options.addOption("considerSameOwner", true,
				"Flag to enable if the properties of the same owner are taken into account when calculating the ST/LT neighborhood pressure");
		options.addOption("moveOnlyLT", true, "Flag to migrate only LT properties");

		options.addOption("alpha", true, "Weight for economic and social pressure");
		options.addOption("phi", true, "Weight for the attraction of past cells");
		options.addOption("delta", true, "Weight for the payoff of destination cells");
		options.addOption("initialAttraction", true, "Initial attraction value for destination cells");
		options.addOption("initialLambda", true, "Inital preferences of the agents to select districts");
		options.addOption("satisfactionThreshold", true,
				"Threshold representing the ST/LT ratio used to determine (in)satisfaction—a Schelling model parameter)");

		options.addOption("rho", true, "Weight for calculating the accumulated experience of cells");
		options.addOption("initialNk", true, "Initial accumulated experience value for destination cells");

		options.addOption("outputLattice", true,
				"Flag to export the regular lattice representing the model properties distribution");
		options.addOption("outputLatticeStep", true, "Steps defined to export the regular lattice");

		options.addOption("metricsActive", true, "Flag to enable segregation metrics calculation from model results");
		options.addOption("metricsTimeStep", true, "Steps defined to calculate the metrics");
		options.addOption("metricsVerbose", true, "Flag to print model metrics to screen");

		options.addOption("statsVerbose", true, "Flag to print statistics to screen");

		options.addOption("MCRuns", true, "Number of MC simulations");
		options.addOption("seed", true, "Seed for running the MC simulations");

		options.addOption("periodicity", true, "Periodicity of the model");

		// parameters for SA
		options.addOption("SA_ALPHA", false, "If running a SA on the alpha parameter");
		options.addOption("SA_DELTA", false, "If running a SA on the delta parameter");
		options.addOption("SA_PHI", false, "If running a SA on the phi parameter");
		options.addOption("SA_MIGRATION_ALTERNATIVES", false, "If running a SA on the migration alternatives");
		options.addOption("SA_ST_MUTATION_PROBABILITY", false, "If running a SA on the st mutation probability");
		options.addOption("SA_SATISFACTION_THRESHOLD", false, "If running a SA on the satisfaction threshold");
		options.addOption("SA_ALPHA_DELTA", false, "If running a SA on the alpha and delta parameters");
		options.addOption("SA_ALPHA_PHI", false, "If running a SA on the alpha and phi parameters");
		options.addOption("SA_ALPHA_SATISFACTION_THRESHOLD", false,
				"If running a SA on the alpha and satisfaction threshold");
		options.addOption("SA_DELTA_PHI", false, "If running a SA on the delta and phi parameters");
		options.addOption("SA_T_DELTA_PHI", false, "If running a SA on the T, delta and phi parameters");
		options.addOption("SA_ALPHA_DELTA_PHI", false, "If running a SA on the alpha, delta and phi parameters");
		options.addOption("SA_CAL_ALPHA", false,
				"If running a SA over the alpha parameter over a calibrated model to measure changes in fitness level");
		options.addOption("SA_CAL_DELTA", false,
				"If running a SA over the delta parameter over a calibrated model to measure changes in fitness level");
		options.addOption("SA_CAL_PHI", false,
				"If running a SA over the phi parameter over a calibrated model to measure changes in fitness level");
		options.addOption("SA_CAL_SATISFACTION_THRESHOLD", false,
				"If running a SA over the satisfaction threshold over a calibrated model to measure changes in fitness level");
		options.addOption("SA_CAL_ALPHA_DELTA", false,
				"If running a SA over the alpha and delta parameters over a calibrated model to measure changes in fitness level");
		options.addOption("SA_CAL_ALPHA_SATISFACTION_THRESHOLD", false,
				"If running a SA over the alpha and satisfaction threshold over a calibrated model to measure changes in fitness level");
		options.addOption("SA_CAL_DELTA_PHI", false,
				"If running a SA over the delta and phi parameters over a calibrated model to measure changes in fitness level");

		// parameters for calibration
		options.addOption("modelEvaluation", true, "If running a model evaluation in a calibration process");
		options.getOption("modelEvaluation").setRequired(false);
		options.addOption("printFitness", true, "If printing the fitness of the model evaluation");
		options.getOption("printFitness").setRequired(false);
		options.addOption("theoreticalModel", true, "If running a theoretical model");
		options.getOption("theoreticalModel").setRequired(false);

		// to show help
		options.addOption("help", false, "Show help information");

	}

	/**
	 * MAIN CONSOLE-BASED FUNCTION TO RUN A SIMPLE RUN OR A SENSITIVITY ANALYSIS OF
	 * THE MODEL PARAMETERS
	 * 
	 * @param args
	 */
	@SuppressWarnings("null")
	public static void main(String[] args) {

		int SA = NO_SA;

		String paramsFile = "";
		String outputFile = "";

		// get parameters
		ModelParameters params = new ModelParameters();

		// parsing the arguments
		Options options = new Options();

		createArguments(options);

		// create the parser
		CommandLineParser parser = new DefaultParser();

		try {

			// parse the command line arguments for the given options
			CommandLine line = parser.parse(options, args);

			// retrieve the arguments
			if (line.hasOption("paramsFile"))
				paramsFile = line.getOptionValue("paramsFile");
			else
				System.err.println("A parameters file is needed");

			if (line.hasOption("outputFile"))
				outputFile = line.getOptionValue("outputFile");

			// read parameters from file
			params.readParameters(paramsFile);

			// set the outputfile
			params.setOutputFile(outputFile);

			// once parameters from file are loaded, we modify those read by arguments of
			// command line

			// save file for the SN
			if (line.hasOption("SNFile"))
				// read again the network apart from setting the name of the file (inside next
				// function)
				try {

					params.readGraphFromFile(line.getOptionValue("SNFile"));

				} catch (IOException e) {

					System.err
							.println("ConsoleSimulation: Error with SN file when loading parameters for the simulation "
									+ line.getOptionValue("SNFile") + "\n" + e.getMessage());
					e.printStackTrace(new PrintWriter(System.err));
				}

			// MC
			if (line.hasOption("MCRuns"))
				params.setRunsMC(Integer.parseInt(line.getOptionValue("MCRuns")));

			// model data file
			if (line.hasOption("modelDataFile"))
				params.setModelDataFile(line.getOptionValue("modelDataFile"));

			// seed
			if (line.hasOption("seed"))
				params.setSeed(Long.parseLong(line.getOptionValue("seed")));

			// maxSteps
			if (line.hasOption("maxSteps"))
				params.setMaxSteps(Integer.parseInt(line.getOptionValue("maxSteps")));

			// Housing density
			if (line.hasOption("densityHousing"))
				params.setDensityHousing(Float.parseFloat(line.getOptionValue("densityHousing")));

			// Short-term accommodations rate
			if (line.hasOption("rateSTProperties"))
				params.setRateSTProperties(Float.parseFloat(line.getOptionValue("rateSTProperties")));

			// Long-term accommodations rate
			if (line.hasOption("rateBlockedCells"))
				params.setRateBlockedCells(Float.parseFloat(line.getOptionValue("rateBlockedCells")));

			// migration speed
			if (line.hasOption("speedOfMigration"))
				params.setSpeedOfMigration(Float.parseFloat(line.getOptionValue("speedOfMigration")));

			if (line.hasOption(("considerSameOwner")))
				params.setConsiderSameOwner(Boolean.parseBoolean(line.getOptionValue("considerSameOwner")));

			if (line.hasOption(("moveOnlyLT")))
				params.setMoveOnlyLT(Boolean.parseBoolean(line.getOptionValue("moveOnlyLT")));

			// Weight for the economic and social pressures
			if (line.hasOption("alpha"))
				params.setAlpha(Float.parseFloat(line.getOptionValue("alpha")));

			// Weight for the attraction of past cells
			if (line.hasOption("phi"))
				params.setPhi(Float.parseFloat(line.getOptionValue("phi")));

			// Weight for the payoff of destination cells
			if (line.hasOption("delta"))
				params.setDelta(Float.parseFloat(line.getOptionValue("delta")));

			// Initial attraction value for destination cells
			if (line.hasOption("initialAttraction"))
				params.setInitialAttraction(Float.parseFloat(line.getOptionValue("initialAttraction")));

			// Weight applied to the accumulated experience of cells
			if (line.hasOption("rho"))
				params.setRho(Float.parseFloat(line.getOptionValue("rho")));

			// Initial preferences of the agents to select districts
			if (line.hasOption("initialLambda"))
				params.setInitialLambda(Integer.parseInt(line.getOptionValue("initialLambda")));

			// Satisfaction threshold parameter, similar to the one used in the Schelling
			// model
			if (line.hasOption("satisfactionThreshold"))
				params.setSatisfactionThreshold(Byte.parseByte(line.getOptionValue("satisfactionThreshold")));

			if (line.hasOption("numMigrationAlternatives"))
				params.setNumMigrationAlternatives(
						(short) Integer.parseInt(line.getOptionValue("numMigrationAlternatives")));

			if (line.hasOption("STmutProb"))
				params.setSTmutProb(Float.parseFloat(line.getOptionValue("STmutProb")));

			if (line.hasOption("outputLattice"))
				params.setOutputLattice(Boolean.parseBoolean(line.getOptionValue("outputLattice")));

			if (line.hasOption("outputLatticeStep"))
				params.setOutputLatticeStep(Integer.parseInt(line.getOptionValue("outputLatticeStep")));

			if (line.hasOption("metricsActive"))
				params.setMetricsActive(Boolean.parseBoolean(line.getOptionValue("metricsActive")));

			if (line.hasOption("metricsTimeStep"))
				params.setMetricsTimeStep(Short.parseShort(line.getOptionValue("metricsTimeStep")));

			if (line.hasOption("metricsVerbose"))
				params.setMetricsVerbose(Boolean.parseBoolean(line.getOptionValue("metricsVerbose")));

			if (line.hasOption("statsVerbose"))
				params.setStatsVerbose(Boolean.parseBoolean(line.getOptionValue("statsVerbose")));

			if (line.hasOption("considerAdjacencyInHoshenKopelman"))
				params.setConsiderAdjacencyInHoshenKopelman(
						Boolean.parseBoolean(line.getOptionValue("considerAdjacencyInHoshenKopelman")));

			if (line.hasOption("periodicity"))
				params.setPeriodicity(line.getOptionValue("periodicity"));

			if (line.hasOption("modelEvaluation")) // An evaluation is performed
				params.setModelEvaluation(Boolean.parseBoolean(line.getOptionValue("modelEvaluation")));

			if (line.hasOption("printFitness"))
				params.setPrintFitness(Boolean.parseBoolean(line.getOptionValue("printFitness")));

			if (line.hasOption("theoreticalModel"))
				params.setTheoreticalModel(Boolean.parseBoolean(line.getOptionValue("theoreticalModel")));

			// help information
			if (line.hasOption("help")) {

				// automatically generate the help statement
				HelpFormatter formatter = new HelpFormatter();
				formatter.printHelp("EvoGame4Tourism. Last update April 2021. Manuel Chica", options);
			}

			// check if we have to store additional information
			if (line.hasOption("output_whole_evolution")) {
				ModelParameters.OUTPUT_WHOLE_EVOLUTION = true;
			}

			if (line.hasOption("SA_ALPHA")) {
				// we have to run a SA on the alpha parameter
				SA = SA_ALPHA;
			} else if (line.hasOption("SA_DELTA")) {
				// we have to run a SA on the delta parameter
				SA = SA_DELTA;
			} else if (line.hasOption("SA_PHI")) {
				// we have to run a SA on the phi parameter
				SA = SA_PHI;
			} else if (line.hasOption("SA_MIGRATION_ALTERNATIVES")) {
				// we have to run a SA on the migration alternatives parameter
				SA = SA_MIGRATION_ALTERNATIVES;
			} else if (line.hasOption("SA_ST_MUTATION_PROBABILITY")) {
				// we have to run a SA on the ST mutation probability parameter
				SA = SA_ST_MUTATION_PROBABILITY;
			} else if (line.hasOption("SA_SATISFACTION_THRESHOLD")) {
				// we have to run a SA on the satisfaction threshold parameter
				SA = SA_SATISFACTION_THRESHOLD;
			} else if (line.hasOption("SA_ALPHA_DELTA")) {
				// we have to run a SA on the alpha and delta parameters
				SA = SA_ALPHA_DELTA;
			} else if (line.hasOption("SA_ALPHA_PHI")) {
				// we have to run a SA on the alpha and phi parameters
				SA = SA_ALPHA_PHI;
			} else if (line.hasOption("SA_ALPHA_SATISFACTION_THRESHOLD")) {
				// we have to run a SA on the alpha and satisfaction threshold parameters
				SA = SA_ALPHA_SATISFACTION_THRESHOLD;
			} else if (line.hasOption("SA_DELTA_PHI")) {
				// we have to run a SA on the delta and phi parameters
				SA = SA_DELTA_PHI;
			} else if (line.hasOption("SA_T_DELTA_PHI")) {
				// we have to run a SA on the T, delta and phi parameters
				SA = SA_T_DELTA_PHI;
			} else if (line.hasOption("SA_ALPHA_DELTA_PHI")) {
				// we have to run a SA on the alpha, delta and phi parameters
				SA = SA_ALPHA_DELTA_PHI;
			} else if (line.hasOption("SA_CAL_ALPHA")) {
				// we have to run a SA on the alpha parameter over a calibrated model
				SA = SA_CAL_ALPHA;
			} else if (line.hasOption("SA_CAL_DELTA")) {
				// we have to run a SA on the delta parameter over a calibrated model
				SA = SA_CAL_DELTA;
			} else if (line.hasOption("SA_CAL_PHI")) {
				// we have to run a SA on the phi parameter over a calibrated model
				SA = SA_CAL_PHI;
			} else if (line.hasOption("SA_CAL_SATISFACTION_THRESHOLD")) { // we have to run a SA on the satisfaction
																			// threshold over a calibrated model
				SA = SA_CAL_SATISFACTION_THRESHOLD;
			} else if (line.hasOption("SA_CAL_ALPHA_DELTA")) {
				// we have to run a SA on the alpha and delta parameters over a calibrated model
				SA = SA_CAL_ALPHA_DELTA;
			} else if (line.hasOption("SA_CAL_ALPHA_SATISFACTION_THRESHOLD")) {
				// we have to run a SA on the alpha and satisfaction threshold parameters over a
				// calibrated model
				SA = SA_CAL_ALPHA_T;
			} else if (line.hasOption("SA_CAL_DELTA_PHI")) {
				// we have to run a SA on the delta and phi parameters over a calibrated model
				SA = SA_CAL_DELTA_PHI;
			}

		} catch (ParseException exp) {

			// oops, something went wrong
			System.err.println("Parsing failed.  Reason: " + exp.getMessage());
			log.log(Level.SEVERE, "Parsing failed.  Reason: " + exp.toString(), exp);

		}

		Date date = new Date();
		if (!params.isModelEvaluation()) {
			System.out.println(
					"\n****** STARTING THE RUN OF THE OVERTOURISM AGENT-BASED MODEL BASED ON SOCIAL SEGREGATION ******\n");
			System.out.println("****** " + date.toString() + "******\n");
		}

		// Create experiments directory if it doesn't exist
		File expDir = new File(EXPERIMENTS_DIR);
		if (!expDir.exists()) {
			if (expDir.mkdirs()) {
				System.out.println("Created experiments directory: " + expDir.getAbsolutePath());
			} else {
				System.err.println("Warning: Could not create experiments directory");
			}
		}

		File currentExpDir = new File("./experiments/" + params.getOutputFile());
		if (!currentExpDir.exists()) {
			if (currentExpDir.mkdirs()) {
				System.out.println("Created current experiment directory: " + currentExpDir.getAbsolutePath());
			} else {
				System.err.println("Warning: Could not create current experiment directory");
			}
		}

		File fileAllMC = new File(currentExpDir.getPath() + "/AllMCruns_" + params.getOutputFile() + ".txt");
		File fileSummaryMC = new File(currentExpDir.getPath() + "/SummaryMCruns_" + params.getOutputFile() + ".txt");
		File fileAllMCLQ = new File(currentExpDir.getPath() + "/AllMCrunsLQ_" + params.getOutputFile() + ".txt");
		File fileSummaryMCLQ = new File(
				currentExpDir.getPath() + "/SummaryMCrunsLQ_" + params.getOutputFile() + ".txt");
		File fileTimeSeriesMC = new File(
				currentExpDir.getPath() + "/TimeSeriesMCruns_" + params.getOutputFile() + ".txt");
		File fileMetricsMC = new File(currentExpDir.getPath() + "/LTBalanceMCruns_" + params.getOutputFile() + ".txt");
		File fileMigrations = new File(currentExpDir.getPath() + "/Migrations_" + params.getOutputFile() + ".txt");
		File fileFitness = new File(currentExpDir.getPath(), "/Fitness_" + params.getOutputFile() + ".txt");

		// the SA check
		if (SA == NO_SA) {

			// no SA, simple run

			Statistics stats;

			// print parameters for double-checking
			PrintWriter out = new PrintWriter(System.out, true);
			if (!params.isModelEvaluation()) {
				System.out.println("-> Parameters values:");
				params.printParameters(out);
			}
			log.log(Level.FINE, "\n*** Parameters values of this model:\n" + params.export());

			// START PREPARING CONTROLLER FOR RUNNING
			long time1 = System.currentTimeMillis();

			Controller controller;

			controller = new Controller(params, paramsFile);

			// END PREPARING CONTROLLER FOR RUNNING

			// BEGIN RUNNING MODEL WITH ALL THE MC SIMULATION
			stats = controller.runModel();
			// END RUNNING MODEL WITH ALL THE MC SIMULATION

			stats.setExpName(params.getOutputFile());

			long time2 = System.currentTimeMillis();

			if (!params.isModelEvaluation()) {
				System.out.println("\n****** " + (double) (time2 - time1) / 1000 + "s spent during the simulation");
			}

			// Compute statistics
			stats.computeStatistics();

			// Compute metrics statistics if metrics are active
			if (params.getMetricsActive()) {
				stats.computeMetricsStatistics();
			}

			if (params.isModelEvaluation()) {
				// Stores the LT percentage simulated values. It is only used in a evaluation
				// process
				float[][] LTPercentageSimulatedValues;
				int evaluationCheckcoutStep = params.getCheckpointFromPeriodicity();
				LTPercentageSimulatedValues = stats.getLTPercentageAtEvaluationSteps(
						controller.getModelEvaluationSteps(), evaluationCheckcoutStep);
				System.out.println(Functions.print2DArrayString(LTPercentageSimulatedValues));

				// To print fitness
				if (params.isPrintFitness()) {
					ModelData mD = null;
					try {
						mD = Functions.readModelData(params.getModelDataFile());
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
						for (int i = 0; i < numRows; i++) {
							historicalDataTrimmed[i][targetCol] = historicalData[i][j];
						}
					}
					float[] weights = MODEL_EVAL_WEIGHTS;
					float mape = Functions.calculateMAPE(historicalDataTrimmed, LTPercentageSimulatedValues, weights);
					stats.setFitness(mape);
					System.out.println("MAPE: " + mape);
				}
			}
			// print the stats to the screen
			if (!params.isModelEvaluation()) {
				if (params.getStatsVerbose()) {
					System.out.println("Map-level statistics:");
					System.out.println("Summary (last step):");
					stats.printSummaryStats(out, false);
					System.out.println("Summary stats by map (averaging last quartile):");
					stats.printSummaryStatsByAveragingLastQuartile(out, false); // also the last quartile info
					System.out.println();
					System.out.println("District-level statistics:");
					System.out.println("Summary stats by districts:");
					stats.printSummaryStatsByDistricts(out, false);
					System.out.println("Summary stats by districts (averaging last quartile):");
					stats.printSummaryStatsByDistrictByAveragingLastQuartile(out, false);
					// Metrics
					stats.printSummaryStatsMetricsByDistricts(out, false);
					System.out.println();
				}
			}

			// print the stats into a file
			PrintWriter printWriter;

			try {

				// print all the runs info into a file
				printWriter = new PrintWriter(fileAllMC);
				stats.printAllStats(printWriter, false);
				printWriter.close();

				// print all the runs info (last quartiles of the sims) into a file
				printWriter = new PrintWriter(fileAllMCLQ);
				stats.printAllStatsByAveragingLastQuartile(printWriter, false);
				printWriter.close();

				// print the summarized MC runs into a file
				printWriter = new PrintWriter(fileSummaryMC);
				stats.printSummaryStats(printWriter, false);
				printWriter.close();

				// print the summarized MC runs (last quartiles of the sims) into a file
				printWriter = new PrintWriter(fileSummaryMCLQ);
				stats.printSummaryStatsByAveragingLastQuartile(printWriter, false);
				printWriter.close();

				// print the time series into a file
				printWriter = new PrintWriter(fileTimeSeriesMC);
				stats.printTimeSeriesStats(printWriter, false);
				printWriter.close();

				// print the metrics into a file
				printWriter = new PrintWriter(fileMetricsMC);
				stats.printSummaryLTDispersionByDistricts(printWriter, false);
				printWriter.close();

				printWriter = new PrintWriter(fileMigrations);
				stats.printSummaryMigrationsFlowByDistricts(printWriter, false);
				printWriter.close();

				System.out.println("\n****** Stats also saved into a file ******\n");

			} catch (FileNotFoundException e) {

				e.printStackTrace();

				log.log(Level.SEVERE, e.toString(), e);
			}
		} else {

			if (SA == SA_ALPHA) {
				SensitivityAnalysis.runSA_Alpha(params, paramsFile, fileAllMC, fileSummaryMC, fileAllMCLQ,
						fileSummaryMCLQ, fileTimeSeriesMC, fileMetricsMC);
			} else if (SA == SA_DELTA) {
				SensitivityAnalysis.runSA_Delta(params, paramsFile, fileAllMC, fileSummaryMC, fileAllMCLQ,
						fileSummaryMCLQ, fileTimeSeriesMC, fileMetricsMC);
			} else if (SA == SA_PHI) {
				SensitivityAnalysis.runSA_Phi(params, paramsFile, fileAllMC, fileSummaryMC, fileAllMCLQ,
						fileSummaryMCLQ, fileTimeSeriesMC, fileMetricsMC);
			} else if (SA == SA_MIGRATION_ALTERNATIVES) {
				SensitivityAnalysis.runSA_MigrationAlternatives(params, paramsFile, fileAllMC, fileSummaryMC,
						fileAllMCLQ, fileSummaryMCLQ, fileTimeSeriesMC, fileMetricsMC);
			} else if (SA == SA_ST_MUTATION_PROBABILITY) {
				SensitivityAnalysis.runSA_MutationProb(params, paramsFile, fileAllMC, fileSummaryMC, fileAllMCLQ,
						fileSummaryMCLQ, fileTimeSeriesMC, fileMetricsMC);
			} else if (SA == SA_SATISFACTION_THRESHOLD) {
				SensitivityAnalysis.runSA_T(params, paramsFile, fileAllMC, fileSummaryMC, fileAllMCLQ, fileSummaryMCLQ,
						fileTimeSeriesMC, fileMetricsMC);
			} else if (SA == SA_ALPHA_DELTA) {
				SensitivityAnalysis.runSA_Alpha_Delta(params, paramsFile, fileAllMC, fileSummaryMC, fileAllMCLQ,
						fileSummaryMCLQ, fileTimeSeriesMC, fileMetricsMC);
			} else if (SA == SA_ALPHA_PHI) {
				SensitivityAnalysis.runSA_Alpha_Phi(params, paramsFile, fileAllMC, fileSummaryMC, fileAllMCLQ,
						fileSummaryMCLQ, fileTimeSeriesMC, fileMetricsMC);
			} else if (SA == SA_ALPHA_SATISFACTION_THRESHOLD) {
				SensitivityAnalysis.runSA_Alpha_T(params, paramsFile, fileAllMC, fileSummaryMC, fileAllMCLQ,
						fileSummaryMCLQ, fileTimeSeriesMC, fileMetricsMC);
			} else if (SA == SA_DELTA_PHI) {
				SensitivityAnalysis.runSA_Delta_Phi(params, paramsFile, fileAllMC, fileSummaryMC, fileAllMCLQ,
						fileSummaryMCLQ, fileTimeSeriesMC, fileMetricsMC);
			} else if (SA == SA_T_DELTA_PHI) {
				SensitivityAnalysis.runSA_T_Delta_Phi(params, paramsFile, fileAllMC, fileSummaryMC, fileAllMCLQ,
						fileSummaryMCLQ, fileTimeSeriesMC, fileMetricsMC);
			} else if (SA == SA_ALPHA_DELTA_PHI) {
				SensitivityAnalysis.runSA_Alpha_Delta_Phi(params, paramsFile, fileAllMC, fileSummaryMC, fileAllMCLQ,
						fileSummaryMCLQ, fileTimeSeriesMC, fileMetricsMC);
			} else if (SA == SA_CAL_ALPHA) {
				SensitivityAnalysis.runSA_Calibration_Alpha(params, paramsFile, fileFitness);
			} else if (SA == SA_CAL_DELTA) {
				SensitivityAnalysis.runSA_Calibration_Delta(params, paramsFile, fileFitness);
			} else if (SA == SA_CAL_PHI) {
				SensitivityAnalysis.runSA_Calibration_Phi(params, paramsFile, fileFitness);
			} else if (SA == SA_CAL_SATISFACTION_THRESHOLD) {
				SensitivityAnalysis.runSA_Calibration_T(params, paramsFile, fileFitness);
			} else if (SA == SA_CAL_ALPHA_DELTA) {
				SensitivityAnalysis.runSA_Calibration_Alpha_Delta(params, paramsFile, fileFitness);
			} else if (SA == SA_CAL_ALPHA_T) {
				SensitivityAnalysis.runSA_Calibration_Alpha_T(params, paramsFile, fileFitness);
			} else if (SA == SA_CAL_DELTA_PHI) {
				SensitivityAnalysis.runSA_Calibration_Delta_Phi(params, paramsFile, fileFitness);
			}
		}
	}

}
