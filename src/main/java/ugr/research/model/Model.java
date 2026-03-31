package ugr.research.model;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.IntStream;

import ugr.research.util.Functions;
import ugr.research.util.Metrics;
import ugr.research.util.Move;
import ugr.research.util.SNIndexHandler;

import org.eclipse.collections.api.list.MutableList;
import org.eclipse.collections.api.set.MutableSet;
import org.eclipse.collections.impl.factory.Sets;
import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;
import org.eclipse.collections.impl.map.mutable.primitive.IntObjectHashMap;
import org.graphstream.ui.graphicGraph.GraphPosLengthUtils;

import sim.engine.*;
import sim.util.*;
import ugr.research.beans.ModelData;
import ugr.research.socialnetwork.*;
import ugr.research.util.BriefFormatter;

/**
 * Simulation core, responsible for scheduling agents of the overtourism ABM
 * 
 * @author jfrobles
 * @date 09/10/2025
 * @place Granada
 * 
 */
public class Model extends SimState {

	// ########################################################################
	// Variables
	// ########################################################################

	private static final long serialVersionUID = 1L; // Serial version

	static String CONFIGFILENAME; // Configuration filename

	// LOGGING
	public static final Logger log = Logger.getLogger(Model.class.getName());

	// STATIC VARIABLES
	public static final float DEFAULT_TERM = (float) 2.0;
	public static final byte DEFAULT_OWNER = -1;
	public static final byte DEFAULT_NR_DISTRICTS = 1;
	public static final byte DEFAULT_SINGLE_DISTRICT_IDX = 0;
	public static final float EPSILON = 0.001f;
	public static final float DEFAULT_ATTRACTION_OWN_CELLS = 1.0f;
	public static final int DEFAULT_CHECKOUT_STEP = -1;

	// Default value for extra steps in the simulation when a real scenario is used.
	// This is needed since the last value of the ModelData object is also used to
	// modify the ST and vacant properties percentage and the economic pressure
	// (i.e., to add exogenous information) so it is recommended to extend the
	// simulation time to include these extra steps.
	public static final float DEFAULT_EXTRA_STEPS = 0.0f;

	// MODEL VARIABLES

	private ModelParameters params; // Model parameters
	private ModelData modelData; // Model data
	private Bag owners; // Owners (agents) bag
	private int[] ownerIndexes; // Array with the indexes of the owners (agents) in the owners bag
	private MutableSet<Integer> ownersMigrationOrder; // Set with the indexes of the owners (agents) in the owners' bag
														// sorted by migration turn

	// Owner agent migration-related variables
	int migrationConsiderationAvg; // average migration consideration
	float migrationConsiderationStdev; // standard deviation of migration
										// consideration

	int mutationStep; // Mutation step

	public enum PropertyUse { // Properties use
		VACANT, ST, LT, BLOCKED, INHABITABLE;
	};

	private int MC_RUN = -1;

	private int[] migrationCounter; // Array with the total number of owner migrations (from a SN node to another SN
									// node) during the simulation
	// Maps containing the number of properties by use type. The ordering matches
	// the PropertyUse enum: index 0 for vacant properties, 1 for ST properties, 2
	// for LT properties, and 3 for blocked properties.
	private IntObjectHashMap<IntArrayList> propertiesDistribution = new IntObjectHashMap<>(4);
	private IntObjectHashMap<IntArrayList>[] propertiesDistributionByDistrict; // Each array index contains the data for
																				// a district.
	// SOCIAL NETWORK
	private LatticeGraphStreamer socialNetwork;

	// Aging Schelling
	private float satisfactionThreshold;

	// Social network index handler
	private SNIndexHandler snIndexHandler;

	// STATISTICS VARIABLES (map and district level)
	// Counters of properties intended for short-term, long-term and vacant
	// (available) accommodation during the simulation.
	private int[] STPropertiesCounter;
	private int[] LTPropertiesCounter;
	private int[] availablePropertiesCounter;
	// " " By district
	private int[][] STPropertiesCounterByDistrict;
	private int[][] LTPropertiesCounterByDistrict;
	private int[][] availablePropertiesCounterByDistrict;
	private int[][] reconsiderationCounterByDistrict;
	private int[][] migrationCounterByDistrict;
	// Statistics to measure migration flows
	private HashMap<String, IntArrayList> initialDistrictsLocations;

	// METRICS (Map and district level)
	private float[] segregationCoefficient;
	private float[] interfaceDensity;
	private float[] shannonEntropy;
	private float[] minLTDispersion;
	private float[] giniIndex;

	private float[][] segregationCoefficientByDistrict;
	private float[][] interfaceDensityByDistrict;
	private float[][] shannonEntropyByDistrict;
	private float[][] minLTDispersionByDistrict;

	// Step to get the location of the properties at the last step of the
	// periodicity
	private int lastStepFromPeriodicity;

	private short metricsTimer; // Metrics timer (enables metrics calculation during simulation)

	private IntArrayList vacantPositionsReference; // Reference to the list of vacant positions. This structure ensures
													// agents can migrate only into vacant positions during a timestep,
													// and prevents multiple migrations into the same position.

	// Calibration-related variables
	private int checkoutStep = DEFAULT_CHECKOUT_STEP;

	// --------------------------- Get/Set methods ---------------------------//

	public static String getConfigFileName() {
		return CONFIGFILENAME;
	}

	public static void setConfigFileName(String _configFileName) {
		CONFIGFILENAME = _configFileName;
	}

	public LatticeGraphStreamer getSocialNetwork() {
		return socialNetwork;
	}

	public ModelParameters getParams() {
		return params;
	}

	/**
	 * 
	 * @return the bag of agents.
	 */
	public Bag getOwners() {
		return owners;
	}

	/**
	 * Returns the owner agent with the given ID.
	 * 
	 * @param ownerId the ID of the owner agent
	 * @return the owner agent with the given ID
	 */
	public OwnerAgent getOwner(int ownerId) {
		return ((OwnerAgent) owners.get(ownerId));
	}

	/**
	 * 
	 * @param _agents is the bag (array) of agents
	 */
	public void setOwners(Bag _agents) {
		this.owners = _agents;
	}

	/**
	 * Get the number of short-term properties at a given step - time
	 * 
	 * @return the number of short-term properties
	 */
	public int getSTPropertiesCounterAtStep(int pos) {
		return this.STPropertiesCounter[pos];
	}

	/**
	 * Get the number of long-term properties for all the period of time
	 * 
	 * @return an ArrayList with the evolution of long-term properties
	 */
	public int[] getLTPropertiesCounterArray() {
		return this.LTPropertiesCounter;
	}

	/**
	 * Get the number of long-term properties for all the period of time
	 * 
	 * @param district district index
	 * @return an ArrayList with the evolution of long-term properties
	 */
	public int[] getLTPropertiesCounterByDistrictArray(int district) {
		return this.LTPropertiesCounterByDistrict[district];
	}

	/**
	 * Get the minimum LT dispersion for all the period of time
	 * 
	 * @return an ArrayList with the evolution of minimum LT dispersion
	 */
	public float calculateMinLTDispersionInDistrict(float STPercentageByDistrict) {
		int nrDistricts = this.getNrDistricts();
		float optimal = (float) 1 / nrDistricts;
		return Math.abs(STPercentageByDistrict - optimal);
	}

	/**
	 * Get the number of short-term properties for all the period of time
	 * 
	 * @return an ArrayList with the evolution of short-term properties
	 */
	public int[] getSTPropertiesCounterArray() {
		return STPropertiesCounter;
	}

	/**
	 * Get the number of short-term properties for all the period of time
	 * 
	 * @param district district index
	 * @return an ArrayList with the evolution of short-term properties
	 */
	public int[] getSTPropertiesCounterByDistrictArray(int district) {
		return STPropertiesCounterByDistrict[district];
	}

	/**
	 * Get the number of long-term properties at a given step - time
	 * 
	 * @return the number of long-term properties
	 */
	public int getLTPropertiesCounterAtStep(int pos) {
		return LTPropertiesCounter[pos];
	}

	/**
	 * Get the number of available properties at a given step - time
	 * 
	 * @return the number of available properties
	 */
	public int getAvailablePropertiesCounterAtStep(int pos) {
		return availablePropertiesCounter[pos];
	}

	/**
	 * Get the number of available properties for all the period of time
	 * 
	 * @return an ArrayList with the evolution of available properties
	 */
	public int[] getAvailablePropertiesCounterArray() {
		return availablePropertiesCounter;
	}

	/**
	 * Get the number of available properties for all the period of time
	 * 
	 * @param district district index
	 * @return an ArrayList with the evolution of available properties
	 */
	public int[] getAvailablePropertiesCounterByDistrictArray(int district) {
		return availablePropertiesCounterByDistrict[district];
	}

	/**
	 * Get the number of changes in the destination use of the agent's proerties for
	 * all the period of time
	 * 
	 * @param district district index
	 * @return an ArrayList with the evolution of the reconsideration changes of the
	 *         agents about their properties destination use.
	 */
	public int[] getReconsiderationCounterByDistrictArray(int district) {
		return reconsiderationCounterByDistrict[district];
	}

	/**
	 * Get the number of migrations for all the period of time
	 * 
	 * @return an ArrayList with the evolution of the migrations of the agents about
	 *         their properties destination use.
	 */
	public int[] getMigrationCounterArray() {
		return migrationCounter;
	}

	/**
	 * Get the number of migrations for all the period of time
	 * 
	 * @param district district index
	 * @return an ArrayList with the evolution of the migrations of the agents about
	 *         their properties destination use.
	 */
	public int[] getMigrationCounterByDistrictArray(int district) {
		return migrationCounterByDistrict[district];
	}

	/**
	 * Get the segregation coefficient for all the period of time
	 * 
	 * @return an ArrayList with the evolution of the segregation coefficient
	 */
	public float[] getSegregationCoefficientArray() {
		return segregationCoefficient;
	}

	/**
	 * Get the segregation coefficient for all the period of time
	 * 
	 * @param district
	 * @return
	 */
	public float[] getSegregationCoefficientByDistrictArray(int district) {
		return segregationCoefficientByDistrict[district];
	}

	/**
	 * Get the interface density for all the period of time
	 * 
	 * @return an ArrayList with the evolution of the interface density
	 */
	public float[] getInterfaceDensityArray() {
		return interfaceDensity;
	}

	/**
	 * Get the interface density for all the period of time
	 * 
	 * @param district
	 * @return
	 */
	public float[] getInterfaceDensityByDistrictArray(int district) {
		return interfaceDensityByDistrict[district];
	}

	/**
	 * Get the shannon entropy for all the period of time
	 * 
	 * @return an ArrayList with the evolution of the shannon entropy
	 */
	public float[] getShannonEntropyArray() {
		return shannonEntropy;
	}

	/**
	 * Get the shannon entropy for all the period of time
	 * 
	 * @param district
	 * @return
	 */
	public float[] getShannonEntropyByDistrictArray(int district) {
		return shannonEntropyByDistrict[district];
	}

	/**
	 * Get the minimum LT dispersion for all the period of time
	 * 
	 * @return an ArrayList with the evolution of the minimum LT dispersion
	 */
	public float[] getMinLTDispersionArray() {
		return minLTDispersion;
	}

	/**
	 * Get the gini index for all the period of time
	 * 
	 * @return an ArrayList with the evolution of the gini index
	 */
	public float[] getGiniIndexArray() {
		return giniIndex;
	}

	/**
	 * Get the minimum LT dispersion for all the period of time
	 * 
	 * @param district
	 * @return
	 */
	public float[] getMinLTDispersionByDistrictArray(int district) {
		return minLTDispersionByDistrict[district];
	}

	/**
	 * Get the parameter object with all the input parameters
	 */
	public ModelParameters getParametersObject() {
		return this.params;
	}

	/**
	 * Set the parameters
	 * 
	 * @param _params the object to be assigned
	 */
	public void setParametersObject(ModelParameters _params) {
		this.params = _params;
	}

	/**
	 * Get the initial Nk value for a node based on whether model data is being
	 * used. If model data is enabled, returns the accumulated experience for the
	 * node's district. Otherwise, returns the initial Nk value from the parameters.
	 * 
	 * @param nodeIndex the index of the node in the social network
	 * @return the initial Nk value for the node
	 */
	public float getInitialNkValueFromNode(int nodeIndex) {
		int districtId = socialNetwork.getDistrictFromNode(nodeIndex);
		return isModelData() ? getAccumulatedExperienceForDistrict(districtId) : params.getInitialNk();
	}

	public String getDistrictName(int districtId) {
		return modelData.getDistrictInfo().getNameById(districtId);
	}

	/**
	 * Get the checkout step
	 * 
	 * @return the checkout step
	 */
	public int getCheckoutStep() {
		return checkoutStep;
	}

	/**
	 * Get the mutation step
	 * 
	 * @return the mutation step
	 */
	public int getMutationStep() {
		return mutationStep;
	}

	// ########################################################################
	// Constructors
	// ########################################################################

	/**
	 * Initializes a new instance of the simulation class.
	 * 
	 * @param _params an object with all the parameters of the model
	 */
	public Model(ModelParameters params) {
		super(params.getSeed());
		this.params = params;

		configureLoggerIfNeeded(params);

		// Initialize social network from file
		this.socialNetwork = new LatticeGraphStreamer(params);
		this.socialNetwork.setGraph(params);

		this.satisfactionThreshold = params.getSatisfactionThreshold();

		// Initialize global distribution arrays
		for (int i = 0; i < PropertyUse.values().length; i++) {
			propertiesDistribution.put(i, new IntArrayList());
		}

		int numDistricts = DEFAULT_NR_DISTRICTS;

		if (params.getModelDataFile() != null) {
			initModelDataWithDistricts(params);
			numDistricts = getNrDistricts();
			this.snIndexHandler = new SNIndexHandler(numDistricts);
			this.snIndexHandler.initializeIndexesDistribution(this.socialNetwork,
					this.modelData.getDistrictInfo().getMatrix());
		} else {
			this.snIndexHandler = new SNIndexHandler(DEFAULT_NR_DISTRICTS);
			this.snIndexHandler.initializeIndexesDistribution(this.socialNetwork);
			initSingleDistrictWithoutData(params);
		}

		initPropertiesDistributionByDistrict(numDistricts);
		initCountersAndMetrics();
	}

	/**
	 * Configures the logger if the model is not in evaluation mode.
	 * 
	 * @param params the model parameters
	 */
	private void configureLoggerIfNeeded(ModelParameters params) {
		if (params.isModelEvaluation()) {
			return;
		}
		try {
			long millis = System.currentTimeMillis();
			FileHandler fh = new FileHandler("./logs/" + params.getOutputFile() + "_" + millis + ".log");
			fh.setFormatter(new BriefFormatter());
			log.addHandler(fh);
			log.setLevel(Level.FINE);
			log.log(Level.FINE, "Log file created at " + millis + " (System Time Millis)\n");
		} catch (IOException | SecurityException e) {
			log.log(Level.SEVERE, "Error configuring logger", e);
		}
	}

	/**
	 * Initializes the model data with districts.
	 * 
	 * @param params the model parameters
	 */
	private void initModelDataWithDistricts(ModelParameters params) {
		try {
			this.modelData = Functions.readModelData(params.getModelDataFile());
			this.modelData.initializeAuxiliaryData();

			String periodicity = params.getPeriodicity();
			if (!periodicity.equals(ModelParameters.DEFAULT_PERIODICITY)) {
				params.setMaxSteps(calculateMaxStepsFromPeriodicityAndDataSteps());
				this.checkoutStep = params.getCheckpointFromPeriodicity();
				setMigrationConsiderationVariablesFromPeriodicity(periodicity);
				setMutationStepFromPeriodicity(periodicity);
			} else {
				if (params.isModelEvaluation()) {
					params.setMaxSteps(calculateMaxStepsFromPeriodicityAndDataSteps());
				}
				this.migrationConsiderationAvg = 1;
				this.migrationConsiderationStdev = 0;
				this.mutationStep = 1;
			}
			this.lastStepFromPeriodicity = calculateLastStepFromPeriodicity();
		} catch (IOException e) {
			throw new IllegalStateException("Error loading model data", e);
		}
	}

	/**
	 * Initializes a single district without data.
	 * 
	 * @param params the model parameters
	 */
	@SuppressWarnings("unchecked")
	private void initSingleDistrictWithoutData(ModelParameters params) {
		propertiesDistributionByDistrict = new IntObjectHashMap[DEFAULT_NR_DISTRICTS];
		propertiesDistributionByDistrict[DEFAULT_SINGLE_DISTRICT_IDX] = new IntObjectHashMap<>(
				PropertyUse.values().length);
		for (int i = 0; i < PropertyUse.values().length; i++) {
			propertiesDistributionByDistrict[DEFAULT_SINGLE_DISTRICT_IDX].put(i, new IntArrayList());
		}
		params.readjustPropertiesFromDensity();
		params.setModelEvaluation(false);
		this.mutationStep = 1;
		this.checkoutStep = Integer.MAX_VALUE;
		this.lastStepFromPeriodicity = params.getMaxSteps() - 1;
	}

	/**
	 * Initializes the properties distribution by district.
	 * 
	 * @param numDistricts the number of districts
	 */
	@SuppressWarnings("unchecked")
	private void initPropertiesDistributionByDistrict(int numDistricts) {
		if (propertiesDistributionByDistrict == null) {
			propertiesDistributionByDistrict = new IntObjectHashMap[numDistricts];
		}
		for (int d = 0; d < numDistricts; d++) {
			propertiesDistributionByDistrict[d] = new IntObjectHashMap<>(PropertyUse.values().length);
			for (int i = 0; i < PropertyUse.values().length; i++) {
				propertiesDistributionByDistrict[d].put(i, new IntArrayList());
			}
		}
	}

	/**
	 * Initializes the counters and metrics.
	 */
	private void initCountersAndMetrics() {
		int modelSteps = params.getMaxSteps();

		STPropertiesCounter = new int[modelSteps];
		LTPropertiesCounter = new int[modelSteps];
		availablePropertiesCounter = new int[modelSteps];
		migrationCounter = new int[modelSteps];

		int nrDistricts = getNrDistricts();
		STPropertiesCounterByDistrict = new int[nrDistricts][modelSteps];
		LTPropertiesCounterByDistrict = new int[nrDistricts][modelSteps];
		availablePropertiesCounterByDistrict = new int[nrDistricts][modelSteps];
		reconsiderationCounterByDistrict = new int[nrDistricts][modelSteps];
		migrationCounterByDistrict = new int[nrDistricts][modelSteps];
		initialDistrictsLocations = new HashMap<String, IntArrayList>();

		if (params.getMetricsActive()) {
			short metricsTimeStep = (short) (params.getMetricsTimeStep() + 1);
			segregationCoefficient = new float[metricsTimeStep];
			interfaceDensity = new float[metricsTimeStep];
			shannonEntropy = new float[metricsTimeStep];
			minLTDispersion = new float[metricsTimeStep];
			giniIndex = new float[metricsTimeStep];

			segregationCoefficientByDistrict = new float[nrDistricts][metricsTimeStep];
			interfaceDensityByDistrict = new float[nrDistricts][metricsTimeStep];
			shannonEntropyByDistrict = new float[nrDistricts][metricsTimeStep];
			minLTDispersionByDistrict = new float[nrDistricts][metricsTimeStep];
			metricsTimer = 0;
		}
	}

	// --------------------------- SimState methods --------------------------//

	/**
	 * Sets up the simulation. The first method called when the simulation.
	 */
	@Override
	public void start() {
		super.start();
		MC_RUN++;

		final int firstScheduleOrder = 0;
		int scheduleOrder = firstScheduleOrder;

		resetCountersAndMetrics();

		socialNetwork.resetUsageAssignment();
		cleanPropertiesStructures();
		cleanPropertiesDistributionByDistrict();
		generatePropertiesForDistricts();

		owners = new Bag();

		int numOccupied = getOccupiedPropertiesIndexes().size();
		if (params.getNrAgents() > numOccupied) {
			params.setNrAgents(numOccupied);
		}

		for (int i = 0; i < params.getNrAgents(); i++) {
			OwnerAgent owner = generateAgent(i, migrationConsiderationAvg, migrationConsiderationStdev);
			owners.add(owner);
			schedule.scheduleRepeating(Schedule.EPOCH, scheduleOrder, owner);
		}

		owners.shuffle(random);
		fillOwnerIndexes();

		ownersMigrationOrder = Sets.adapt(new LinkedHashSet<>());
		distributeOccupiedPropertiesConsideringAvg(owners);

		setAnonymousAgentApriori(scheduleOrder);
		scheduleOrder++;
		setAnonymousAgentAposteriori(scheduleOrder);
	}

	private void resetCountersAndMetrics() {
		int steps = params.getMaxSteps();
		int nrDistricts = getNrDistricts();

		for (int i = 0; i < steps; i++) {
			STPropertiesCounter[i] = 0;
			LTPropertiesCounter[i] = 0;
			availablePropertiesCounter[i] = 0;
			migrationCounter[i] = 0;

			for (int d = 0; d < nrDistricts; d++) {
				STPropertiesCounterByDistrict[d][i] = 0;
				LTPropertiesCounterByDistrict[d][i] = 0;
				availablePropertiesCounterByDistrict[d][i] = 0;
				reconsiderationCounterByDistrict[d][i] = 0;
				migrationCounterByDistrict[d][i] = 0;
			}
		}
		initialDistrictsLocations = new HashMap<String, IntArrayList>();
		metricsTimer = 0;
	}

	// -------------------------- Auxiliary methods --------------------------//

	/*
	 * Generates an agent with a given node ID and migration time step.
	 */
	private OwnerAgent generateAgent(int _nodeId, int mean, float stdev) {
		OwnerAgent cl = new OwnerAgent(_nodeId);
		double nextGaussian = Functions.nextGaussian(random);
		double value = Math.round(Functions.nextGaussianValue((double) mean, nextGaussian, (double) stdev));
		int migrationStep = Math.max(1, (int) value);
		cl.setMigrationTimeStep(migrationStep);
		return cl;
	}

	/**
	 * Cleans the properties structures
	 */
	private void cleanPropertiesStructures() {
		for (int i = 0; i < PropertyUse.values().length; i++) {
			propertiesDistribution.get(i).clear();
		}
	}

	/**
	 * Cleans the properties distribution by district
	 */
	private void cleanPropertiesDistributionByDistrict() {
		for (int i = 0; i < propertiesDistributionByDistrict.length; i++) {
			for (int j = 0; j < PropertyUse.values().length; j++) {
				propertiesDistributionByDistrict[i].get(j).clear();
			}
		}
	}

	/**
	 * Returns the satisfaction threshold for the Aging Schelling model.
	 * 
	 * @return The satisfaction threshold.
	 */
	public float getSatisfactionThreshold() {
		return satisfactionThreshold;
	}

	/**
	 * Returns true if the model data is available.
	 * 
	 * @return True if the model data is available.
	 */
	public boolean isModelData() {
		return modelData != null;
	}

	/**
	 * Returns the initial preference for a given district.
	 * 
	 * @param district The district identifier.
	 * @return The initial preference for the given district.
	 */
	public int getPreferenceForDistrict(int district) {
		return this.modelData.getPreferenceForDistrict(district);
	}

	/**
	 * Returns the initial accumulated experience for a given district.
	 * 
	 * @param district The district identifier.
	 * @return The initial accumulated experience for the given district.
	 */
	public float getAccumulatedExperienceForDistrict(int district) {
		return this.modelData.getInitialAccumulatedExperienceForDistrict(district);
	}

	/**
	 * Returns the number of districts in the model.
	 * 
	 * @return The number of districts.
	 */
	public int getNrDistricts() {
		return this.modelData != null ? this.modelData.getNrDistricts() : DEFAULT_NR_DISTRICTS;
	}

	public void fillVacantPositionsReference() {
		vacantPositionsReference = IntArrayList.newList(getVacantPropertiesList());
	}

	public IntArrayList getVacantPositionsReference() {
		return vacantPositionsReference;
	}

	public void updateVacantPositionsIndex(int toRemove, int toAdd) {
		int index = vacantPositionsReference.indexOf(toRemove);
		vacantPositionsReference.set(index, toAdd);
	}

	public void removeVacantPositionsIndex(int index) {
		vacantPositionsReference.remove(index);
	}

	/**
	 * Returns the indexes of all occupied properties.
	 * 
	 * @return A list of indexes of occupied properties.
	 */
	private IntArrayList getOccupiedPropertiesIndexes() {
		IntArrayList occupiedPropsIndexes = new IntArrayList();
		occupiedPropsIndexes.addAll(propertiesDistribution.get(PropertyUse.ST.ordinal()));
		occupiedPropsIndexes.addAll(propertiesDistribution.get(PropertyUse.LT.ordinal()));
		return occupiedPropsIndexes;
	}

	/**
	 * Returns the indexes of all occupied properties for a given district.
	 * 
	 * @return A list of indexes of occupied properties for a given district.
	 */
	private IntArrayList getOccupiedPropertiesIndexesByDistrict(int districtId) {
		IntArrayList occupiedPropsIndexes = new IntArrayList();
		occupiedPropsIndexes.addAll(propertiesDistributionByDistrict[districtId].get(PropertyUse.ST.ordinal()));
		occupiedPropsIndexes.addAll(propertiesDistributionByDistrict[districtId].get(PropertyUse.LT.ordinal()));
		return occupiedPropsIndexes;
	}

	/**
	 * Returns the indexes of all occupied and vacant properties.
	 * 
	 * @return A list of indexes of occupied and vacant properties.
	 */
	private IntArrayList getOccupiedAndVacantPropertiesIndexes() {
		IntArrayList occupiedPropsIndexes = new IntArrayList();
		occupiedPropsIndexes.addAll(propertiesDistribution.get(PropertyUse.ST.ordinal()));
		occupiedPropsIndexes.addAll(propertiesDistribution.get(PropertyUse.LT.ordinal()));
		occupiedPropsIndexes.addAll(propertiesDistribution.get(PropertyUse.VACANT.ordinal()));
		return occupiedPropsIndexes;
	}

	/**
	 * Returns the indexes of all blocked properties.
	 * 
	 * @return A list of indexes of blocked properties.
	 */
	public IntArrayList getBlockedPropertiesIndexes() {
		IntArrayList blockedPropsIndexes = new IntArrayList();
		blockedPropsIndexes.addAll(propertiesDistribution.get(PropertyUse.BLOCKED.ordinal()));
		return blockedPropsIndexes;
	}

	/**
	 * Returns the indexes of all occupied and vacant properties for a given
	 * district.
	 * 
	 * @return A list of indexes of occupied and vacant properties for a given
	 *         district.
	 */
	private IntArrayList getOccupiedAndVacantPropertiesIndexesForDistrict(int districtId) {
		IntArrayList occupiedPropsIndexes = new IntArrayList();
		occupiedPropsIndexes.addAll(propertiesDistributionByDistrict[districtId].get(PropertyUse.ST.ordinal()));
		occupiedPropsIndexes.addAll(propertiesDistributionByDistrict[districtId].get(PropertyUse.LT.ordinal()));
		occupiedPropsIndexes.addAll(propertiesDistributionByDistrict[districtId].get(PropertyUse.VACANT.ordinal()));
		return occupiedPropsIndexes;
	}

	/**
	 * Generates the accommodations with their initial use (ST, LT or VACANT) and
	 * fills the property distribution map
	 */
	public void generatePropertiesOneDistrict() {
		// Generate a shuffled array of social network positions
		int[] positionsSN = IntStream.range(0, socialNetwork.getGraph().getNodeCount()).toArray();
		Functions.shuffleArray(this.random, positionsSN);
		int numUnblockedProperties = positionsSN.length - params.getNumBlockedCells();
		// Get the average economic effort from the parameters file or set it to 0.5 if
		// it is not
		// defined
		float avgEffort = getParams().getAvgEconomicEffort();
		// Insert the properties by use in the map and set the use of the
		// accommodation
		int nodeId = -1;
		for (int i = 0; i < positionsSN.length; i++) {
			nodeId = positionsSN[i];
			if (i < params.getNumSTProperties()) { // ST
				propertiesDistribution.get(PropertyUse.ST.ordinal()).add(nodeId);
				propertiesDistributionByDistrict[DEFAULT_SINGLE_DISTRICT_IDX].get(PropertyUse.ST.ordinal()).add(nodeId);
				socialNetwork.setUsageToNode(PropertyUse.ST.toString(), nodeId);
				socialNetwork.setBlockedStatusToNode(false, nodeId);
			} else if (i >= params.getNumSTProperties() && i < params.getNumOccupiedProperties()) { // LT
				propertiesDistribution.get(PropertyUse.LT.ordinal()).add(nodeId);
				propertiesDistributionByDistrict[DEFAULT_SINGLE_DISTRICT_IDX].get(PropertyUse.LT.ordinal()).add(nodeId);
				socialNetwork.setUsageToNode(PropertyUse.LT.toString(), nodeId);
				socialNetwork.setBlockedStatusToNode(false, nodeId);
			} else if (i >= params.getNumOccupiedProperties() && i < numUnblockedProperties) { // VACANT
				propertiesDistribution.get(PropertyUse.VACANT.ordinal()).add(nodeId);
				propertiesDistributionByDistrict[DEFAULT_SINGLE_DISTRICT_IDX].get(PropertyUse.VACANT.ordinal())
						.add(nodeId);
				socialNetwork.setUsageToNode(PropertyUse.VACANT.toString(), nodeId);
				socialNetwork.setBlockedStatusToNode(false, nodeId);
			} else { // BLOCKED
				propertiesDistribution.get(PropertyUse.BLOCKED.ordinal()).add(nodeId);
				propertiesDistributionByDistrict[DEFAULT_SINGLE_DISTRICT_IDX].get(PropertyUse.BLOCKED.ordinal())
						.add(nodeId);
				socialNetwork.setUsageToNode(PropertyUse.BLOCKED.toString(), nodeId);
				socialNetwork.setBlockedStatusToNode(true, nodeId);
			}
			float effort = (float) Functions.nextGaussianValueRestricted(avgEffort, Functions.nextGaussian(random),
					getParams().getEconomicEffortStdev());
			this.socialNetwork.setEconomicEffortToNode(effort, nodeId);
			this.socialNetwork.setDistrictToNode(0, nodeId);
		}
	}

	/**
	 * Generates the accommodations with their initial use (ST, LT or VACANT) and
	 * fills the property distribution map
	 */
	public void generatePropertiesForDistricts() {

		if (modelData == null) {
			generatePropertiesOneDistrict();
		} else {
			int nrDistricts = modelData.getNrDistricts();
			for (int d = 0; d < nrDistricts; d++) {
				float avgEffort = modelData.getInitialEconomicEffortForDistrict(d);
				float effortStdev = modelData.getEconomicEffortStdev();
				// Generate a shuffled array of social network positions
				int[] snIndexes = this.snIndexHandler.getIndexesOfDistrict(d).toArray();
				Functions.shuffleArray(this.random, snIndexes);
				int numProperties = snIndexes.length;

				// Calculate the number of ST and LT properties for the district
				int numFreeProperties = (int) Math
						.round(numProperties * modelData.getInitialResidentialRatioForDistrict(d));
				int numSTProperties = (int) Math
						.round(numFreeProperties * modelData.getInitialSTPercentageForDistrict(d));
				int numLTProperties = (int) Math
						.round(numFreeProperties * modelData.getInitialLTPercentageForDistrict(d));
				int numOccupiedProperties = numSTProperties + numLTProperties;
				// For each property in the district
				for (int i = 0; i < numProperties; i++) {
					int nodeId = snIndexes[i];
					// Insert the properties by use in the map and set the use of the
					// accommodation
					socialNetwork.setBlockedStatusToNode(false, nodeId);
					if (i < numSTProperties) { // ST
						propertiesDistributionByDistrict[d].get(PropertyUse.ST.ordinal()).add(nodeId);
						propertiesDistribution.get(PropertyUse.ST.ordinal()).add(nodeId);
						socialNetwork.setUsageToNode(PropertyUse.ST.toString(), nodeId);
					} else if (i >= numSTProperties && i < numOccupiedProperties) { // LT
						propertiesDistributionByDistrict[d].get(PropertyUse.LT.ordinal()).add(nodeId);
						propertiesDistribution.get(PropertyUse.LT.ordinal()).add(nodeId);
						socialNetwork.setUsageToNode(PropertyUse.LT.toString(), nodeId);
					} else if (i >= numOccupiedProperties && i < numFreeProperties) { // VACANT
						propertiesDistribution.get(PropertyUse.VACANT.ordinal()).add(nodeId);
						propertiesDistributionByDistrict[d].get(PropertyUse.VACANT.ordinal()).add(nodeId);
						socialNetwork.setUsageToNode(PropertyUse.VACANT.toString(), nodeId);
					} else { // Blocked
						propertiesDistribution.get(PropertyUse.BLOCKED.ordinal()).add(nodeId);
						propertiesDistributionByDistrict[d].get(PropertyUse.BLOCKED.ordinal()).add(nodeId);
						socialNetwork.setUsageToNode(PropertyUse.BLOCKED.toString(), nodeId);
						socialNetwork.setBlockedStatusToNode(true, nodeId);
					}
					float economicEffortValue = (float) Functions.nextGaussianValueRestricted(avgEffort,
							Functions.nextGaussian(random), effortStdev);
					this.socialNetwork.setEconomicEffortToNode(economicEffortValue, nodeId);
					this.socialNetwork.setDistrictToNode(d, nodeId);
				}
			}
		}
	}

	/**
	 * Prints the distribution of the accommodations.
	 */
	public void printPropertiesDistribution() {
		for (int i = 0; i < propertiesDistribution.size(); i++) {
			log.log(Level.INFO, "Total " + PropertyUse.values()[i] + " accommodations: "
					+ propertiesDistribution.get(i).size() + "\n");
		}
	}

	public void printPropertiesDistributionByDistrict() {
		for (int i = 0; i < propertiesDistribution.size(); i++) {
			System.out.println("Total " + PropertyUse.values()[i] + " accommodations: "
					+ propertiesDistribution.get(i).size() + "\n");
		}
		System.out.println("Districts");
		for (int d = 0; d < propertiesDistributionByDistrict.length; d++) {
			int totalPropertiesInDistrict = this.snIndexHandler.getIndexesOfDistrict(d).toArray().length;
			if (modelData != null) {
				System.out.println("Properties distribution for district " + modelData.getDistrictName(d) + " (total "
						+ totalPropertiesInDistrict + "): ");
			} else {
				System.out.println(
						"Properties distribution for district " + d + " (total " + totalPropertiesInDistrict + "): ");
			}
			for (int a = 0; a < propertiesDistributionByDistrict[d].size(); a++) {
				System.out.println("Total " + PropertyUse.values()[a] + " accommodations: "
						+ propertiesDistributionByDistrict[d].get(a).size());
			}
		}
	}

	/**
	 * Adds the anonymous agent to schedule (at the beginning of each step), which
	 * calculates the statistics.
	 * 
	 * @param scheduleCounter
	 */
	private void setAnonymousAgentApriori(int scheduleCounter) {

		// Add to the schedule at the end of each step
		schedule.scheduleRepeating(Schedule.EPOCH, scheduleCounter, new Steppable() {
			/**
			 * 
			 */
			private static final long serialVersionUID = -2837885990121299044L;

			public void step(SimState state) {

			}
		});

	}

	/**
	 * Fills the owner indexes array with the owner agent IDs.
	 */
	public void fillOwnerIndexes() {
		ownerIndexes = new int[owners.size()];
		for (int i = 0; i < owners.size(); i++) {
			OwnerAgent owner = ((OwnerAgent) owners.get(i));
			ownerIndexes[owner.getOwnerAgentId()] = i;
		}
	}

	/**
	 * Add an owner agent identifier to the migration order set
	 * 
	 * @param ownerAgentId the owner agent identifier
	 */
	public void addOnwerToMigrationOrder(int ownerAgentId) {
		ownersMigrationOrder.add(ownerAgentId);

	}

	/**
	 * Clear the migration order set
	 */
	public void clearOwnersMigrationOrder() {
		ownersMigrationOrder.clear();
	}

	/**
	 * Adds the anonymous agent to schedule (at the end of each step), which
	 * calculates the statistics.
	 * 
	 * @param scheduleCounter
	 */
	private void setAnonymousAgentAposteriori(int scheduleCounter) {

		// Add to the schedule at the end of each step
		schedule.scheduleRepeating(Schedule.EPOCH, scheduleCounter, new Steppable() {

			private static final long serialVersionUID = 3078492735754898981L;

			public void step(SimState state) {

				int currentStep = (int) schedule.getSteps();

				// Register map-level statistics
				STPropertiesCounter[currentStep] = LTPropertiesCounter[currentStep] = availablePropertiesCounter[currentStep] = migrationCounter[currentStep] = 0;
				LTPropertiesCounter[currentStep] = getLTPropertiesList().size();
				STPropertiesCounter[currentStep] = getSTPropertiesList().size();
				availablePropertiesCounter[currentStep] = getVacantPropertiesList().size();
				registerMigrationCounter(currentStep);
				// Register district-level statistics
				for (int d = 0; d < getNrDistricts(); d++) {
					STPropertiesCounterByDistrict[d][currentStep] = LTPropertiesCounterByDistrict[d][currentStep] = availablePropertiesCounterByDistrict[d][currentStep] = reconsiderationCounterByDistrict[d][currentStep] = migrationCounterByDistrict[d][currentStep] = 0;
					LTPropertiesCounterByDistrict[d][currentStep] = getLTPropertiesListByDistrict(d).size();
					STPropertiesCounterByDistrict[d][currentStep] = getSTPropertiesListByDistrict(d).size();
					availablePropertiesCounterByDistrict[d][currentStep] = getVacantPropertiesListByDistrict(d).size();

				}

				// Metrics calculation by map and district level
				short metricsTimeStepTrigger = (short) Math
						.round((float) params.getMaxSteps() / params.getMetricsTimeStep());

				if (params.getMetricsActive() && currentStep % metricsTimeStepTrigger == 0) {
					Metrics metrics = new Metrics();
					int[][] matrix = generateMatrixFromSN();
					boolean verbose = false;
					boolean considerAdjacency = params.getConsiderAdjacencyInHoshenKopelman();
					float residentialRatio = calculateResidentialRatio();
					metrics.calculateSegregationCoefficient(matrix, residentialRatio, considerAdjacency, verbose);
					segregationCoefficient[metricsTimer] = metrics.getSegregationCoefficient();
					metrics.calculateInterfaceDensity(socialNetwork, getOccupiedPropertiesIndexes(), verbose);
					interfaceDensity[metricsTimer] = metrics.getInterfaceDensity();
					boolean considerVacant = params.getConsiderVacantInShannonEntropy();
					metrics.calculateShannonEntropy(STPropertiesCounter[currentStep], LTPropertiesCounter[currentStep],
							socialNetwork.getNumberOfNodes(), considerVacant, verbose);
					shannonEntropy[metricsTimer] = metrics.getShannonEntropy();

					// LT dispersion
					float[] LTPercentageByDistrict = new float[getNrDistricts()];
					for (int d = 0; d < getNrDistricts(); d++) {
						LTPercentageByDistrict[d] = metrics.calculateMinLTDispersionForDistrict(
								LTPropertiesCounterByDistrict[d][currentStep], LTPropertiesCounter[currentStep]);
					}
					metrics.calculateMinLTDispersion(LTPercentageByDistrict);
					minLTDispersion[metricsTimer] = metrics.getMinLTDispersion();
					metrics.calculateGiniIndex(LTPercentageByDistrict);
					giniIndex[metricsTimer] = metrics.getGiniIndex();
					// District level
					Metrics metricsByDistrict = new Metrics();
					for (int d = 0; d < getNrDistricts(); d++) {
						int[][] matrixByDistrict = generateMatrixFromDistrict(d);
						float residentialRatioByDistrict = calculateResidentialRatioByDistrict(d);
						metricsByDistrict.calculateSegregationCoefficient(matrixByDistrict, residentialRatioByDistrict,
								considerAdjacency, verbose);
						segregationCoefficientByDistrict[d][metricsTimer] = metricsByDistrict
								.getSegregationCoefficient();
						metricsByDistrict.calculateInterfaceDensity(socialNetwork,
								getOccupiedPropertiesIndexesByDistrict(d), verbose);
						interfaceDensityByDistrict[d][metricsTimer] = metricsByDistrict.getInterfaceDensity();
						metricsByDistrict.calculateShannonEntropy(STPropertiesCounter[currentStep],
								LTPropertiesCounter[currentStep], socialNetwork.getNumberOfNodes(), considerVacant,
								verbose);
						shannonEntropyByDistrict[d][metricsTimer] = metricsByDistrict.getShannonEntropy();
						minLTDispersionByDistrict[d][metricsTimer] = calculateMinLTDispersionInDistrict(
								LTPercentageByDistrict[d]);

					}
					metricsTimer++;
				}

				// plotting and saving additional output information for analysis
				plotSaveAdditionalInfo(currentStep);

			}
		});

	}

	/**
	 * Generates a matrix from the social network.
	 * 
	 * @return the matrix generated
	 */
	private int[][] generateMatrixFromSN() {
		int n = Math.round((float) socialNetwork.getSqrtNodeCount());
		int[][] matrix = new int[n][n];

		// Initialize as BLOCKED
		for (int i = 0; i < n; i++) {
			int[] row = matrix[i];
			for (int j = 0; j < n; j++) {
				row[j] = PropertyUse.BLOCKED.ordinal();
			}
		}

		double[] pos = new double[3];

		IntArrayList occupied = getOccupiedAndVacantPropertiesIndexes();
		for (int i = 0; i < occupied.size(); i++) {
			int nodeIndex = occupied.get(i);
			int currentUsage = socialNetwork.getUsageFromNode(nodeIndex).ordinal();
			GraphPosLengthUtils.nodePosition(socialNetwork.getGraph().getNode(nodeIndex), pos);
			matrix[(int) pos[0]][(int) pos[1]] = currentUsage;
		}

		IntArrayList blocked = getBlockedPropertiesIndexes();
		int inh = PropertyUse.INHABITABLE.ordinal();
		for (int i = 0; i < blocked.size(); i++) {
			int nodeIndex = blocked.get(i);
			GraphPosLengthUtils.nodePosition(socialNetwork.getGraph().getNode(nodeIndex), pos);
			matrix[(int) pos[0]][(int) pos[1]] = inh;
		}
		return matrix;
	}

	/**
	 * Generates a matrix from the district
	 * 
	 * @return the matrix generated
	 */
	private int[][] generateMatrixFromDistrict(int district) {
		// init matrix
		int n = Math.round((float) Math.sqrt(socialNetwork.getGraph().getNodeCount()));
		int matrixLattice[][] = new int[n][n];

		for (int i = 0; i < n; i++)
			for (int j = 0; j < n; j++)
				// The matrix positions are initialized with the vacant identifier by default
				matrixLattice[i][j] = PropertyUse.BLOCKED.ordinal();

		// Get the indexes of all occupied properties
		IntArrayList occupiedPropsIndexes = getOccupiedAndVacantPropertiesIndexesForDistrict(district);
		int nodeIndex = -1;
		for (int i = 0; i < occupiedPropsIndexes.size(); i++) {
			nodeIndex = occupiedPropsIndexes.get(i);
			int currentUsage = socialNetwork.getUsageFromNode(nodeIndex).ordinal();
			double pos[] = new double[3];
			GraphPosLengthUtils.nodePosition(socialNetwork.getGraph().getNode(nodeIndex), pos);
			matrixLattice[((int) pos[0])][((int) pos[1])] = currentUsage;
		}
		return matrixLattice;
	}

	/**
	 * This method wraps all the processes of saving and plotting additional
	 * information to study the dynamics of the simulation (e.g., SN, correlation
	 * between agents, or spatial/temporal correlations in the output)
	 * 
	 * Depending if the static variables of Model (SHOW_SN, OUTPUT_LATTICE,
	 * CALCULATE_SPATIO_TEMP_CORR etc...) are activated or not, the function will do
	 * and save all the required information
	 * 
	 * @param _currentStep is the step of the simulation
	 * 
	 */

	public void plotSaveAdditionalInfo(int _currentStep) {

		// FIXED PICTURE OF THE LATTICE:
		// If the flag "outputLattice" is enabled, then plot the regular lattice every
		// "outputLatticeStep" steps that satisfy the condition in a 2D image
		boolean outputLattice = this.getParams().getOutputLattice();

		if (outputLattice) {

			int outputLatticeStep = this.getParams().getOutputLatticeStep();

			if (_currentStep % outputLatticeStep == 0) {
				// Generate the matrix from the social network
				int matrixLattice[][] = generateMatrixFromSN();
				int n = Math.round((float) Math.sqrt(socialNetwork.getGraph().getNodeCount()));
				// save to file for static lattice
				try {

					// print the lattice plots into a file for each step
					File file = new File("./logs/latticeFiles/" + "2Dlattice_" + params.getOutputFile() + "_"
							+ _currentStep + "." + this.MC_RUN + ".txt");
					PrintWriter printWriter = new PrintWriter(file);

					String toPrint = "";
					for (int i = 0; i < n; i++) {
						for (int j = 0; j < (n - 1); j++) {
							toPrint = toPrint + matrixLattice[i][j] + ";";
						}
						toPrint = toPrint + matrixLattice[i][(n - 1)] + "\n";
					}
					toPrint = toPrint + "\n";

					printWriter.print(toPrint);
					printWriter.close();

				} catch (FileNotFoundException e) {

					e.printStackTrace();

					log.log(Level.SEVERE, e.toString(), e);
				}

			}
		}

	}

	/**
	 * Distribute the occupied properties among the owners considering the average
	 * number of properties per owner and the remaining properties, which are
	 * distributed randomly.
	 * 
	 * The usage of the average number of properties per owner avoids launching
	 * unnecessary calls to the random number generator, saving computing time.
	 * 
	 * The distribution process follows the next steps:
	 * 
	 * 1) An array containing the occupied properties (ST and LT) is first created
	 * from the propertiesDistribution map.
	 * 
	 * 2) The array is shuffled to randomize the order.
	 * 
	 * 3) The average number of properties per owner is calculated and distributed
	 * among the owners.
	 * 
	 * 4) The remaining properties are distributed randomly among the owners.
	 * 
	 * @param owners the bag of owners
	 */
	public void distributeOccupiedPropertiesConsideringAvg(Bag owners) {

		// get the indexes of all occupied properties
		IntArrayList occupiedPropsIndexes = getOccupiedPropertiesIndexes();
		int numOccupiedProperties = occupiedPropsIndexes.size();
		// Shuffle the list of occupied properties indexes
		Functions.shuffleIntArrayList(random, occupiedPropsIndexes);

		int minimumProperties = 1;
		float avgPropertiesPerOwner = (float) numOccupiedProperties / params.getNrAgents();
		int remainingProperties = numOccupiedProperties % params.getNrAgents();
		int nodeIndex = -1;

		if (avgPropertiesPerOwner < minimumProperties) {
			System.err.println("Average properties per owner (" + avgPropertiesPerOwner
					+ ") is less than minimum properties (" + minimumProperties + ")");
		}
		OwnerAgent owner;
		for (int i = 0; i < params.getNrAgents(); i++) {
			// First assing the average number of properties to each agent and set the owner
			// identifier to the property
			owner = getOwner(i);
			for (int j = 0; j < (int) avgPropertiesPerOwner; j++) {
				nodeIndex = occupiedPropsIndexes.getFirst();

				PropertyUse currPropertyUse = socialNetwork.getUsageFromNode(nodeIndex);
				// Insert the initial district of the property owned by an agent if it is a LT
				if (currPropertyUse == PropertyUse.LT) {
					String ownerIdProp = Integer.toString(owner.getOwnerAgentId()) + "_" + owner.getProperties().size();
					int district = socialNetwork.getDistrictFromNode(nodeIndex);
					// Register the initial district of the property
					if (initialDistrictsLocations.get(ownerIdProp) == null) {
						initialDistrictsLocations.put(ownerIdProp, IntArrayList.newListWith(district));
					} else {
						initialDistrictsLocations.get(ownerIdProp).add(district);
					}
				}

				owner.addProperty(nodeIndex);
				socialNetwork.setOwnerToNode(owner.getOwnerAgentId(), nodeIndex);
				owner.initializeCellAttractionsForProperty(nodeIndex, DEFAULT_ATTRACTION_OWN_CELLS);
				owner.initializeAccumulatedDistrictExperiencesForProperty(nodeIndex,
						getInitialNkValueFromNode(nodeIndex));
				occupiedPropsIndexes.removeAtIndex(0);
			}
		}
		// The remaining properties are distributed randomly
		int randOwnerIndex = -1;
		for (int i = 0; i < remainingProperties; i++) {
			randOwnerIndex = random.nextInt(params.getNrAgents());
			nodeIndex = occupiedPropsIndexes.get(0);
			owner = getOwner(randOwnerIndex);

			PropertyUse currPropertyUse = socialNetwork.getUsageFromNode(nodeIndex);
			// Insert the initial district of the property owned by an agent if it is a LT
			if (currPropertyUse == PropertyUse.LT) {
				String ownerIdProp = Integer.toString(owner.getOwnerAgentId()) + "_" + owner.getProperties().size();
				int district = socialNetwork.getDistrictFromNode(nodeIndex);
				// Register the initial district of the property
				if (initialDistrictsLocations.get(ownerIdProp) == null) {
					initialDistrictsLocations.put(ownerIdProp, IntArrayList.newListWith(district));
				} else {
					initialDistrictsLocations.get(ownerIdProp).add(district);
				}
			}

			owner.addProperty(nodeIndex);
			socialNetwork.setOwnerToNode(owner.getOwnerAgentId(), nodeIndex);
			owner.initializeCellAttractionsForProperty(nodeIndex, DEFAULT_ATTRACTION_OWN_CELLS);
			owner.initializeAccumulatedDistrictExperiencesForProperty(nodeIndex, getInitialNkValueFromNode(nodeIndex));
			occupiedPropsIndexes.removeAtIndex(0);
		}
	}

	/**
	 * Returns the number of steps to evaluate (minus 1 because the first step is
	 * not considered)
	 * 
	 * @return the number of steps to evaluate
	 */
	public int getEvaluationSteps() {
		return modelData.getNrSteps() - 1;
	}

	/**
	 * Calculate the maximum steps based on the periodicity and the number of steps
	 * in the data
	 * 
	 * @return the new maximum steps
	 */
	private int calculateMaxStepsFromPeriodicityAndDataSteps() {
		float steps = modelData.getNrSteps();
		int stepsByPeriodicity = params.getCheckpointFromPeriodicity();
		int newMaxSteps = (int) Math.round((steps + DEFAULT_EXTRA_STEPS) * stepsByPeriodicity);
		return newMaxSteps;
	}

	/**
	 * Calculate the last step from the periodicity
	 * 
	 * @return the last step from the periodicity
	 */
	private int calculateLastStepFromPeriodicity() {
		int checkpoint = params.getCheckpointFromPeriodicity();
		return checkpoint > 0 ? (modelData.getNrSteps() - 1) * checkpoint : params.getMaxSteps() - 1;
	}

	/**
	 * Returns the last step from the periodicity
	 * 
	 * @return the last step from the periodicity
	 */
	public int getLastStepFromPeriodicity() {
		return lastStepFromPeriodicity;
	}

	/**
	 * Set the migration consideration variables based on the periodicity
	 * 
	 * @param periodicity the periodicity
	 */
	private void setMigrationConsiderationVariablesFromPeriodicity(String periodicity) {
		switch (periodicity) {
		case "WEEKLY":
			migrationConsiderationAvg = 26;
			migrationConsiderationStdev = 12f;
			break;
		case "MONTHLY":
			migrationConsiderationAvg = 4;
			migrationConsiderationStdev = 2.0f;
			break;
		default:
			migrationConsiderationAvg = 1;
			migrationConsiderationStdev = 0f;
			break;
		}
	}

	/**
	 * Set the mutation step based on the periodicity
	 * 
	 * @param periodicity the periodicity
	 */
	private void setMutationStepFromPeriodicity(String periodicity) {
		switch (periodicity) {
		case "WEEKLY":
			mutationStep = 4;
			break;
		case "MONTHLY":
			mutationStep = 1;
			break;
		default:
			mutationStep = 1;
			break;
		}
	}

	/**
	 * Modify the properties distribution from the model data considering the
	 * current and the new ST and vacant properties ratios.
	 * 
	 * This method uses blocked data to fill the new distributions in case the
	 * movements between from/to ST/vacant properties do not match the real ratios.
	 * 
	 * @param currentStep the current step
	 */
	public void modifyPropertiesDistributionFromModelData(int currentStep) {
		int indexToUse = currentStep / checkoutStep; // Get the index to use
		int nrDistricts = getNrDistricts();
		for (int d = 0; d < nrDistricts; d++) {
			// Get the total number of properties in the district (including vacant
			// properties)
			int currentNrSTProperties = getSTPropertiesListByDistrict(d).size();
			int currentNrVacantProperties = getVacantPropertiesListByDistrict(d).size();
			int currentTotalSTAndVacantProperties = currentNrSTProperties + currentNrVacantProperties;
			float currentSTPercentage = (float) currentNrSTProperties / currentTotalSTAndVacantProperties;
			float currentVacantPercentage = (float) currentNrVacantProperties / currentTotalSTAndVacantProperties;
			// Get the new properties distribution from data
			float newSTPercentage = modelData.getSTPercentageForDistrictAtStep(d, indexToUse);
			float newVacantPercentage = modelData.getVacantPercentageForDistrictAtStep(d, indexToUse);
			float totalNewSTAndVacantPercentage = newSTPercentage + newVacantPercentage;
			newSTPercentage = newSTPercentage / totalNewSTAndVacantPercentage;
			newVacantPercentage = newVacantPercentage / totalNewSTAndVacantPercentage;

			// Calculate the new number of ST and vacant properties to set
			int nrNewSTProperties = currentSTPercentage > 0f
					? (int) Math.round(newSTPercentage * currentNrSTProperties / currentSTPercentage)
					: 0;
			int nrNewVacantProperties = currentVacantPercentage > 0f
					? (int) Math.round(newVacantPercentage * currentNrVacantProperties / currentVacantPercentage)
					: 0;

			// If the new ST percentage is higher than the current one, move vacant
			// properties to ST
			if (newSTPercentage > currentSTPercentage) {
				int nrPropertiesToMove = nrNewSTProperties - currentNrSTProperties;
				IntArrayList vacantPropertiesCopy = IntArrayList.newList(getVacantPropertiesListByDistrict(d));
				Functions.shuffleIntArrayList(random, vacantPropertiesCopy);

				for (int m = 0; m < nrPropertiesToMove; m++) {
					int propertyIndex = vacantPropertiesCopy.getFirst();
					vacantPropertiesCopy.removeAtIndex(0);
					// Add the property to a random owner
					int ownerIndex = ownerIndexes[random.nextInt(ownerIndexes.length)]; // Get a random owner
					OwnerAgent owner = (OwnerAgent) owners.get(ownerIndex);
					owner.addProperty(propertyIndex);
					updatePropertyDistribution(propertyIndex, PropertyUse.ST);
					socialNetwork.linkProperty(propertyIndex, PropertyUse.ST.toString(), owner.getOwnerAgentId());
				}
			} else if (newVacantPercentage > currentVacantPercentage) { // If the new vacant percentage is higher than
																		// the current one, move ST properties to vacant
				int nrPropertiesToMove = nrNewVacantProperties - currentNrVacantProperties;
				IntArrayList STPropertiesCopy = IntArrayList.newList(getSTPropertiesListByDistrict(d));
				Functions.shuffleIntArrayList(random, STPropertiesCopy);

				for (int m = 0; m < nrPropertiesToMove; m++) {
					int propertyIndex = STPropertiesCopy.getFirst();
					STPropertiesCopy.removeAtIndex(0);
					// Remove the property from the owner
					int ownerIndex = ownerIndexes[socialNetwork.getOwnerFromNode(propertyIndex)];
					OwnerAgent owner = (OwnerAgent) owners.get(ownerIndex);
					owner.removeProperty(propertyIndex); // Modify the index of the agent property.
					updatePropertyDistribution(propertyIndex, PropertyUse.VACANT);
					socialNetwork.changeToVacant(propertyIndex);
				}
			}
		}
	}

	/**
	 * Modifies the properties distribution from the model data considering the
	 * current and the new ST and vacant properties ratios.
	 * 
	 * This method uses blocked data to fill the new distributions in case the
	 * movements between from/to ST/vacant properties do not match the real ratios.
	 * 
	 * @param currentStep the current step
	 */
	public void modifyPropertiesDistributionFromModelDataConsideringBlockedCells(int currentStep) {
		int indexToUse = currentStep % checkoutStep;
		int nrDistricts = getNrDistricts();
		for (int d = 0; d < nrDistricts; d++) {
			// Get the total number of properties in the district (including vacant
			// properties)
			int totalResidencesByDistrict = getOccupiedAndVacantPropertiesIndexesForDistrict(d).size();
			int currentNrSTProperties = getSTPropertiesListByDistrict(d).size();
			int currentNrVacantProperties = getVacantPropertiesListByDistrict(d).size();
			float currentSTPercentage = (float) currentNrSTProperties / totalResidencesByDistrict;
			float currentVacantPercentage = (float) currentNrVacantProperties / totalResidencesByDistrict;
			// Get the new properties distribution from data
			float newSTPercentage = modelData.getSTPercentageForDistrictAtStep(d, indexToUse);
			float newVacantPercentage = modelData.getVacantPercentageForDistrictAtStep(d, indexToUse);
			// Calculate the new number of ST and vacant properties to set
			int nrNewSTProperties = (int) Math.round(newSTPercentage * currentNrSTProperties / currentSTPercentage);
			int nrNewVacantProperties = (int) Math
					.round(newVacantPercentage * currentNrVacantProperties / currentVacantPercentage);
			// Fist take the ST and vacant properties to remove (if any)
			IntArrayList STPropertiesCopy = IntArrayList.newList(getSTPropertiesListByDistrict(d));
			IntArrayList vacantPropertiesCopy = IntArrayList.newList(getVacantPropertiesListByDistrict(d));
			// Shuffle the lists
			Functions.shuffleIntArrayList(random, STPropertiesCopy);
			Functions.shuffleIntArrayList(random, vacantPropertiesCopy);
			// Get the properties to remove and add them to a bag
			IntArrayList propertiesBag = new IntArrayList();
			if (nrNewSTProperties < currentNrSTProperties) {
				while (STPropertiesCopy.size() > nrNewSTProperties && STPropertiesCopy.size() > 0) {
					int propertyIndex = STPropertiesCopy.getFirst();
					propertiesBag.add(propertyIndex);
					STPropertiesCopy.removeAtIndex(0);
					// Update the properties distribution and owners information
					updatePropertyDistribution(propertyIndex, PropertyUse.BLOCKED);
					int ownerIndex = ownerIndexes[socialNetwork.getOwnerFromNode(propertyIndex)];
					OwnerAgent owner = (OwnerAgent) owners.get(ownerIndex);
					owner.removeProperty(propertyIndex); // Modify the index of the agent property.
					socialNetwork.unlinkProperty(propertyIndex);
				}

			}
			if (nrNewVacantProperties < currentNrVacantProperties) {
				while (vacantPropertiesCopy.size() > nrNewVacantProperties && vacantPropertiesCopy.size() > 0) {
					int propertyIndex = vacantPropertiesCopy.getFirst();
					propertiesBag.add(propertyIndex);
					vacantPropertiesCopy.removeAtIndex(0);
					// Update the properties distribution and owners information
					updatePropertyDistribution(propertyIndex, PropertyUse.BLOCKED);
					socialNetwork.unlinkProperty(propertyIndex);
				}
			}
			// Check if the new ST and vacant properties distribution can be achieved with
			// the properties in the bag
			int totalNewProperties = nrNewSTProperties + nrNewVacantProperties;
			int totalPropertiesNewDistribution = STPropertiesCopy.size() + vacantPropertiesCopy.size()
					+ propertiesBag.size();
			// If the new distribution cannot be achieved with the properties in the bag,
			// use blocked properties
			if (totalNewProperties > totalPropertiesNewDistribution) {
				IntArrayList blockedPropertiesCopy = IntArrayList.newList(getBlockedPropertiesListByDistrict(d));
				Functions.shuffleIntArrayList(random, blockedPropertiesCopy);
				// Add the blocked properties to the bag
				while (totalNewProperties > totalNewProperties && blockedPropertiesCopy.size() > 0) {
					propertiesBag.add(blockedPropertiesCopy.getFirst());
					blockedPropertiesCopy.removeAtIndex(0);
					totalNewProperties--;
				}
			}

			// Redistribute the properties
			Functions.shuffleIntArrayList(random, propertiesBag);
			if (nrNewSTProperties > getSTPropertiesListByDistrict(d).size()) {
				while (getSTPropertiesListByDistrict(d).size() < nrNewSTProperties && propertiesBag.size() > 0) {
					int propertyIndex = propertiesBag.getFirst();
					getSTPropertiesListByDistrict(d).add(propertyIndex);
					propertiesBag.removeAtIndex(0);
					// Add the property to the owner
					int ownerIndex = ownerIndexes[random.nextInt(ownerIndexes.length)]; // Get a random owner
					OwnerAgent owner = (OwnerAgent) owners.get(ownerIndex);
					owner.addProperty(propertyIndex);
					updatePropertyDistribution(propertyIndex, PropertyUse.ST);
					socialNetwork.linkProperty(propertyIndex, PropertyUse.ST.toString(), owner.getOwnerAgentId());
				}
			}
			if (nrNewVacantProperties > getVacantPropertiesListByDistrict(d).size()) {
				while (getVacantPropertiesListByDistrict(d).size() < nrNewVacantProperties
						&& propertiesBag.size() > 0) {
					int propertyIndex = propertiesBag.getFirst();
					propertiesBag.removeAtIndex(0);
					// Change the status of the property
					updatePropertyDistribution(propertyIndex, PropertyUse.VACANT);
					socialNetwork.changeToVacant(propertyIndex);
				}
			}
		}
	}

	// ----------------------------- I/O methods -----------------------------//

	/**
	 * Prints simple statistics evolution during the time.
	 */
	public String printStatistics() {

		String toPrint = "";
		int metricsStep = metricsTimer - 1; // Previous metrics step
		int currentStep = (int) schedule.getSteps() - 1; // Previous step

		short metricsTimeStepTrigger = (short) Math.round((float) params.getMaxSteps() / params.getMetricsTimeStep());
		boolean lastStep = currentStep == params.getMaxSteps() - 1 ? true : false;

		if (currentStep % metricsTimeStepTrigger == 0 || lastStep) {
			// Print header
			toPrint += "District Statistics Matrix (Step " + currentStep + "):\n";
			toPrint += String.format("%-20s %8s %8s %8s %15s %18s %16s %16s%n", "District", "LT(%)", "ST(%)",
					"Vacant(%)", "Segreg.Coeff", "InterfaceDens", "ShannonEntr", "MinLTDisp");
			toPrint += "--------------------------------------------------------------------------------------------------------------------------------------------------\n";

			int nrDistricts = getNrDistricts();
			// Print matrix rows
			for (int d = 0; d < nrDistricts; d++) {
				String districtName = String.valueOf(d);
				if (modelData != null) {
					districtName = modelData.getDistrictName(d);
				}
				int totalResidencesByDistrict = getOccupiedAndVacantPropertiesIndexesForDistrict(d).size();

				float LTPercentage = (float) getLTPropertiesCounterByDistrictArray(d)[currentStep]
						/ totalResidencesByDistrict;
				float STPercentage = (float) getSTPropertiesCounterByDistrictArray(d)[currentStep]
						/ totalResidencesByDistrict;
				float vacantPercentage = (float) getAvailablePropertiesCounterByDistrictArray(d)[currentStep]
						/ totalResidencesByDistrict;

				toPrint += String.format("%-20s %8.2f %8.2f %8.2f %15.4f %18.4f %16.4f %16.4f%n", districtName,
						LTPercentage, STPercentage, vacantPercentage, segregationCoefficientByDistrict[d][metricsStep],
						interfaceDensityByDistrict[d][metricsStep], shannonEntropyByDistrict[d][metricsStep],
						minLTDispersionByDistrict[d][metricsStep]);
			}
			toPrint += "--------------------------------------------------------------------------------------------------------------------------------------------------\n";
			// Map level metrics in matrix format
			toPrint += "Map Statistics (Step " + currentStep + "):\n";
			toPrint += String.format("%-20s %8s %8s %8s %15s %18s %16s %16s %12s%n", "Level", "LT(%)", "ST(%)",
					"Vacant(%)", "Segreg.Coeff", "InterfaceDens", "ShannonEntr", "MinLTDisp", "GiniIndex");
			toPrint += "-----------------------------------------------------------------------------------------------------------------------------------------------------\n";

			int totalResidencesByMap = getOccupiedAndVacantPropertiesIndexes().size();
			float LTPercentage = (float) getLTPropertiesCounterAtStep(currentStep) / totalResidencesByMap;
			float STPercentage = (float) getSTPropertiesCounterAtStep(currentStep) / totalResidencesByMap;
			float vacantPercentage = (float) getAvailablePropertiesCounterArray()[currentStep] / totalResidencesByMap;

			toPrint += String.format("%-20s %8.2f %8.2f %8.2f %15.4f %18.4f %16.4f %16.4f %12.4f%n", "MAP",
					LTPercentage, STPercentage, vacantPercentage, segregationCoefficient[metricsStep],
					interfaceDensity[metricsStep], shannonEntropy[metricsStep], minLTDispersion[metricsStep],
					giniIndex[metricsStep]);

			toPrint += "-----------------------------------------------------------------------------------------------------------------------------------------------------\n";

		}

		return toPrint;
	}

	/**
	 * Updates the counter of the number of ST, LT and vacant properties at each
	 * step.
	 * 
	 * @param currentStep The current step of the simulation.
	 */
	public void registerPropertiesUseCounters(int currentStep) {
		IntArrayList vacantPropsIndexes = getVacantPropertiesList();
		IntArrayList stPropsIndexes = getSTPropertiesList();
		IntArrayList ltPropsIndexes = getLTPropertiesList();
		this.STPropertiesCounter[currentStep] = stPropsIndexes.size();
		this.LTPropertiesCounter[currentStep] = ltPropsIndexes.size();
		this.availablePropertiesCounter[currentStep] = vacantPropsIndexes.size();
	}

	/**
	 * Mutates ST properties to vacant properties.
	 * 
	 * @param currentStep The current step of the simulation.
	 */
	public void mutateSTProperties(int currentStep) {
		float STmutProb = getParams().getSTmutProb();
		int nrDistricts = getNrDistricts();

		for (int d = 0; d < nrDistricts; d++) {
			IntArrayList stPropsIndexes = getSTPropertiesListByDistrict(d);
			IntArrayList vacantPropsIndexes = getVacantPropertiesListByDistrict(d);
			if (vacantPropsIndexes.size() > 0) {
				for (int i = 0; i < stPropsIndexes.size(); i++) {
					if (random.nextFloat() < STmutProb) {
						int vacantIndexToMove = random.nextInt(vacantPropsIndexes.size());
						int STindexToMove = random.nextInt(stPropsIndexes.size());
						int currentSTPosition = stPropsIndexes.get(STindexToMove);
						int currentVacantPosition = vacantPropsIndexes.get(vacantIndexToMove);

						// Update properties distribution
						updatePropertyDistribution(currentSTPosition, PropertyUse.VACANT);
						updatePropertyDistribution(currentVacantPosition, PropertyUse.ST);
						int ownerIndex = ownerIndexes[socialNetwork.getOwnerFromNode(currentSTPosition)];
						OwnerAgent owner = (OwnerAgent) owners.get(ownerIndex);
						owner.replacePropertyIndex(currentSTPosition, currentVacantPosition); // Modify the index of the
																								// agent property.
						socialNetwork.flipProperties(currentSTPosition, currentVacantPosition,
								PropertyUse.ST.toString());

					}
				}
			}
		}
	}

	/**
	 * Updates economic effort values across all districts and their corresponding LT, ST, and vacant properties.
	 * 
	 * @param currentStep The current step of the simulation.
	 */
	public void updateEconomicEfforts(int currentStep) {
		int nrDistricts = modelData.getNrDistricts();
		int stepIndex = currentStep / getCheckoutStep(); // Get the index to get the economic effort from the model data

		for (int d = 0; d < nrDistricts; d++) {
			float avgEffort = modelData.getEconomicEffortForDistrictAtStep(d, stepIndex);
			float effortStdev = modelData.getEconomicEffortStdev();

			IntArrayList stPropsIndexes = getOccupiedAndVacantPropertiesIndexesForDistrict(d);
			int numProperties = stPropsIndexes.size();
			// Update the economic efforts for each district and for all the properties
			for (int i = 0; i < numProperties; i++) {
				int nodeId = stPropsIndexes.get(i);
				float economicEffortValue = (float) Functions.nextGaussianValueRestricted(avgEffort,
						Functions.nextGaussian(random), effortStdev);
				this.socialNetwork.setEconomicEffortToNode(economicEffortValue, nodeId);
			}
		}
	}

	public void printEconomicEffortsForDistrict(int districtIndex) {
		int nrOwners = owners.size();
		int propCounter = 0;
		for (int i = 0; i < nrOwners; i++) {
			OwnerAgent owner = getOwner(ownerIndexes[i]); // The owner
			IntArrayList properties = owner.getProperties();

			for (int p = 0; p < properties.size(); p++) {
				int nodeIndex = properties.get(p);
				if (socialNetwork.getDistrictFromNode(nodeIndex) == districtIndex
						&& socialNetwork.getUsageFromNode(nodeIndex) == PropertyUse.LT) {
					System.out.println("Owner " + i + " has property " + nodeIndex + " economic effort: "
							+ socialNetwork.getEconomicEffortFromNode(nodeIndex));
					propCounter++;
				}
			}
		}
		System.out.println(propCounter + " properties in district " + districtIndex);
	}

	/**
	 * Updates the properties that have been migrated during a model step.
	 * 
	 * @param currentStep The current step of the simulation.
	 */
	public void updateMigratedProperties(int currentStep) {
		MutableList<Integer> ownersMigrationOrderList = ownersMigrationOrder.toList();
		int nrOwners = ownersMigrationOrderList.size();

		for (int i = 0; i < nrOwners; i++) {
			OwnerAgent owner = getOwner(ownerIndexes[ownersMigrationOrderList.get(i)]); // The owner
			ArrayList<Move> migrations = owner.getMigrationStatisticsAtStep(currentStep); // The arraylist of migrations
																							// in the step given as
																							// input
			// If there is any migration
			if (migrations != null) {
				// System.out.println("Migrations in step " + currentStep + ": " +
				// migrations.size());
				int origin;
				int destination;
				for (Move migration : migrations) {
					// System.out.println("Migrates from " + migration.getFrom() + " to " +
					// migration.getTo());
					origin = migration.getFrom();
					destination = migration.getTo(); // Destination property
					PropertyUse currentPropUse = socialNetwork.getUsageFromNode(origin); // Current property use
					owner.replacePropertyIndex(migration.getFrom(), migration.getTo()); // Modify the index of the agent
																						// property.

					updatePropertyDistribution(origin, PropertyUse.VACANT); // Update the properties
																			// distribution
					updatePropertyDistribution(destination, currentPropUse);
					socialNetwork.flipProperties(origin, destination, currentPropUse.toString()); // Make the
																									// migration
				}
			}
		}
	}

	/**
	 * Updates the counter of the number of migrations at each step.
	 * 
	 * @param currentStep The current step of the simulation.
	 */
	public void registerMigrationCounter(int currentStep) {
		int nrOwners = owners.size();
		for (int i = 0; i < nrOwners; i++) {
			OwnerAgent owner = getOwner(i);
			ArrayList<Move> migrations = owner.getMigrationStatisticsAtStep(currentStep);
			if (migrations == null || migrations.isEmpty()) {
				continue;
			}
			for (Move move : migrations) {
				int districtId = socialNetwork.getDistrictFromNode(move.getFrom());
				migrationCounterByDistrict[districtId][currentStep]++;
			}
			migrationCounter[currentStep] += migrations.size();
		}
	}

	/**
	 * Returns the indexes of all ST properties.
	 * 
	 * @return A list of indexes of ST properties.
	 */
	public IntArrayList getSTPropertiesList() {
		return propertiesDistribution.get(PropertyUse.ST.ordinal());
	}

	/**
	 * Returns the indexes of all ST properties for a given district.
	 * 
	 * @param district The district identifier.
	 * @return A list of indexes of ST properties for the given district.
	 */
	public IntArrayList getSTPropertiesListByDistrict(int district) {
		return propertiesDistributionByDistrict[district].get(PropertyUse.ST.ordinal());
	}

	/**
	 * Returns the indexes of all LT properties.
	 * 
	 * @return A list of indexes of LT properties.
	 */
	public IntArrayList getLTPropertiesList() {
		return propertiesDistribution.get(PropertyUse.LT.ordinal());
	}

	/**
	 * Returns a map of property indexes to their district locations.
	 * 
	 * @return A map where key is property index and value is district identifier.
	 */
	public HashMap<String, IntArrayList> getDistrictsLocationsFromPropertiesList() {
		HashMap<String, IntArrayList> districtsLocations = new HashMap<String, IntArrayList>();
		for (int a = 0; a < owners.size(); a++) {
			OwnerAgent owner = (OwnerAgent) owners.get(a);
			IntArrayList properties = owner.getProperties();
			for (int p = 0; p < properties.size(); p++) {
				int nodeIndex = properties.get(p);
				PropertyUse currPropertyUse = socialNetwork.getUsageFromNode(nodeIndex);
				// Insert the initial district of the property owned by an agent if it is a LT
				if (currPropertyUse == PropertyUse.LT) {
					String ownerIdProp = Integer.toString(owner.getOwnerAgentId()) + "_" + p;
					int district = socialNetwork.getDistrictFromNode(nodeIndex);
					if (districtsLocations.get(ownerIdProp) == null) {
						districtsLocations.put(ownerIdProp, IntArrayList.newListWith(district));
					} else {
						districtsLocations.get(ownerIdProp).add(district);
					}
				}
			}
		}
		return districtsLocations;
	}

	/**
	 * Calculates the migration flow matrix between districts.
	 * 
	 * @param step The current simulation step.
	 * @return A 2D array where flow[i][j] represents the number of migrations from
	 *         district i to district j.
	 */
	public int[][] getMigrationFlowMatrix() {
		HashMap<String, IntArrayList> districtsLocationsLastStep = getDistrictsLocationsFromPropertiesList();
		
		int[][] flow = new int[getNrDistricts()][getNrDistricts()];
		initialDistrictsLocations.forEach((key, value) -> {
			int nrProperties = initialDistrictsLocations.get(key).size();
			for (int p = 0; p < nrProperties; p++) {
				int origin = initialDistrictsLocations.get(key).get(p);
				int destiny = districtsLocationsLastStep.get(key).get(p);
				if (origin != destiny) {
					flow[origin][destiny]++;
				}
			}
		});
		return flow;
	}

	/**
	 * Returns the indexes of all LT properties for a given district.
	 * 
	 * @param district The district identifier.
	 * @return A list of indexes of LT properties for the given district.
	 */
	public IntArrayList getLTPropertiesListByDistrict(int district) {
		return propertiesDistributionByDistrict[district].get(PropertyUse.LT.ordinal());
	}

	/**
	 * Calculates the percentage of residential properties.
	 * 
	 * @return The percentage of residential properties.
	 */
	public float calculateResidentialRatio() {
		int total = this.socialNetwork.getNumberOfNodes();
		return (float) (this.propertiesDistribution.get(PropertyUse.ST.ordinal()).size()
				+ this.propertiesDistribution.get(PropertyUse.LT.ordinal()).size()) / total;
	}

	/**
	 * Calculates the total number of residences in a district.
	 * 
	 * @param district The district identifier.
	 * @return The total number of residences in the district.
	 */
	public int getTotalResidencesInDistrict(int district) {
		int totalResidential = snIndexHandler.getIndexesOfDistrict(district).size();
		int totalBlocked = propertiesDistributionByDistrict[district].get(PropertyUse.BLOCKED.ordinal()).size();
		return totalResidential - totalBlocked;
	}

	/**
	 * Calculates the percentage of residential properties in a district.
	 * 
	 * @param district The district identifier.
	 * @return The percentage of residential properties in the district.
	 */
	public float calculateResidentialRatioByDistrict(int district) {
		int totalOccupied = this.propertiesDistributionByDistrict[district].get(PropertyUse.ST.ordinal()).size()
				+ this.propertiesDistributionByDistrict[district].get(PropertyUse.LT.ordinal()).size();
		int totalResidential = getTotalResidencesInDistrict(district);
		return (float) totalOccupied / totalResidential;
	}

	/**
	 * Returns the indexes of all vacant properties.
	 * 
	 * @return A list of indexes of vacant properties.
	 */
	public IntArrayList getVacantPropertiesList() {
		return propertiesDistribution.get(PropertyUse.VACANT.ordinal());
	}

	/**
	 * Returns the indexes of all vacant properties for a given district.
	 * 
	 * @param district The district identifier.
	 * @return A list of indexes of vacant properties for the given district.
	 */
	public IntArrayList getVacantPropertiesListByDistrict(int district) {
		return propertiesDistributionByDistrict[district].get(PropertyUse.VACANT.ordinal());
	}

	/**
	 * Returns the indexes of all blocked properties for a given district.
	 * 
	 * @param district The district identifier.
	 * @return A list of indexes of blocked properties for the given district.
	 */
	public IntArrayList getBlockedPropertiesListByDistrict(int district) {
		return propertiesDistributionByDistrict[district].get(PropertyUse.BLOCKED.ordinal());
	}

	/**
	 * Returns the total number of cells in a district.
	 * 
	 * @param district The district identifier.
	 * @return The total number of cells in the district.
	 */
	public int getTotalCellsInDistrict(int district) {
		return getLTPropertiesListByDistrict(district).size() + getSTPropertiesListByDistrict(district).size()
				+ getVacantPropertiesListByDistrict(district).size()
				+ getBlockedPropertiesListByDistrict(district).size();
	}

	/**
	 * Updates the properties distribution when a property changes its use.
	 * 
	 * @param property The property that changed its use
	 * @param newUse   The new use type of the property
	 */
	public void updatePropertyDistribution(int property, PropertyUse newUse) {
		int currentDistrict = socialNetwork.getDistrictFromNode(property);
		PropertyUse currentUse = socialNetwork.getUsageFromNode(property);
		// Remove the property for its current list
		propertiesDistribution.get(currentUse.ordinal()).remove(property);
		propertiesDistributionByDistrict[currentDistrict].get(currentUse.ordinal()).remove(property);
		// Add property to its new list
		propertiesDistribution.get(newUse.ordinal()).add(property);
		propertiesDistributionByDistrict[currentDistrict].get(newUse.ordinal()).add(property);
	}

	// TEST METHODS
	public void launchPropertyDistribution() {
		generatePropertiesForDistricts();
		printPropertiesDistribution();
	}

	public void showPropertyDistributionByDistrict() {
		printPropertiesDistributionByDistrict();
	}
}
