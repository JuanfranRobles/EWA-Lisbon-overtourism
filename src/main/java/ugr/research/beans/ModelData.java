package ugr.research.beans;

import ugr.research.util.Functions;

/**
 * 
 * This class stores the data of a market model.
 * 
 * It is used to read the data from a JSON file and store it in a structured
 * way.
 * 
 * In this case, the data read comes from the districts of Lisbon (Portugal).
 * 
 * The data considered is the following:
 * 
 * - Annual rent amount - Long-term percentage - Short-term percentage - Vacant
 * percentage - Median annual household income - Residential ratio - Accumulated
 * experience - Initial preference
 * 
 * @author jfrobles
 * @date 2025/11/20, 2026/01/09, 2026/02/23
 * @place Granada
 * 
 */
public class ModelData {
    // ########################################################################
    // Variables
    // ########################################################################
    private String city;
    private int nrDistricts;
    private int nrSteps;
    private float[][] annualRent;
    private float[][] LTPercentage;
    private float[][] STPercentage;
    private float[][] VacantPercentage;
    private float[][] medianAnnualHouseholdIncome;
    private float[] residentialRatio;
    private float[] accumulatedExperience;
    private int[] preference;
    private DistrictInfo districtInfo;
    private float[][] economicEffort;
    private float economicEffortStdev = DEFAULT_NORMALIZED_ECONOMIC_EFFORT_STDEV;

    // Static variable for standard deviation of normalized economic effort
    private static final float DEFAULT_NORMALIZED_ECONOMIC_EFFORT_STDEV = 0.0f;
    // Maximum and minimum normalization range values
    private float minNormVal = DEFAULT_NORMALIZED_ECONOMIC_EFFORT_MIN;
    private float maxNormVal = DEFAULT_NORMALIZED_ECONOMIC_EFFORT_MAX;
    private static final float DEFAULT_NORMALIZED_ECONOMIC_EFFORT_MIN = 0f;
    private static final float DEFAULT_NORMALIZED_ECONOMIC_EFFORT_MAX = 1.5f;

    /**
     * Checks if the data is valid.
     * 
     * @throws IllegalArgumentException if the data is invalid
     */
    public void checkData() {
        if (annualRent == null)
            throw new IllegalArgumentException("Annual rent is null");
        if (LTPercentage == null)
            throw new IllegalArgumentException("Long-term percentage is null");
        if (STPercentage == null)
            throw new IllegalArgumentException("Short-term percentage is null");
        if (VacantPercentage == null)
            throw new IllegalArgumentException("Vacant percentage is null");
        if (medianAnnualHouseholdIncome == null)
            throw new IllegalArgumentException("Median annual household income is null");
        if (residentialRatio == null)
            throw new IllegalArgumentException("Residential ratio is null");
        if (accumulatedExperience == null)
            throw new IllegalArgumentException("Accumulated experience is null");
        if (preference == null)
            throw new IllegalArgumentException("Initial preference is null");
    }
    // ########################################################################
    // Methods
    // ########################################################################

    /**
     * Initializes the auxiliary data.
     */
    public void initializeAuxiliaryData() {
        this.nrDistricts = districtInfo.getNrDistricts();
        this.nrSteps = annualRent[0].length;
        if (this.economicEffort == null) {
            this.economicEffort = calculateEconomicEffort();
        }
    }

    /**
     * Initializes the normalized economic effort for each district and step.
     * 
     * @return the normalized economic effort for each district and step
     */
    private float[][] calculateEconomicEffort() {
        float[][] economicEffortValues = new float[nrDistricts][nrSteps];
        // Calculate the economic effort from rent and median annual household income by
        // district and year, normalizing the economic effort values (min-max
        // normalization in [minNormVal, maxNormVal])
        for (int j = 0; j < nrSteps; j++) {
            for (int i = 0; i < nrDistricts; i++) {
                float value = annualRent[i][j] / medianAnnualHouseholdIncome[i][j];
                economicEffortValues[i][j] = Functions.normalizeMinMax(value, minNormVal, maxNormVal);
            }
        }
        return economicEffortValues;
    }

    /**
     * Returns the city name.
     * 
     * @return the city name
     */
    public String getCity() {
        return city;
    }

    /**
     * Returns the number of districts.
     * 
     * @return the number of districts
     */
    public int getNrDistricts() {
        return nrDistricts;
    }

    /**
     * Returns the number of steps.
     * 
     * @return the number of steps
     */
    public int getNrSteps() {
        return nrSteps;
    }

    /**
     * Returns the name of a district.
     * 
     * @param district
     * @return
     */
    public String getDistrictName(int district) {
        return districtInfo.getNameById(district);
    }

    /**
     * Returns the names of all districts.
     * 
     * @return
     */
    public String[] getDistrictNames() {
        return districtInfo.getNames();
    }

    /**
     * Returns the annual rent for a given district.
     * 
     * @param district
     * @return
     */
    public float[] getAnnualRentForDistrict(int district) {
        return annualRent[district];
    }

    /**
     * Returns the long-term percentage for all districts.
     * 
     * @return the long-term percentage for all districts
     */
    public float[][] getLTPercentageForAllDistricts() {
        return LTPercentage;
    }

    /**
     * Returns the long-term percentage for a given district.
     * 
     * @param district
     * @return
     */
    public float[] getLTPercentageForDistrict(int district) {
        return LTPercentage[district];
    }

    /**
     * Returns the short-term percentage for a given district.
     * 
     * @param district
     * @return
     */
    public float[] getSTPercentageForDistrict(int district) {
        return STPercentage[district];
    }

    /**
     * Returns the vacant percentage for a given district.
     * 
     * @param district
     * @return
     */
    public float[] getVacantPercentageForDistrict(int district) {
        return VacantPercentage[district];
    }

    /**
     * Returns the median annual household income for a given district.
     * 
     * @param district
     * @return
     */
    public float[] getMedianAnnualHouseholdIncomeForDistrict(int district) {
        return medianAnnualHouseholdIncome[district];
    }

    /**
     * Returns the annual rent for a given district and step (year).
     * 
     * @param district
     * @param step
     * @return
     */
    public float getAnnualRentForDistrictAtStep(int district, int step) {
        return annualRent[district][step];
    }

    /**
     * Returns the short-term percentage for a given district and step (year).
     * 
     * @param district
     * @param step
     * @return
     */
    public float getSTPercentageForDistrictAtStep(int district, int step) {
        return STPercentage[district][step];
    }

    /**
     * Returns the long-term percentage for a given district and step (year).
     * 
     * @param district
     * @param step
     * @return
     */
    public float getLTPercentageForDistrictAtStep(int district, int step) {
        return LTPercentage[district][step];
    }

    /**
     * Returns the vacant percentage for a given district and step (year).
     * 
     * @param district
     * @param step
     * @return
     */
    public float getVacantPercentageForDistrictAtStep(int district, int step) {
        return VacantPercentage[district][step];
    }

    /**
     * Returns the average household income for a given district and step (year).
     * 
     * @param district
     * @param step
     * @return
     */
    public float getMedianAnnualHouseholdIncomeForDistrictAtStep(int district, int step) {
        return medianAnnualHouseholdIncome[district][step];
    }

    public float getInitialAnnualRentForDistrict(int district) {
        return annualRent[district][0];
    }

    public float getInitialSTPercentageForDistrict(int district) {
        return STPercentage[district][0];
    }

    public float[] getInitialSTPercentagesForAllDistricts() {
        float[] stPercentages = new float[STPercentage.length];
        for (int i = 0; i < STPercentage.length; i++) {
            stPercentages[i] = getInitialSTPercentageForDistrict(i);
        }
        return stPercentages;
    }

    public float getInitialLTPercentageForDistrict(int district) {
        return LTPercentage[district][0];
    }

    public float getInitialVacantPercentageForDistrict(int district) {
        return VacantPercentage[district][0];
    }

    public float getInitialMedianAnnualHouseholdIncomeForDistrict(int district) {
        return medianAnnualHouseholdIncome[district][0];
    }

    public float getInitialResidentialRatioForDistrict(int district) {
        return residentialRatio[district];
    }

    public float getInitialAccumulatedExperienceForDistrict(int district) {
        return accumulatedExperience[district];
    }

    public int getPreferenceForDistrict(int district) {
        return preference[district];
    }

    /**
     * Returns the district info.
     * 
     * @return the district info
     */
    public DistrictInfo getDistrictInfo() {
        return districtInfo;
    }

    /**
     * Returns the normalized economic effort for a given district.
     * 
     * @param district
     * @return
     */
    public float[] getEconomicEffortForDistrict(int district) {
        return economicEffort[district];
    }

    /**
     * Returns the initial normalized economic effort for a given district.
     * 
     * @param district
     * @return
     */
    public float getInitialEconomicEffortForDistrict(int district) {
        return economicEffort[district][0];
    }

    /**
     * Returns the normalized economic effort for a given district and step (year).
     * 
     * @param district
     * @param step
     * @return
     */
    public float getEconomicEffortForDistrictAtStep(int district, int step) {
        return economicEffort[district][step];
    }

    /**
     * Returns the normalized economic effort standard deviation.
     * 
     * @return the normalized economic effort standard deviation
     */
    public float getEconomicEffortStdev() {
        return economicEffortStdev;
    }
}