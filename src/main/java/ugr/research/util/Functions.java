package ugr.research.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.apache.commons.math.linear.ArrayRealVector;
import org.apache.commons.math.linear.RealVector;
import org.eclipse.collections.impl.list.mutable.primitive.FloatArrayList;
import org.eclipse.collections.impl.list.mutable.primitive.IntArrayList;

import com.google.gson.Gson;

import ec.util.MersenneTwisterFast;
import ugr.research.beans.ModelData;

/**
 * Function class contains support and utility functions used on several
 * segments of the code.
 */
public class Functions {

	// Include zero when generating random value from 0 to 1
	public static final boolean INCLUDE_ZERO = true;
	// Include one when generating random value from 0 to 1
	public static final boolean INCLUDE_ONE = true;
	/**
	 * Used for some methods that offers scaling. This constant represent the
	 * willing for not modifying the values.
	 */
	public static final double IDENTITY_SCALE = 1.0;

	/**
	 * The precision value used for comparing double values.
	 */
	public static final double DOUBLE_EQUALS_DELTA = 0.01;

	/**
	 * The goal value that the elements to be normalized should satisfy.
	 */
	public static final double TOTAL_AMOUNT_NORMALIZABLE_VALUE = 1.0;

	/**
	 * The minimum value for economic effort.
	 */
	public static final double MIN_ECONOMIC_EFFORT = 0.0;
	/**
	 * The maximum value for economic effort.
	 */
	public static final double MAX_ECONOMIC_EFFORT = 1.0;

	/**
	 * Applies a normal distribution centered on "value" with the given standard
	 * deviation.
	 * 
	 * @param mean        the value used as mean for the distribution.
	 * @param gaussian    the value used for a standard deviation of one.
	 * @param stDeviation the value used for standard deviation.
	 * @return
	 */
	public static double nextGaussianValueRestricted(double mean, double gaussian, double stDeviation) {
		if (gaussian == 0.0) {
			return mean;
		} else {
			double value = gaussian * stDeviation + mean;
			if (value < MIN_ECONOMIC_EFFORT) {
				value = MIN_ECONOMIC_EFFORT;
			} else if (value > MAX_ECONOMIC_EFFORT) {
				value = MAX_ECONOMIC_EFFORT;
			}
			return value;
		}
	}

	/**
	 * Returns a value between the given mean and standard deviation, normally
	 * distributed.
	 * 
	 * @param mean        the value used as mean for the distribution.
	 * @param gaussian    the value used for a standard deviation of one.
	 * @param stDeviation the value used for standard deviation.
	 * @return the next value from the normal distribution.
	 */
	public static double nextGaussianValue(double mean, double gaussian, double stDeviation) {
		if (gaussian == 0.0) {
			return mean;
		} else {
			double value = gaussian * stDeviation + mean;
			return value;
		}
	}

	/**
	 * Returns numbers between -1 and 1, normally distributed with 0 as its mean.
	 * [KT] Keep in mind that dividing by 3, the stdev is 0.333.
	 * 
	 * @param randomizer.
	 * @return the next value from the normal distribution.
	 */
	public static double nextGaussian(MersenneTwisterFast randomizer) {
		double gaussian;

		do {
			gaussian = randomizer.nextGaussian() / 3.0;
		} while (gaussian > 1.0 || gaussian < -1.0);

		return gaussian;
	}

	/**
	 * Calculates the migration probabilities from the attractions array.
	 * 
	 * @param attractions Array of attractions.
	 * @return Array of migration probabilities.
	 */
	public static float[] calculateMigrationProbabilities(FloatArrayList attractions, FloatArrayList preferences) {
		float sum = 0.0f;
		float[] numerators = new float[attractions.size()];
		for (int i = 0; i < attractions.size(); i++) {
			numerators[i] = (float) Math.pow(attractions.get(i), preferences.get(i));
			sum += numerators[i];
		}
		float[] probabilities = new float[attractions.size()];
		float equalValue = 1f / attractions.size();
		for (int i = 0; i < attractions.size(); i++) {
			probabilities[i] = sum > 0 ? numerators[i] / sum : equalValue;
		}
		return probabilities;
	}

	/**
	 * Random Weighted Selection (like tournament selection in GA)
	 * 
	 * @param ProbVec - the vector of probability weights.
	 * @param r       - the random value.
	 * @return - the position selected at random
	 */
	public static int randomWeightedSelection(float ProbVec[], double r) {
		// Variables
		final double NOTCONSIDERED = 0.000;
		double totalWeight = 0;
		int VecLength = ProbVec.length;
		double randValue;

		// Calculate total weight
		for (int i = 0; i < VecLength; i++) {
			totalWeight += ProbVec[i];
		}

		randValue = r * totalWeight;

		// Select the output
		for (int i = 0; i < VecLength; i++) {
			if (randValue < ProbVec[i]) {
				if (ProbVec[i] == NOTCONSIDERED) {
					System.err.println("Node connection prob. is: " + ProbVec[i] + " randValue is: " + randValue);
				}
				return i;
			}
			randValue = randValue - ProbVec[i];
		}

		return (VecLength - 1);
	}

	/**
	 * Reduces the decimal digits of a float value to two.
	 * 
	 * @param val
	 * @return
	 */
	public static float setTwoDecimalDigits(float val) {
		DecimalFormat df = (DecimalFormat) NumberFormat.getNumberInstance(Locale.of("en", "UK"));
		df.applyPattern("#.##");
		return Float.valueOf(df.format(val));
	}

	public static double truncateValue(double value, int decimalDigits) {
		double scale = Math.pow(10, (double) decimalDigits);
		int newValue = (int) (value *= scale);
		value = newValue / scale;
		return value;
	}

	/**
	 * Sub array from begin position, excluding end position.
	 * 
	 * @param array
	 * @param begin
	 * @param end
	 * @return
	 */
	public static <E> E[] getSubArray(E[] array, E[] emptyArray, int begin, int end) {
		List<E> subArray = new ArrayList<E>();
		for (int i = begin; i < end; i++) {
			subArray.add(array[i]);
		}
		return subArray.toArray(emptyArray);
	}

	public static void shuffleArray(MersenneTwisterFast r, int[] array) {
		int ind;
		int temp;
		for (int i = array.length - 1; i > 0; i--) {
			ind = r.nextInt(i + 1);
			temp = array[ind];
			array[ind] = array[i];
			array[i] = temp;
		}
	}

	/**
	 * Shuffles an IntArrayList.
	 * 
	 * @param r
	 * @param list
	 */
	public static void shuffleIntArrayList(MersenneTwisterFast r, IntArrayList list) {
		int ind;
		int temp;
		for (int i = list.size() - 1; i > 0; i--) {
			ind = r.nextInt(i + 1);
			temp = list.get(ind);
			list.set(ind, list.get(i));
			list.set(i, temp);
		}
	}

	/**
	 * Shuffles an IntArrayList using a Fisher-Yates partial shuffle.
	 * 
	 * @param r the random generator	
	 * @param list the list to shuffle
	 * @param n the number of elements to shuffle
	 */
	public static void shuffleIntArrayListPartial(MersenneTwisterFast r, IntArrayList list, int n) {

		if (list.size() < n) {
			System.err.println("The list size (" + list.size() + ") is smaller than the number of elements to shuffle (" + n + ")");
		} else {
			int m = list.size();
			// Partial Fisher–Yates: shuffles only n elements
			for (int i = 0; i < n; i++) {
				int j = i + r.nextInt(m - i); // [i, m)
				int tmp = list.get(i);
				list.set(i, list.get(j));
				list.set(j, tmp);
			}
		}
	}

	/**
	 * Normalizes a value from a given range to another range.
	 * 
	 * @param valueIn Value to normalize.
	 * @param minIn Minimum value of the input range.
	 * @param maxIn Maximum value of the input range.
	 * @param minOut Minimum value of the output range.
	 * @param maxOut Maximum value of the output range.
	 * @return The normalized value.
	 */
	public static double normalizeMinMax(double valueIn, double minIn, double maxIn, double minOut, double maxOut) {
		double valueOut = 0;
		valueOut = minOut + ((valueIn - minIn) * (maxOut - minOut)) / (maxIn - minIn);
		return valueOut;
	}

	/**
	 * Normalizes a value from a given range to the range [0, 1].
	 * 
	 * @param valueIn Value to normalize.
	 * @param minIn Minimum value of the input range.
	 * @param maxIn Maximum value of the input range.
	 * @return The normalized value.
	 */
	public static float normalizeMinMax(float valueIn, float minIn, float maxIn) {
		float valueOut = 0;
		valueOut = (valueIn - minIn) / (maxIn - minIn);
		return valueOut < 0f ? 0f : valueOut;
	}

	/**
	 * Normalizes an array of values to the range [0, 1].
	 * 
	 * @param values Array of values to normalize.
	 * @return The normalized array.
	 */
	public static double[] normalizeArrayValues(double[] values) {
		double min = Arrays.stream(values).min().getAsDouble();
		double max = Arrays.stream(values).max().getAsDouble();
		ArrayRealVector v = new ArrayRealVector(values);
		RealVector vMinMax = v.mapSubtract(min).mapDivide(max - min);
		return vMinMax.toArray();
	}

	public static void scaleDouble3DMatrix(double[][][] matrix, double scaleValue) {
		for (int i = 0; i < matrix.length; i++) {
			scaleDoubleMatrix(matrix[i], scaleValue);
		}
	}

	public static void scaleDoubleMatrix(double[][] matrix, double scaleValue) {
		for (int i = 0; i < matrix.length; i++) {
			scaleDoubleArray(matrix[i], scaleValue);
		}
	}

	public static void scaleDoubleArray(double[] array, double scaleValue) {
		for (int i = 0; i < array.length; i++) {
			double a = array[i];
			array[i] = a / scaleValue;
		}
	}

	public static double[][][] scaleCopyOfDouble3DMatrix(double[][][] matrix, double scaleValue) {
		double[][][] copy = new double[matrix.length][][];
		for (int i = 0; i < matrix.length; i++) {
			copy[i] = scaleCopyOfDoubleMatrix(matrix[i], scaleValue);
		}
		return copy;
	}

	public static double[][] scaleCopyOfDoubleMatrix(double[][] matrix, double scaleValue) {
		double[][] copy = new double[matrix.length][];
		for (int i = 0; i < matrix.length; i++) {
			copy[i] = scaleCopyOfDoubleArray(matrix[i], scaleValue);
		}
		return copy;
	}

	public static double[] scaleCopyOfDoubleArray(double[] array, double scaleValue) {
		double[] copy = new double[array.length];
		for (int i = 0; i < array.length; i++) {
			double a = array[i];
			copy[i] = a * scaleValue;
		}
		return copy;
	}

	public static int addArraySegment(int[] array, int begin, int end) {
		int sum = 0;
		for (int i = begin; i < end; i++) {
			sum += array[i];
		}
		return sum;
	}

	/**
	 * Sums the elements of an array.
	 * 
	 * @param array the array to be summed.
	 * @return the sum of the array elements.
	 */
	public static float sumArray(float[] array) {
		float sum = 0.0f;
		for (int i = 0; i < array.length; i++) {
			sum += array[i];
		}
		return sum;
	}

	/**
     * Calculate a weighted score based on MAPE (Mean Absolute Percentage Error).
     *
     * For each district i and year j:
     *   - If historical == 0:
     *       - If error == 0, contribution = 100 (perfect) * weight
     *       - Else, contribution = 0
     *   - Else:
     *       score = |sim - hist| / hist (clamped to [0,1])
     *       contribution = (1 - score) * 100 * weight
     *
     * Final value is the average contribution across all points, in [0, 100].
     *
     * @param historicalData Historical LT percentages [district][year].
     * @param simulationResults Simulated LT percentages [district][year].
     * @param fittingFunctionWeights Weights for each district.
     * @return MAPE-based similarity score in [0, 100]; higher is better.
     */
    public static float calculateMAPE(float[][] historicalData,float[][] simulationResults, float[] fittingFunctionWeights) {
        int nrDistricts = simulationResults.length;
        int nrYears     = simulationResults[0].length;

        float sumScore = 0.0f;
        for (int j = 0; j < nrYears; j++) {
            for (int i = 0; i < nrDistricts; i++) {
                float[] simRow  = simulationResults[i];
                float[] histRow = historicalData[i];
                
                float simVal  = simRow[j];
                float histVal = histRow[j];
                float pointError = Math.abs(simVal - histVal);

                if (histVal == 0f) {
                    sumScore += ((pointError == 0f) ? 100.0f : 0.0f) * fittingFunctionWeights[i];
                } else {
                    float score = pointError / histVal;
                    if (score < 0.0f) {
                        score = 0.0f;
                    } else if (score > 1.0f) {
                        score = 1.0f;
                    }
                    sumScore += ((1.0f - score) * 100.0f) * fittingFunctionWeights[i];
                }
            }
        }
        return sumScore / nrYears;
    }

	// ########################################################################
	// Copy Methods
	// ########################################################################

	/**
	 * Creates a deep copy of a 2D int array.
	 * 
	 * @param array the 2D int array to be copied
	 * @return a deep copy of the input array
	 */
	public static int[][] copyInt2DArray(int[][] array) {
		int[][] copy = new int[array.length][];
		for (int i = 0; i < array.length; i++) {
			copy[i] = Arrays.copyOf(array[i], array[i].length);
		}
		return copy;
	}

	// ########################################################################
	// I-O Methods
	// ########################################################################

	/**
	 * Reads a model data from a file.
	 * 
	 * @param filePath the path to the file
	 * @return the model data
	 * @throws IOException if the file cannot be read
	 */
	public static ModelData readModelData(String filePath) throws IOException {
		ModelData modelData = null;
		Path input = Paths.get(filePath);
		String data = Files.readString(input);
		modelData = new Gson().fromJson(data, ModelData.class);
		return modelData;
	}

	/**
	 * Counts the number of cells in each district.
	 * 
	 * @param grid        Matrix containing the grid representation of a map.
	 * @param nrDistricts Number of districts in the grid.
	 * @return Array containing the number of cells in each district.
	 */
	public static int[] countCellsByDistrict(int[][] grid, int nrDistricts) {
		int[] cellsByDistrict = new int[nrDistricts];
		for (int i = 0; i < grid.length; i++) {
			for (int j = 0; j < grid[i].length; j++) {
				if (grid[i][j] != -1)
					cellsByDistrict[grid[i][j]]++;
			}
		}
		return cellsByDistrict;
	}

	/**
	 * Prints a 2D array as a string.
	 * 
	 * @param array the 2D array to print
	 * @return the 2D array as a string
	 */
	public static String print2DArrayString(float[][] array) {
		StringBuilder sb = new StringBuilder();
		
		for (int i = 0; i < array.length; i++) {
			for (int j = 0; j < array[i].length; j++) {
				sb.append(String.format("%.2f", array[i][j])).append(" ");
			}
			sb.append("\n");
		}
		
		return sb.toString();
	}
}
