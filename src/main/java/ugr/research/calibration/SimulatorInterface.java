package ugr.research.calibration;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 
 * This class is a bridge between the abm4sales executable and the optimization
 * engine.
 * 
 * Briefly, the class allows launching simulations by:
 * 
 * 1st. Receiving a series of strings representing commands (such as execution
 * options) and values for the abm4sales engine.
 * 
 * 2nd. Composing a runnable command to launch a simulation process.
 * 
 * 3rd. Receives the simulation results in a format usable for the optimization
 * engine.
 * 
 * @author jfrobles
 * @email jfrobles@ugr.es
 * @date 2026/01/20
 * @place Granada, Spain
 * 
 */
public class SimulatorInterface {

	/**
	 * Class attributes.
	 */
	// Singleton instance.
	public static SimulatorInterface simulatorInterface;
	// Instance identifier.
	private short identifier;
	// Simulation command.
	private String command;
	// List of options for the simulation process.
	private List<String> simulationOptions;
	// Simulation working directory.
	final String WORKING_DIRECTORY = ".\\";
	// Results directory
	final String RESULTS_DIRECTORY = ".\\logs\\";
	// Results file name
	final String RESULTS_FILE_PATH = RESULTS_DIRECTORY + "SummaryFitExpectedData_simpleTest_WithExpectedSales.txt";

	/**
	 * Builders.
	 */
	private SimulatorInterface(short id, String command) {
		this.identifier = id;
		this.command = command;
		this.simulationOptions = this.getSimulationCommandOptions();
	}

	public static SimulatorInterface getInstance(short id, String command) {
		if (simulatorInterface == null) {
			simulatorInterface = new SimulatorInterface(id, command);
		}
		return simulatorInterface;
	}

	/**
	 * Getters & Setters
	 */
	public short getIdentifier() {
		return identifier;
	}

	public void setIdentifier(short identifier) {
		this.identifier = identifier;
	}

	public String getCommand() {
		return command;
	}

	public void setCommand(String command) {
		this.command = command;
	}

	public List<String> getSimulationOptions() {
		return simulationOptions;
	}

	public void setSimulationOptions(List<String> simulationOptions) {
		this.simulationOptions = simulationOptions;
	}

	/**
	 * Other Methods
	 * 
	 **/

	/**
	 * Returns the command options defined for running an abm4sales simulation
	 * process.
	 * 
	 * @throws NullPointerException NullPointerException when command is not
	 *                              defined.
	 */
	private List<String> getSimulationCommandOptions() throws NullPointerException {
		List<String> simulationCommandList = null;
		if (this.command == null) {
			throw new NullPointerException("The command for launching the simulation is not initialized.");
		} else {
			String[] simulationCommandArray = command.split(" -calibrationOptions ");
			simulationCommandList = Arrays.asList(simulationCommandArray[0].split(" "));
		}
		return simulationCommandList;
	}

	/**
	 * Generates a list that is used as input for the abm4sales application.
	 * 
	 * This input considers as much variables as the @varNames and the @varValues
	 * parameters contains.
	 * 
	 * @param varNames  Names of the variables to consider.
	 * @param varValues Values of the variables to consider (it should be equal to
	 *                  the number of variables given in the @varNames parameter).
	 * @return list with the parameter names and values to pass to the abm4sales
	 *         application.
	 */
	private List<String> composeInputs(String varNames, String varValues) {
		String[] names = varNames.split(";");
		String[] values = varValues.split(";");
		// Generate the options list.
		List<String> input = new ArrayList<String>();
		for (int i = 0; i < Math.min(names.length, values.length); i++) {
			input.add("-" + names[i]);
			input.add(values[i]);
		}
		return input;
	}

	/**
	 * Launches a remote simulation process.
	 * 
	 * @param variableNames  Names of the variables to consider.
	 * @param variableValues Values of the variables to consider.
	 * @return The simulation results.
	 */
	public float[][] launchRemoteSimulation(String variableNames, String variableValues) {
		List<String> simulationCommand = new ArrayList<>(simulationOptions);
		List<String> optimizationVariables = composeInputs(variableNames, variableValues);
		simulationCommand.addAll(optimizationVariables);
		// Creating and launching the process builder
		ProcessBuilder pb = new ProcessBuilder(simulationCommand);
		pb.redirectErrorStream(true);  // Merges stderr into stdout
		Process p = null;
		try {
			p = pb.start();
			// Capturing stdout in threads to avoid blocking
			List<String> outputLines = new ArrayList<>();
			StreamGobbler stdoutGobbler = new StreamGobbler(p.getInputStream(), outputLines);
			stdoutGobbler.start();
			
			int exitCode = p.waitFor(); // Wait for the process to finish
			stdoutGobbler.stopReading();

			if (exitCode != 0) {
				System.err.println("External JAR failed with exit code: " + exitCode);
				System.err.println("Output including errors:");
				outputLines.forEach(System.err::println);
				throw new RuntimeException("External JAR failed: " + exitCode);
			}
			
			// If outputLines is empty, throw an exception
			if (outputLines.isEmpty()) {
				throw new RuntimeException("No output from external JAR");
			}
			// Read the results from the output lines
			return parseResultsToFloat2DArray(outputLines);
		} catch (IOException e) {
			e.printStackTrace();
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		return null;
	}


	/**
	 * Parses the results to a float 2D array.
	 * 
	 * @param outputLines List of strings with the results.
	 * @return float 2D array with the results.
	 */
	private static float[][] parseResultsToFloat2DArray(List<String> outputLines) {
		outputLines.removeLast(); // Remove the last line since it is empty
		// Get the number of columns and rows
		int columns = outputLines.get(0).trim().split(" ").length;
		int rows = outputLines.size();
		float[][] result = new float[rows][columns];
		// Parse the results
		for (int i = 0; i < rows; i++) {
			String line = outputLines.get(i);
			String[] parts = line.trim().replace(",", ".").split(" ");
			for (int j = 0; j < parts.length; j++) {
				result[i][j] = Float.parseFloat(parts[j].trim());
			}
		}
		return result;
	}

	/**
	 * Prints the command options on screen depending on is type.
	 * 
	 * @param option Char 's' for printing simulation associated commands, 'c' for
	 *               optimization associated commands. Other for no printing.
	 * @throws NullPointerException
	 */
	public void printCommandOptions(char option) throws Exception {
		if (option == 's') {
			List<String> simConfigList = getSimulationCommandOptions();
			System.out.println("List options: " + simConfigList.toString());
		} else {
			System.out.println("The options for printing the simulation commands are not defined");
		}
	}

	/**
	 * Class to read stream without blocking.
	 */
	private static class StreamGobbler extends Thread {
		private static final int BUFFER_SIZE = 8192;
		private final InputStream inputStream;
		private final List<String> lines;
		private volatile boolean running = true;

		public StreamGobbler(InputStream inputStream, List<String> lines) {
			this.inputStream = inputStream;
			this.lines = lines;
			setDaemon(true); // Don't block JVM shutdown
		}

		@Override
		/**
		 * Reads the stream and adds the lines to the list.
		 */
		public void run() {
			try (BufferedReader reader = new BufferedReader(
					new InputStreamReader(inputStream), BUFFER_SIZE)) {
				String line;
				while (running && (line = reader.readLine()) != null) {
					synchronized (lines) {
						lines.add(line);
					}
				}
			} catch (IOException e) {
				if (running) { // Only log if we didn't interrupt the read
					System.err.println("Error reading process output: " + e.getMessage());
				}
			}
		}

		/**
		 * Stops the reading of the stream.
		 */
		public void stopReading() {
			running = false;
			interrupt();
			try {
				inputStream.close();
			} catch (IOException e) {
				// Ignore close exception
			}
		}
	}
}
