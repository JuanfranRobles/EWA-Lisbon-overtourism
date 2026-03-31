package ugr.research.calibration;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.uma.jmetal.algorithm.Algorithm;
import org.uma.jmetal.algorithm.examples.AlgorithmRunner;
import org.uma.jmetal.algorithm.singleobjective.geneticalgorithm.GeneticAlgorithmBuilder;
import org.uma.jmetal.operator.crossover.CrossoverOperator;
import org.uma.jmetal.operator.crossover.impl.IntegerSBXCrossover;
import org.uma.jmetal.operator.mutation.MutationOperator;
import org.uma.jmetal.operator.mutation.impl.IntegerPolynomialMutation;
import org.uma.jmetal.operator.selection.SelectionOperator;
import org.uma.jmetal.operator.selection.impl.BinaryTournamentSelection;
import org.uma.jmetal.problem.integerproblem.IntegerProblem;
import org.uma.jmetal.solution.Solution;
import org.uma.jmetal.solution.integersolution.IntegerSolution;
import org.uma.jmetal.util.JMetalLogger;
import org.uma.jmetal.util.evaluator.SolutionListEvaluator;
import org.uma.jmetal.util.evaluator.impl.MultiThreadedSolutionListEvaluator;
import org.uma.jmetal.util.fileoutput.SolutionListOutput;
import org.uma.jmetal.util.fileoutput.impl.DefaultFileOutputContext;
import org.uma.jmetal.util.observable.Observable;
import org.uma.jmetal.util.pseudorandom.JMetalRandom;

/**
 * 
 * This class is responsible of launching an calibration process based in an
 * steady-state genetic algorithm for maximizing the adjustment between the
 * overtourism EWA model's output and the real data.
 * 
 * This module has been created inside a research collaboration task.
 * 
 * @author jfrobles
 * @email jfrobles@ugr.es
 * @date 2026/10/20
 * @place Granada, Spain
 * 
 */
public class CalibrationEngine {
	// Constants
	private static final String JAR_PATH = "java";
	private static final String JAR_NAME = "OvertourismModel.jar";
	private static final String JAR_LAUNCHER_COMMAND = JAR_PATH + " -jar " + JAR_NAME + " ";
	private static final String CALIBRATION_OPTIONS_FLAG = "-calibrationOptions";
	private static final String SIMULATION_OPTIONS_FLAG = "-simulationOptions";
	private static final String CALIBRATION_CONFIG_FLAG = "-calibrationConfigFile";
	private static final String CALIBRATION_SEED_FLAG = "-calibrationSeed";
	private static final int MIN_CORES = 1;

	public static void main(String[] args) {
		try {
			validateArguments(args);

			List<List<String>> splittedArgs = getProgramArguments(args);
			String[] calibrationArgs = splittedArgs.get(0).toArray(String[]::new);
			String[] simulationArgs = splittedArgs.get(1).toArray(String[]::new);

			logStartupInfo(calibrationArgs, simulationArgs);

			CalibrationParameters calibrationParams = loadCalibrationParameters(calibrationArgs);
			JMetalRandom.getInstance().setSeed(calibrationParams.getSeed()); // Set calibration seed
			System.out.println(String.format("Seed %d", calibrationParams.getSeed()));
			String command = buildCommand(simulationArgs); // Create the command to run simulations for model
															// evaluation.

			IntegerProblem problem = new CalibrationProblem(calibrationParams, command);
			Algorithm<IntegerSolution> algorithm = configureGeneticAlgorithm(problem, calibrationParams);

			runAlgorithm(algorithm, problem);

		} catch (Exception e) {
			JMetalLogger.logger.severe("Error during calibration: " + e.getMessage());
			e.printStackTrace();
			System.exit(1);
		}
	}

	/**
	 * Validates that arguments are provided
	 * 
	 * @param args Program arguments
	 * @throws IllegalArgumentException if no arguments are provided
	 */
	private static void validateArguments(String[] args) {
		if (args == null || args.length == 0) {
			throw new IllegalArgumentException("No arguments provided");
		}
	}

	/**
	 * Loads calibration parameters from configuration file
	 * 
	 * @param calibrationArgs Calibration command line arguments
	 * @return CalibrationParameters object
	 * @throws IllegalArgumentException if configuration file is not specified
	 */
	private static CalibrationParameters loadCalibrationParameters(String[] calibrationArgs) {
		String configPath = getParameterValue(calibrationArgs, CALIBRATION_CONFIG_FLAG)
				.orElseThrow(() -> new IllegalArgumentException("No configuration file specified"));
		CalibrationParameters params = new CalibrationParameters();
		params.readParameters(configPath);
		long seed = Long.parseLong(
				getParameterValue(calibrationArgs, CALIBRATION_SEED_FLAG).orElse(String.valueOf(params.getSeed())));
		params.setSeed(seed);
		return params;
	}

	/**
	 * Extracts a parameter value from command line arguments
	 * 
	 * @param args      Command line arguments
	 * @param paramName Parameter name to extract
	 * @return Optional containing the parameter value if found, empty otherwise
	 */
	private static Optional<String> getParameterValue(String[] args, String paramName) {
		for (int i = 0; i < args.length - 1; i++) {
			if (paramName.equals(args[i])) {
				return Optional.of(args[i + 1]);
			}
		}
		return Optional.empty();
	}

	/**
	 * Configures and creates the genetic algorithm for calibration
	 * 
	 * @param problem Calibration problem to solve
	 * @param params  Calibration parameters
	 * @return Configured genetic algorithm
	 */
	private static Algorithm<IntegerSolution> configureGeneticAlgorithm(IntegerProblem problem,
			CalibrationParameters params) {
		int populationSize = params.getPopulationSize(); // Population size for the genetic algorithm
		int evaluations = params.getMaxEvaluations(); // Maximum number of evaluations
		int cores = params.getNumCores(); // Number of cores to use
		if (cores >= Runtime.getRuntime().availableProcessors()) {
			cores = Math.max(Runtime.getRuntime().availableProcessors() - 2, MIN_CORES);
		}
		int problemNumVars = problem.numberOfVariables();

		CrossoverOperator<IntegerSolution> crossover = new IntegerSBXCrossover(0.9, problemNumVars);
		MutationOperator<IntegerSolution> mutation = new IntegerPolynomialMutation(1.0 / problem.numberOfVariables(),
				problemNumVars);
		SelectionOperator<List<IntegerSolution>, IntegerSolution> selection = new BinaryTournamentSelection<>();
		SolutionListEvaluator<IntegerSolution> evaluator = new MultiThreadedSolutionListEvaluator<IntegerSolution>(
				cores);

		Algorithm<IntegerSolution> algorithm = new GeneticAlgorithmBuilder<IntegerSolution>(problem, crossover,
				mutation).setPopulationSize(populationSize).setMaxEvaluations(evaluations)
						.setSelectionOperator(selection).setSolutionListEvaluator(evaluator)
						.setVariant(GeneticAlgorithmBuilder.GeneticAlgorithmVariant.STEADY_STATE).build();

		// Register observer for progress (the observable is obtained from the algorithm
		// if it implements Observable)
		int convergenceSteps = params.getConvergenceSteps();
		if (algorithm instanceof Observable && convergenceSteps > 0) {
			@SuppressWarnings("unchecked")
			Observable<Map<String, Object>> observable = (Observable<Map<String, Object>>) algorithm;
			observable.register(new ConvergenceObserver(convergenceSteps));
		}

		return algorithm;
	}

	/**
	 * Runs the genetic algorithm and saves the results
	 * 
	 * @param algorithm The genetic algorithm to run
	 * @param problem   The calibration problem
	 * @throws Exception If an error occurs while running the algorithm
	 */
	private static void runAlgorithm(Algorithm<IntegerSolution> algorithm, IntegerProblem problem) throws Exception {
		AlgorithmRunner algorithmRunner = new AlgorithmRunner.Executor(algorithm).execute();
		IntegerSolution solution = algorithm.result();

		saveResults(solution, algorithmRunner.getComputingTime());

		if (problem instanceof CalibrationProblem) {
			CalibrationProblem calibrationProblem = (CalibrationProblem) problem;
			JMetalLogger.logger.info("Fitness: " + calibrationProblem.getBestFitting());
			JMetalLogger.logger.info("Solution: " + Arrays.toString(calibrationProblem.getBestParameters()));
		}
	}

	/**
	 * Saves the results of the calibration
	 * 
	 * @param solution      The solution to save
	 * @param computingTime The computing time
	 */
	private static void saveResults(IntegerSolution solution, long computingTime) {
		List<IntegerSolution> population = List.of(solution);
		new SolutionListOutput(population).setVarFileOutputContext(new DefaultFileOutputContext("VAR.tsv"))
				.setFunFileOutputContext(new DefaultFileOutputContext("FUN.tsv")).print();

		JMetalLogger.logger.info("Total execution time: " + computingTime + "ms");
		JMetalLogger.logger.info("Objectives values have been written to file FUN.tsv");
		JMetalLogger.logger.info("Variables values have been written to file VAR.tsv");
	}

	/**
	 * Logs the startup information
	 * 
	 * @param calibrationArgs The calibration arguments
	 * @param simulationArgs  The simulation arguments
	 */
	private static void logStartupInfo(String[] calibrationArgs, String[] simulationArgs) {
		JMetalLogger.logger.info("Starting calibration process...");
		JMetalLogger.logger.info("Calibration arguments: " + Arrays.toString(calibrationArgs));
		JMetalLogger.logger.info("Simulation arguments: " + Arrays.toString(simulationArgs));
	}

	/**
	 * Builds the command to launch the simulation
	 * 
	 * @param args The simulation arguments
	 * @return The command to launch the simulation
	 */
	private static String buildCommand(String[] args) {
		if (args == null || args.length == 0) {
			throw new IllegalArgumentException("No simulation arguments provided");
		}
		return JAR_LAUNCHER_COMMAND + String.join(" ", args);
	}

	/**
	 * Gets the program arguments
	 * 
	 * @param arguments The program arguments
	 * @return The program arguments
	 */
	private static List<List<String>> getProgramArguments(String[] arguments) {
		List<String> simOptions = new ArrayList<>();
		List<String> optimOptions = new ArrayList<>();

		boolean inSimulation = false;
		boolean inCalibration = false;

		for (String arg : arguments) {
			if (SIMULATION_OPTIONS_FLAG.equals(arg)) {
				inSimulation = true;
				inCalibration = false;
				continue;
			} else if (CALIBRATION_OPTIONS_FLAG.equals(arg)) {
				inCalibration = true;
				inSimulation = false;
				continue;
			}

			if (inSimulation) {
				simOptions.add(arg);
			} else if (inCalibration) {
				optimOptions.add(arg);
			}
		}

		return List.of(optimOptions, simOptions);
	}

	/**
	 * Writes the variable values of a population to a file
	 * 
	 * @param population The population to write
	 * @param fileName   The name of the file to write to
	 * @throws IOException If an I/O error occurs
	 */
	public static void writeSolutions(List<? extends Solution<?>> population, String fileName) throws IOException {
		try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(fileName))) {
			for (Solution<?> s : population) {
				StringBuilder sb = new StringBuilder();
				for (Object var : s.variables()) {
					sb.append(var.toString()).append(' ');
				}
				sb.append(": ").append(s.objectives()[0]);
				writer.write(sb.toString().trim());
				writer.newLine();
			}
		}
	}
}
