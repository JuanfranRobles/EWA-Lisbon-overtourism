package ugr.research.util;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;

import ugr.research.model.Model.PropertyUse;
import ugr.research.socialnetwork.LatticeGraphStreamer;

public class Metrics {

    // ########################################################################
    // Variables
    // ########################################################################
    private float segregationCoefficient;
    private float interfaceDensity;
    private float shannonEntropy;
    private float minDispersion;
    private float giniIndex;

    // Static variables
    private static final int SEGREGATION_COEFFICIENT_NUMERATOR = 2;

    // ########################################################################
    // Constructors
    // ########################################################################
    public Metrics() {
    }

    // ########################################################################
    // Methods
    // ########################################################################
    /**
     * Calculates the segregation coefficient metric value.
     * 
     * @param neighborhoodMatrix the neighborhood matrix
     * @param housingDensity     the housing density
     * @param considerAdjacency  if true, the adjacency will be considered in the
     *                           Hoshen-Kopelman algorithm
     * @param verbose            if true, the method will print verbose output
     */
    public void calculateSegregationCoefficient(int[][] neighborhoodMatrix, float housingDensity,
            boolean considerAdjacency, boolean verbose) {
        HoshenKopelman hk = new HoshenKopelman(neighborhoodMatrix, null, verbose, considerAdjacency);
        hk.runHoshenKopelman();
        Map<Integer, Integer> clusterSizes = hk.getResult().getClustersizes();
        float sum = 0.0f;
        // Loop over the clusters
        for (Integer cluster : clusterSizes.keySet()) {
            sum += Math.pow(clusterSizes.get(cluster), 2);
        }
        float numAgents = (float) Math.pow(neighborhoodMatrix.length, 2) * housingDensity;
        segregationCoefficient = (float) (SEGREGATION_COEFFICIENT_NUMERATOR / Math.pow(numAgents, 2)) * sum;
    }

    /**
     * Convert agent type to sigma: 0 -> vacant (σ = 0) 1 -> ST (σ = +1) 2 -> LT (σ
     * = -1)
     */
    private static int sigmaFromType(PropertyUse use) {
        return switch (use) {
        case ST -> +1; // ST
        case LT -> -1; // LT
        default -> 0; // vacant
        };
    }

    /**
     * Calculates the @see <a href=
     * "https://iopscience.iop.org/article/10.1088/1742-5468/2008/07/L07002">interface
     * density</a> metric value.
     * 
     * @param socialNetwork        the social network
     * @param properties           the list of properties
     * @param occupiedPropsIndexes the list of indexes of occupied properties
     * @param verbose              if true, the method will print verbose output
     */
    public void calculateInterfaceDensity(LatticeGraphStreamer socialNetwork, IntArrayList occupiedPropsIndexes, boolean verbose) {
        int indexNode = -1;
        float rhoSum = 0.0f;
        int occupierPropsCount = occupiedPropsIndexes.size();
        if (occupierPropsCount == 0)
            interfaceDensity = 0.0f;
        else {
            for (int i = 0; i < occupiedPropsIndexes.size(); i++) {
                indexNode = occupiedPropsIndexes.get(i);
                int sigmaProperty = sigmaFromType(socialNetwork.getUsageFromNode(indexNode));
                List<Integer> neighbors = socialNetwork.returnNeighboringPropertyIdsOfNode(indexNode);
                int sumSigmaNeighbors = 0;
                int sumSigmaNeighbors_sq = 0;
                for (Integer neighborIndex : neighbors) {
                    int sigmaNeighbor = sigmaFromType(socialNetwork.getUsageFromNode(neighborIndex));
                    if (sigmaNeighbor == 0)
                        continue; // ignore vacant neighbors
                    sumSigmaNeighbors += sigmaNeighbor;
                    sumSigmaNeighbors_sq += sigmaNeighbor * sigmaNeighbor; // Always 1 for ST and LT
                }
                // Surrounded only by empty sites → sigmaProperty = 0
                if (sumSigmaNeighbors_sq == 0)
                    continue;

                float rho_j = 0.5f * (1.0f - sigmaProperty * (float) (sumSigmaNeighbors / sumSigmaNeighbors_sq));
                rhoSum += rho_j;

            }
            interfaceDensity = rhoSum / (float) occupierPropsCount;
        }
    }

    /**
     * Calculates the @see <a href=
     * "https://www.sciencedirect.com/science/article/pii/S2307410823000433">Shannon
     * entropy</a> metric value.
     */
    public void calculateShannonEntropy(int nrST, int nrLT, int totalProperties, boolean considerVacant, boolean verbose) {
        float percST = (float) nrST / totalProperties;
        float percLT = (float) nrLT / totalProperties;
        float percVacant = considerVacant ? (float) (totalProperties - nrST - nrLT) / totalProperties : 0.0f;
        float pST = (float) (percST * Math.log(percST));
        float pLT = (float) (percLT * Math.log(percLT));
        float pVacant = considerVacant ? (float) (percVacant * Math.log(percVacant)) : 0.0f;
        
        shannonEntropy = -1.0f * (pST + pLT + pVacant);

        if (verbose) {
            System.out.println("Perc ST: " + percST);
            System.out.println("Perc LT: " + percLT);
            System.out.println("Perc Vacant: " + percVacant);
            System.out.println("pST: " + pST);
            System.out.println("pLT: " + pLT);
            System.out.println("pVacant: " + pVacant);
            System.out.println("Shannon entropy: " + shannonEntropy);
        }
    }

    /**
     * Calculates the minimum LT dispersion metric value.
     * 
     * @param minDispersionByDistrict
     * 
     */
    public void calculateMinLTDispersion(float[] minDispersionByDistrict) {
        int nrDistricts = minDispersionByDistrict.length;
        float optimalDispersion = (float) 1 / nrDistricts;
        float minDispersionValue = 0.0f;
        for (int d = 0; d < minDispersionByDistrict.length; d++) {
            minDispersionValue += Math.abs(minDispersionByDistrict[d] - optimalDispersion);
        }
        this.minDispersion = (float) minDispersionValue;
    }

    /**
     * Calculates the Gini index metric value.
     * 
     * @param proportions the array of proportions.
     */
    public void calculateGiniIndex(float[] proportions) {
        
        int n = proportions.length;
        if (n == 0) {
            giniIndex = 0f;
            return;
        }

        // Normalize to sum = 1 for safety
        float sum = 0f;
        for (float v : proportions) {
            if (v < 0f) {
                throw new IllegalArgumentException("Values must be non-negative");
            }
            sum += v;
        }
        if (sum == 0f) {
            giniIndex = 0f;
            return;
        }

        float[] x = new float[n];
        for (int i = 0; i < n; i++) {
            x[i] = proportions[i] / sum;
        }

        // Sort ascending
        Arrays.sort(x);

        // Cumulative and weighted cumulative sums
        float cumulative = 0f;
        float weightedCumulative = 0f;
        for (int i = 0; i < n; i++) {
            cumulative += x[i];
            weightedCumulative += cumulative;
        }

        // Lorenz curve area approximation
        float areaLorenz = (weightedCumulative / (n * 1f)) - (0.5f / n);

        // Gini coefficient: G = 1 - 2 * area(Lorenz)
        giniIndex = 1f - 2f * areaLorenz;
    }

    // Standard Gini formula from positive values
    public static float giniFromValues(float[] values) {
        int n = values.length;
        if (n == 0) return 0f;

        // Copy and sort ascending
        float[] x = values.clone();
        Arrays.sort(x);

        // Sum of all values
        float sum = 0f;
        for (float v : x) {
            sum += v;
        }
        if (sum == 0f) return 0f;

        // Cumulative and weighted cumulative sums
        float cumulative = 0f;
        float weightedCumulative = 0f;
        for (int i = 0; i < n; i++) {
            cumulative += x[i];
            weightedCumulative += cumulative;
        }

        // Lorenz curve area approximation
        // areaLorenz = (weightedCumulative / (n * sum)) - 0.5 / n
        float areaLorenz = (weightedCumulative / (n * sum)) - (0.5f / n);

        // Gini coefficient: G = 1 - 2 * area(Lorenz)
        float gini = 1f - 2f * areaLorenz;

        return gini;
    }

    /**
	 * Calculates the minimum LT dispersion metric value for a district.
	 */
	public float calculateMinLTDispersionForDistrict(int districLTs, int totalLTs) {
		return (float) districLTs / totalLTs;
	}

    // --------------------------- Get/Set methods ---------------------------//
    /**
     * Returns the segregation coefficient metric value.
     * 
     * @return segregation coefficient value.
     */
    public float getSegregationCoefficient() {
        return segregationCoefficient;
    }

    /**
     * Returns the interface density metric value.
     * 
     * @return interface density value.
     */
    public float getInterfaceDensity() {
        return interfaceDensity;
    }

    /**
     * Returns the Shannon entropy value. 
     * 
     * @return Shannon entropy value.
     */
    public float getShannonEntropy() {
        return this.shannonEntropy;
    }

    /**
     * Returns the minimum LT dispersion metric value.
     * 
     * @return minimum LT dispersion value.
     */
    public float getMinLTDispersion() {
        return this.minDispersion;
    }

    /**
     * Returns the Gini index metric value.
     * 
     * @return Gini index value.
     */
    public float getGiniIndex() {
        return this.giniIndex;
    }

}
