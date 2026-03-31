package ugr.research.socialnetwork;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.TreeMap;

import ugr.research.model.Model;
import ugr.research.model.Model.PropertyUse;
import ugr.research.model.ModelParameters;

import org.graphstream.algorithm.Toolkit;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.Graphs;
import org.graphstream.graph.implementations.SingleGraph;

import sim.engine.SimState;

import org.eclipse.collections.impl.map.mutable.primitive.IntFloatHashMap;
import org.graphstream.algorithm.ConnectedComponents;

/**
 * Incorporates a social network graph (lattice) from the GraphStream framework.
 * 
 * CREATE A WRAPPER JUST FOR A STATIC LATTICE NETWORK...
 * 
 * The nodes of this class represent properties in this project.
 * 
 * @author mchica
 * @author jfrobles
 * 
 */

public class LatticeGraphStreamer {

	// ########################################################################
	// Static
	// ########################################################################

	// types of Social Networks
	public static enum NetworkType {
		SCALE_FREE_NETWORK, RANDOM_NETWORK, SW_NETWORK, WELL_MIXED_POP, EMAIL_NETWORK, PGP_NETWORK, REGULAR_NETWORK
	}

	// ########################################################################
	// Variables
	// ########################################################################

	private Graph graph;

	// treemap with the neighbours of the nodes
	private TreeMap<Integer, ArrayList<Integer>> mapNeighbours;

	// we calculate avgDegree and save here when loading the graph
	double avgDegreeGraph = 0.;

	// we calculate density and save here when loading the graph
	double densityGraph = 0.;

	// Auxiliary structures to manage attractions toward own/foreign cells and
	// accumulate experience at the district level
	IntFloatHashMap cellsAttractions;
	IntFloatHashMap migrationCellsAttractions;
	IntFloatHashMap accumulatedDistrictExperience;

	// ########################################################################
	// Constructors
	// ########################################################################

	/**
	 * Constructor for getting the DSG file (static SN)
	 * 
	 * @param nrNodes
	 * @param _graph
	 * 
	 */
	public LatticeGraphStreamer(ModelParameters params) {

		graph = new SingleGraph("SNFromFile");

		graph.setAttribute("ui.antialias");
		graph.setAttribute("stylesheet", "graph {padding : 20px;}" + "node {fill-mode: dyn-plain; fill-color: black;}"
				+ "node.company " + "{fill-mode: dyn-plain; fill-color: red, green, blue;}");

	}

	/**
	 * with this function we copy the initial network read from a file in order not
	 * to have edges removed and added
	 * 
	 * @param params
	 */
	public void setGraph(ModelParameters params) {

		graph.clear();

		Graphs.mergeIn(graph, params.getGraph());

		this.avgDegreeGraph = Toolkit.averageDegree(graph);
		this.densityGraph = Toolkit.density(graph);

		// while read we create a hash map with the neighbours
		this.mapNeighbours = new TreeMap<Integer, ArrayList<Integer>>();

		for (int i = 0; i < graph.getNodeCount(); i++) {

			// get neighbours of the i-th node
			ArrayList<Integer> neighbors = getNeighborsOfNodeFromGS(i);
			this.mapNeighbours.put(i, neighbors);
		}
	}

	// ########################################################################
	// Methods/Functions
	// ########################################################################

	/**
	 * Clear the cells attractions
	 */
	public void clearCellsAttractions() {
		this.cellsAttractions.clear();
	}

	/**
	 * Clear the migration cells attractions
	 */
	public void clearMigrationCellsAttractions() {
		this.migrationCellsAttractions.clear();
	}
	/**
	 * Clear the accumulated district experience
	 */
	public void clearAccumulatedDistrictExperience() {
		this.accumulatedDistrictExperience.clear();
	}

	/**
	 * Returns the square root of the number of nodes in the graph.
	 * @return the square root of the number of nodes in the graph
	 */
	public int getSqrtNodeCount() {
    	return (int) Math.sqrt(getGraph().getNodeCount());
	}

	/**
	 * Clear all auxiliary structures
	 */
	public void clearAuxiliaryStructures() {
		this.clearCellsAttractions();
		this.clearMigrationCellsAttractions();
		this.clearAccumulatedDistrictExperience();
	}
	
	public Graph getGraph() {
		return graph;
	}

	public void setGraph(Graph graph) {
		this.graph = graph;
	}

	public int getNumberOfNodes() {
		return getGraph().getNodeCount();
	}

	/**
	 * to free the object of the graph and all their structures we unset the graph�
	 * 
	 */
	public void removeGraph() {
		this.graph = null;
	}

	/**
	 * Return a list of the nodes' indexes of a node which are neighbors
	 * 
	 * @param _index - index of the node.
	 * @return - the neighbors indexes in the ArrayList.
	 */
	public ArrayList<Integer> returnNeighboringPropertyIdsOfNode(int _index) {
		ArrayList<Integer> indexesNeighborsOfNode = this.mapNeighbours.get(_index);
		return indexesNeighborsOfNode;
	}

	/**
	 * Gets the neighbors of the given node from the cached map.
	 * 
	 * @param ind - index of the node.
	 * @return - the neighbors in the ArrayList.
	 */
	private ArrayList<Integer> getNeighborsOfNodeFromGS(int ind) {
		// Return cached neighbors if available
		if (mapNeighbours != null && mapNeighbours.containsKey(ind)) {
			return mapNeighbours.get(ind);
		}
		
		// If not in cache, compute and cache the neighbors
		ArrayList<Integer> neighbors = new ArrayList<>();
		Node node = graph.getNode(ind);
		if (node != null) {
			// Use the neighborNodes() method which returns a Stream<Node>
			node.neighborNodes().forEach(neighbor -> neighbors.add(neighbor.getIndex()));
		}
		
		// Initialize the map if needed
		if (mapNeighbours == null) {
			mapNeighbours = new TreeMap<>();
		}
		
		// Cache the result
		mapNeighbours.put(ind, neighbors);
		
		return neighbors;
	}

	/**
	 * set a value to the attribute of an edge given by two nodes (it creates it if
	 * it doesn't exist)
	 * 
	 * @param index1 - index of the first node.
	 * @param index2 - index of the second node.
	 * @param key    - the string key of the attribute of the edge
	 * @param value  - the object value to be set for the attribute of the edge
	 */
	public void setAttributeEdge(int index1, int index2, String key, Object value) {

		Edge edgeNodes = (graph.getNode(index1)).getEdgeBetween(index2);

		if (edgeNodes == null) {
			System.err.println(
					"Error (setAttributeEdge) when getting an edge between node " + index1 + " and node " + index2);
			return;
		}

		edgeNodes.setAttribute(key, value);
	}

	/**
	 * Set the owner of the property represented by this node.
	 * 
	 * @param owner
	 * @param indexOfTheNode
	 */
	public void setOwnerToNode(int owner, int indexOfTheNode) {
		(graph.getNode(indexOfTheNode)).setAttribute("owner", owner);
	}

	/**
	 * Set the economic effort of the property represented by this node.
	 * 
	 * @param economicEffort
	 * @param indexOfTheNode
	 */
	public void setEconomicEffortToNode(float economicEffort, int indexOfTheNode) {
		(graph.getNode(indexOfTheNode)).setAttribute("economicEffort", economicEffort);
	}

	/**
	 * Set the income of the property represented by this node.
	 * 
	 * @param income
	 * @param indexOfTheNode
	 */
	public void setIncomeToNode(float income, int indexOfTheNode) {
		(graph.getNode(indexOfTheNode)).setAttribute("income", income);
	}

	/**
	 * Set the type of use for the property represented by this node.
	 * 
	 * @param usageDestination - the usage destination
	 * @param indexOfTheNode   - index of the node.
	 */
	public void setUsageToNode(String usageDestination, int indexOfTheNode) {
		(graph.getNode(indexOfTheNode)).setAttribute("usage", usageDestination);
	}

	/**
	 * Set the district of the property represented by this node.
	 * 
	 * @param district
	 * @param indexOfTheNode
	 */
	public void setDistrictToNode(int district, int indexOfTheNode) {
		(graph.getNode(indexOfTheNode)).setAttribute("district", district);
	}

	/**
	 * Set if the accommodation status is blocker or not in the social network.
	 * 
	 * If the “locked” attribute is 0, the node can contain an accommodation.
	 * Otherwise, the position in the grid is blocked and the node is not taken into
	 * account for migration, satisfaction value calculation, etc.
	 * 
	 * @param district
	 * @param indexOfTheNode
	 */
	public void setBlockedStatusToNode(boolean status, int indexOfTheNode) {
		(graph.getNode(indexOfTheNode)).setAttribute("blocked", status);
	}

	/**
	 * Get the owner of the property represented by this node.
	 * 
	 * @param indexOfTheNode
	 * @return
	 */
	public int getOwnerFromNode(int indexOfTheNode) {
		return (Integer) (graph.getNode(indexOfTheNode)).getAttribute("owner");
	}

	/**
	 * Get the economic effort of the property represented by this node.
	 * 
	 * @param indexOfTheNode
	 * @return
	 */
	public float getEconomicEffortFromNode(int indexOfTheNode) {
		return (Float) (graph.getNode(indexOfTheNode)).getAttribute("economicEffort");
	}

	/**
	 * Get the type of use for the property represented by this node.
	 * 
	 * @param indexOfTheNode
	 * @return
	 */
	public PropertyUse getUsageFromNode(int indexOfTheNode) {
		return PropertyUse.valueOf((String) graph.getNode(indexOfTheNode).getAttribute("usage"));
	}

	/**
	 * Get the district of the property represented by this node.
	 * 
	 * @param indexOfTheNode
	 * @return
	 */
	public int getDistrictFromNode(int indexOfTheNode) {
		return (Integer) (graph.getNode(indexOfTheNode)).getAttribute("district");
	}

	/**
	 * Get the vacant status of the property represented by this node.
	 * 
	 * @param indexOfTheNode
	 * @return
	 */
	public boolean getVacantStatusFromNode(int indexOfTheNode) {
		return getUsageFromNode(indexOfTheNode) == PropertyUse.VACANT;
	}

	/**
	 * Get the blocked status of the property represented by this node.
	 * 
	 * @param indexOfTheNode
	 * @return
	 */
	public boolean getBlockedStatusFromNode(int indexOfTheNode) {
		return (Boolean) (graph.getNode(indexOfTheNode)).getAttribute("blocked");
	}

	/**
	 * reset all the nodes of the lattice to ModelParameters.UNASSIGNED_SN_NODE for
	 * the agents' assignment
	 * 
	 */
	public void resetPropertiesAssignment() {
		Iterator<Node> it = graph.nodes().iterator();
		while (it.hasNext()) {
			it.next().setAttribute("propertyID", ModelParameters.VACANT_NODE);
		}

	}

	/**
	 * Reset all the nodes of the lattice to ModelParameters.UNASSIGNED_SN_NODE for
	 * the agents' assignment
	 * 
	 */
	public void resetUsageAssignment() {
		Iterator<Node> it = graph.nodes().iterator();
		while (it.hasNext()) {
			it.next().setAttribute("usage", PropertyUse.VACANT.toString());
		}

	}

	/**
	 * set the same value to the attributes of the edges of all the neighbors of the
	 * given node (it creates it if it doesn't exist)
	 * 
	 * @param index - index of the first node.
	 * @param key   - the string key of the attribute of the edges
	 * @param value - the object value to be set for the attribute of the edges
	 */
	public void setAttributeEdgeAllNeighbours(int index, String key, Object value) {

		Iterator<Node> it = graph.getNode(index).neighborNodes().iterator();

		while (it.hasNext()) {

			// get the edge
			int indNeighbor = it.next().getIndex();
			Edge edgeNodes = (graph.getNode(index)).getEdgeBetween(indNeighbor);

			if (edgeNodes == null) {
				System.err.println("Error (setAttributeEdgeAllNeighbours) when getting an " + "edge between node "
						+ index + " and node " + indNeighbor);
				return;
			}

			// set the attribute value
			edgeNodes.setAttribute(key, value);
		}
	}

	/**
	 * get a value of the attribute of an edge given by two nodes (it creates it if
	 * it doesn't exist)
	 * 
	 * @param index1 - index of the first node.
	 * @param index2 - index of the second node.
	 * @param key    - the string key of the attribute of the edge
	 * @return the object value of the attribute of the edge
	 */
	public Object getAttributeEdge(int index1, int index2, String key) {

		Edge edgeNodes = (graph.getNode(index1)).getEdgeBetween(index2);

		if (edgeNodes == null) {
			System.err.println(
					"Error (getAttributeEdge) when getting an edge between node " + index1 + " and node " + index2);
			return null;
		}

		return edgeNodes.getAttribute(key);

	}

	/**
	 * Sets node's color in case of buying a product or changing the company
	 * (product).
	 * 
	 * @param ind - the index of the node.
	 * @param val - the current index of the company.
	 * @param tot - the total nr of companes.
	 */
	public void setNodeColor(int ind, int val, int tot) {

		Node n = graph.getNode(ind);
		// Colors vary between 0 and 1; we have to normalize the value: val/tot
		double tmp = (double) val / tot;
		n.setAttribute("ui.class", "company");
		n.setAttribute("ui.color", tmp);
	}

	/**
	 * Removes node's color in case of not buying anything.
	 * 
	 * @param ind - the index of the node.
	 */
	public void removeNodeColor(int ind) {

		Node n = graph.getNode(ind);
		// PREVIOUS IMPLEMENTATION
		// n.removeAttribute("ui.class");
		// Set to black
		n.setAttribute("ui.style", "fill-color: rgb(0, 0, 0);");
	}

	public void cleanGraph() {
		this.graph = null;
	}

	public double getAvgDegree() {
		return avgDegreeGraph;
	}

	public double getDensity() {
		return densityGraph;
	}

	public int getConnectedComponents() {
		ConnectedComponents cc = new ConnectedComponents();
		cc.init(this.graph);
		return cc.getConnectedComponentsCount();
	}

	/**
	 * Updates the old and the new destination properties status
	 * 
	 * @param socialNetwork        The social network
	 * @param currentPropertyIndex The current property index
	 * @param newPropertyIndex     The new property index
	 * @param newPropertyUsage     The new property usage
	 */
	public void flipProperties(int currentPropertyIndex, int newPropertyIndex, String newPropertyUsage) {
		int currentOwnerId = getOwnerFromNode(currentPropertyIndex);
		setUsageToNode(PropertyUse.VACANT.toString(), currentPropertyIndex);
		setOwnerToNode(Model.DEFAULT_OWNER, currentPropertyIndex);
		setUsageToNode(newPropertyUsage, newPropertyIndex);
		setOwnerToNode(currentOwnerId, newPropertyIndex);
	}

	/**
	 * Unlinks a property from the social network
	 * 
	 * @param currentPropertyIndex The current property index
	 */
	public void unlinkProperty(int currentPropertyIndex) {
		setUsageToNode(PropertyUse.BLOCKED.toString(), currentPropertyIndex);
		setOwnerToNode(Model.DEFAULT_OWNER, currentPropertyIndex);
		setBlockedStatusToNode(true, currentPropertyIndex);
	}

	/**
	 * Links a property to the social network
	 * 
	 * @param propertyIndex The property index
	 * @param newPropertyUsage The new property usage
	 * @param newPropertyOwnerId The new property owner id
	 */
	public void linkProperty(int propertyIndex, String newPropertyUsage, int newPropertyOwnerId) {
		setUsageToNode(newPropertyUsage, propertyIndex);
		setOwnerToNode(newPropertyOwnerId, propertyIndex);
		setBlockedStatusToNode(false, propertyIndex);
	}

	/**
	 * Changes a property to vacant
	 * 
	 * @param propertyIndex The property index
	 */
	public void changeToVacant(int propertyIndex) {
		setUsageToNode(PropertyUse.VACANT.toString(), propertyIndex);
		setOwnerToNode(Model.DEFAULT_OWNER, propertyIndex);
		setBlockedStatusToNode(false, propertyIndex);
	}

	///////////////////////////////////////////
	/// Methods related to the accommodations dynamics
	///////////////////////////////////////////

	/**
	 * Checks whether a property meets the satisfaction threshold defined in the
	 * model.
	 * 
	 * The method allows properties belonging to the same agent or not to be taken
	 * into account in the process of calculating the satisfaction level.
	 * 
	 * @param state             Model state
	 * @param considerSameOwner A boolean indicating if the same owner is considered
	 *                          during the calculation of the satisfaction level or
	 *                          not.
	 * @param nodeId            The node index in the social network
	 * @return True if the property satisfies (is below) the satisfaction threshold,
	 *         false otherwise.
	 */
	public boolean isSatisfied(SimState state, boolean considerSameOwner, int nodeId) {
		Model model = (Model) state;
		PropertyUse currentUse = this.getUsageFromNode(nodeId);
		PropertyUse differentUse = (currentUse == PropertyUse.LT) ? PropertyUse.ST : PropertyUse.LT;

		List<Integer> neighbors = returnNeighboringPropertyIdsOfNode(nodeId);
		if (neighbors.isEmpty())
			return false; // no neighbors to compare

		int differentUseCount = 0;
		int totalNeighbors = 0;

		for (Integer neighborId : neighbors) {
			if ((!considerSameOwner && getOwnerFromNode(neighborId) == nodeId)
					|| getBlockedStatusFromNode(neighborId)) {
				continue; // skip same-owner properties if not considering them
			}
			totalNeighbors++;
			if (getUsageFromNode(neighborId) == differentUse) {
				differentUseCount++;
			}
		}

		// Avoid division by zero if all neighbors were skipped
		if (totalNeighbors == 0)
			return false;

		float percDifferent = (float) differentUseCount / totalNeighbors;
		return percDifferent < model.getSatisfactionThreshold();
	}

	/**
	 * Calculates the number of neighbors with different use for a given property.
	 * 
	 * The method allows properties belonging to the same agent or not to be taken
	 * into account in the process of counting the neighbors with different use.
	 * 
	 * @param state             Model state
	 * @param considerSameOwner A boolean indicating if the same owner is considered
	 *                          during the calculation of the satisfaction level or
	 *                          not.
	 * @param originNodeId      The origin node index in the social network
	 * @param destinyNodeId     The destiny node index in the social network
	 * @return The number of neighbors with different use.
	 */
	public byte getDifferentUseNeighbors(SimState state, boolean considerSameOwner, int originNodeId, int destinyNodeId) {
		
		PropertyUse currenOrigintUse = this.getUsageFromNode(originNodeId);
		PropertyUse differentUse = (currenOrigintUse == PropertyUse.LT) ? PropertyUse.ST : PropertyUse.LT;

		List<Integer> neighbors = returnNeighboringPropertyIdsOfNode(destinyNodeId);
		if (neighbors.isEmpty())
			return 0; // no neighbors to compare

		byte differentUseCount = 0;

		for (Integer neighborId : neighbors) {
			if ((!considerSameOwner && getOwnerFromNode(neighborId) == destinyNodeId)) {
				continue; // skip same-owner properties if not considering them
			}
			if (getUsageFromNode(neighborId) == differentUse) {	
				differentUseCount++;
			}
		}
		return differentUseCount;
	}

	/**
	 * Calculates the different use pressure for a property.
	 * 
	 * @param destinyNodeId The destiny node index in the social network
	 * @param numDifferentUseNeighbors The number of neighbors with different use
	 * @return The percentage of neighbors with different use.
	 */
	public float calculateDifferentUsePressure(int destinyNodeId, byte numDifferentUseNeighbors) {
		int numNeighbors = returnNeighboringPropertyIdsOfNode(destinyNodeId).size();
		float percDifferent = (float) numDifferentUseNeighbors / numNeighbors;
		return percDifferent;
	}
}
