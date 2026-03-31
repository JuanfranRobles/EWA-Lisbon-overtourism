package ugr.research.util;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Implementation of the Hoshen-Kopelman algorithm for cluster labeling.
 * 
 * This implementation is based on the original @see <a href=
 * "https://en.wikipedia.org/wiki/Hoshen%E2%80%93Kopelman_algorithm">algorithm
 * by Hoshen and Kopelman (1974)</a> and has been adapted to work with 2D
 * lattices.
 * 
 * @author jfrobles
 * @date 2025/11/18
 * @place Granada
 */
public class HoshenKopelman {

    // ########################################################################
    // Variables
    // ########################################################################
    private Result result; // Result of the Hoshen-Kopelman algorithm
    private String inputFilePath = null; // Path to the input file
    private boolean outputFile = false; // Whether to output the result to a file
    private String outputFilePath = null; // Path to the output file
    private boolean verbose = false; // Whether to print verbose output
    private boolean considerAdjacency = false; // Whether to consider adjacency in the Hoshen-Kopelman algorithm
    private int[][] inputMatrix;

    // ########################################################################
    // Constructor
    // ########################################################################
    /**
     * Constructor for HoshenKopelman class.
     * 
     * @param inputFilePath  path to the input file
     * @param outputFilePath path to the output file
     * @param verbose        whether to print verbose output
     */
    public HoshenKopelman(String inputFilePath, String outputFilePath, boolean verbose, boolean considerAdjacency) {
        this.inputFilePath = inputFilePath;
        if (outputFilePath == null)
            this.outputFile = false;
        this.outputFilePath = outputFilePath;
        this.verbose = verbose;
    }

    /**
     * Constructor for HoshenKopelman class.
     * 
     * @param inputMatrix    input matrix
     * @param outputFilePath path to the output file
     * @param verbose        whether to print verbose output
     */
    public HoshenKopelman(int[][] inputMatrix, String outputFilePath, boolean verbose, boolean considerAdjacency) {
        this.inputMatrix = inputMatrix;
        this.outputFilePath = outputFilePath;
        if (outputFilePath == null)
            this.outputFile = false;
        this.verbose = verbose;
        this.considerAdjacency = considerAdjacency;
    }

    // ########################################################################
    // Auxiliary classes
    // ########################################################################

    /**
     * Union-Find data structure for efficient union and find operations.
     */
    private static class UnionFind {
        private int[] parent;
        private int[] rank;

        /**
         * Constructor for UnionFind data structure.
         * 
         * @param maxLabels maximum number of labels
         */
        public UnionFind(int maxLabels) {
            parent = new int[maxLabels + 1];
            rank = new int[maxLabels + 1];
            for (int i = 0; i < parent.length; i++)
                parent[i] = i;
        }

        /**
         * Find the root of the set containing x.
         * 
         * @param x element to find
         * @return root of the set containing x
         */
        public int find(int x) {
            if (parent[x] != x)
                parent[x] = find(parent[x]);
            return parent[x];
        }

        /**
         * Union the sets containing a and b.
         * 
         * @param a element to union
         * @param b element to union
         */
        public void union(int a, int b) {
            int ra = find(a);
            int rb = find(b);
            if (ra == rb)
                return;
            if (rank[ra] < rank[rb])
                parent[ra] = rb;
            else if (rank[ra] > rank[rb])
                parent[rb] = ra;
            else {
                parent[rb] = ra;
                rank[ra]++;
            }
        }
    }

    /**
     * Result of the Hoshen-Kopelman algorithm.
     */
    public static class Result {
        public final int[][] labels1; // Labels for the first value
        public final int[][] labels2; // Labels for the second value
        public final int[][] combined; // Combined labels

        public final int count1; // Number of clusters for the first value
        public final int count2; // Number of clusters for the second value

        public final Map<Integer, Integer> sizes1; // Sizes of clusters for the first value
        public final Map<Integer, Integer> sizes2; // Sizes of clusters for the second value
        public final Map<Integer, Integer> sizesCombined; // Sizes of combined clusters

        /**
         * Constructor for Result class.
         * 
         * @param l1   labels for the first value
         * @param l2   labels for the second value
         * @param comb combined labels
         * @param c1   number of clusters for the first value
         * @param c2   number of clusters for the second value
         * @param s1   sizes of clusters for the first value
         * @param s2   sizes of clusters for the second value
         * @param sc   sizes of combined clusters
         */
        public Result(int[][] l1, int[][] l2, int[][] comb, int c1, int c2, Map<Integer, Integer> s1,
                Map<Integer, Integer> s2, Map<Integer, Integer> sc) {
            labels1 = l1;
            labels2 = l2;
            combined = comb;
            count1 = c1;
            count2 = c2;
            sizes1 = s1;
            sizes2 = s2;
            sizesCombined = sc;
        }

        /**
         * Returns the sizes of the clusters.
         * 
         * @return sizes of the clusters
         */
        public Map<Integer, Integer> getClustersizes() {
            return this.sizesCombined;
        }
    }

    // ########################################################################
    // Methods/Functions
    // ########################################################################

    // --------------------------- Get/Set methods ---------------------------//
    /**
     * Returns the result of the Hoshen-Kopelman algorithm.
     * 
     * @return result of the Hoshen-Kopelman algorithm
     */
    public Result getResult() {
        return result;
    }

    /**
     * Sets the result of the Hoshen-Kopelman algorithm.
     * 
     * @param result result of the Hoshen-Kopelman algorithm
     */
    public void setResult(Result result) {
        this.result = result;
    }

    /**
     * Returns the path to the input file.
     * 
     * @return path to the input file
     */
    public String getInputFilePath() {
        return inputFilePath;
    }

    /**
     * Sets the path to the input file.
     * 
     * @param inputFilePath path to the input file
     */
    public void setInputFilePath(String inputFilePath) {
        this.inputFilePath = inputFilePath;
    }

    /**
     * Returns whether to write the output to a file.
     * 
     * @return whether to write the output to a file
     */
    public boolean isOutputFile() {
        return outputFile;
    }

    /**
     * Sets whether to write the output to a file.
     * 
     * @param outputFile whether to write the output to a file
     */
    public void setOutputFile(boolean outputFile) {
        this.outputFile = outputFile;
    }

    /**
     * Returns the path to the output file.
     * 
     * @return path to the output file
     */
    public String getOutputFilePath() {
        return outputFilePath;
    }

    /**
     * Sets the path to the output file.
     * 
     * @param outputFilePath path to the output file
     */
    public void setOutputFilePath(String outputFilePath) {
        this.outputFilePath = outputFilePath;
    }

    /**
     * Returns whether to print verbose output.
     * 
     * @return whether to print verbose output
     */
    public boolean isVerbose() {
        return verbose;
    }

    /**
     * Sets whether to print verbose output.
     * 
     * @param verbose whether to print verbose output
     */
    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }

    /**
     * Returns whether to consider adjacency.
     * 
     * @return whether to consider adjacency
     */
    public boolean getConsiderAdjacent() {
        return considerAdjacency;
    }

    /**
     * Sets whether to consider adjacency.
     * 
     * @param considerAdjacent whether to consider adjacency
     */
    public void setConsiderAdjacent(boolean considerAdjacent) {
        this.considerAdjacency = considerAdjacent;
    }

    /**
     * Returns the input matrix.
     * 
     * @return input matrix
     */
    public int[][] getInputMatrix() {
        return inputMatrix;
    }

    /**
     * Sets the input matrix.
     * 
     * @param inputMatrix input matrix
     */
    public void setInputMatrix(int[][] inputMatrix) {
        this.inputMatrix = inputMatrix;
    }

    /**
     * Reads a matrix from a file.
     * 
     * @param path path to the file
     * @return matrix read from the file
     * @throws IOException if an I/O error occurs
     */
    public static int[][] readMatrixFromFile(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        if (lines.isEmpty())
            return new int[0][0];

        // Determinar número de columnas en la primera línea (y validar)
        String[] first = lines.get(0).trim().split(";");
        int cols = first.length;
        int rows = lines.size();
        int[][] mat = new int[rows][cols];

        for (int r = 0; r < rows; r++) {
            String line = lines.get(r).trim();
            if (line.isEmpty()) {
                Arrays.fill(mat[r], 0);
                continue;
            }
            String[] parts = line.split(";");
            if (parts.length != cols) {
                throw new IOException("Número de columnas inconsistente en la línea " + (r + 1));
            }
            for (int c = 0; c < cols; c++) {
                String p = parts[c].trim();
                if (p.isEmpty())
                    mat[r][c] = 0;
                else
                    mat[r][c] = Integer.parseInt(p);
            }
        }
        return mat;
    }

    /**
     * Writes a matrix to a file.
     * 
     * @param mat  matrix to write
     * @param path path to the file
     * @throws IOException if an I/O error occurs
     */
    public static void writeMatrixToFile(int[][] mat, Path path) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(path)) {
            for (int[] row : mat) {
                StringBuilder sb = new StringBuilder();
                for (int j = 0; j < row.length; j++) {
                    if (j > 0)
                        sb.append(";");
                    sb.append(row[j]);
                }
                bw.write(sb.toString());
                bw.newLine();
            }
        }
    }

    /**
     * Applies the Hoshen-Kopelman algorithm to a matrix for a specific value.
     * 
     * @param mat   matrix to process
     * @param value value to process
     * @return matrix with labels
     */
    public int[][] hoshenKopelmanForValue(int[][] mat, int value) {
        int rows = mat.length;
        int cols = (rows > 0 ? mat[0].length : 0);
        int[][] labels = new int[rows][cols];

        int maxLabels = rows * cols;
        UnionFind uf = new UnionFind(maxLabels);
        int nextLabel = 1;

        // ----- FIRST PASS: label clusters ignoring wrap-around -----
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (mat[r][c] != value) {
                    labels[r][c] = 0;
                    continue;
                }

                // Only consider left and top neighbors
                Integer leftLabel = (c > 0 && mat[r][c - 1] == value) ? labels[r][c - 1] : null;
                Integer upLabel = (r > 0 && mat[r - 1][c] == value) ? labels[r - 1][c] : null;

                Integer bestLabel = null;
                if (leftLabel != null) bestLabel = leftLabel;
                if (upLabel != null && (bestLabel == null || upLabel < bestLabel)) bestLabel = upLabel;

                if (bestLabel == null) {
                    labels[r][c] = nextLabel++;
                } else {
                    labels[r][c] = bestLabel;
                    if (leftLabel != null && !leftLabel.equals(bestLabel)) uf.union(bestLabel, leftLabel);
                    if (upLabel != null && !upLabel.equals(bestLabel)) uf.union(bestLabel, upLabel);
                }
            }
        }

        // ----- HANDLE TOROIDAL CONNECTIONS -----
        if (this.getConsiderAdjacent()) {
            // Connect top row with bottom row
            for (int c = 0; c < cols; c++) {
                if (mat[0][c] == value && mat[rows - 1][c] == value) {
                    uf.union(labels[0][c], labels[rows - 1][c]);
                }
            }
            // Connect left column with right column
            for (int r = 0; r < rows; r++) {
                if (mat[r][0] == value && mat[r][cols - 1] == value) {
                    uf.union(labels[r][0], labels[r][cols - 1]);
                }
            }
        }

        // ----- SECOND PASS: compact labels -----
        Map<Integer, Integer> remap = new HashMap<>();
        int nextCompact = 1;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (labels[r][c] == 0) continue;
                int root = uf.find(labels[r][c]);
                Integer mapped = remap.get(root);
                if (mapped == null) {
                    mapped = nextCompact++;
                    remap.put(root, mapped);
                }
                labels[r][c] = mapped;
            }
        }

        return labels;
    }


    /**
     * Processes a matrix using the Hoshen-Kopelman algorithm.
     * 
     * @param mat matrix to process
     * @return result of the Hoshen-Kopelman algorithm
     */
    public Result processMatrix(int[][] mat) {

        // Run HK separately for ST (1) and LT (2)
        int[][] labels1 = hoshenKopelmanForValue(mat, 1);
        int[][] labels2 = hoshenKopelmanForValue(mat, 2);

        int rows = mat.length;
        int cols = (rows > 0 ? mat[0].length : 0);

        // Compute maximum labels in each layer
        int max1 = 0, max2 = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (labels1[r][c] > max1) max1 = labels1[r][c];
                if (labels2[r][c] > max2) max2 = labels2[r][c];
            }
        }

        // Build combined labelled matrix
        int[][] combined = new int[rows][cols];
        int offset = max1;   // ST labels go first, LT labels are offset

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (labels1[r][c] != 0) {
                    combined[r][c] = labels1[r][c];
                } else if (labels2[r][c] != 0) {
                    combined[r][c] = labels2[r][c] + offset;
                }
            }
        }

        // Cluster size maps
        Map<Integer, Integer> sizes1 = countClusterSizes(labels1);
        Map<Integer, Integer> sizes2 = countClusterSizes(labels2);
        Map<Integer, Integer> sizesComb = countClusterSizes(combined);

        return new Result(labels1, labels2, combined, max1, max2, sizes1, sizes2, sizesComb);
    }


    /**
     * Counts the sizes of the clusters in a matrix.
     * 
     * @param labels matrix with labels
     * @return map of cluster sizes
     */
    public static Map<Integer, Integer> countClusterSizes(int[][] labels) {
        Map<Integer, Integer> map = new HashMap<>();
        for (int[] row : labels) {
            for (int v : row) {
                if (v == 0)
                    continue;
                map.put(v, map.getOrDefault(v, 0) + 1);
            }
        }
        return map;
    }

    /**
     * Runs the Hoshen-Kopelman algorithm on the input matrix.
     */
    public void runHoshenKopelman() {
        String inputFilePath = this.getInputFilePath();
        if (this.getInputMatrix() == null && inputFilePath == null) {
            throw new IllegalArgumentException("Input matrix or file path is null");
        } else if (inputFilePath != null) {
            try {
                Path input = Paths.get(inputFilePath);
                this.setInputMatrix(readMatrixFromFile(input));
            } catch (IOException e) {
                throw new IllegalArgumentException("Input file path is invalid");
            }
        }
        // Run the Hoshen-Kopelman algorithm
        this.setResult(processMatrix(this.getInputMatrix()));
        if (verbose) {
            this.printResult();
        }
        if (outputFilePath != null) {
            try {
                Path output = Paths.get(outputFilePath);
                writeMatrixToFile(this.getResult().combined, output);
            } catch (IOException e) {
                throw new IllegalArgumentException("Output file path is invalid");
            }
        }
    }

    /**
     * Prints the result of the Hoshen-Kopelman algorithm.
     */
    public void printResult() {
        if (this.getResult() == null) {
            throw new IllegalArgumentException("Result is null");
        }
        Result res = this.getResult();
        System.out.println("Components of ST: " + res.count1);
        System.out.println("Components of LT: " + res.count2);
        System.out.println("\nSizes of ST clusters:");
        res.sizes1.forEach((k, v) -> System.out.println("Label " + k + " -> " + v));
        System.out.println("\nSizes of LT clusters:");
        res.sizes2.forEach((k, v) -> System.out.println("Label " + k + " -> " + v));
        System.out.println("\nSizes of combined clusters:");
        res.sizesCombined.forEach((k, v) -> System.out.println("Etiqueta " + k + " -> " + v));
    }

    public static void main(String[] args) {
        String inputFilePath = "./logs/latticeFiles/2Dlattice_null_1500.0.txt";
        String outputFilePath = "./logs/latticeFiles/2Dlattice_null_1500.HK.txt";
        HoshenKopelman hk = new HoshenKopelman(inputFilePath, outputFilePath, true, true);
        hk.runHoshenKopelman();
    }
}