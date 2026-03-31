package ugr.research.util;

import java.io.FileWriter;
import java.io.IOException;

public abstract class MatrixGenerator {
    /**
     * Generates a square matrix
     * 
     * @param size          size of the matrix (size x size)
     * @param numDistricts  number of districts/areas (ring)
     * @return  result matrix
     */
    public abstract int[][] generateMatrix(int size, int numDistricts);

    /**
     * Stores a matrix in a JSON file
     * 
     * @param matrix        matrix to store
     * @param filePath      output file path
     * @throws IOException  input/output exception
     */
    public static void saveMatrixAsJson(int[][] matrix, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("[\n");
            for (int i = 0; i < matrix.length; i++) {
                writer.write("  [");
                for (int j = 0; j < matrix[i].length; j++) {
                    writer.write(String.valueOf(matrix[i][j]));
                    if (j < matrix[i].length - 1) {
                        writer.write(", ");
                    }
                }
                writer.write("]");
                if (i < matrix.length - 1) {
                    writer.write(",\n");
                } else {
                    writer.write("\n");
                }
            }
            writer.write("]\n");
        }
    }
}
