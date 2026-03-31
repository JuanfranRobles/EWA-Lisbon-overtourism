package ugr.research.model;

import sim.engine.*;
import ugr.research.model.Model.PropertyUse;
import ugr.research.socialnetwork.LatticeGraphStreamer;
import ugr.research.util.Functions;
import ugr.research.util.Move;
import ugr.research.util.Move.MoveType;

import java.util.*;

import org.eclipse.collections.impl.list.mutable.primitive.FloatArrayList;
import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;
import org.eclipse.collections.impl.map.mutable.primitive.IntFloatHashMap;
import org.eclipse.collections.impl.map.mutable.primitive.IntObjectHashMap;

/**
 * Class of the players of the tourists-stakeholders dilemma
 * 
 * @author mchica
 * @date 2021/04/15
 * @place Las Palmas GC
 *
 */

public class OwnerAgent implements Steppable {

	// ########################################################################
	// Variables
	// ########################################################################

	private static final long serialVersionUID = 1L;

	// --------------------------------- Fixed -------------------------------//

	int ownerAgentId; // An unique agent Id

	int currentStep; // The current step of the simulation

	int migrationTimeStep;

	// ------------------------------- Dynamic -------------------------------//

	IntArrayList properties; // list of properties owned by the agent

	// ------------------------------- Statistics -------------------------------//
	IntObjectHashMap<ArrayList<Move>> migrationStatistics; // Migration statistics

	// ----------------------- EWA Reinforcement learning ----------------------- //
	IntObjectHashMap<IntFloatHashMap> cellAttractions; // Vacant cell attractions (by property and vacant position
														// considered during migration)
	IntObjectHashMap<IntFloatHashMap> accumulatedDistrictExperiences; // Districts accumulated experience

	// ########################################################################
	// Constructors
	// ########################################################################

	/**
	 * Initializes a new instance of the GamerAgent class.
	 * 
	 * @param _gameId   is the id for the agent
	 * @param _strategy is the strategy used at the beginning of the simulation
	 * 
	 */
	public OwnerAgent(int _gamerId) {
		this.ownerAgentId = _gamerId;
		this.properties = new IntArrayList();
		this.migrationStatistics = new IntObjectHashMap<>();
		this.cellAttractions = new IntObjectHashMap<>();
		this.accumulatedDistrictExperiences = new IntObjectHashMap<>();
	}

	// ########################################################################
	// Methods/Functions
	// ########################################################################

	// --------------------------- Get/Set methods ---------------------------//

	/**
	 * Gets the id of the agent
	 * 
	 * @return
	 */
	public int getOwnerAgentId() {
		return ownerAgentId;
	}

	/**
	 * Sets the id of the agent
	 * 
	 * @param ownerAgentId
	 */
	public void setOwnerAgentId(int _gamerAgentId) {
		this.ownerAgentId = _gamerAgentId;
	}

	/**
	 * Adds a property to the agent
	 * 
	 * @param propertyId - the id of the property to be added
	 */
	public void addProperty(int propertyId) {
		this.properties.add(propertyId);
	}

	/**
	 * Returns the properties of the agent
	 * 
	 * @return the properties of the agent
	 */
	public IntArrayList getProperties() {
		return this.properties;
	}

	/**
	 * Gets the migration time step of the agent
	 * 
	 * @return the migration time step of the agent
	 */
	public int getMigrationTimeStep() {
		return migrationTimeStep;
	}

	/**
	 * Sets the migration time step of the agent
	 * 
	 * @param migrationTimeStep
	 */
	public void setMigrationTimeStep(int migrationTimeStep) {
		this.migrationTimeStep = migrationTimeStep;
	}

	/**
	 * Initializes the cell attractions for a property
	 * 
	 * @param propertyId the property id
	 * @param value      the initial value for the cell attractions
	 */
	public void initializeCellAttractionsForProperty(int propertyId, float value) {
		int propertyIndex = this.properties.indexOf(propertyId);
		this.cellAttractions.put(propertyIndex, IntFloatHashMap.newWithKeysValues(propertyId, value));
	}

	/**
	 * Gets the attraction of a vacant cell for a property
	 * 
	 * @param propertyId the property id
	 * @param cellId     the cell id
	 * @return the attraction of the cell
	 */
	public float getCellAttractionFromPropertyOrDefault(SimState state, int propertyId, int cellId, boolean ownCell) {
		int propertyIndex = this.properties.indexOf(propertyId);
		return this.cellAttractions.get(propertyIndex).getIfAbsent(cellId,
				ownCell ? 1.0f : ((Model) state).getParams().getInitialAttraction());
	}

	/**
	 * Sets the attraction of a cell for a property
	 * 
	 * @param propertyId the property id
	 * @param cellId     the cell id
	 * @param attraction the attraction of the cell
	 */
	public void setCellAttractionForProperty(int propertyId, int cellId, float value) {
		int propertyIndex = this.properties.indexOf(propertyId);
		this.cellAttractions.get(propertyIndex).put(cellId, value);
	}

	/**
	 * Initializes the accumulated district experiences for a property
	 * 
	 * @param propertyId the property id
	 * @param value      the initial value for the accumulated district experiences
	 */
	public void initializeAccumulatedDistrictExperiencesForProperty(int propertyId, float value) {
		int propertyIndex = this.properties.indexOf(propertyId);
		this.accumulatedDistrictExperiences.put(propertyIndex, IntFloatHashMap.newWithKeysValues(propertyId, value));
	}

	/**
	 * Get the accumulated experience for a property and district
	 * 
	 * @param propertyId the property id
	 * @param districtId the district id
	 * @return the accumulated experience for the district
	 */
	public float getAccumulatedExperienceForPropertyAndDistrict(SimState state, int propertyId, int districtId) {
		Model model = ((Model) state);
		int propertyIndex = this.properties.indexOf(propertyId);
		return this.accumulatedDistrictExperiences.get(propertyIndex).getIfAbsent(districtId,
				model.isModelData() ? model.getAccumulatedExperienceForDistrict(districtId)
						: model.getParams().getInitialNk());
	}

	/**
	 * Sets the accumulated experience for a property and district
	 * 
	 * @param propertyId the property id
	 * @param districtId the district id
	 * @param experience the accumulated experience for the district
	 */
	public void setAccumulatedExperienceForPropertyAndDistrict(int propertyId, int districtId, float value) {
		int propertyIndex = this.properties.indexOf(propertyId);
		this.accumulatedDistrictExperiences.get(propertyIndex).put(districtId, value);
	}

	/**
	 * Launches the migration process for all the properties of an agent owner.
	 * 
	 * @param state The model state.
	 */
	public void migrateProperties(SimState state) {
		Model model = (Model) state;
		boolean onlyLTCanMigrate = model.getParams().getMoveOnlyLT();
		LatticeGraphStreamer sn = model.getSocialNetwork();

		for (int i = 0; i < this.properties.size(); i++) {
			int propertyIndex = this.properties.get(i);
			// Skip properties that can't migrate based on the flag
			if (onlyLTCanMigrate && sn.getUsageFromNode(propertyIndex) != PropertyUse.LT) {
				continue;
			}
			migrateProperty(state, propertyIndex); // Migrate the property
		}
	}

	/**
	 * Migrate the property to a vacant position.
	 * 
	 * @param state          The model state.
	 * @param originProperty The property to migrate.
	 * @return if the agent moved
	 */
	public boolean migrateProperty(SimState state, int originProperty) {

		Model model = (Model) state;

		// Reference to vacant positions that must be taken into account for migration.
		// Does not allow migration to a new vacant cell in a simulation step.
		IntArrayList vacantPositions = model.getVacantPositionsReference();
		int alternatives = model.getParams().getNumMigrationAlternatives();

		if (!vacantPositions.isEmpty()) {
			int originPos = originProperty; // Origin position
			int posToMove = selectMigrationDestiny(state, originPos, alternatives);

			if (originPos != posToMove) {
				model.addOnwerToMigrationOrder(getOwnerAgentId());
				model.updateVacantPositionsIndex(posToMove, originPos); // Remove the vacant position from the list
				updateMigrationStatistics((int) model.schedule.getSteps(), originPos, posToMove);
			}
			return true;

		} else {
			System.err.println("No vacant positions found for migrating property " + originProperty);
			return false;
		}
	}

	/**
	 * Gets n random migration indexes from the vacant properties list.
	 * 
	 * @param state The model state.
	 * @param n     The number of indexes to get.
	 * @return The n random migration indexes.
	 */
	private IntArrayList getMigrationIndexes(SimState state, int n) {
		Model model = (Model) state;
		IntArrayList vacantPositions = new IntArrayList(model.getVacantPositionsReference().toArray());
		int numAvailableMigrationAlternatives = Math.min(n, vacantPositions.size());
		// If there are no vacant positions, return an empty list.
		if (numAvailableMigrationAlternatives == 0) {
			return new IntArrayList();
		}

		// Shuffles the first n elements of the list of vacant positions and takes the
		// first n elements as destinations
		Functions.shuffleIntArrayListPartial(model.random, vacantPositions, numAvailableMigrationAlternatives);

		IntArrayList destinations = new IntArrayList(numAvailableMigrationAlternatives);
		for (int i = 0; i < numAvailableMigrationAlternatives; i++) {
			destinations.add(vacantPositions.get(i));
		}
		return destinations;
	}

	/**
	 * Selects a migration destination based on the scaled fitness of the options.
	 *
	 * @param state      The model state.
	 * @param nodeId     The current node id.
	 * @param numOptions The number of alternative options to sample (vacant cells).
	 * @return The selected migration destination node id.
	 */
	public int selectMigrationDestiny(SimState state, int nodeId, int numOptions) {
		Model model = (Model) state;

		// Randomly sample N vacant cells (without replacement)
		IntArrayList migrationOptions = getMigrationIndexes(state, numOptions);
		if (migrationOptions.isEmpty()) {
			// No vacant cells: stay in the current node
			return nodeId;
		}

		// Add the current node as an additional option
		migrationOptions.add(nodeId);

		// Precompute new accumulated experiences for all options
		IntFloatHashMap newAccumulatedExperiences = caculateNewAccumulatedExperiences(state, nodeId, migrationOptions);

		final int optionsCount = migrationOptions.size();

		// Use capacity hint to avoid internal resizes
		FloatArrayList destinyCellsAttraction = new FloatArrayList(optionsCount);
		FloatArrayList districtPreferences = new FloatArrayList(optionsCount);
		FloatArrayList payoffs = new FloatArrayList(optionsCount);

		final boolean isModelData = model.isModelData();
		final LatticeGraphStreamer sn = model.getSocialNetwork();
		final boolean considerSameOwner = model.getParams().considerSameOwner();

		int maxIndex = 0;
		float maximumAttraction = Float.NEGATIVE_INFINITY;

		// Compute attractions and (optionally) district preferences
		for (int i = 0; i < optionsCount; i++) {

			final int destinyId = migrationOptions.get(i);
			final boolean isCurrentProp = (destinyId == nodeId);
			final int district = sn.getDistrictFromNode(destinyId);
			final float payoff = calculatePayoff(state, considerSameOwner, nodeId, destinyId);
			final float newAccumExp = newAccumulatedExperiences.get(district);
			final float attraction = calculateAttraction(state, nodeId, destinyId, payoff, isCurrentProp, newAccumExp);

			payoffs.add(payoff);
			destinyCellsAttraction.add(attraction);
			districtPreferences.add(isModelData ? (float) model.getPreferenceForDistrict(district) : 1f);

			// Track maximum attraction index
			if (attraction >= maximumAttraction) {
				maximumAttraction = attraction;
				maxIndex = i;
			}
		}
		
		// Update the accumulated experiences for this property
		updateAccumulatedExperiences(newAccumulatedExperiences, nodeId);

		// Index of the current node in migrationOptions is the last one
		final int ownIndex = optionsCount - 1;

		// Update the attraction for the current property
		// If the best option is the current node, stay put
		if (maxIndex == ownIndex ) {
			//setCellAttractionForProperty(nodeId, nodeId, maximumAttraction);
			return nodeId;
		}

		float[] migrationProbabilities = Functions.calculateMigrationProbabilities(destinyCellsAttraction,
				districtPreferences);
		int selectedIndex = Functions.randomWeightedSelection(migrationProbabilities, model.random.nextDouble());
		return migrationOptions.get(selectedIndex);
	}

	/**
	 * Calculate the new accumulated experiences for the district based on a series
	 * of candidate nodes.
	 * 
	 * @param state           The model state.
	 * @param propertyId      The proerty id
	 * @param cadidateNodeIds The array of candidate node identifiers
	 * @return An IntFloatHashMap containing the new accumulated experience values
	 *         for the districts in which the nodes are located.
	 */
	private IntFloatHashMap caculateNewAccumulatedExperiences(SimState state, int propertyId,
			IntArrayList candidateNodeIds) {
		IntFloatHashMap newAccExperiences = new IntFloatHashMap();
		LatticeGraphStreamer sn = ((Model) state).getSocialNetwork();
		float rho = ((Model) state).getParams().getRho();
		for (int i = 0; i < candidateNodeIds.size(); i++) {
			int node = candidateNodeIds.get(i);
			int district = sn.getDistrictFromNode(node);
			float newValue = rho * getAccumulatedExperienceForPropertyAndDistrict(state, propertyId, district) + 1;
			newAccExperiences.put(district, newValue);
		}
		return newAccExperiences;
	}

	/**
	 * Updates the accumulated experiences for a property based on a series of
	 * candidate nodes.
	 * 
	 * @param newValues  The new accumulated experiences for the districts.
	 * @param propertyId The property id.
	 */
	private void updateAccumulatedExperiences(IntFloatHashMap newValues, int propertyId) {
		newValues.forEachKey(district -> {
			setAccumulatedExperienceForPropertyAndDistrict(propertyId, district, newValues.get(district));
		});
	}

	/**
	 * Calculates the payoff for a property.
	 * 
	 * It applies a Schelling-based satisfaction threshold step function to
	 * calculate the ST pressure value.
	 * 
	 * @param state             Model state
	 * @param considerSameOwner A boolean indicating if the same owner is considered
	 *                          during the calculation of the satisfaction level or
	 *                          not.
	 * @param nodeId            The node index in the social network
	 * @return The probability of migration for a property.
	 */
	public float calculatePayoff(SimState state, boolean considerSameOwner, int originNodeId, int destinyNodeId) {
		LatticeGraphStreamer sn = ((Model) state).getSocialNetwork(); // Reference to the social network
		byte satisfactionThreshold = ((Model) state).getParams().getSatisfactionThreshold();
		byte numDifferentUseNeighbors = sn.getDifferentUseNeighbors(state, considerSameOwner, originNodeId,
				destinyNodeId);
		float STPressure = numDifferentUseNeighbors >= satisfactionThreshold ? 1
				: sn.calculateDifferentUsePressure(destinyNodeId, numDifferentUseNeighbors);
		float economicPressure = sn.getEconomicEffortFromNode(destinyNodeId);
		float alpha = ((Model) state).getParams().getAlpha();
		
		return 1.0f - alpha * economicPressure - 1.0f * (1.0f - alpha) * STPressure;
	}

	/**
	 * Calculates the attraction of a destination property for the given agent.
	 *
	 * @param state                    The model state
	 * @param propertyId               The index of the agent's current property
	 * @param destinationPropertyId    The index of the destination property
	 * @param payoff                   The payoff of the destination property
	 * @param currentProperty          Whether the destination property is the
	 *                                 current property
	 * @param newAccumulatedExperience The updated accumulated experience for the
	 *                                 destination property
	 * @return The calculated attraction for the destination property
	 */
	public float calculateAttraction(SimState state, int propertyId, int destinationPropertyId, float payoff,
			boolean currentProperty, float newAccumulatedExperience) {

		Model model = (Model) state;
		ModelParameters params = model.getParams();
		LatticeGraphStreamer sn = model.getSocialNetwork();

		// District of destination property
		final int district = sn.getDistrictFromNode(destinationPropertyId);

		// Model parameters (phi: weight for past experience, delta: weight for payoff)
		final float phi = params.getPhi();
		final float delta = currentProperty ? 1f : params.getDelta();

		// Current attraction of the destination property for this agent
		final float currentAttraction = getCellAttractionFromPropertyOrDefault(state, propertyId, destinationPropertyId,
				currentProperty);

		// Accumulated experience of this agent in the district
		final float currentAccumulatedExperience = getAccumulatedExperienceForPropertyAndDistrict(state, propertyId,
				district);

		// Weighted combination of past experience and current payoff, normalized by new
		// experience
		return (phi * currentAccumulatedExperience * currentAttraction + delta * payoff) / newAccumulatedExperience;
	}

	/**
	 * Replaces the property at the origin index with the property at the
	 * destination index.
	 * 
	 * @param origin      Origin property index
	 * @param destination Destination property index
	 */
	public void replacePropertyIndex(int origin, int destination) {
		int originIndex = properties.indexOf(origin);
		properties.set(originIndex, destination);
	}

	/**
	 * Removes the property at the origin index.
	 * 
	 * @param propertyId Property index
	 */
	public void removeProperty(int propertyId) {
		properties.remove(propertyId);
	}

	/**
	 * Updates the migration statistics.
	 * 
	 * @param currentStep The current step of the simulation.
	 * @param origin      The origin property index.
	 * @param destination The destination property index.
	 */
	private void updateMigrationStatistics(int currentStep, int origin, int destination) {
		if (migrationStatistics.get(currentStep) == null) { // If no step exists, create it
			migrationStatistics.put(currentStep, new ArrayList<Move>());
		}
		Move m = new Move(MoveType.MIGRATION, origin, destination);
		migrationStatistics.get(currentStep).add(m);
	}

	/**
	 * Prints the migration statistics.
	 */
	public void printMigrationStatistics() {
		System.out.println("Migration statistics for agent " + ownerAgentId + ":");
		System.out.println("Total migration movements: " + migrationStatistics.size());
		/*
		 * for (int i = 0; i < migrationStatistics.size(); i++) {
		 * System.out.println("Step " + i + ": "); if (migrationStatistics.get(i) !=
		 * null) { for (Move m : migrationStatistics.get(i)) { System.out.println("  " +
		 * m.toString()); } } }
		 */
	}

	/**
	 * Returns the migration statistics at a given step.
	 * 
	 * @param step The step to get the migration statistics from.
	 * @return The migration statistics at the given step.
	 */
	public ArrayList<Move> getMigrationStatisticsAtStep(int step) {
		return migrationStatistics.get(step);
	}

	// --------------------------- Steppable method --------------------------//

	/**
	 * Step of the simulation.
	 * 
	 * @param state - a simulation model object (SimState).
	 */

	// @Override
	public void step(SimState state) {

		Model model = (Model) state;

		currentStep = (int) model.schedule.getSteps();

		// Check if migration is planned for the current step
		if (currentStep > 0 && currentStep % getMigrationTimeStep() == 0) {
			migrateProperties(state);
		}
	}
}
