package ugr.research.calibration;

import java.util.Arrays;

import ugr.research.util.ConfigFileReader;

/**
 * This class stores the calibration configuration parameters.
 * 
 * @author jfrobles
 * @email jfrobles@ugr.es
 * @date 2026/01/20
 * @place Granada, Spain
 * 
 */
public class CalibrationParameters {
    // ########################################################################
    // Variables
    // ########################################################################

    // Configuration file reader
    private ConfigFileReader config;

    // Calibrated parameters: names, lower bounds, upper bounds, step size
    private String[] parameterNames;
    private float[] lowerBounds;
    private float[] upperBounds;
    private float[] stepSize;
    private boolean[] integerParameters; // True if the parameter is an integer

    // Calibration configuration: max runs, algorithm and number of cores
    private int maxEvaluations;
    private String algorithm = DEFAULT_ALGORITHM;
    private int numCores;
    private int populationSize;
    private int convergenceSteps = DEFAULT_CONVERGENCE_STEPS;
    private long seed;
    // Fitting function weight
    private String fittingFunctionWeightType = DEFAULT_FITTING_FUNCTION_WEIGHT_TYPE;
    private float fittingFunctionWeightValue = DEFAULT_FITTING_FUNCTION_WEIGHT_VALUE;

    // Static variables
    public static final String DEFAULT_ALGORITHM = "StationaryGA";
    public static final int DEFAULT_CONVERGENCE_STEPS = -1;
    public static final String DEFAULT_FITTING_FUNCTION_WEIGHT_TYPE = "PROPORTIONAL";
    public static final float DEFAULT_FITTING_FUNCTION_WEIGHT_VALUE = 0.5f;

    // ########################################################################
    // Constructors
    // ########################################################################

    /**
     * 
     */
    public CalibrationParameters() {

    }

    // ########################################################################
    // Methods
    // ########################################################################

    /**
     * Reads the configuration file.
     * 
     * @param configFile - the path to the configuration file.
     */
    public void readConfigFile(String configFile) {
        this.config = new ConfigFileReader(configFile);
    }

    /**
     * Returns the names of the calibrated parameters.
     * 
     * @return the names of the calibrated parameters.
     */
    public String[] getParameterNames() {
        return parameterNames;
    }

    /**
     * Returns the lower bounds of the calibrated parameters.
     * 
     * @return the lower bounds of the calibrated parameters.
     */
    public float[] getLowerBounds() {
        return lowerBounds;
    }

    /**
     * Returns the upper bounds of the calibrated parameters.
     * 
     * @return the upper bounds of the calibrated parameters.
     */
    public float[] getUpperBounds() {
        return upperBounds;
    }

    /**
     * Returns the step size of the calibrated parameters.
     * 
     * @return the step size of the calibrated parameters.
     */
    public float[] getStepSize() {
        return stepSize;
    }

    /**
     * Returns the integer parameters.
     * 
     * @return the integer parameters.
     */
    public boolean[] getIntegerParameters() {
        return integerParameters;
    }

    /**
     * Returns the maximum number of evaluations.
     * 
     * @return the maximum number of evaluations.
     */
    public int getMaxEvaluations() {
        return maxEvaluations;
    }

    /**
     * Returns the number of cores to be used for calibration.
     * 
     * @return the number of cores to be used for calibration.
     */
    public int getNumCores() {
        return numCores;
    }

    /**
     * Returns the population size to be used for calibration.
     * 
     * @return the population size to be used for calibration.
     */
    public int getPopulationSize() {
        return populationSize;
    }

    /**
     * Returns the convergence steps to be used for calibration.
     * 
     * @return the convergence steps to be used for calibration.
     */
    public int getConvergenceSteps() {
        return convergenceSteps;
    }

    /**
     * Returns the seed to be used for calibration.
     * 
     * @return the seed to be used for calibration.
     */
    public long getSeed() {
        return seed;
    }

    /**
     * Sets the seed to be used for calibration.
     * 
     * @param seed the seed to be used for calibration.
     */
    public void setSeed(long seed) {
        this.seed = seed;
    }
    
    /**
     * Returns the fitting function weight type to be used for calibration.
     * 
     * @return the fitting function weight type to be used for calibration.
     */
    public String getFittingFunctionWeightType() {
        return fittingFunctionWeightType;
    }

    /**
     * Returns the fitting function weight value to be used for calibration.
     * 
     * @return the fitting function weight value to be used for calibration.
     */
    public float getFittingFunctionWeightValue() {
        return fittingFunctionWeightValue;
    }

    /**
     * Returns the algorithm to be used for calibration.
     * 
     * @return the algorithm to be used for calibration.
     */
    public String getAlgorithm() {
        return algorithm;
    }

    /**
     * Reads parameters from the configuration file.
     */
    public void readParameters(String CONFIGFILENAME) {
        // Read parameters from the file
        readConfigFile(CONFIGFILENAME);
        config.readConfigFile();

        // Get calibrated parameters
        this.parameterNames = config.getParameterStringArray("parameterNames");
        this.lowerBounds = config.getParameterFloatArray("lowerBounds");
        this.upperBounds = config.getParameterFloatArray("upperBounds");
        this.stepSize = config.getParameterFloatArray("stepSize");
        this.integerParameters = config.getParameterBooleanArray("integerParameters");

        // Get calibration configuration
        this.maxEvaluations = config.getParameterInteger("maxEvaluations");
        this.algorithm = config.getParameterString("algorithm");
        this.numCores = config.getParameterInteger("numCores");
        this.populationSize = config.getParameterInteger("populationSize");
        this.convergenceSteps = config.getParameterInteger("convergenceSteps");
        this.seed = config.getParameterLong("seed");
        this.fittingFunctionWeightType = config.getParameterString("fittingFunctionWeightType");
        this.fittingFunctionWeightValue = (float) config.getParameterDouble("fittingFunctionWeightValue");
    }

    /**
     * Exports the parameters to a string.
     * 
     * @return the parameters as a string.
     */
    public String exportParametersToString() {
        String result = "";
        result += "\n***Calibrated parameters configuration (names, lower bounds, upper bounds, step size and integer-type parameters): \n";
        result += Arrays.toString(this.parameterNames) + "\n";
        result += Arrays.toString(this.lowerBounds) + "\n";
        result += Arrays.toString(this.upperBounds) + "\n";
        result += Arrays.toString(this.stepSize) + "\n";
        result += Arrays.toString(this.integerParameters) + "\n";
        result += "\n***Calibration configuration : \n";
        result += "maxEvaluations = " + this.maxEvaluations + "\n";
        result += "algorithm = " + this.algorithm + "\n";
        result += "numCores = " + this.numCores + "\n";
        result += "populationSize = " + this.populationSize + "\n";
        result += "seed = " + this.seed + "\n";
        result += "fittingFunctionWeightType = " + this.fittingFunctionWeightType + "\n";
        result += "fittingFunctionWeightValue = " + this.fittingFunctionWeightValue + "\n";
        return result;
    }
}
