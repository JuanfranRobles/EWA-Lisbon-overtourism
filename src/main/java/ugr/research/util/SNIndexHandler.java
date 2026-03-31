package ugr.research.util;

import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;
import org.graphstream.graph.Graph;
import org.graphstream.ui.graphicGraph.GraphPosLengthUtils;

import ugr.research.socialnetwork.LatticeGraphStreamer;

/**
 * This class manages the indices of the nodes in the social network according
 * to their status in the grid matrix that represents the city map used in this
 * study.
 * 
 * This class manages the indices of the nodes in the social network according
 * to their status in the grid matrix that represents the city map used in this
 * study.
 * 
 * - Nodes whose positions correspond to grid cells with a value of -1 are
 * treated as blocked.
 * 
 * - Nodes whose positions correspond to grid cells with positive values are
 * treated as unblocked and are assigned to the district associated with that
 * grid value.
 * 
 * @author jfrobles
 * @date 2025/11/27
 * @place Granada
 */
public class SNIndexHandler {

    // ########################################################################
    // Variables
    // ########################################################################

    private IntArrayList blockedIndexes; // Contain the indexes of the blocked nodes
    private IntArrayList[] indexesByDistrict; // Contain the indexes of the available nodes by district
    private static final int BLOCKED_VALUE = -1; // Value of a blocked position in the grid
    private static final int DEFAULT_BLOCKED_NODE_DISTRICT = BLOCKED_VALUE; // Default district for blocked nodes

    // ########################################################################
    // Constructors
    // ########################################################################

    public SNIndexHandler(int nrDistricts) {
        this.blockedIndexes = new IntArrayList();
        this.indexesByDistrict = new IntArrayList[nrDistricts];
        for (int i = 0; i < nrDistricts; i++) {
            this.indexesByDistrict[i] = new IntArrayList();
        }
    }

    // ########################################################################
    // Getters and Setters
    // ########################################################################

    public IntArrayList getBlockedIndexes() {
        return blockedIndexes;
    }

    public IntArrayList[] getIndexesByDistrict() {
        return indexesByDistrict;
    }

    public IntArrayList getIndexesOfDistrict(int districtId) {
        return indexesByDistrict[districtId];
    }

    public void addBlockedIndex(int index) {
        this.blockedIndexes.add(index);
    }

    public void addIndexByDistrict(int district, int index) {
        this.indexesByDistrict[district].add(index);
    }

    /**
     * Initialize the distribution of the indexes of the nodes in the social
     * network according to their status in the grid matrix.
     * 
     * @param socialNetwork 
     * @param grid
     */
    public void initializeIndexesDistribution(LatticeGraphStreamer socialNetwork, int[][] grid) {
        int numNodes = socialNetwork.getGraph().getNodeCount();
        Graph graph = socialNetwork.getGraph();
        // Loop over the social network nodes, get their position and check the status
        // corresponding to that position in the grid. Then add the node identifier to
        // the appropiate list.
        for (int i = 0; i < numNodes; i++) {
            double pos[] = new double[3];
            GraphPosLengthUtils.nodePosition(graph.getNode(i), pos);
            int cellInfo = grid[(int) pos[0]][(int) pos[1]];

            if (cellInfo == BLOCKED_VALUE) {
                // Set the blocked status in a SN attribute
                socialNetwork.setBlockedStatusToNode(true, i);
                addBlockedIndex(i);
                socialNetwork.setDistrictToNode(DEFAULT_BLOCKED_NODE_DISTRICT, i);
            } else {
                socialNetwork.setBlockedStatusToNode(false, i);
                addIndexByDistrict(cellInfo, i);
            }
        }
    }

    /**
     * Initialize the distribution of the indexes of the nodes in the social
     * network
     * 
     * @param socialNetwork 
     */
    public void initializeIndexesDistribution(LatticeGraphStreamer socialNetwork) {
        int numNodes = socialNetwork.getGraph().getNodeCount();
        Graph graph = socialNetwork.getGraph();
        // Loop over the social network nodes, get their position and check the status
        // corresponding to that position in the grid. Then add the node identifier to
        // the appropiate list.
        for (int i = 0; i < numNodes; i++) {
            double pos[] = new double[3];
            GraphPosLengthUtils.nodePosition(graph.getNode(i), pos);
            addIndexByDistrict(0, i);
        }
    }

    /**
     * Returns the total number of available indexes (nodes or cells) for all the districts.
     * @return 
     */
    public int getTotalAvailableIndexes() {
        int total = 0;
        for (int i = 0; i < this.indexesByDistrict.length; i++) {
            total += this.indexesByDistrict[i].size();       
        }
        return total;
    }

    public void printIndexesDistribution()  {
        System.out.println("Blocked indexes: " + blockedIndexes.toString());
        System.out.println("Available indexes by district: ");
        for (int i = 0; i < indexesByDistrict.length; i++) {
            System.out.println("District " + i + ": " + indexesByDistrict[i].toString());
        }
    }
}
