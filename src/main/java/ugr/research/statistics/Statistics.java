package ugr.research.statistics;

import java.io.PrintWriter;
import java.util.Locale;

import org.apache.commons.math3.stat.descriptive.DescriptiveStatistics;

public class Statistics {
    private int nrMCs; // number of MC simulations
    private int nrSteps; // number of steps simulation
    private int nrDistricts;
    private int nrMetricsSteps; // number of steps for metrics

    // Map-level statistics
    // Fields for LT properties (time series)
    private int[][] LT; // all the LT properties (each for run and step)
    private float[] avgLTPerc; // average LT over all the runs for each step
    private float[] stdLTPerc; // std LT over all the runs for each step
    private float[] minLTPerc;
    private float[] maxLTPerc;

    // Fields for ST properties (time series)
    private int[][] ST; // all the ST properties (each for run and step)
    private float[] avgSTPerc; // average ST over all the runs for each step
    private float[] stdSTPerc; // std ST over all the runs for each step
    private float[] minSTPerc;
    private float[] maxSTPerc;

    // Fields for vacant properties (time series)
    private int[][] vacant; // all the vacant properties (each for run and step)
    private float[] avgVacantPerc; // average vacant over all the runs for each step
    private float[] stdVacantPerc; // std vacant over all the runs for each step
    private float[] minVacantPerc;
    private float[] maxVacantPerc;

    // Fields related to migrations in the population (time series)
    private int[][] migrations; // all the migrations (each for run and step)
    private float[] avgMigrations; // average migrations over all the runs for each step
    private float[] stdMigrations; // std migrations over all the runs for each step
    private float[] minMigrations;
    private float[] maxMigrations;

    // Fields realated to migration between districts considering the first and last
    // step of the simulation
    private int[][][] migrationsFlow; // Migrations flow by run, district in and district out
    private float[][] avgMigrationsFlow; // Average migrations over all runs for each district out and district in
    private float[][] stdMigrationsFlow; // Std migrations over all runs for each district out and district in
    private float[][] minMigrationsFlow; // Min migrations over all runs for each district out and district in
    private float[][] maxMigrationsFlow; // Max migrations over all runs for each district out and district in

    // Fields related to segregation metrics (time series)
    private float[][] segregationCoefficient;
    private float[] avgSegregationCoefficient;
    private float[] stdSegregationCoefficient;
    private float[] minSegregationCoefficient;
    private float[] maxSegregationCoefficient;

    private float[][] interfaceDensity;
    private float[] avgInterfaceDensity;
    private float[] stdInterfaceDensity;
    private float[] minInterfaceDensity;
    private float[] maxInterfaceDensity;

    private float[][] shannonEntropy;
    private float avgShannonEntropy[];
    private float stdShannonEntropy[];
    private float[] minShannonEntropy;
    private float[] maxShannonEntropy;

    private float[][] minLTDispersion;
    private float[] avgMinLTDispersion;
    private float[] stdMinLTDispersion;
    private float[] minMinLTDispersion;
    private float[] maxMinLTDispersion;

    private float[][] giniIndex;
    private float[] avgGiniIndex;
    private float[] stdGiniIndex;
    private float[] minGiniIndex;
    private float[] maxGiniIndex;

    // District-level statistics
    // Fields for LT properties (time series)
    private int[][][] LTByDistrict; // all the LT properties (each for run, step and district)
    private float[][] avgLTPercByDistrict; // average LT (%) over all the runs for each step and district
    private float[][] stdLTPercByDistrict; // std LT (%) over all the runs for each step and district
    private float[][] minLTPercByDistrict; // min LT (%) over all the runs for each step and district
    private float[][] maxLTPercByDistrict; // max LT (%) over all the runs for each step and district

    private float[][] avgLTByDistrict; // average LT over all the runs for each step and district
    private float[][] stdLTByDistrict; // std LT over all the runs for each step and district
    private float[][] minLTByDistrict; // min LT over all the runs for each step and district
    private float[][] maxLTByDistrict; // max LT over all the runs for each step and district

    // Fields for ST properties (time series)
    private int[][][] STByDistrict; // all the ST properties (each for run, step and district)
    private float[][] avgSTPercByDistrict; // average (%) ST over all the runs for each step and district
    private float[][] stdSTPercByDistrict; // std (%) ST over all the runs for each step and district
    private float[][] minSTPercByDistrict; // min (%) ST over all the runs for each step and district
    private float[][] maxSTPercByDistrict; // max (%) ST over all the runs for each step and district

    // Fields for vacant properties (time series)
    private int[][][] vacantByDistrict; // all the vacant properties (each for run, step and district)
    private float[][] avgVacantPercByDistrict; // average vacant (%) over all the runs for each step and district
    private float[][] stdVacantPercByDistrict; // std vacant (%) over all the runs for each step and district
    private float[][] minVacantPercByDistrict; // min vacant (%) over all the runs for each step and district
    private float[][] maxVacantPercByDistrict; // max vacant (%) over all the runs for each step and district

    // Fields related to migrations in the population (time series)
    private int[][][] migrationsByDistrict; // all the migrations (each for run and step)
    private float[][] avgMigrationsByDistrict; // average migrations over all the runs for each step
    private float[][] stdMigrationsByDistrict; // std migrations over all the runs for each step
    private float[][] minMigrationsByDistrict; // min migrations over all the runs for each step
    private float[][] maxMigrationsByDistrict; // max migrations over all the runs for each step

    // Fields related to segregation metrics (time series)
    private float[][][] segregationCoefficientByDistrict;
    private float[][] avgSegregationCoefficientByDistrict;
    private float[][] stdSegregationCoefficientByDistrict;
    private float[][] minSegregationCoefficientByDistrict;
    private float[][] maxSegregationCoefficientByDistrict;

    private float[][][] interfaceDensityByDistrict;
    private float[][] avgInterfaceDensityByDistrict;
    private float[][] stdInterfaceDensityByDistrict;
    private float[][] minInterfaceDensityByDistrict;
    private float[][] maxInterfaceDensityByDistrict;

    private float[][][] shannonEntropyByDistrict;
    private float[][] avgShannonEntropyByDistrict;
    private float[][] stdShannonEntropyByDistrict;
    private float[][] minShannonEntropyByDistrict;
    private float[][] maxShannonEntropyByDistrict;

    private float[][][] minLTDispersionByDistrict;
    private float[][] avgMinLTDispersionByDistrict;
    private float[][] stdMinLTDispersionByDistrict;
    private float[][] minMinLTDispersionByDistrict;
    private float[][] maxMinLTDispersionByDistrict;

    private float fitness; // To store a simulation MAPE fitness

    private String expName; // the key name of this experiment (all the MC runs)

    // ########################################################################
    // Methods/Functions
    // ########################################################################

    // --------------------------- Builders ---------------------------//
    public Statistics(int nrMCs, int nrSteps, int nrDistricts) {
        this.nrMCs = nrMCs;
        this.nrSteps = nrSteps;
        this.nrDistricts = nrDistricts;
        this.nrMetricsSteps = -1;

        // Memory space allocation for map-level metrics
        this.LT = new int[nrMCs][nrSteps];
        this.ST = new int[nrMCs][nrSteps];
        this.vacant = new int[nrMCs][nrSteps];
        this.migrations = new int[nrMCs][nrSteps];
        this.migrationsFlow = new int[nrMCs][nrDistricts][nrDistricts];

        this.avgLTPerc = new float[nrSteps];
        this.stdLTPerc = new float[nrSteps];
        this.minLTPerc = new float[nrSteps];
        this.maxLTPerc = new float[nrSteps];
        this.avgSTPerc = new float[nrSteps];
        this.stdSTPerc = new float[nrSteps];
        this.minSTPerc = new float[nrSteps];
        this.maxSTPerc = new float[nrSteps];
        this.avgVacantPerc = new float[nrSteps];
        this.stdVacantPerc = new float[nrSteps];
        this.minVacantPerc = new float[nrSteps];
        this.maxVacantPerc = new float[nrSteps];
        this.avgMigrations = new float[nrSteps];
        this.stdMigrations = new float[nrSteps];
        this.minMigrations = new float[nrSteps];
        this.maxMigrations = new float[nrSteps];
        this.avgMigrationsFlow = new float[nrDistricts][nrDistricts];
        this.stdMigrationsFlow = new float[nrDistricts][nrDistricts];
        this.minMigrationsFlow = new float[nrDistricts][nrDistricts];
        this.maxMigrationsFlow = new float[nrDistricts][nrDistricts];

        // Memory allocation for district-level metrics
        this.LTByDistrict = new int[nrMCs][nrDistricts][nrSteps];
        this.avgLTPercByDistrict = new float[nrDistricts][nrSteps];
        this.stdLTPercByDistrict = new float[nrDistricts][nrSteps];
        this.minLTPercByDistrict = new float[nrDistricts][nrSteps];
        this.maxLTPercByDistrict = new float[nrDistricts][nrSteps];

        this.avgLTByDistrict = new float[nrDistricts][nrSteps];
        this.stdLTByDistrict = new float[nrDistricts][nrSteps];
        this.minLTByDistrict = new float[nrDistricts][nrSteps];
        this.maxLTByDistrict = new float[nrDistricts][nrSteps];

        this.STByDistrict = new int[nrMCs][nrDistricts][nrSteps];
        this.avgSTPercByDistrict = new float[nrDistricts][nrSteps];
        this.stdSTPercByDistrict = new float[nrDistricts][nrSteps];
        this.minSTPercByDistrict = new float[nrDistricts][nrSteps];
        this.maxSTPercByDistrict = new float[nrDistricts][nrSteps];

        this.vacantByDistrict = new int[nrMCs][nrDistricts][nrSteps];
        this.avgVacantPercByDistrict = new float[nrDistricts][nrSteps];
        this.stdVacantPercByDistrict = new float[nrDistricts][nrSteps];
        this.minVacantPercByDistrict = new float[nrDistricts][nrSteps];
        this.maxVacantPercByDistrict = new float[nrDistricts][nrSteps];

        this.migrationsByDistrict = new int[nrMCs][nrDistricts][nrSteps];
        this.avgMigrationsByDistrict = new float[nrDistricts][nrSteps];
        this.stdMigrationsByDistrict = new float[nrDistricts][nrSteps];
        this.minMigrationsByDistrict = new float[nrDistricts][nrSteps];
        this.maxMigrationsByDistrict = new float[nrDistricts][nrSteps];

    }

    // --------------------------- Getters and setters ---------------------------//

    /**
     * @return the nrMCs
     */
    public int getNrMCs() {
        return nrMCs;
    }

    /**
     * @param nrMCs the nrMCs to set
     */
    public void setNrMCs(int nrMCs) {
        this.nrMCs = nrMCs;
    }

    /**
     * @return the nrSteps
     */
    public int getNrSteps() {
        return nrSteps;
    }

    /**
     * @param nrSteps the nrSteps to set
     */
    public void setNrSteps(int nrSteps) {
        this.nrSteps = nrSteps;
    }

    /**
     * 
     * @return the nrDistricts
     */
    public int getNrDistricts() {
        return this.nrDistricts;
    }

    /**
     * 
     * @param nrDistricts the nrDistricts
     */
    public void setNrDistricts(int nrDistricts) {
        this.nrDistricts = nrDistricts;
    }

    /**
     * @return the LT
     */
    public int[][] getLT() {
        return LT;
    }

    /**
     * @param lT the LT to set
     */
    public void setLT(int[][] lT) {
        LT = lT;
    }

    /**
     * @param run the run to set
     * @param lT  the lT to set
     */
    public void setLTForRun(int run, int[] lT) {
        this.LT[run] = lT;
    }

    /**
     * Sets the LT for a run and a district
     * 
     * @param run      the run to set
     * @param district the district to set
     * @param lT       the lT to set
     */
    public void setLTForRunAndDistrict(int run, int district, int[] lT) {
        this.LTByDistrict[run][district] = lT;
    }

    /**
     * @return the avgLTPerc
     */
    public float[] getAvgLTPerc() {
        return avgLTPerc;
    }

    /**
     * @param avgLTPerc the avgLTPerc to set
     */
    public void setAvgLTPerc(float[] avgLTPerc) {
        this.avgLTPerc = avgLTPerc;
    }

    /**
     * @return the stdLTPerc
     */
    public float[] getStdLTPerc() {
        return stdLTPerc;
    }

    /**
     * @param stdLTPerc the stdLTPerc to set
     */
    public void setStdLTPerc(float[] stdLTPerc) {
        this.stdLTPerc = stdLTPerc;
    }

    /**
     * @return the minLTPerc
     */
    public float[] getMinLTPerc() {
        return minLTPerc;
    }

    /**
     * @param minLTPerc the minLTPerc to set
     */
    public void setMinLTPerc(float[] minLTPerc) {
        this.minLTPerc = minLTPerc;
    }

    /**
     * @return the maxLTPerc
     */
    public float[] getMaxLTPerc() {
        return maxLTPerc;
    }

    /**
     * @param maxLTPerc the maxLTPerc to set
     */
    public void setMaxLTPerc(float[] maxLTPerc) {
        this.maxLTPerc = maxLTPerc;
    }

    /**
     * @return the ST
     */
    public int[][] getST() {
        return ST;
    }

    /**
     * @param sT the ST to set
     */
    public void setST(int[][] sT) {
        ST = sT;
    }

    /**
     * @param run the run to set
     * @param sT  the sT to set
     */
    public void setSTForRun(int run, int[] sT) {
        this.ST[run] = sT;
    }

    /**
     * Sets the ST for a run and a district
     * 
     * @param run      the run to set
     * @param district the district to set
     * @param sT       the sT to set
     */
    public void setSTForRunAndDistrict(int run, int district, int[] sT) {
        this.STByDistrict[run][district] = sT;
    }

    /**
     * @return the avgSTPerc
     */
    public float[] getAvgSTPerc() {
        return avgSTPerc;
    }

    /**
     * @param avgSTPerc the avgSTPerc to set
     */
    public void setAvgSTPerc(float[] avgSTPerc) {
        this.avgSTPerc = avgSTPerc;
    }

    /**
     * @return the stdSTPerc
     */
    public float[] getStdSTPerc() {
        return stdSTPerc;
    }

    /**
     * @param stdSTPerc the stdSTPerc to set
     */
    public void setStdSTPerc(float[] stdSTPerc) {
        this.stdSTPerc = stdSTPerc;
    }

    /**
     * @return the minSTPerc
     */
    public float[] getMinSTPerc() {
        return minSTPerc;
    }

    /**
     * @param minSTPerc the minSTPerc to set
     */
    public void setMinSTPerc(float[] minSTPerc) {
        this.minSTPerc = minSTPerc;
    }

    /**
     * @return the maxSTPerc
     */
    public float[] getMaxSTPerc() {
        return maxSTPerc;
    }

    /**
     * @param maxSTPerc the maxSTPerc to set
     */
    public void setMaxSTPerc(float[] maxSTPerc) {
        this.maxSTPerc = maxSTPerc;
    }

    /**
     * @return the vacant
     */
    public int[][] getVacant() {
        return vacant;
    }

    /**
     * @param vacant the vacant to set
     */
    public void setVacant(int[][] vacant) {
        this.vacant = vacant;
    }

    /**
     * @param run    the run to set
     * @param vacant the vacant to set
     */
    public void setVacantForRun(int run, int[] vacant) {
        this.vacant[run] = vacant;
    }

    /**
     * Sets the vacant positions for a run and a district
     * 
     * @param run      the run to set
     * @param district the district to set
     * @param vacant   the vacant positions to set
     */
    public void setVacantForRunAndDistrict(int run, int district, int[] vacant) {
        this.vacantByDistrict[run][district] = vacant;
    }

    /**
     * @return the avgVacantPerc
     */
    public float[] getAvgVacantPerc() {
        return avgVacantPerc;
    }

    /**
     * @param avgVacantPerc the avgVacantPerc to set
     */
    public void setAvgVacantPerc(float[] avgVacantPerc) {
        this.avgVacantPerc = avgVacantPerc;
    }

    /**
     * @return the stdVacantPerc
     */
    public float[] getStdVacantPerc() {
        return stdVacantPerc;
    }

    /**
     * @param stdVacantPerc the stdVacantPerc to set
     */
    public void setStdVacantPerc(float[] stdVacantPerc) {
        this.stdVacantPerc = stdVacantPerc;
    }

    /**
     * @return the minVacantPerc
     */
    public float[] getMinVacantPerc() {
        return minVacantPerc;
    }

    /**
     * @param minVacantPerc the minVacantPerc to set
     */
    public void setMinVacantPerc(float[] minVacantPerc) {
        this.minVacantPerc = minVacantPerc;
    }

    /**
     * @return the maxVacantPerc
     */
    public float[] getMaxVacantPerc() {
        return maxVacantPerc;
    }

    /**
     * @param maxVacantPerc the maxVacantPerc to set
     */
    public void setMaxVacantPerc(float[] maxVacantPerc) {
        this.maxVacantPerc = maxVacantPerc;
    }

    /**
     * @return the migrations
     */
    public int[][] getMigrations() {
        return migrations;
    }

    /**
     * @param migrations the migrations to set
     */
    public void setMigrations(int[][] migrations) {
        this.migrations = migrations;
    }

    /**
     * @param run        the run to set
     * @param migrations the migrations to set
     */
    public void setMigrationsForRun(int run, int[] migrations) {
        this.migrations[run] = migrations;
    }

    /**
     * Sets the migrations for a run and a district
     * 
     * @param run        the run to set
     * @param district   the district to set
     * @param migrations the migrations to set
     */
    public void setMigrationsForRunAndDistrict(int run, int district, int[] migrations) {
        this.migrationsByDistrict[run][district] = migrations;
    }

    /**
     * Sets the migration flow for a run
     * 
     * @param run           the run to set
     * @param migrationFlow the migration flow to set
     */
    public void setMigrationFlowForRun(int run, int[][] migrationFlow) {
        this.migrationsFlow[run] = migrationFlow;
    }

    /**
     * @return the avgMigrations
     */
    public float[] getAvgMigrations() {
        return avgMigrations;
    }

    /**
     * @param avgMigrations the avgMigrations to set
     */
    public void setAvgMigrations(float[] avgMigrations) {
        this.avgMigrations = avgMigrations;
    }

    /**
     * @return the stdMigrations
     */
    public float[] getStdMigrations() {
        return stdMigrations;
    }

    /**
     * @param stdMigrations the stdMigrations to set
     */
    public void setStdMigrations(float[] stdMigrations) {
        this.stdMigrations = stdMigrations;
    }

    /**
     * @return the minMigrations
     */
    public float[] getMinMigrations() {
        return minMigrations;
    }

    /**
     * @param minMigrations the minMigrations to set
     */
    public void setMinMigrations(float[] minMigrations) {
        this.minMigrations = minMigrations;
    }

    /**
     * @return the maxMigrations
     */
    public float[] getMaxMigrations() {
        return maxMigrations;
    }

    /**
     * @param maxMigrations the maxMigrations to set
     */
    public void setMaxMigrations(float[] maxMigrations) {
        this.maxMigrations = maxMigrations;
    }

    /**
     * @return the expName
     */
    public String getExpName() {
        return expName;
    }

    /**
     * @param expName the expName to set
     */
    public void setExpName(String expName) {
        this.expName = expName;
    }

    /**
     * Returns the segregation coefficient metric value.
     * 
     * @return segregation coefficient value.
     */
    public float[][] getSegregationCoefficient() {
        return segregationCoefficient;
    }

    /**
     * Sets the segregation coefficient metric value.
     * 
     * @param segregationCoefficient
     */
    public void setSegregationCoefficient(float[][] segregationCoefficient) {
        this.segregationCoefficient = segregationCoefficient;
    }

    /**
     * Sets the segregation coefficient metric value for a specific run.
     * 
     * @param run
     * @param segregationCoefficient
     */
    public void setSegregationCoefficientForRun(int run, float[] segregationCoefficient) {
        this.segregationCoefficient[run] = segregationCoefficient;
    }

    /**
     * Sets the segregation coefficient metric value for a specific run and
     * district.
     * 
     * @param run                    the run number
     * @param district               the district number
     * @param segregationCoefficient the segregation coefficient values for the run
     *                               and district
     */
    public void setSegregationCoefficientForRunAndDistrict(int run, int district, float[] segregationCoefficient) {
        this.segregationCoefficientByDistrict[run][district] = segregationCoefficient;
    }

    /**
     * Returns the average segregation coefficient metric value.
     * 
     * @return average segregation coefficient value.
     */
    public float[] getAvgSegregationCoefficient() {
        return avgSegregationCoefficient;
    }

    /**
     * Sets the average segregation coefficient metric value.
     * 
     * @param avgSegregationCoefficient
     */
    public void setAvgSegregationCoefficient(float[] avgSegregationCoefficient) {
        this.avgSegregationCoefficient = avgSegregationCoefficient;
    }

    /**
     * Returns the standard deviation of the segregation coefficient metric value.
     * 
     * @return standard deviation of the segregation coefficient value.
     */
    public float[] getStdSegregationCoefficient() {
        return stdSegregationCoefficient;
    }

    /**
     * Sets the standard deviation of the segregation coefficient metric value.
     * 
     * @param stdSegregationCoefficient
     */
    public void setStdSegregationCoefficient(float[] stdSegregationCoefficient) {
        this.stdSegregationCoefficient = stdSegregationCoefficient;
    }

    /**
     * Returns the minimum segregation coefficient metric value.
     * 
     * @return minimum segregation coefficient value.
     */
    public float[] getMinSegregationCoefficient() {
        return minSegregationCoefficient;
    }

    /**
     * Sets the minimum segregation coefficient metric value.
     * 
     * @param minSegregationCoefficient
     */
    public void setMinSegregationCoefficient(float[] minSegregationCoefficient) {
        this.minSegregationCoefficient = minSegregationCoefficient;
    }

    /**
     * Returns the maximum segregation coefficient metric value.
     * 
     * @return maximum segregation coefficient value.
     */
    public float[] getMaxSegregationCoefficient() {
        return maxSegregationCoefficient;
    }

    /**
     * Sets the maximum segregation coefficient metric value.
     * 
     * @param maxSegregationCoefficient
     */
    public void setMaxSegregationCoefficient(float[] maxSegregationCoefficient) {
        this.maxSegregationCoefficient = maxSegregationCoefficient;
    }

    /**
     * Returns the interface density metric value.
     * 
     * @return interface density value.
     */
    public float[][] getInterfaceDensity() {
        return interfaceDensity;
    }

    /**
     * Sets the interface density metric value.
     * 
     * @param interfaceDensity
     */
    public void setInterfaceDensity(float[][] interfaceDensity) {
        this.interfaceDensity = interfaceDensity;
    }

    /**
     * Sets the interface density metric value for a specific run.
     * 
     * @param run
     * @param interfaceDensity
     */
    public void setInterfaceDensityForRun(int run, float[] interfaceDensity) {
        this.interfaceDensity[run] = interfaceDensity;
    }

    /**
     * Sets the interface density metric value for a specific run and district.
     * 
     * @param run              the run number
     * @param district         the district number
     * @param interfaceDensity the interface density values for the run and district
     */
    public void setInterfaceDensityForRunAndDistrict(int run, int district, float[] interfaceDensity) {
        this.interfaceDensityByDistrict[run][district] = interfaceDensity;
    }

    /**
     * Returns the average interface density metric value.
     * 
     * @return average interface density value.
     */
    public float[] getAvgInterfaceDensity() {
        return avgInterfaceDensity;
    }

    /**
     * Sets the average interface density metric value.
     * 
     * @param avgInterfaceDensity
     */
    public void setAvgInterfaceDensity(float[] avgInterfaceDensity) {
        this.avgInterfaceDensity = avgInterfaceDensity;
    }

    /**
     * Returns the standard deviation of the interface density metric value.
     * 
     * @return standard deviation of the interface density value.
     */
    public float[] getStdInterfaceDensity() {
        return stdInterfaceDensity;
    }

    /**
     * Sets the standard deviation of the interface density metric value.
     * 
     * @param stdInterfaceDensity
     */
    public void setStdInterfaceDensity(float[] stdInterfaceDensity) {
        this.stdInterfaceDensity = stdInterfaceDensity;
    }

    /**
     * Returns the minimum interface density metric value.
     * 
     * @return minimum interface density value.
     */
    public float[] getMinInterfaceDensity() {
        return minInterfaceDensity;
    }

    /**
     * Sets the minimum interface density metric value.
     * 
     * @param minInterfaceDensity
     */
    public void setMinInterfaceDensity(float[] minInterfaceDensity) {
        this.minInterfaceDensity = minInterfaceDensity;
    }

    /**
     * Returns the maximum interface density metric value.
     * 
     * @return maximum interface density value.
     */
    public float[] getMaxInterfaceDensity() {
        return maxInterfaceDensity;
    }

    /**
     * Sets the maximum interface density metric value.
     * 
     * @param maxInterfaceDensity
     */
    public void setMaxInterfaceDensity(float[] maxInterfaceDensity) {
        this.maxInterfaceDensity = maxInterfaceDensity;
    }

    /**
     * Returns the Shannon entropy metric value.
     * 
     * @return Shannon entropy value.
     */
    public float[][] getShannonEntropy() {
        return shannonEntropy;
    }

    /**
     * Sets the Shannon entropy metric value.
     * 
     * @param shannonEntropy
     */
    public void setShannonEntropy(float[][] shannonEntropy) {
        this.shannonEntropy = shannonEntropy;
    }

    /**
     * Sets the Shannon entropy metric value for a specific run.
     * 
     * @param run
     * @param shannonEntropy
     */
    public void setShannonEntropyForRun(int run, float[] shannonEntropy) {
        this.shannonEntropy[run] = shannonEntropy;
    }

    /**
     * Sets the minimum LT dispersion metric value for a specific run.
     * 
     * @param run
     * @param minLTDispersion
     */
    public void setMinLTDispersionForRun(int run, float[] minLTDispersion) {
        this.minLTDispersion[run] = minLTDispersion;
    }

    /**
     * Sets the Gini index metric value for a specific run.
     * 
     * @param run
     * @param giniIndex
     */
    public void setGiniIndexForRun(int run, float[] giniIndex) {
        this.giniIndex[run] = giniIndex;
    }

    /**
     * Sets the Shannon entropy metric value for a specific run and district.
     * 
     * @param run
     * @param district
     * @param shannonEntropy
     */
    public void setShannonEntropyForRunAndDistrict(int run, int district, float[] shannonEntropy) {
        this.shannonEntropyByDistrict[run][district] = shannonEntropy;
    }

    /**
     * Sets the minimum LT dispersion metric value for a specific run and district.
     * 
     * @param run
     * @param district
     * @param minLTDispersion
     */
    public void setMinLTDispersionForRunAndDistrict(int run, int district, float[] minLTDispersion) {
        this.minLTDispersionByDistrict[run][district] = minLTDispersion;
    }

    /**
     * Sets the fitness value for a specific run.
     * 
     * @param fitness
     */
    public void setFitness(float fitness) {
        this.fitness = fitness;
    }

    /**
     * Gets the fitness value for a specific run.
     * 
     * @return the fitness value
     */
    public float getFitness() {
        return this.fitness;
    }

    /**
     * Initializes the metric statistics.
     * 
     * @param nrMCs          number of Monte Carlo runs
     * @param nrMetricsSteps number of steps for metrics
     * @param nrDistricts    number of districts
     */
    public void initializeMetricStatistics(int nrMCs, int nrMetricsSteps, int nrDistricts) {
        this.nrMetricsSteps = nrMetricsSteps;
        // Map-level metrics
        this.segregationCoefficient = new float[nrMCs][nrMetricsSteps];
        this.avgSegregationCoefficient = new float[nrMetricsSteps];
        this.stdSegregationCoefficient = new float[nrMetricsSteps];
        this.minSegregationCoefficient = new float[nrMetricsSteps];
        this.maxSegregationCoefficient = new float[nrMetricsSteps];
        this.interfaceDensity = new float[nrMCs][nrMetricsSteps];
        this.avgInterfaceDensity = new float[nrMetricsSteps];
        this.stdInterfaceDensity = new float[nrMetricsSteps];
        this.minInterfaceDensity = new float[nrMetricsSteps];
        this.maxInterfaceDensity = new float[nrMetricsSteps];
        this.shannonEntropy = new float[nrMCs][nrMetricsSteps];
        this.avgShannonEntropy = new float[nrMetricsSteps];
        this.stdShannonEntropy = new float[nrMetricsSteps];
        this.minShannonEntropy = new float[nrMetricsSteps];
        this.maxShannonEntropy = new float[nrMetricsSteps];
        this.minLTDispersion = new float[nrMCs][nrMetricsSteps];
        this.avgMinLTDispersion = new float[nrMetricsSteps];
        this.stdMinLTDispersion = new float[nrMetricsSteps];
        this.minMinLTDispersion = new float[nrMetricsSteps];
        this.maxMinLTDispersion = new float[nrMetricsSteps];
        this.giniIndex = new float[nrMCs][nrMetricsSteps];
        this.avgGiniIndex = new float[nrMetricsSteps];
        this.stdGiniIndex = new float[nrMetricsSteps];
        this.minGiniIndex = new float[nrMetricsSteps];
        this.maxGiniIndex = new float[nrMetricsSteps];

        // District-level metrics
        this.segregationCoefficientByDistrict = new float[nrMCs][nrDistricts][nrMetricsSteps];
        this.avgSegregationCoefficientByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.stdSegregationCoefficientByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.minSegregationCoefficientByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.maxSegregationCoefficientByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.interfaceDensityByDistrict = new float[nrMCs][nrDistricts][nrMetricsSteps];
        this.avgInterfaceDensityByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.stdInterfaceDensityByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.minInterfaceDensityByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.maxInterfaceDensityByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.shannonEntropyByDistrict = new float[nrMCs][nrDistricts][nrMetricsSteps];
        this.avgShannonEntropyByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.stdShannonEntropyByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.minShannonEntropyByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.maxShannonEntropyByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.minLTDispersionByDistrict = new float[nrMCs][nrDistricts][nrMetricsSteps];
        this.avgMinLTDispersionByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.stdMinLTDispersionByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.minMinLTDispersionByDistrict = new float[nrMetricsSteps][nrDistricts];
        this.maxMinLTDispersionByDistrict = new float[nrMetricsSteps][nrDistricts];
    }

    /**
     * This method is for calculating all the statistical information for the runs
     * of the metrics.
     */
    public void computeStatistics() {

        for (int j = 0; j < this.nrSteps; j++) {

            // Create DescriptiveStatistics instances
            DescriptiveStatistics statsLT = new DescriptiveStatistics();
            DescriptiveStatistics statsST = new DescriptiveStatistics();
            DescriptiveStatistics statsVacant = new DescriptiveStatistics();
            DescriptiveStatistics statsMigrations = new DescriptiveStatistics();

            // Create DescriptiveStatistics instances for district-level statistics
            DescriptiveStatistics[] statsLTPercDistrict = new DescriptiveStatistics[this.nrDistricts];
            DescriptiveStatistics[] statsLTDistrict = new DescriptiveStatistics[this.nrDistricts];
            DescriptiveStatistics[] statsSTPercDistrict = new DescriptiveStatistics[this.nrDistricts];
            DescriptiveStatistics[] statsVacantPercDistrict = new DescriptiveStatistics[this.nrDistricts];
            DescriptiveStatistics[] statsMigrationsDistrict = new DescriptiveStatistics[this.nrDistricts];
            DescriptiveStatistics[][] statsMigrationFlowDistricts = new DescriptiveStatistics[this.nrDistricts][this.nrDistricts];

            // DescriptiveStatistics objects initialization
            for (int k = 0; k < this.nrDistricts; k++) {
                statsLTPercDistrict[k] = new DescriptiveStatistics();
                statsLTDistrict[k] = new DescriptiveStatistics();
                statsSTPercDistrict[k] = new DescriptiveStatistics();
                statsVacantPercDistrict[k] = new DescriptiveStatistics();
                statsMigrationsDistrict[k] = new DescriptiveStatistics();
                for (int l = 0; l < this.nrDistricts; l++) {
                    statsMigrationFlowDistricts[k][l] = new DescriptiveStatistics();
                }
            }

            // Add the data from the array
            for (int i = 0; i < this.nrMCs; i++) {
                float totalProperties = this.LT[i][j] + this.ST[i][j] + this.vacant[i][j];
                statsLT.addValue(this.LT[i][j] / totalProperties);
                statsST.addValue(this.ST[i][j] / totalProperties);
                statsVacant.addValue(this.vacant[i][j] / totalProperties);
                statsMigrations.addValue(this.migrations[i][j]);

                // District level
                for (int d = 0; d < this.nrDistricts; d++) {
                    float totalPropertiesDistrict = this.LTByDistrict[i][d][j] + this.STByDistrict[i][d][j]
                            + this.vacantByDistrict[i][d][j];
                    statsLTPercDistrict[d].addValue(this.LTByDistrict[i][d][j] / totalPropertiesDistrict);
                    statsLTDistrict[d].addValue(this.LTByDistrict[i][d][j]);
                    statsSTPercDistrict[d].addValue(this.STByDistrict[i][d][j] / totalPropertiesDistrict);
                    statsVacantPercDistrict[d].addValue(this.vacantByDistrict[i][d][j] / totalPropertiesDistrict);
                    statsMigrationsDistrict[d].addValue(this.migrationsByDistrict[i][d][j]);

                    for (int d2 = 0; d2 < this.nrDistricts; d2++) {
                        statsMigrationFlowDistricts[d][d2].addValue(this.migrationsFlow[i][d][d2]);
                    }
                }
            }

            // Calc mean, average, minimum and maximum for all of them
            this.avgLTPerc[j] = (float) statsLT.getMean();
            this.stdLTPerc[j] = (float) statsLT.getStandardDeviation();
            this.minLTPerc[j] = (float) statsLT.getMin();
            this.maxLTPerc[j] = (float) statsLT.getMax();

            this.avgSTPerc[j] = (float) statsST.getMean();
            this.stdSTPerc[j] = (float) statsST.getStandardDeviation();
            this.minSTPerc[j] = (float) statsST.getMin();
            this.maxSTPerc[j] = (float) statsST.getMax();

            this.avgVacantPerc[j] = (float) statsVacant.getMean();
            this.stdVacantPerc[j] = (float) statsVacant.getStandardDeviation();
            this.minVacantPerc[j] = (float) statsVacant.getMin();
            this.maxVacantPerc[j] = (float) statsVacant.getMax();

            this.avgMigrations[j] = (float) statsMigrations.getMean();
            this.stdMigrations[j] = (float) statsMigrations.getStandardDeviation();
            this.minMigrations[j] = (float) statsMigrations.getMin();
            this.maxMigrations[j] = (float) statsMigrations.getMax();

            // Calculate district-level statistics
            for (int d = 0; d < this.nrDistricts; d++) {
                this.avgLTPercByDistrict[d][j] = (float) statsLTPercDistrict[d].getMean();
                this.stdLTPercByDistrict[d][j] = (float) statsLTPercDistrict[d].getStandardDeviation();
                this.minLTPercByDistrict[d][j] = (float) statsLTPercDistrict[d].getMin();
                this.maxLTPercByDistrict[d][j] = (float) statsLTPercDistrict[d].getMax();

                this.avgLTByDistrict[d][j] = (float) statsLTDistrict[d].getMean();
                this.stdLTByDistrict[d][j] = (float) statsLTDistrict[d].getStandardDeviation();
                this.minLTByDistrict[d][j] = (float) statsLTDistrict[d].getMin();
                this.maxLTByDistrict[d][j] = (float) statsLTDistrict[d].getMax();

                this.avgSTPercByDistrict[d][j] = (float) statsSTPercDistrict[d].getMean();
                this.stdSTPercByDistrict[d][j] = (float) statsSTPercDistrict[d].getStandardDeviation();
                this.minSTPercByDistrict[d][j] = (float) statsSTPercDistrict[d].getMin();
                this.maxSTPercByDistrict[d][j] = (float) statsSTPercDistrict[d].getMax();

                this.avgVacantPercByDistrict[d][j] = (float) statsVacantPercDistrict[d].getMean();
                this.stdVacantPercByDistrict[d][j] = (float) statsVacantPercDistrict[d].getStandardDeviation();
                this.minVacantPercByDistrict[d][j] = (float) statsVacantPercDistrict[d].getMin();
                this.maxVacantPercByDistrict[d][j] = (float) statsVacantPercDistrict[d].getMax();
                this.minVacantPercByDistrict[d][j] = (float) statsVacantPercDistrict[d].getMin();

                this.avgMigrationsByDistrict[d][j] = (float) statsMigrationsDistrict[d].getMean();
                this.stdMigrationsByDistrict[d][j] = (float) statsMigrationsDistrict[d].getStandardDeviation();
                this.minMigrationsByDistrict[d][j] = (float) statsMigrationsDistrict[d].getMin();
                this.maxMigrationsByDistrict[d][j] = (float) statsMigrationsDistrict[d].getMax();

                for (int d2 = 0; d2 < this.nrDistricts; d2++) {
                    this.avgMigrationsFlow[d][d2] = (float) statsMigrationFlowDistricts[d][d2].getMean();
                    this.stdMigrationsFlow[d][d2] = (float) statsMigrationFlowDistricts[d][d2].getStandardDeviation();
                    this.minMigrationsFlow[d][d2] = (float) statsMigrationFlowDistricts[d][d2].getMin();
                    this.maxMigrationsFlow[d][d2] = (float) statsMigrationFlowDistricts[d][d2].getMax();
                }
            }
        }
    }

    /**
     * Returns the percentage of LT properties at the evaluation steps.
     */
    public float[][] getLTPercentageAtEvaluationSteps(int nrEvaluationSteps, int evaluationStep) {
        float[][] LTPercentage = new float[this.nrDistricts][nrEvaluationSteps];
        int evaluationStepIndex = 0;
        for (int i = 0; i < nrSteps; i++) {
            if (i > 0 && i % evaluationStep == 0) {
                for (int j = 0; j < this.nrDistricts; j++) {
                    LTPercentage[j][evaluationStepIndex] = this.avgLTPercByDistrict[j][i];
                }
                evaluationStepIndex++;
            }
        }
        return LTPercentage;
    }

    /**
     * This method is for calculating all the statistical information for the runs
     * of the metrics.
     */
    public void computeMetricsStatistics() {

        for (int j = 0; j < this.nrMetricsSteps; j++) {
            // Create DescriptiveStatistics instances
            DescriptiveStatistics statsSegregationCoefficient = new DescriptiveStatistics();
            DescriptiveStatistics statsInterfaceDensity = new DescriptiveStatistics();
            DescriptiveStatistics statsShannonEntropy = new DescriptiveStatistics();
            DescriptiveStatistics statsMinLTDispersion = new DescriptiveStatistics();
            DescriptiveStatistics statsGiniIndex = new DescriptiveStatistics();

            DescriptiveStatistics[] statsSegregationCoefficientDistrict = new DescriptiveStatistics[this.nrDistricts];
            DescriptiveStatistics[] statsInterfaceDensityDistrict = new DescriptiveStatistics[this.nrDistricts];
            DescriptiveStatistics[] statsShannonEntropyDistrict = new DescriptiveStatistics[this.nrDistricts];
            DescriptiveStatistics[] statsMinLTDispersionDistrict = new DescriptiveStatistics[this.nrDistricts];

            // DescriptiveStatistics objects initialization
            for (int k = 0; k < this.nrDistricts; k++) {
                statsSegregationCoefficientDistrict[k] = new DescriptiveStatistics();
                statsInterfaceDensityDistrict[k] = new DescriptiveStatistics();
                statsShannonEntropyDistrict[k] = new DescriptiveStatistics();
                statsMinLTDispersionDistrict[k] = new DescriptiveStatistics();
            }

            // Add the data from the array
            for (int i = 0; i < this.nrMCs; i++) {
                statsSegregationCoefficient.addValue(this.segregationCoefficient[i][j]);
                statsInterfaceDensity.addValue(this.interfaceDensity[i][j]);
                statsShannonEntropy.addValue(this.shannonEntropy[i][j]);
                statsMinLTDispersion.addValue(this.minLTDispersion[i][j]);
                statsGiniIndex.addValue(this.giniIndex[i][j]);

                // District level
                for (int k = 0; k < this.nrDistricts; k++) {
                    statsSegregationCoefficientDistrict[k].addValue(this.segregationCoefficientByDistrict[i][k][j]);
                    statsInterfaceDensityDistrict[k].addValue(this.interfaceDensityByDistrict[i][k][j]);
                    statsShannonEntropyDistrict[k].addValue(this.shannonEntropyByDistrict[i][k][j]);
                    statsMinLTDispersionDistrict[k].addValue(this.minLTDispersionByDistrict[i][k][j]);
                }
            }

            // calc mean, average, minimum and maximum for all of them
            this.avgSegregationCoefficient[j] = (float) statsSegregationCoefficient.getMean();
            this.stdSegregationCoefficient[j] = (float) statsSegregationCoefficient.getStandardDeviation();
            this.minSegregationCoefficient[j] = (float) statsSegregationCoefficient.getMin();
            this.maxSegregationCoefficient[j] = (float) statsSegregationCoefficient.getMax();

            this.avgInterfaceDensity[j] = (float) statsInterfaceDensity.getMean();
            this.stdInterfaceDensity[j] = (float) statsInterfaceDensity.getStandardDeviation();
            this.minInterfaceDensity[j] = (float) statsInterfaceDensity.getMin();
            this.maxInterfaceDensity[j] = (float) statsInterfaceDensity.getMax();

            this.avgShannonEntropy[j] = (float) statsShannonEntropy.getMean();
            this.stdShannonEntropy[j] = (float) statsShannonEntropy.getStandardDeviation();
            this.minShannonEntropy[j] = (float) statsShannonEntropy.getMin();
            this.maxShannonEntropy[j] = (float) statsShannonEntropy.getMax();

            this.avgMinLTDispersion[j] = (float) statsMinLTDispersion.getMean();
            this.stdMinLTDispersion[j] = (float) statsMinLTDispersion.getStandardDeviation();
            this.minMinLTDispersion[j] = (float) statsMinLTDispersion.getMin();
            this.maxMinLTDispersion[j] = (float) statsMinLTDispersion.getMax();

            this.avgGiniIndex[j] = (float) statsGiniIndex.getMean();
            this.stdGiniIndex[j] = (float) statsGiniIndex.getStandardDeviation();
            this.minGiniIndex[j] = (float) statsGiniIndex.getMin();
            this.maxGiniIndex[j] = (float) statsGiniIndex.getMax();

            // Calculate district-level statistics
            for (int k = 0; k < this.nrDistricts; k++) {
                this.avgSegregationCoefficientByDistrict[j][k] = (float) statsSegregationCoefficientDistrict[k]
                        .getMean();
                this.stdSegregationCoefficientByDistrict[j][k] = (float) statsSegregationCoefficientDistrict[k]
                        .getStandardDeviation();
                this.minSegregationCoefficientByDistrict[j][k] = (float) statsSegregationCoefficientDistrict[k]
                        .getMin();
                this.maxSegregationCoefficientByDistrict[j][k] = (float) statsSegregationCoefficientDistrict[k]
                        .getMax();

                this.avgInterfaceDensityByDistrict[j][k] = (float) statsInterfaceDensityDistrict[k].getMean();
                this.stdInterfaceDensityByDistrict[j][k] = (float) statsInterfaceDensityDistrict[k]
                        .getStandardDeviation();
                this.minInterfaceDensityByDistrict[j][k] = (float) statsInterfaceDensityDistrict[k].getMin();
                this.maxInterfaceDensityByDistrict[j][k] = (float) statsInterfaceDensityDistrict[k].getMax();

                this.avgShannonEntropyByDistrict[j][k] = (float) statsShannonEntropyDistrict[k].getMean();
                this.stdShannonEntropyByDistrict[j][k] = (float) statsShannonEntropyDistrict[k].getStandardDeviation();
                this.minShannonEntropyByDistrict[j][k] = (float) statsShannonEntropyDistrict[k].getMin();
                this.maxShannonEntropyByDistrict[j][k] = (float) statsShannonEntropyDistrict[k].getMax();

                this.avgMinLTDispersionByDistrict[j][k] = (float) statsMinLTDispersionDistrict[k].getMean();
                this.stdMinLTDispersionByDistrict[j][k] = (float) statsMinLTDispersionDistrict[k]
                        .getStandardDeviation();
                this.minMinLTDispersionByDistrict[j][k] = (float) statsMinLTDispersionDistrict[k].getMin();
                this.maxMinLTDispersionByDistrict[j][k] = (float) statsMinLTDispersionDistrict[k].getMax();
            }
        }
    }

    /**
     * This method prints all the steps values (avg and stdev of the MC RUNS) to a
     * stream file (or to the console)
     * 
     * @param writer that is opened before calling the function
     * @param append if true, the data is appended to the file, if false, the file
     *               is overwritten
     */
    public void printTimeSeriesStats(PrintWriter writer, boolean append) {

        String toPrint = "keyNameExp;district;step;LTAvg (%);LTStd (%);LTMin (%);LTMax (%);"
                + "STAvg (%);STStd (%);STMin (%);STMax (%);"
                + "VacantAvg (%);VacantStd (%);VacantMin (%);VacantMax (%);"
                + "LTAvg (total);LTStd (total);LTMin (total);LTMax (total);"
                + "MigrationsAvg;MigrationsStd;MigrationsMin;MigrationsMax;\n";
        for (int d = 0; d < this.nrDistricts; d++) {
            for (int i = 0; i < this.nrSteps; i++) {
                toPrint += this.expName + ";" + d + ";" + i + ";"

                        + String.format(Locale.US, "%.4f", this.avgLTPercByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.stdLTPercByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.minLTPercByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.maxLTPercByDistrict[d][i]) + ";"

                        + String.format(Locale.US, "%.4f", this.avgSTPercByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.stdSTPercByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.minSTPercByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.maxSTPercByDistrict[d][i]) + ";"

                        + String.format(Locale.US, "%.4f", this.avgVacantPercByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.stdVacantPercByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.minVacantPercByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.maxVacantPercByDistrict[d][i]) + ";"

                        + String.format(Locale.US, "%.4f", this.avgLTByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.stdLTByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.minLTByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.maxLTByDistrict[d][i]) + ";"

                        + String.format(Locale.US, "%.4f", this.avgMigrationsByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.stdMigrationsByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.minMigrationsByDistrict[d][i]) + ";"
                        + String.format(Locale.US, "%.4f", this.maxMigrationsByDistrict[d][i]) + "\n";
            }
        }
        if (append) {
            writer.append(toPrint);
            writer.append("\n");
        } else {
            writer.println(toPrint);
        }

    }

    /**
     * This method prints summarized stats (avg and std of MC runs) to a stream file
     * (or to the console)
     * 
     * @append true if we append the line to an existing file, false if we destroy
     *         it first
     * @param writer that is opened before calling the function
     */
    public void printSummaryStats(PrintWriter writer, boolean append) {
        String toPrint = "";
        float totalProperties = this.avgLTPerc[(this.nrSteps - 1)] + this.avgSTPerc[(this.nrSteps - 1)]
                + this.avgVacantPerc[(this.nrSteps - 1)];
        toPrint += "keyNameExp;" + this.expName + ";LT (%);"
                + String.format(Locale.US, "%.4f", this.avgLTPerc[(this.nrSteps - 1)] / totalProperties) + ";"
                + String.format(Locale.US, "%.4f", this.stdLTPerc[(this.nrSteps - 1)] / totalProperties) + ";ST (%);"
                + String.format(Locale.US, "%.4f", this.avgSTPerc[(this.nrSteps - 1)] / totalProperties) + ";"
                + String.format(Locale.US, "%.4f", this.stdSTPerc[(this.nrSteps - 1)] / totalProperties) + ";vacant (%);"
                + String.format(Locale.US, "%.4f", this.avgVacantPerc[(this.nrSteps - 1)] / totalProperties) + ";"
                + String.format(Locale.US, "%.4f", this.stdVacantPerc[(this.nrSteps - 1)] / totalProperties)
                + ";migrations (nr);" + String.format(Locale.US, "%.4f", this.avgMigrations[(this.nrSteps - 1)]) + ";"
                + String.format(Locale.US, "%.4f", this.stdMigrations[(this.nrSteps - 1)]) + ";";

        if (append) {
            writer.append(toPrint);
            writer.append("\n");
        } else {
            writer.println(toPrint);
        }
    }

    /**
     * This method prints summarized stats by district (avg and std of MC runs) to a
     * stream file (or to the console)
     * 
     * @param writer true if we append the line to an existing file, false if we
     *               destroy it first
     * @param append that is opened before calling the function
     */
    public void printSummaryStatsByDistricts(PrintWriter writer, boolean append) {
        String toPrint = "";
        for (int d = 0; d < this.nrDistricts; d++) {
            toPrint += "District" + d + ";LT (%);"
                    + String.format(Locale.US, "%.4f", this.avgLTPercByDistrict[d][(this.nrSteps - 1)]) + ";"
                    + String.format(Locale.US, "%.4f", this.stdLTPercByDistrict[d][(this.nrSteps - 1)]) + ";ST (%);"
                    + String.format(Locale.US, "%.4f", this.avgSTPercByDistrict[d][(this.nrSteps - 1)]) + ";"
                    + String.format(Locale.US, "%.4f", this.stdSTPercByDistrict[d][(this.nrSteps - 1)]) + ";vacant (%);"
                    + String.format(Locale.US, "%.4f", this.avgVacantPercByDistrict[d][(this.nrSteps - 1)]) + ";"
                    + String.format(Locale.US, "%.4f", this.stdVacantPercByDistrict[d][(this.nrSteps - 1)]) + ";migrations (nr);"
                    + String.format(Locale.US, "%.4f", this.avgMigrationsByDistrict[d][(this.nrSteps - 1)]) + ";"
                    + String.format(Locale.US, "%.4f", this.stdMigrationsByDistrict[d][(this.nrSteps - 1)]) + ";"
                    + "\n";
        }
        if (append) {
            writer.append(toPrint);
            writer.append("\n");
        } else {
            writer.println(toPrint);
        }
    }

    /**
     * This method prints summarized stats (avg and std of MC runs) to a stream file
     * (or to the console)
     * 
     * @append true if we append the line to an existing file, false if we destroy
     *         it first
     * @param writer that is opened before calling the function
     */
    public void printSummaryStatsMetrics(PrintWriter writer, boolean append) {
        String toPrint = "keyNameExp;" + this.expName + ";SegregationCoefficient;"
                + String.format(Locale.US, "%.4f", this.avgSegregationCoefficient[(this.nrMetricsSteps - 1)]) + ";"
                + String.format(Locale.US, "%.4f", this.stdSegregationCoefficient[(this.nrMetricsSteps - 1)])
                + ";InterfaceDensity;"
                + String.format(Locale.US, "%.4f", this.avgInterfaceDensity[(this.nrMetricsSteps - 1)]) + ";"
                + String.format(Locale.US, "%.4f", this.stdInterfaceDensity[(this.nrMetricsSteps - 1)])
                + ";ShannonEntropy;"
                + String.format(Locale.US, "%.4f", this.avgShannonEntropy[(this.nrMetricsSteps - 1)]) + ";"
                + String.format(Locale.US, "%.4f", this.stdShannonEntropy[(this.nrMetricsSteps - 1)])
                + ";MinimumLTDispersion;"
                + String.format(Locale.US, "%.4f", this.avgMinLTDispersion[(this.nrMetricsSteps - 1)]) + ";"
                + String.format(Locale.US, "%.4f", this.stdMinLTDispersion[(this.nrMetricsSteps - 1)]) + ";GiniIndex;"
                + String.format(Locale.US, "%.4f", this.avgGiniIndex[(this.nrMetricsSteps - 1)]) + ";"
                + String.format(Locale.US, "%.4f", this.stdGiniIndex[(this.nrMetricsSteps - 1)]);
        if (append) {
            writer.append(toPrint);
            writer.append("\n");
        } else {
            writer.println(toPrint);
        }
    }

    /**
     * This method prints summarized stats by district (avg and std of MC runs) to a
     * stream file (or to the console)
     * 
     * @append true if we append the line to an existing file, false if we destroy
     *         it first
     * @param writer that is opened before calling the function
     */
    public void printSummaryStatsMetricsByDistricts(PrintWriter writer, boolean append) {
        String toPrint = "keyNameExp;district;SegregationCoefficient;InterfaceDensity;ShannonEntropy;MinimumLTDispersion;GiniIndex;";

        for (int d = 0; d < this.nrDistricts; d++) {
            toPrint += this.expName + ";" + d + ";"
                    + String.format(
                            Locale.US, "%.4f", this.avgSegregationCoefficientByDistrict[(this.nrMetricsSteps - 1)][d])
                    + ";"
                    + String.format(Locale.US, "%.4f",
                            this.stdSegregationCoefficientByDistrict[(this.nrMetricsSteps - 1)][d])
                    + ";InterfaceDensity;"
                    + String.format(Locale.US, "%.4f", this.avgInterfaceDensityByDistrict[(this.nrMetricsSteps - 1)][d])
                    + ";"
                    + String.format(Locale.US, "%.4f", this.stdInterfaceDensityByDistrict[(this.nrMetricsSteps - 1)][d])
                    + ";ShannonEntropy;"
                    + String.format(Locale.US, "%.4f", this.avgShannonEntropyByDistrict[(this.nrMetricsSteps - 1)][d])
                    + ";"
                    + String.format(Locale.US, "%.4f", this.stdShannonEntropyByDistrict[(this.nrMetricsSteps - 1)][d])
                    + ";MinimumLTDispersion;"
                    + String.format(Locale.US, "%.4f", this.avgMinLTDispersionByDistrict[(this.nrMetricsSteps - 1)][d])
                    + ";"
                    + String.format(Locale.US, "%.4f", this.stdMinLTDispersionByDistrict[(this.nrMetricsSteps - 1)][d])
                    + "\n";
        }

        if (append) {
            writer.append(toPrint);
            writer.append("\n");
        } else {
            writer.println(toPrint);
        }
    }

    /**
     * This method prints
     * 
     * @append true if we append the line to an existing file, false if we destroy
     *         it first
     * @param writer that is opened before calling the function
     */
    public void printSummaryLTDispersionByDistricts(PrintWriter writer, boolean append) {
        String toPrint = "keyNameExp;district;avgLTDispersion;stdLTDispersion;minLTDispersion;maxLTDispersion;\n";

        for (int d = 0; d < this.nrDistricts; d++) {
            toPrint += this.expName + ";" + d + ";"
                    + String.format(Locale.US, "%.4f", this.avgMinLTDispersionByDistrict[(this.nrMetricsSteps - 1)][d])
                    + ";"
                    + String.format(Locale.US, "%.4f", this.stdMinLTDispersionByDistrict[(this.nrMetricsSteps - 1)][d])
                    + ";"
                    + String.format(Locale.US, "%.4f", this.minMinLTDispersionByDistrict[(this.nrMetricsSteps - 1)][d])
                    + ";"
                    + String.format(Locale.US, "%.4f", this.maxMinLTDispersionByDistrict[(this.nrMetricsSteps - 1)][d])
                    + "\n";
        }

        if (append) {
            writer.append(toPrint);
            writer.append("\n");
        } else {
            writer.println(toPrint);
        }
    }

    /**
     * This method prints
     * 
     * @append true if we append the line to an existing file, false if we destroy
     *         it first
     * @param writer that is opened before calling the function
     */
    public void printSummaryMigrationsFlowByDistricts(PrintWriter writer, boolean append) {
        String toPrint = "keyNameExp;districtOut;districtIn;avgMigrationsFlow;stdMigrationsFlow;minMigrationsFlow;maxMigrationsFlow;\n";

        for (int d = 0; d < this.nrDistricts; d++) {
            for (int d2 = 0; d2 < this.nrDistricts; d2++) {
                toPrint += this.expName + ";" + d + ";" + d2 + ";"
                        + String.format(Locale.US, "%.4f", this.avgMigrationsFlow[d][d2])
                        + ";"
                        + String.format(Locale.US, "%.4f", this.stdMigrationsFlow[d][d2])
                        + ";"
                        + String.format(Locale.US, "%.4f", this.minMigrationsFlow[d][d2])
                        + ";"
                        + String.format(Locale.US, "%.4f", this.maxMigrationsFlow[d][d2])
                        + "\n";
            }
        }
        
        if (append) {
            writer.append(toPrint);
            writer.append("\n");
        } else {
            writer.println(toPrint);
        }
    }

    /**
     * This method prints (by appending to an existing file) the summarized stats
     * (avg and std of MC runs) to a stream file (or to the console)
     * 
     * @param writer that is opened before calling the function
     */
    public void appendSummaryStats(PrintWriter writer) {
        printSummaryStats(writer, true);
    }

    /**
     * This method prints all the stats of the MC runs (by appending to an existing
     * file) to a stream file (or to the console)
     * 
     * @param writer that is opened before calling the function
     */
    public void appendAllStats(PrintWriter writer) {
        printAllStats(writer, true);
    }

    /**
     * This method prints all statistics for MC executions at the map level to a
     * stream file (or to the console).
     * 
     * @param writer that is opened before calling the function
     * @append true if we append the line to an existing file, false if we destroy
     *         it first
     */
    public void printAllStats(PrintWriter writer, boolean append) {

        for (int i = 0; i < this.nrMCs; i++) {
            float totalProperties = this.LT[i][(this.nrSteps - 1)] + this.ST[i][(this.nrSteps - 1)]
                    + this.vacant[i][(this.nrSteps - 1)];
            String toPrint = "keyNameExp;" + this.expName + ";MCrun;" + i + ";LT (%);"
                    + String.format(Locale.US, "%.4f", (this.LT[i][(this.nrSteps - 1)]) / totalProperties) + ";ST (%);"
                    + String.format(Locale.US, "%.4f", (this.ST[i][(this.nrSteps - 1)]) / totalProperties)
                    + ";vacant (%);"
                    + String.format(Locale.US, "%.4f", (this.vacant[i][(this.nrSteps - 1)]) / totalProperties)
                    + ";migrations;" + String.format(Locale.US, "%d", (this.migrations[i][(this.nrSteps - 1)])) + ";\n";

            if (append)
                writer.append(toPrint);
            else
                writer.print(toPrint);
        }
    }

    /**
     * This method prints all the stats of the MC runs at the district level to a
     * stream file (or to the console)
     * 
     * @param writer that is opened before calling the function
     * @append true if we append the line to an existing file, false if we destroy
     *         it first
     */
    public void printAllStatsByDistrict(PrintWriter writer, boolean append) {

        String toPrint = "";
        for (int i = 0; i < this.nrMCs; i++) {
            for (int d = 0; d < this.nrDistricts; d++) {
                float totalPropertiesByDistrict = this.LTByDistrict[i][d][(this.nrSteps - 1)]
                        + this.STByDistrict[i][d][(this.nrSteps - 1)] + this.vacantByDistrict[i][d][(this.nrSteps - 1)];
                toPrint += "keyNameExp;"
                        + this.expName + ";MCrun;" + i + ";District;" + d + ";LT (%);" + String.format(Locale.US,
                                "%.4f", (this.LTByDistrict[i][d][(this.nrSteps - 1)]) / totalPropertiesByDistrict)
                        + ";ST (%);"
                        + String.format(Locale.US, "%.4f",
                                (this.STByDistrict[i][d][(this.nrSteps - 1)]) / totalPropertiesByDistrict)
                        + ";vacant (%);"
                        + String.format(Locale.US, "%.4f",
                                (this.vacantByDistrict[i][d][(this.nrSteps - 1)]) / totalPropertiesByDistrict)
                        + ";migrations;"
                        + String.format(Locale.US, "%d", (this.migrationsByDistrict[i][d][(this.nrSteps - 1)])) + ";\n";
            }
        }   
        if (append) {
            writer.append(toPrint);
            writer.append("\n");
        } else {
            writer.println(toPrint);
        }     
    }

    /**
     * This method prints summarized stats of the last quartile of the simulation
     * (avg and std of MC runs) at the map level to a stream file (or to the
     * console)
     * 
     * @append true if we append the line to an existing file, false if we destroy
     *         it first
     * @param writer that is opened before calling the function
     */
    public void printSummaryStatsByAveragingLastQuartile(PrintWriter writer, boolean append) {

        double lastQuartileLT = 0.;
        double lastQuartileST = 0.;
        double lastQuartileVacant = 0.;
        double lastQuartileMigrations = 0.;

        double lastQuartileLTStd = 0.;
        double lastQuartileSTStd = 0.;
        double lastQuartileVacantStd = 0.;
        double lastQuartileMigrationsStd = 0.;

        // check the number of steps which means the last 25% of them
        int quartileSteps = (int) Math.round(0.25 * this.nrSteps);

        for (int j = 1; j <= quartileSteps; j++) {
            // averaging the MC outputs for the last quartile of the simulation
            lastQuartileLT += this.avgLTPerc[(this.nrSteps - j)];
            lastQuartileST += this.avgSTPerc[(this.nrSteps - j)];
            lastQuartileVacant += this.avgVacantPerc[(this.nrSteps - j)];
            lastQuartileMigrations += this.avgMigrations[(this.nrSteps - j)];

            // averaging the MC stdev outputs for the last quartile of the simulation
            lastQuartileLTStd += this.stdLTPerc[(this.nrSteps - j)];
            lastQuartileSTStd += this.stdSTPerc[(this.nrSteps - j)];
            lastQuartileVacantStd += this.stdVacantPerc[(this.nrSteps - j)];
            lastQuartileMigrationsStd += this.stdMigrations[(this.nrSteps - j)];

        }

        lastQuartileLT /= quartileSteps;
        lastQuartileST /= quartileSteps;
        lastQuartileVacant /= quartileSteps;
        lastQuartileMigrations /= quartileSteps;

        lastQuartileLTStd /= quartileSteps;
        lastQuartileSTStd /= quartileSteps;
        lastQuartileVacantStd /= quartileSteps;
        lastQuartileMigrationsStd /= quartileSteps;

        String toPrint = "LQkeyNameExp;" + this.expName + ";LTLQ (%);" + String.format(Locale.US, "%.4f", lastQuartileLT)
                + ";" + String.format(Locale.US, "%.4f", lastQuartileLTStd) + ";STLQ (%);"
                + String.format(Locale.US, "%.4f", lastQuartileST) + ";"
                + String.format(Locale.US, "%.4f", lastQuartileSTStd) + ";vacantLQ (%);"
                + String.format(Locale.US, "%.4f", lastQuartileVacant) + ";"
                + String.format(Locale.US, "%.4f", lastQuartileVacantStd) + ";migrationsLQ (nr);"
                + String.format(Locale.US, "%.4f", lastQuartileMigrations) + ";"
                + String.format(Locale.US, "%.4f", lastQuartileMigrationsStd) + ";";

        if (append) {
            writer.append(toPrint);
        } else {
            writer.println(toPrint);
        }

    }

    /**
     * This method prints summarized stats of the last quartile of the simulation
     * (avg and std of MC runs) at the district level to a stream file (or to the
     * console)
     * 
     * @append true if we append the line to an existing file, false if we destroy
     *         it first
     * @param writer that is opened before calling the function
     */
    public void printSummaryStatsByDistrictByAveragingLastQuartile(PrintWriter writer, boolean append) {

        double lastQuartileLTByDistrict = 0.;
        double lastQuartileSTByDistrict = 0.;
        double lastQuartileVacantByDistrict = 0.;
        double lastQuartileMigrationsByDistrict = 0.;

        double lastQuartileLTByDistrictStd = 0.;
        double lastQuartileSTByDistrictStd = 0.;
        double lastQuartileVacantByDistrictStd = 0.;
        double lastQuartileMigrationsByDistrictStd = 0.;

        // check the number of steps which means the last 25% of them
        int quartileSteps = (int) Math.round(0.25 * this.nrSteps);

        String toPrint = "";
        for (int d = 0; d < this.nrDistricts; d++) {

            for (int j = 1; j <= quartileSteps; j++) {
                // averaging the MC outputs for the last quartile of the simulation
                lastQuartileLTByDistrict += this.avgLTPercByDistrict[d][(this.nrSteps - j)];
                lastQuartileSTByDistrict += this.avgSTPercByDistrict[d][(this.nrSteps - j)];
                lastQuartileVacantByDistrict += this.avgVacantPercByDistrict[d][(this.nrSteps - j)];
                lastQuartileMigrationsByDistrict += this.avgMigrationsByDistrict[d][(this.nrSteps - j)];

                // averaging the MC stdev outputs for the last quartile of the simulation
                lastQuartileLTByDistrictStd += this.stdLTPercByDistrict[d][(this.nrSteps - j)];
                lastQuartileSTByDistrictStd += this.stdSTPercByDistrict[d][(this.nrSteps - j)];
                lastQuartileVacantByDistrictStd += this.stdVacantPercByDistrict[d][(this.nrSteps - j)];
                lastQuartileMigrationsByDistrictStd += this.stdMigrationsByDistrict[d][(this.nrSteps - j)];

            }

            lastQuartileLTByDistrict /= quartileSteps;
            lastQuartileSTByDistrict /= quartileSteps;
            lastQuartileVacantByDistrict /= quartileSteps;
            lastQuartileMigrationsByDistrict /= quartileSteps;

            lastQuartileLTByDistrictStd /= quartileSteps;
            lastQuartileSTByDistrictStd /= quartileSteps;
            lastQuartileVacantByDistrictStd /= quartileSteps;
            lastQuartileMigrationsByDistrictStd /= quartileSteps;

            toPrint += "LQkeyNameExp;" + this.expName + "District" + d + ";LTLQ (%);"
                    + String.format(Locale.US, "%.4f", lastQuartileLTByDistrict) + ";"
                    + String.format(Locale.US, "%.4f", lastQuartileLTByDistrictStd) + ";STLQ (%);"
                    + String.format(Locale.US, "%.4f", lastQuartileSTByDistrict) + ";"
                    + String.format(Locale.US, "%.4f", lastQuartileSTByDistrictStd) + ";vacantLQ (%);"
                    + String.format(Locale.US, "%.4f", lastQuartileVacantByDistrict) + ";"
                    + String.format(Locale.US, "%.4f", lastQuartileVacantByDistrictStd) + ";migrationsLQ (nr);"
                    + String.format(Locale.US, "%.4f", lastQuartileMigrationsByDistrict) + ";"
                    + String.format(Locale.US, "%.4f", lastQuartileMigrationsByDistrictStd) + ";";
        }
        if (append) {
            writer.append(toPrint);
            writer.append("\n");
        } else {
            writer.println(toPrint);
        }

    }

    /**
     * This method prints all the averaging stats in the last quartile of the
     * simulation for all the MC runs at the map level to a stream file (or to the
     * console)
     * 
     * @param writer that is opened before calling the function
     * @append true if we append the line to an existing file, false if we destroy
     *         it first
     */
    public void printAllStatsByAveragingLastQuartile(PrintWriter writer, boolean append) {

        for (int i = 0; i < this.nrMCs; i++) {

            // Map-level
            double lastQuartileLT = 0.;
            double lastQuartileST = 0.;
            double lastQuartileVacant = 0.;
            double lastQuartileMigrations = 0.;

            // check the number of steps which means the last 25% of them
            int quartileSteps = (int) Math.round(0.25 * this.nrSteps);

            for (int j = 1; j <= quartileSteps; j++) {
                float totalProperties = this.LT[i][(this.nrSteps - j)] + this.ST[i][(this.nrSteps - j)]
                        + this.vacant[i][(this.nrSteps - j)];
                lastQuartileLT += this.LT[i][(this.nrSteps - j)] / totalProperties;
                lastQuartileST += this.ST[i][(this.nrSteps - j)] / totalProperties;
                lastQuartileVacant += this.vacant[i][(this.nrSteps - j)] / totalProperties;
                lastQuartileMigrations += this.migrations[i][(this.nrSteps - j)];

            }

            lastQuartileLT /= quartileSteps;
            lastQuartileST /= quartileSteps;
            lastQuartileVacant /= quartileSteps;
            lastQuartileMigrations /= quartileSteps;

            String toPrint = "LQKeyNameExp;" + this.expName + ";MCrun;" + i + ";LTLQ;"
                    + String.format(Locale.US, "%.4f", lastQuartileLT) + ";STLQ;"
                    + String.format(Locale.US, "%.4f", lastQuartileST) + ";vacantLQ;"
                    + String.format(Locale.US, "%.4f", lastQuartileVacant) + ";migrationsLQ;"
                    + String.format(Locale.US, "%.4f", lastQuartileMigrations) + ";\n";

            if (append) {
                writer.append(toPrint);
            } else {
                writer.print(toPrint);
            }

        }
    }

    /**
     * This method prints all the averaging stats in the last quartile of the
     * simulation for all the MC runs at the district level to a stream file (or to
     * the console)
     * 
     * @param writer that is opened before calling the function
     * @append true if we append the line to an existing file, false if we destroy
     *         it first
     */
    public void printAllStatsByDistrictByAveragingLastQuartile(PrintWriter writer, boolean append) {

        for (int i = 0; i < this.nrMCs; i++) {

            // District-level
            float[] lastQuartileLTByDistrict = new float[this.nrDistricts];
            float[] lastQuartileSTByDistrict = new float[this.nrDistricts];
            float[] lastQuartileVacantByDistrict = new float[this.nrDistricts];
            float[] lastQuartileMigrationsByDistrict = new float[this.nrDistricts];

            // check the number of steps which means the last 25% of them
            int quartileSteps = (int) Math.round(0.25 * this.nrSteps);

            for (int j = 1; j <= quartileSteps; j++) {

                // District-level
                for (int k = 0; k < this.nrDistricts; k++) {
                    float totalPropertiesDistrict = this.LTByDistrict[i][k][(this.nrSteps - j)]
                            + this.STByDistrict[i][k][(this.nrSteps - j)]
                            + this.vacantByDistrict[i][k][(this.nrSteps - j)];
                    lastQuartileLTByDistrict[k] += this.LTByDistrict[i][k][(this.nrSteps - j)]
                            / totalPropertiesDistrict;
                    lastQuartileSTByDistrict[k] += this.STByDistrict[i][k][(this.nrSteps - j)]
                            / totalPropertiesDistrict;
                    lastQuartileVacantByDistrict[k] += this.vacantByDistrict[i][k][(this.nrSteps - j)]
                            / totalPropertiesDistrict;
                    lastQuartileMigrationsByDistrict[k] += this.migrationsByDistrict[i][k][(this.nrSteps - j)];
                }
            }

            for (int d = 0; d < this.nrDistricts; d++) {
                lastQuartileLTByDistrict[d] /= quartileSteps;
                lastQuartileSTByDistrict[d] /= quartileSteps;
                lastQuartileVacantByDistrict[d] /= quartileSteps;
                lastQuartileMigrationsByDistrict[d] /= quartileSteps;
            }

            String toPrint = "LQKeyNameExp;" + this.expName + ";MCrun;" + i;
            for (int k = 0; k < this.nrDistricts; k++) {
                toPrint += ";LTByDistrictLQ;" + String.format(Locale.US, "%.4f", lastQuartileLTByDistrict[k])
                        + ";STByDistrictLQ;" + String.format(Locale.US, "%.4f", lastQuartileSTByDistrict[k])
                        + ";vacantByDistrictLQ;" + String.format(Locale.US, "%.4f", lastQuartileVacantByDistrict[k])
                        + ";migrationsByDistrictLQ;"
                        + String.format(Locale.US, "%.4f", lastQuartileMigrationsByDistrict[k]) + ";";
            }

            if (append) {
                writer.append(toPrint);
            } else {
                writer.print(toPrint);
            }

        }
    }

    /**
     * This method prints the fitness file header 
     * 
     * @param writer true if we append the line to an existing file, false if we
     *               destroy it first
     * @param append that is opened before calling the function
     */
    public void printFitnessFileHeader(PrintWriter writer, boolean append) {
        String toPrint = "keyNameExp;Fitness;";
        
        if (append) {
            writer.append(toPrint);
            writer.append("\n");
        } else {
            writer.println(toPrint);
        }
    }

    /**
     * This method prints fitness stats by simulation run to a
     * stream file (or to the console)
     * 
     * @param writer true if we append the line to an existing file, false if we
     *               destroy it first
     * @param append that is opened before calling the function
     */
    public void printFitnessStats(PrintWriter writer, boolean append) {
        String toPrint = this.expName + ";" + this.fitness + ";";
        
        if (append) {
            writer.append(toPrint);
            writer.append("\n");
        } else {
            writer.println(toPrint);
        }
    }
}
