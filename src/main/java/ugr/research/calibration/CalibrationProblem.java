package ugr.research.calibration;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.uma.jmetal.problem.integerproblem.impl.AbstractIntegerProblem;
import org.uma.jmetal.solution.integersolution.IntegerSolution;

import ugr.research.beans.ModelData;
import ugr.research.util.Functions;

/**
 * Calibration problem for the OEWA-ABM overtourism model.
 *
 * The goal is to reduce the distance between:
 *   - The real percentage of long-term (LT) properties per Lisbon district and year
 *   - The percentages produced by the agent-based model
 *
 * Objective:
 *   - Maximize a similarity score derived from MAPE (Mean Absolute Percentage Error),
 *     implemented as minimization by storing the negative value in the objective.
 *
 * The LT percentage is measured at district level: one value per year and district.
 *
 * @author  jfrobles
 * @email   jfrobles@ugr.es
 * @date    2026/01/19
 * @place   Granada, Spain
 */
public class CalibrationProblem extends AbstractIntegerProblem {

    private static final long serialVersionUID = -6286560604343440988L;

    /** Interface for launching the external simulation that evaluates parameter sets. */
    private final SimulatorInterface simulatorInterface;

    /** Names of the calibration variables (for ABM simulation). */
    private final String[] variableNames;

    /** Lower bounds of real-valued parameters. */
    private final float[] varLowerLimits;

    /** Upper bounds of real-valued parameters. */
    private final float[] varUpperLimits;

    /** Step sizes used to discretize each parameter. */
    private final float[] varSteps;

    /** Flags indicating which parameters are integer-valued. */
    private final boolean[] varIntegerParameters;

    /** Best similarity score (fitting) found so far. */
    private float bestFitting;

    /** Real-valued parameters corresponding to the best solution. */
    private final float[] bestParameters;

    /** Historical LT percentages: [district][yearIndex] (first column removed). */
    private float[][] historicalData;

    // Static configuration
    private static final float DEFAULT_VAR_STEP = 0.01f;
    private static final int   NR_OBJECTIVES    = 1;
    private static final int   NR_CONSTRAINTS   = 0;
    private static final int   DEFAULT_NR_WEIGHTED_DISTRICTS = 5;

    // Fitting function weights for each district
    private float[] fittingFunctionWeights;

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    /**
     * Builds a CalibrationProblem instance.
     *
     * @param calibrationParameters Calibration parameter metadata (names, bounds, steps, types).
     * @param simulationCommand     Base command used by the SimulatorInterface to launch simulations.
     */
    public CalibrationProblem(CalibrationParameters calibrationParameters,
                              String simulationCommand) {

        // Historical data path from simulation command: "... -modelDataFile <path> ..."
        String[] splitOnFlag = simulationCommand.split(" -modelDataFile", 2);
        if (splitOnFlag.length < 2) {
            throw new IllegalArgumentException(
                "simulationCommand must contain ' -modelDataFile <path>'");
        }
        String pathToHistoricalData = splitOnFlag[1].trim().split(" ")[0];

        try {
            ModelData modelData = Functions.readModelData(pathToHistoricalData);
            initializeHistoricalData(modelData.getLTPercentageForAllDistricts());
            // Initialize fitting function weights
            float[] STPercentagesFirstSixDistricts = modelData.getInitialSTPercentagesForAllDistricts();
            this.fittingFunctionWeights = initializeFittingFunctionWeights(calibrationParameters, STPercentagesFirstSixDistricts);
        } catch (IOException e) {
            // If historical data cannot be loaded, calibration is meaningless
            throw new RuntimeException(
                "Error reading historical data from: " + pathToHistoricalData, e);
        }
        
        // Calibration variable metadata
        this.variableNames          = calibrationParameters.getParameterNames();
        this.varLowerLimits         = calibrationParameters.getLowerBounds();
        this.varUpperLimits         = calibrationParameters.getUpperBounds();
        this.varSteps               = calibrationParameters.getStepSize();
        this.varIntegerParameters   = calibrationParameters.getIntegerParameters();

        int numberOfVariables = variableNames.length;

        numberOfObjectives(NR_OBJECTIVES);
        numberOfConstraints(NR_CONSTRAINTS);
        name("Overtourism model calibration");

        List<Integer> lowerLimit = new ArrayList<>(numberOfVariables);
        List<Integer> upperLimit = new ArrayList<>(numberOfVariables);

        // Discretized bounds: index ∈ [lowerLimit_i, upperLimit_i]
        // where real = lower_i + step_i * index
        setDiscretizedVariableBounds(lowerLimit, upperLimit);

        // Best solution tracking
        this.bestFitting    = Float.NEGATIVE_INFINITY;
        this.bestParameters = new float[numberOfVariables];

        variableBounds(lowerLimit, upperLimit);

        // Simulation interface
        this.simulatorInterface = SimulatorInterface.getInstance((short) 0, simulationCommand);
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    /**
     * Initializes historical data, discarding the first column (used for initialization in the ABM).
     *
     * @param historicalData Input array [district][timeIndexIncludingInit].
     */
    private void initializeHistoricalData(float[][] historicalData) {
        int numRows    = historicalData.length;
        int numColumns = historicalData[0].length;

        this.historicalData = new float[numRows][numColumns - 1];

        // Copy discarding the first column
        for (int j = 1; j < numColumns; j++) {
            int targetCol = j - 1;
            for (int i = 0; i < numRows; i++) {
                this.historicalData[i][targetCol] = historicalData[i][j];
            }
        }
    }

    /**
     * Compute integer bounds for discretized variables.
     *
     * Each real-valued parameter x ∈ [L, U] is mapped to an integer index k such that:
     *   k ∈ [floor(L/step), floor(U/step)]
     *
     * @param lowerLimit Output list of lower integer bounds.
     * @param upperLimit Output list of upper integer bounds.
     */
    private void setDiscretizedVariableBounds(List<Integer> lowerLimit, List<Integer> upperLimit) {
        int numVariables = variableNames.length;

        for (int i = 0; i < numVariables; i++) {
            float varStep = (varSteps[i] == 0f) ? DEFAULT_VAR_STEP : varSteps[i];
            int lower = (int) (varLowerLimits[i] / varStep);
            int upper = (int) (varUpperLimits[i] / varStep);
            lowerLimit.add(lower);
            upperLimit.add(upper);
        }
    }

    public float[] initializeFittingFunctionWeights(CalibrationParameters calibrationParameters, float[] values) {
        int nrDistricts = values.length;
        String weightType = calibrationParameters.getFittingFunctionWeightType();

        if (weightType.equals(CalibrationParameters.DEFAULT_FITTING_FUNCTION_WEIGHT_TYPE)){
            // Put the values in the map
            float[] fittingFunctionWeights = new float[nrDistricts];
            Arrays.fill(fittingFunctionWeights, 1f / nrDistricts);
            return fittingFunctionWeights;
        } else {
            // Put the values in the map
            LinkedHashMap<Integer, Float> STPercByDistrict = new LinkedHashMap<>();
            for (int i = 0; i < nrDistricts; i++) {
                STPercByDistrict.put(i, values[i]);
            }
            // Sort the map by value in descending order
            LinkedHashMap<Integer, Float> sortedWeights = STPercByDistrict.entrySet()
                .stream()
                .sorted(Map.Entry.<Integer, Float>comparingByValue().reversed())
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    Map.Entry::getValue,
                    (e1, e2) -> e1,
                    LinkedHashMap::new
                ));
            STPercByDistrict = sortedWeights;

            // Calculate the weight ratio for the first DEFAULT_NR_WEIGHTED_DISTRICTS districts
            float totalWeightWorstST = 0f;
            Integer[] keys = STPercByDistrict.keySet().toArray(new Integer[0]);

            for (int i = 0; i < DEFAULT_NR_WEIGHTED_DISTRICTS; i++) {
                totalWeightWorstST += STPercByDistrict.get(keys[i]);
            }

            float worstWeigth = calibrationParameters.getFittingFunctionWeightValue();
            float restWeight = 1f - worstWeigth;
            float restWeightPerDistrict = restWeight / (STPercByDistrict.size() - DEFAULT_NR_WEIGHTED_DISTRICTS);
            float[] fittingFunctionWeights = new float[nrDistricts];
            float auxSum = 0f;
            for (int i = 0; i < STPercByDistrict.size(); i++) {
                if (i < DEFAULT_NR_WEIGHTED_DISTRICTS-1) {
                    float weight = STPercByDistrict.get(keys[i]) / totalWeightWorstST * worstWeigth;
                    fittingFunctionWeights[keys[i]] = weight;
                    auxSum += weight;
                } else if (i == DEFAULT_NR_WEIGHTED_DISTRICTS-1) {
                    float weight = worstWeigth - auxSum;
                    fittingFunctionWeights[keys[i]] = weight;
                    auxSum += weight;
                } else if (i >= DEFAULT_NR_WEIGHTED_DISTRICTS && i < STPercByDistrict.size() - 1) {
                    float weight = restWeightPerDistrict;
                    fittingFunctionWeights[keys[i]] = weight;
                    auxSum += weight;
                } else {
                    float weight = 1f - auxSum;
                    fittingFunctionWeights[keys[i]] = weight;
                    auxSum += weight;
                }
            }
            return fittingFunctionWeights;
        }
    }

    /**
     * Returns the real parameter value given its discretized value.
     *
     * @param var   Index of the variable.
     * @param value Discretized integer value.
     * @return Real-valued parameter.
     */
    public float getRealParameterValue(int var, int value) {
        float step = (varSteps[var] == 0f) ? DEFAULT_VAR_STEP : varSteps[var];
        float real = step * value;
        // Keep same rounding behavior as before
        return Functions.setTwoDecimalDigits(real);
    }

    /**
     * Returns the calibration variable names separated by ';'.
     *
     * @return String "var1;var2;...;varN"
     */
    public String getCalibrationVariableNames() {
        // E.g. ["a", "b"] -> "a;b"
        return String.join(";", variableNames);
    }

    /**
     * Best fitting value found so far.
     */
    public float getBestFitting() {
        return bestFitting;
    }

    /**
     * Best real-valued parameter vector found so far.
     */
    public float[] getBestParameters() {
        return bestParameters;
    }

    // -------------------------------------------------------------------------
    // JMetal evaluation
    // -------------------------------------------------------------------------

    /**
     * Evaluates a solution:
     *  1) Build the parameter string.
     *  2) Launch ABM simulation.
     *  3) Compute MAPE-based score.
     *  4) Store -score as objective (minimization).
     *  5) Track global best solution and print it.
     */
    @Override
    public IntegerSolution evaluate(IntegerSolution solution) {
        int numVariables = solution.variables().size();

        // Build variableValues string and real values vector
        StringBuilder variableValuesBuilder = new StringBuilder(numVariables * 8);
        float[] realVariableValues = new float[numVariables];

        for (int var = 0; var < numVariables; var++) {
            int discreteValue = solution.variables().get(var);
            float realValue;

            if (varIntegerParameters[var]) {
                realValue = discreteValue * varSteps[var];
                variableValuesBuilder.append(discreteValue);
            } else {
                realValue = getRealParameterValue(var, discreteValue);
                variableValuesBuilder.append(realValue);
            }

            realVariableValues[var] = realValue;
            variableValuesBuilder.append(';');
        }

        String variableValues = variableValuesBuilder.toString();
        String variableNames  = getCalibrationVariableNames();

        // Launch remote simulation
        float[][] simulationResults =
                simulatorInterface.launchRemoteSimulation(variableNames, variableValues);

        // Compute MAPE-based similarity
        float mapeScore = Functions.calculateMAPE(historicalData, simulationResults, fittingFunctionWeights);

        // JMetal minimization: store negative to maximize similarity
        solution.objectives()[0] = -mapeScore;

        // Update global best (no need to negate here, we use real score)
        if (mapeScore > bestFitting) {
            bestFitting = mapeScore;
            System.arraycopy(realVariableValues, 0, bestParameters, 0, numVariables);
            printBestSolution();
        } else {
			System.out.println("Parameters: " + Arrays.toString(realVariableValues) + " - " + mapeScore + " fitness value (MAPE)");
		}

        return solution;
    }

    // -------------------------------------------------------------------------
    // Logging
    // -------------------------------------------------------------------------

    /** Prints the current best solution and its fitness to stdout. */
    private void printBestSolution() {
        System.out.println("Parameters and fitness of the best solution found:");
        System.out.println(Arrays.toString(variableNames));
        System.out.println(Arrays.toString(bestParameters) + " | " + bestFitting + " (Fitness)");
    }
}
