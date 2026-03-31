package ugr.research.util;
import java.io.IOException;

/**
 * Generates a square matrix with quadrants labeled from zero to numDistricts-1
 * 
 * @author jfrobles
 * @date 2025-12-09
 * @place Granada
 * 
 */
public class QuadrantMatrixGenerator extends MatrixGenerator{

    /**
     * Generates a square matrix with concentrics rings labeled from zero to numDistricts-1
     * 
     * @param size          size of the matrix (size x size)
     * @param numDistricts  number of districts/areas (ring)
     * @return  result matrix
     */
    public int[][] generateMatrix(int size, int numDistricts) {
        if (size <= 0 || numDistricts <= 0) {
            throw new IllegalArgumentException("size and numDistricts must be greather than 0");
        }

        int[][] matrix = new int[size][size];

        // Initialize all cells as "no quadrant"
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                matrix[r][c] = -1;
            }
        }

        

        if (numDistricts == 2) {
            // Special case: 2 quadrants -> vertical split with equal size blocks
            // Each quadrant has size rows and size/2 columns (integer division)
            int blockCols = size / 2; // both quadrants have the same number of columns

            // If size is odd, the last column will remain -1 (no quadrant)
            for (int r = 0; r < size; r++) {
                for (int c = 0; c < blockCols; c++) {
                    matrix[r][c] = 0; // left half
                }
                for (int c = blockCols; c < 2 * blockCols && c < size; c++) {
                    matrix[r][c] = 1; // right half
                }
            }
            return matrix;
        }

        // For other numbers of quadrants, create a grid rQ x cQ
        // Example: 4 -> 2x2, 6 -> 2x3, 9 -> 3x3, etc.
        int rQ = (int) Math.floor(Math.sqrt(numDistricts)); // size of quadrants
        if (rQ == 0) rQ = 1;
        int cQ = (int) Math.ceil((double) numDistricts / rQ); // columns of quadrants

        // Compute exact equal block size using integer division
        int blockRows = size / rQ;
        int blockCols = size / cQ;

        // If blockRows or blockCols is 0, we cannot create equal blocks
        if (blockRows == 0 || blockCols == 0) {
            throw new Error("Nothing to do, matrix is too small for that many equal quadrants");
        }

        // Fill only the part of the matrix that fits into the equal blocks
        for (int qr = 0; qr < rQ; qr++) {            // quadrant row
            for (int qc = 0; qc < cQ; qc++) {        // quadrant column
                int quadrantIndex = qr * cQ + qc;
                if (quadrantIndex >= numDistricts) {
                    // Do not create extra quadrants beyond the requested number
                    continue;
                }

                // Compute bounds for this quadrant
                int rowStart = qr * blockRows;
                int rowEnd = rowStart + blockRows;   // exclusive
                int colStart = qc * blockCols;
                int colEnd = colStart + blockCols;   // exclusive

                // Fill cells of this quadrant
                for (int r = rowStart; r < rowEnd && r < size; r++) {
                    for (int c = colStart; c < colEnd && c < size; c++) {
                        matrix[r][c] = quadrantIndex;
                    }
                }
            }
        }

        return matrix;
    }

    // Usage example: Generates a 70x70 matrix with 10 districts and stores it in "concentricMatrix.json"
    public static void main(String[] args) {
        int size = 32;
        int numDistricts = 4;
        int[][] matrix = new QuadrantMatrixGenerator().generateMatrix(size, numDistricts);

        try {
            saveMatrixAsJson(matrix, "quadrantMatrix.json");
            System.out.println("Concentric matrix generated and stored in QuadrantMatrix.json");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}