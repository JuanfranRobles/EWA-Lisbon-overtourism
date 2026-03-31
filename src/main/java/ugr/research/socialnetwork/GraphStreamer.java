package ugr.research.socialnetwork;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.TreeMap;

import ugr.research.model.ModelParameters;

import org.graphstream.algorithm.Toolkit;
import org.graphstream.graph.Edge;
import org.graphstream.graph.Graph;
import org.graphstream.graph.Node;
import org.graphstream.graph.implementations.Graphs;
import org.graphstream.graph.implementations.SingleGraph;
import org.graphstream.algorithm.ConnectedComponents;

import ec.util.MersenneTwisterFast;

/**
 * Incorporates a social network graph from the GraphStream framework.
 * 
 * CREATE A WRAPPER JUST FOR STATIC NETWORK... REMOVE ALL THE SF/RANDOM WITH A GENERATOR
 * OFFLINE, CREATE DSG FILES FOR SF, RANDOM, REGULAR (1000 NODES) AND A REAL-WORLD
 * 
 * @author mchica
 * 
 */


public class GraphStreamer {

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
	public GraphStreamer(ModelParameters params) {
		graph = new SingleGraph("SNFromFile");
		graph.setAttribute("ui.antialias");
		graph.setAttribute("stylesheet", "graph {padding : 20px;}" 
				+ "node {fill-mode: dyn-plain; fill-color: black;}"
				+ "node.company "
				+ "{fill-mode: dyn-plain; fill-color: red, green, blue;}");
	}

	/** 
	 * with this function we copy the initial network read from a file
	 * in order not to have edges removed and added
	 * 
	 * @param params
	 */
	public void setGraph (ModelParameters params) {

		graph.clear();
		
		Graphs.mergeIn(graph, params.getGraph());		
		
		this.avgDegreeGraph = Toolkit.averageDegree(graph);
		this.densityGraph = Toolkit.density(graph);
		
		// while read we create a hash map with the neighbours
		this.mapNeighbours = new TreeMap <Integer, ArrayList<Integer>> ();

		for (int i = 0; i < graph.getNodeCount(); i++) {

			// get neighbours of the i-th node
			ArrayList<Integer> neighbors = getNeighborsOfNodeFromGS(i);			
			this.mapNeighbours.put(i, neighbors);						
		}	
	}
	
		
	// ########################################################################	
	// Methods/Functions
	// ########################################################################
	
	
	public Graph getGraph() {
		return graph;
	}

	public void setGraph(Graph graph) {
		this.graph = graph;
	}

	/**
	 * to free the object of the graph and all their structures we unset the graph�
	 * 
	 */
	public void removeGraph() {
		this.graph = null;
	}

	/**
	 * e. 
	 * @param ind - index of the node.
	 * @return - the neighbors in the ArrayList.
	 */
	public ArrayList<Integer> getNeighborsOfNode(int ind) {
						
		return this.mapNeighbours.get(ind);
			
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
	 * set a value to the attribute of an edge given by two nodes
	 * (it creates it if it doesn't exist)
	 * 
	 * @param ind1 - index of the first node.
	 * @param ind2 - index of the second node.
	 * @param key - the string key of the attribute of the edge
	 * @param value - the object value to be set for the attribute of the edge
	 */
	public void setAttributeEdge(int ind1, int ind2, String key, Object value ) {
		
		Edge edgeNodes = (graph.getNode(ind1)).getEdgeBetween(ind2);
		
		if (edgeNodes == null) {
			System.err.println("Error (setAttributeEdge) when getting an edge between node "+
						ind1 + " and node " + ind2);
			return;
		}
		
		edgeNodes.setAttribute(key, value);		
	}
	
	/**
	 * set the same value to the attributes of the edges
	 * of all the neighbors of the given node
	 * (it creates it if it doesn't exist)
	 * 
	 * @param ind - index of the first node.
	 * @param key - the string key of the attribute of the edges
	 * @param value - the object value to be set for the attribute of the edges
	 */
	public void setAttributeEdgeAllNeighbours(int ind, String key, Object value ) {
				
		Iterator<Node> it = graph.getNode(ind).neighborNodes().iterator();
		
		while(it.hasNext()) {
			
			// get the edge 
			int indNeighbor = it.next().getIndex();			
			Edge edgeNodes = graph.getNode(ind).getEdgeBetween(indNeighbor);
			
			if (edgeNodes == null) {
				System.err.println("Error (setAttributeEdgeAllNeighbours) when getting an "
						+ "edge between node " +	ind + " and node " + indNeighbor);
				return;
			}
			
			// set the attribute value
			edgeNodes.setAttribute(key, value);								
		}		
	}
	

	/**
	 * get a value of the attribute of an edge given by two nodes
	 * (it creates it if it doesn't exist)
	 * 
	 * @param ind1 - index of the first node.
	 * @param ind2 - index of the second node.
	 * @param key - the string key of the attribute of the edge
	 * @return the object value of the attribute of the edge
	 */
	public Object getAttributeEdge(int ind1, int ind2, String key) {

		Edge edgeNodes = (graph.getNode(ind1)).getEdgeBetween(ind2);
		
		if (edgeNodes == null) {
			System.err.println("Error (getAttributeEdge) when getting an edge between node "+
						ind1 + " and node " + ind2);
			return null;
		}
		
		return edgeNodes.getAttribute(key);	
	}		
	
	
	/**
	 * This function add a new edge with another node which has no previous edge with ind
	 * 
	 * @param ind - index of the source node.
	 * @return the id of the target node for the new edge. 
	 * 			Return -1 if not created (already has all the possible edges)
	 */
	public int addNewNeighborForNode(int ind, MersenneTwisterFast random) {
		
		if (graph.getNode(ind).getOutDegree() == (graph.getNodeCount() - 1)) {
			// the node has edges with all the remaining nodes
			return -1;
		}
		
		// at random, get a new node to be connected. It cannot be already connected
		// or be the node itself
		int node2Connect = random.nextInt(graph.getNodeCount());
		
		while (graph.getNode(ind).hasEdgeBetween(node2Connect) || (node2Connect == ind)) {
			node2Connect = random.nextInt(graph.getNodeCount());
		}
		
		// till that point we have to nodes to link (it is not efficient but works...)
		
		String idEdge = String.valueOf(ind) + "_" + String.valueOf(node2Connect);
		graph.addEdge(idEdge, ind, node2Connect, false);

		return node2Connect;
	} 
	
	/**
	 *  Remove an edge between the source node given by ind and one of its neighbors at random
	 * @param ind - index of the node.
	 * @return the other node of the removed edge. Returns -1 if not removed (no edges before)
	 */
	public int removeNeighborForNode(int ind, MersenneTwisterFast random) {
		
		if (graph.getNode(ind).getOutDegree() == 0) {
			// the node has no edges so we cannot remove anything
			return -1;
		}
		
		ArrayList<Integer> neighbors = getNeighborsOfNode(ind);
				
		int randomPos = random.nextInt(neighbors.size());
		
		int node2Disconnect = neighbors.get(randomPos);
		
		graph.removeEdge(ind, node2Disconnect);
		
		return node2Disconnect;
	} 
	
	/**
	 * Sets node's color in case of buying a product 
	 * or changing the company (product).
	 * @param ind - the index of the node.
	 * @param val - the current index of the company.
	 * @param tot - the total nr of companes.
	 */
	public void setNodeColor(int ind, int val, int tot) {
		
		Node n = graph.getNode(ind);
		// Colors vary between 0 and 1; we have to normalize the value: val/tot
		double tmp = (double) val/tot;
		n.setAttribute("ui.class", "company");
		n.setAttribute("ui.color", tmp );
	}

	/**
	 * Removes node's color in case of not buying anything.
	 * @param ind - the index of the node.
	 */
	public void removeNodeColor(int ind) {
		
		Node n = graph.getNode(ind);
		// PREVIOUS IMPLEMENTATION
		//n.removeAttribute("ui.class");
		// Set to black
		n.setAttribute("ui.style", "fill-color: rgb(0, 0, 0);");
	}
	
	public void cleanGraph () {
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
	
}
