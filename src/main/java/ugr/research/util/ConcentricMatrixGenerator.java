package ugr.research.util;
import java.io.IOException;

/**
 * Generates a concentric matrix with quadrants labeled from zero to numDistricts-1
 * 
 * @author jfrobles
 * @date 2025-12-05
 * @place Granada
 * 
 */
public class ConcentricMatrixGenerator extends MatrixGenerator {

    /**
     * Generates a square matrix with concentrics rings labeled from zero to numDistricts-1
     * 
     * @param size          size of the matrix (size x size)
     * @param numDistricts  number of districts/areas (ring)
     * @return  result matrix
     */
    public int[][] generateMatrix(int size, int numDistricts) {
        if (size <= 0 || numDistricts <= 0) {
            throw new IllegalArgumentException("size y numDistricts deben ser > 0");
        }

        int[][] matrix = new int[size][size];

        // Maximum number of layers from the border to the center
        int maxLayer = size / 2; // most internal layer (0-based)
        if (maxLayer == 0) {
            maxLayer = 1;
        }

        // Factor to map layers -> districts/areas (0 .. numDistricts-1)
        double scale = (double) numDistricts / (double) maxLayer;

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                int layer = Math.min(
                        Math.min(r, c),
                        Math.min(size - 1 - r, size - 1 - c)
                );
                // Layer 0 is the outermost layer; invert it so that the center has the label 0.
                int invertedLayer = maxLayer - 1 - layer;
                int district = (int) Math.floor(invertedLayer * scale);
                if (district < 0) district = 0;
                if (district >= numDistricts) district = numDistricts - 1;
                matrix[r][c] = district;
            }
        }

        return matrix;
    }

    // Usage example: Generates a 70x70 matrix with 10 districts and stores it in "concentricMatrix.json"
    public static void main(String[] args) {
        int size = 70;
        int numDistricts = 6;
        int[][] matrix = new ConcentricMatrixGenerator().generateMatrix(size, numDistricts);

        try {
            saveMatrixAsJson(matrix, "concentricMatrix_6districts_4900cells.json");
            System.out.println("Concentric matrix generated and stored in concentricMatrix.json");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}