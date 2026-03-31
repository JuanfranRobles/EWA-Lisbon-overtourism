package ugr.research.model;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Set;

import org.eclipse.collections.api.map.primitive.ImmutableObjectIntMap;
import org.eclipse.collections.impl.factory.primitive.ObjectIntMaps;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.stream.file.FileSourceDGS;

import ugr.research.socialnetwork.LatticeGraphStreamer.NetworkType;
import ugr.research.util.ConfigFileReader;

/**
 * Parameters of the evolutionary dynamics model for the overtourism EWA model.
 *
 * This class encapsulates: 
 * 
 * - Global simulation parameters (steps, runs, seed, etc.) 
 * 
 * - Network parameters (graph, type, density, migration) 
 * 
 * - Behavioral parameters (heuristics, EWA) 
 * 
 * - Output / metrics parameters
 * 
 * @author mchica, jfrobles
 * @date 2021/04/15, 2025/10/15
 * @place Las Palmas GC, Granada
 */
public class ModelParameters {

    // -------------------------------------------------------------------------
    // Constants
    // -------------------------------------------------------------------------

    // Configuration to calculate/store statistics
    public static boolean OUTPUT_WHOLE_EVOLUTION = false;

    public static final int WELL_MIXED_POP = -1;
    public static final int SF_NETWORK = 0;
    public static final int ER_NETWORK = 1;
    public static final int SW_NETWORK = 2;
    public static final int PGP_NETWORK = 3;
    public static final int EMAIL_NETWORK = 4;
    public static final int REGULAR_NETWORK = 5;

    public static final int VACANT_NODE = -1;

    /** Map: periodicity -> number of steps between checkpoints. */
    public static final ImmutableObjectIntMap<String> PERIODICITY_CHECKPOINT_MAP = ObjectIntMaps.mutable.<String>empty()
            .withKeyValue("WEEKLY", 52).withKeyValue("MONTHLY", 12).withKeyValue("YEARLY", 1).toImmutable();

    public static final String DEFAULT_PERIODICITY = "NONE";
    public static final boolean DEFAULT_STATS_VERBOSE = false;
    public static final int DEFAULT_OWNER_MIGRATION_CONSIDERATION_AVG = 6;
    public static final int DEFAULT_OWNER_MIGRATION_CONSIDERATION_STDEV = 2;
    public static final byte MOORE_NEIGHBORHOOD_SIZE = 8; // 8 neighbors
    public static final boolean PRINT_FITNESS = false;
    public static final boolean THEORETICAL_MODEL = false;

    // -------------------------------------------------------------------------
    // Internal state
    // -------------------------------------------------------------------------

    /** Configuration file reader. */
    private ConfigFileReader config;

    /** Output file for model parameters. */
    private String outputFile;

    /** Type of social network. */
    private NetworkType typeOfNetwork;

    /** Pattern / path of the network file(s). */
    private String networkFilesPattern;

    /** Graph read from file. */
    private Graph graphFromFile;

    // Population and housing parameters
    private int nrAgents; // Number of agents (owners)
    private float densityHousing; // ∈ (0,1]; 0 is invalid (no accommodations)
    private float speedMigration; // Migration speed (0: no migration)
    private boolean considerSameOwner; // Consider same-owner properties in satisfaction

    private float rateSTProperties; // Fraction of short-term properties
    private float rateBlockedCells; // Fraction of blocked cells

    private int numSTProperties; // Short-term properties
    private int numLTProperties; // Long-term properties
    private int numBlockedCells; // Blocked cells
    private int numAvailableProperties; // Empty/unoccupied properties
    private int numOccupiedProperties; // Occupied properties

    // Simulation control
    private int maxSteps; // Max simulation steps
    private String periodicity; // Simulation periodicity
    private int runsMC; // Number of Monte Carlo runs
    private int numProperties; // Number of properties (graph nodes)
    private long seed; // RNG seed
    private int migrationTimeStep; // Time step when migration is activated

    private float STmutProb; // ST property mutation probability
    private short numMigrationAlternatives;

    // Aging Schelling model parameters
    private boolean moveOnlyLT;
    private byte satisfactionThreshold;

    // Single-district initialization parameters
    private float avgEconomicEffort;
    private float economicEffortStdev;

    // Heuristics parameters
    private float alpha;

    // Experience-weighted attraction (EWA)
    private float phi;
    private float delta;
    private float rho;
    private int initialNk;
    private float initialAttraction;
    private int initialLambda;

    // Additional plot parameters
    private boolean outputLattice;
    private int outputLatticeStep;

    // Metrics and statistics
    private boolean metricsActive;
    private short metricsTimeStep;
    private boolean metricsVerbose;
    private boolean considerAdjacencyInHoshenKopelman;
    private boolean considerVacantInShannonEntropy;
    private boolean statsVerbose = DEFAULT_STATS_VERBOSE;

    // Model data file
    private String modelDataFile;

    // Calibration-related parameters
    private boolean modelEvaluation;
    private boolean printFitness = PRINT_FITNESS;

    private boolean theoreticalModel = THEORETICAL_MODEL; // Theoretical model flag

    // -------------------------------------------------------------------------
    // Getters / setters
    // -------------------------------------------------------------------------

    public float getSTmutProb() {
        return STmutProb;
    }

    public void setSTmutProb(float stMutProb) {
        this.STmutProb = stMutProb;
    }

    public void setSpeedOfMigration(float speed) {
        this.speedMigration = speed;
    }

    public float getSpeedOfMigration() {
        return speedMigration;
    }

    public boolean isModelEvaluation() {
        return modelEvaluation;
    }

    public void setModelEvaluation(boolean modelEvaluation) {
        this.modelEvaluation = modelEvaluation;
    }

    public boolean isPrintFitness() {
        return printFitness;
    }

    public void setPrintFitness(boolean printFitness) {
        this.printFitness = printFitness;
    }

    public boolean isTheoreticalModel() {
        return theoreticalModel;
    }

    public void setTheoreticalModel(boolean theoreticalModel) {
        this.theoreticalModel = theoreticalModel;
    }

    public void setConsiderSameOwner(boolean considerSameOwner) {
        this.considerSameOwner = considerSameOwner;
    }

    public boolean considerSameOwner() {
        return considerSameOwner;
    }

    public long getSeed() {
        return seed;
    }

    public void setSeed(long seed) {
        this.seed = seed;
    }

    public int getMaxSteps() {
        return maxSteps;
    }

    public void setMaxSteps(int maxSteps) {
        this.maxSteps = maxSteps;
    }

    public String getPeriodicity() {
        return periodicity;
    }

    public void setPeriodicity(String periodicity) {
        this.periodicity = periodicity;
    }

    /** Returns steps between checkpoints for the current periodicity. */
    public int getCheckpointFromPeriodicity() {
        // If periodicity not in map, default to 0 (no checkpoint)
        return PERIODICITY_CHECKPOINT_MAP.getIfAbsent(periodicity, 0);
    }

    public String getOutputFile() {
        return outputFile;
    }

    public void setOutputFile(String outputFile) {
        this.outputFile = outputFile;
    }

    public NetworkType getTypeOfNetwork() {
        return typeOfNetwork;
    }

    public void setTypeOfNetwork(NetworkType typeOfNetwork) {
        this.typeOfNetwork = typeOfNetwork;
    }

    public Graph getGraph() {
        return graphFromFile;
    }

    public void setGraph(Graph graph) {
        this.graphFromFile = graph;
    }

    public String getNetworkFilesPattern() {
        return networkFilesPattern;
    }

    public void setNetworkFilesPattern(String networkFilesPattern) {
        this.networkFilesPattern = networkFilesPattern;
    }

    public void setMoveOnlyLT(boolean moveOnlyLT) {
        this.moveOnlyLT = moveOnlyLT;
    }

    public boolean getMoveOnlyLT() {
        return moveOnlyLT;
    }

    public byte getSatisfactionThreshold() {
        return satisfactionThreshold;
    }

    public void setSatisfactionThreshold(byte satisfactionThreshold) {
        if (satisfactionThreshold < 0 || satisfactionThreshold > MOORE_NEIGHBORHOOD_SIZE) {
            throw new IllegalArgumentException("Satisfaction threshold must be in [0," + MOORE_NEIGHBORHOOD_SIZE
                    + "] for a Moore neighborhood of size " + MOORE_NEIGHBORHOOD_SIZE);
        }
        this.satisfactionThreshold = satisfactionThreshold;
    }

    public boolean getOutputLattice() {
        return outputLattice;
    }

    public void setOutputLattice(boolean outputLattice) {
        this.outputLattice = outputLattice;
    }

    public int getOutputLatticeStep() {
        return outputLatticeStep;
    }

    public void setOutputLatticeStep(int outputLatticeStep) {
        this.outputLatticeStep = outputLatticeStep;
    }

    public boolean getMetricsActive() {
        return metricsActive;
    }

    public void setMetricsActive(boolean metricsActive) {
        this.metricsActive = metricsActive;
    }

    public short getMetricsTimeStep() {
        return metricsTimeStep;
    }

    public void setMetricsTimeStep(short metricsTimeStep) {
        this.metricsTimeStep = metricsTimeStep;
    }

    public boolean getMetricsVerbose() {
        return metricsVerbose;
    }

    public void setMetricsVerbose(boolean metricsVerbose) {
        this.metricsVerbose = metricsVerbose;
    }

    public boolean getStatsVerbose() {
        return statsVerbose;
    }

    public void setStatsVerbose(boolean statsVerbose) {
        this.statsVerbose = statsVerbose;
    }

    public void setConsiderAdjacencyInHoshenKopelman(boolean considerAdjacencyInHoshenKopelman) {
        this.considerAdjacencyInHoshenKopelman = considerAdjacencyInHoshenKopelman;
    }

    public boolean getConsiderAdjacencyInHoshenKopelman() {
        return considerAdjacencyInHoshenKopelman;
    }

    public void setConsiderVacantInShannonEntropy(boolean considerVacantInShannonEntropy) {
        this.considerVacantInShannonEntropy = considerVacantInShannonEntropy;
    }

    public boolean getConsiderVacantInShannonEntropy() {
        return considerVacantInShannonEntropy;
    }

    public void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    public float getAlpha() {
        return alpha;
    }

    public void setPhi(float phi) {
        this.phi = phi;
    }

    public float getPhi() {
        return phi;
    }

    public void setDelta(float delta) {
        this.delta = delta;
    }

    public float getDelta() {
        return delta;
    }

    public void setRho(float rho) {
        this.rho = rho;
    }

    public float getRho() {
        return rho;
    }

    public void setInitialNk(int initialNk) {
        this.initialNk = initialNk;
    }

    public int getInitialNk() {
        return initialNk;
    }

    public void setInitialAttraction(float initialAttraction) {
        this.initialAttraction = initialAttraction;
    }

    public float getInitialAttraction() {
        return initialAttraction;
    }

    public void setInitialLambda(int initialLambda) {
        this.initialLambda = initialLambda;
    }

    public int getInitialLambda() {
        return initialLambda;
    }

    public void setNumMigrationAlternatives(short numMigrationAlternatives) {
        this.numMigrationAlternatives = numMigrationAlternatives;
    }

    public short getNumMigrationAlternatives() {
        return numMigrationAlternatives;
    }

    public void setModelDataFile(String modelDataFile) {
        this.modelDataFile = modelDataFile;
    }

    public String getModelDataFile() {
        return modelDataFile;
    }

    public float getAvgEconomicEffort() {
        return avgEconomicEffort;
    }

    public float getEconomicEffortStdev() {
        return economicEffortStdev;
    }

    public int getNrAgents() {
        return nrAgents;
    }

    public void setNrAgents(int nrAgents) {
        if (nrAgents > 0) {
            this.nrAgents = nrAgents;
        }
    }

    public float getDensityHousing() {
        return densityHousing;
    }

    public void setDensityHousing(float densityHousing) {
        this.densityHousing = densityHousing;
    }

    public float getRateSTProperties() {
        return rateSTProperties;
    }

    public void setRateSTProperties(float rateSTProperties) {
        this.rateSTProperties = rateSTProperties;
    }

    public float getRateBlockedCells() {
        return rateBlockedCells;
    }

    public void setRateBlockedCells(float rateBlockedCells) {
        this.rateBlockedCells = rateBlockedCells;
    }

    public int getNumSTProperties() {
        return numSTProperties;
    }

    public void setNumSTProperties(int numSTProperties) {
        this.numSTProperties = numSTProperties;
    }

    public int getNumLTProperties() {
        return numLTProperties;
    }

    public void setNumLTProperties(int numLTProperties) {
        this.numLTProperties = numLTProperties;
    }

    public int getNumAvailableProperties() {
        return numAvailableProperties;
    }

    public void setNumAvailableProperties(int numAvailableProperties) {
        this.numAvailableProperties = numAvailableProperties;
    }

    public int getNumOccupiedProperties() {
        return numOccupiedProperties;
    }

    public void setNumOccupiedProperties(int numOccupiedProperties) {
        this.numOccupiedProperties = numOccupiedProperties;
    }

    public int getNumBlockedCells() {
        return numBlockedCells;
    }

    public void setNumBlockedCells(int numBlockedCells) {
        this.numBlockedCells = numBlockedCells;
    }

    public int getRunsMC() {
        return runsMC;
    }

    public void setRunsMC(int runsMC) {
        this.runsMC = runsMC;
    }

    public int getNumProperties() {
        return numProperties;
    }

    public void setNumProperties(int numProperties) {
        this.numProperties = numProperties;
    }

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    public ModelParameters() {
        // Default empty constructor
    }

    // -------------------------------------------------------------------------
    // Export / logging
    // -------------------------------------------------------------------------

    /** Export all parameters as a human-readable string. */
    public String export() {
        return exportGeneral() + exportSN();
    }

    private String exportSN() {
        StringBuilder sb = new StringBuilder(64);
        sb.append("SNFile = ").append(networkFilesPattern).append('\n');
        sb.append("typeOfSN = ").append(typeOfNetwork).append('\n');
        return sb.toString();
    }

    private String exportGeneral() {
        StringBuilder result = new StringBuilder(512);

        result.append("\n***General and population: \n");
        result.append("MC_runs = ").append(runsMC).append('\n');
        result.append("seed = ").append(seed).append('\n');
        result.append("nrAgents = ").append(nrAgents).append('\n');
        result.append("maxSteps = ").append(maxSteps).append('\n');
        result.append("periodicity = ").append(periodicity).append('\n');
        result.append("densityHousing = ").append(densityHousing).append('\n');
        result.append("numProperties = ").append(numProperties).append('\n');
        result.append("rateSTProperties = ").append(rateSTProperties).append('\n');
        result.append("rateBlockedCells = ").append(rateBlockedCells).append('\n');
        result.append("numBlockedCells = ").append(numBlockedCells).append('\n');
        result.append("numAvailableProperties = ").append(numAvailableProperties).append('\n');
        result.append("numSTProperties = ").append(numSTProperties).append('\n');
        result.append("numLTProperties = ").append(numLTProperties).append('\n');
        result.append("numOccupiedProperties = ").append(numOccupiedProperties).append('\n');
        result.append("considerSameOwner = ").append(considerSameOwner).append('\n');
        result.append("STmutProb = ").append(STmutProb).append('\n');

        result.append("\n***Network and migration dependent: \n");
        result.append("densityPopulation = ").append(densityHousing).append('\n');
        result.append("speedOfMigration = ").append(speedMigration).append('\n');
        result.append("migrationTimeStep = ").append(migrationTimeStep).append('\n');
        result.append("numMigrationAlternatives = ").append(numMigrationAlternatives).append('\n');

        result.append("\n***Aging Schelling model: \n");
        result.append("satisfactionThreshold = ").append(satisfactionThreshold).append('\n');
        result.append("moveOnlyLT = ").append(moveOnlyLT).append('\n');

        result.append("\n***Heuristics parameters: \n");
        result.append("alpha = ").append(alpha).append('\n');
        result.append("\n***EWA parameters: \n");
        result.append("delta = ").append(delta).append('\n');
        result.append("phi = ").append(phi).append('\n');
        result.append("M (number of migration alternatives) = ").append(numMigrationAlternatives).append('\n');
        result.append("ST mutation probability = ").append(STmutProb).append('\n');
        result.append("rho = ").append(rho).append('\n');
        result.append("initialNk = ").append(initialNk).append('\n');
        result.append("initialAttraction = ").append(initialAttraction).append('\n');
        result.append("initialLambda = ").append(initialLambda).append('\n');

        result.append("\n***Model data: \n");
        result.append("modelDataFile = ").append(modelDataFile).append('\n');

        result.append("\n***Calibration parameters: \n");
        result.append("modelEvaluation = ").append(modelEvaluation).append('\n');
        result.append("printFitness = ").append(printFitness).append('\n');
        result.append("theoreticalModel = ").append(theoreticalModel).append('\n');

        return result.toString();
    }

    /** Print all parameters to a given writer. */
    public void printParameters(PrintWriter writer) {
        writer.println(export());
    }

    // -------------------------------------------------------------------------
    // Graph IO / visualization
    // -------------------------------------------------------------------------

    /** Read graph from DGS file. */
    public void readGraphFromFile(String fileNameGraph) throws IOException {
        setNetworkFilesPattern(fileNameGraph);
        FileSourceDGS fileSource = new FileSourceDGS();
        graphFromFile = new SingleGraph("SNFromFile");
        fileSource.addSink(graphFromFile);
        fileSource.readAll(fileNameGraph);
        fileSource.removeSink(graphFromFile);
    }

    /**
     * Display the graph, colouring nodes by type: - k_I: green - k_T: mix (0.5) -
     * k_U: red
     */
    public void displayGraph(Set<Integer> k_I, Set<Integer> k_T, Set<Integer> k_U) {
        for (Node node : graphFromFile) {
            node.setAttribute("ui.color", 3);
            node.setAttribute("size", "medium");
            node.setAttribute("ui.label", node.getId());

            int nodeId = Integer.parseInt(node.getId());
            if (k_I.contains(nodeId)) {
                node.setAttribute("ui.color", 0); // green
            } else if (k_T.contains(nodeId)) {
                node.setAttribute("ui.color", 0.5); // mix
            } else if (k_U.contains(nodeId)) {
                node.setAttribute("ui.color", 1); // red
            }
        }
        graphFromFile.display();
    }

    // -------------------------------------------------------------------------
    // Parameter reading and derived quantities
    // -------------------------------------------------------------------------

    /**
     * Read parameters from configuration file and initialize derived variables.
     */
    public void readParameters(String configFileName) {
        try {
            config = new ConfigFileReader(configFileName);
            config.readConfigFile();

            // Global parameters
            maxSteps = config.getParameterInteger("maxSteps");
            periodicity = config.getParameterString("periodicity");
            if (periodicity == null) {
                periodicity = DEFAULT_PERIODICITY;
            }

            runsMC = config.getParameterInteger("MCRuns");
            seed = config.getParameterInteger("seed");
            nrAgents = config.getParameterInteger("nrAgents");
            densityHousing = (float) config.getParameterDouble("densityHousing");
            rateSTProperties = (float) config.getParameterDouble("rateSTProperties");
            rateBlockedCells = (float) config.getParameterDouble("rateBlockedCells");
            speedMigration = (float) config.getParameterDouble("speedOfMigration");
            considerSameOwner = config.getParameterBoolean("considerSameOwner");

            metricsActive = config.getParameterBoolean("metricsActive");
            outputLattice = config.getParameterBoolean("outputLattice");

            if (outputLattice) {
                outputLatticeStep = config.getParameterInteger("outputLatticeStep");
            }

            if (metricsActive) {
                metricsTimeStep = (short) config.getParameterInteger("metricsTimeStep");
                metricsVerbose = config.getParameterBoolean("metricsVerbose");
                considerAdjacencyInHoshenKopelman = config.getParameterBoolean("considerAdjacencyInHoshenKopelman");
                considerVacantInShannonEntropy = config.getParameterBoolean("considerVacantInShannonEntropy");
            }

            // Statistics verbose
            statsVerbose = config.getParameterBoolean("statsVerbose");

            if (densityHousing > 1.0f) {
                throw new IOException("Error when defining density. It must be <= 1");
            }

            // Single-district initialization parameters (optional)
            try {
                avgEconomicEffort = (float) config.getParameterDouble("avgEconomicEffort");
                economicEffortStdev = (float) config.getParameterDouble("economicEffortStdev");
            } catch (NullPointerException e) {
                avgEconomicEffort = 0.5f;
                economicEffortStdev = 0.05f;
            }

            STmutProb = (float) config.getParameterDouble("STmutProb");

            // Read social network file
            readGraphFromFile(config.getParameterString("SNFile"));

            // Network type
            int typeCode = config.getParameterInteger("typeOfNetwork");
            switch (typeCode) {
            case SW_NETWORK:
                typeOfNetwork = NetworkType.SW_NETWORK;
                break;
            case ER_NETWORK:
                typeOfNetwork = NetworkType.RANDOM_NETWORK;
                break;
            case SF_NETWORK:
                typeOfNetwork = NetworkType.SCALE_FREE_NETWORK;
                break;
            case WELL_MIXED_POP:
                typeOfNetwork = NetworkType.WELL_MIXED_POP;
                break;
            case PGP_NETWORK:
                typeOfNetwork = NetworkType.PGP_NETWORK;
                break;
            case EMAIL_NETWORK:
                typeOfNetwork = NetworkType.EMAIL_NETWORK;
                break;
            case REGULAR_NETWORK:
                typeOfNetwork = NetworkType.REGULAR_NETWORK;
                break;
            default:
                throw new IOException("Unknown typeOfNetwork: " + typeCode);
            }

            // Model data file (optional)
            String dataFile = config.getParameterString("modelDataFile");
            if (dataFile != null) {
                modelDataFile = dataFile;
            }

            // EWA / heuristics parameters
            moveOnlyLT = config.getParameterBoolean("moveOnlyLT");
            setSatisfactionThreshold((byte) config.getParameterInteger("satisfactionThreshold"));
            numMigrationAlternatives = (short) config.getParameterInteger("numMigrationAlternatives");

            alpha = (float) config.getParameterDouble("alpha");
            phi = (float) config.getParameterDouble("phi");
            delta = (float) config.getParameterDouble("delta");
            rho = (float) config.getParameterDouble("rho");
            initialNk = config.getParameterInteger("initialNk");
            initialAttraction = (float) config.getParameterDouble("initialAttraction");
            initialLambda = config.getParameterInteger("initialLambda");

            // Properties derived from graph and density
            numProperties = graphFromFile.getNodeCount();
            readjustPropertiesFromDensity();

            // Model calibration
            modelEvaluation = config.getParameterBoolean("modelEvaluation");
            printFitness = config.getParameterBoolean("printFitness");

            // Theoretical model
            theoreticalModel = config.getParameterBoolean("theoreticalModel");

        } catch (IOException e) {
            System.err.println(
                    "ModelParameters: Error loading parameters from file " + configFileName + "\n" + e.getMessage());
            e.printStackTrace(new PrintWriter(System.err));
        }
    }

    /**
     * From a given density, recompute blocked, available, ST and LT properties.
     */
    public void readjustPropertiesFromDensity() {
        if (densityHousing > 0.0f && densityHousing < 1.0f) {
            numBlockedCells = Math.round(numProperties * (float) config.getParameterDouble("rateBlockedCells"));
            int unblockedCells = numProperties - numBlockedCells;

            numAvailableProperties = unblockedCells - Math.round(densityHousing * unblockedCells);
            int occupiedProperties = unblockedCells - numAvailableProperties;

            numSTProperties = Math.round(occupiedProperties * (float) config.getParameterDouble("rateSTProperties"));
            numLTProperties = unblockedCells - (numAvailableProperties + numSTProperties);
            numOccupiedProperties = numSTProperties + numLTProperties;
        } else if (densityHousing == 1.0f) {
            numBlockedCells = Math.round(numProperties * (float) config.getParameterDouble("rateBlockedCells"));
            int unblockedCells = numProperties - numBlockedCells;

            numAvailableProperties = 0;
            numSTProperties = Math.round(unblockedCells * (float) config.getParameterDouble("rateSTProperties"));
            numLTProperties = unblockedCells - numSTProperties;
            numOccupiedProperties = numSTProperties + numLTProperties;
        } else {
            throw new IllegalArgumentException("Density of accommodations cannot be 0. Use (0,1] interval.");
        }
    }
}
