package ugr.research.controller;

import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

import ugr.research.model.*;
import ugr.research.statistics.Statistics;
import ugr.research.util.Functions;

/** 
 * Controller
 * 
 * This class is the controller to call the model
 * It calls the model, run it to get all the steps and returns a list
 * of simulated values
 * 
 * @author mchica, jfrobles
 * @date 2021/04/15, 2025/01/11
 * @place Las Palmas GC, Granada
 * 
 */

public class Controller {

	// LOGGING
	private static final Logger log = Logger.getLogger( Model.class.getName() );
	
	protected Model model = null;
	
	/**
	 * @return the ModelParameters object where all the parameters are defined
	 */
	public ModelParameters getModelParameters() {
		return model.getParametersObject();
	}


	/**
	 * Set the ModelParameters object for all the defined parameters 
	 */
	public void setModelParameters(ModelParameters _params) {
		model.setParametersObject(_params);
	}

	/**
	 * @return the number of evaluation steps in the model
	 */
	public int getModelEvaluationSteps() {
		return model.getEvaluationSteps();
	}

	/**
	 * @return the number of districts in the model
	 */
	public int getModelNrDistricts() {
		return model.getNrDistricts();
	}
	
	/**
	 * Constructor having config, seed and maxSteps
	 */
	public Controller(ModelParameters _params, String _paramsFile) {
				
		Model.setConfigFileName(_paramsFile);
		
		this.model = new Model(_params);
	}
		
	
	/**
	 * Run the model one time
	 * @return the statistics after running the model
	 * 
	 */
	public Statistics runModel() {
		
		ModelParameters parameters = model.getParametersObject();
		// Statistics object to store results
		Statistics stats = new Statistics(parameters.getRunsMC(),
				parameters.getMaxSteps(), model.getNrDistricts());

		// Initialize metric statistics if metrics are active
		if (model.getParametersObject().getMetricsActive()) {
			stats.initializeMetricStatistics(parameters.getRunsMC(), parameters.getMetricsTimeStep(), model.getNrDistricts());
		}

		if (!parameters.isModelEvaluation()) {
			log.log(Level.FINE, "\n**Starting MC sim\n");
			log.log (Level.FINE, "\n" + model.getParametersObject().export()  + "\n");	
			System.out.print("\nMC runs (" + model.getParametersObject().getRunsMC() + "): ");
		}
		
		for (int i = 0; i <  model.getParametersObject().getRunsMC(); i++) {
						
			// Migration flow matrix
			int[][] migrationFlowMatrix = new int[model.getNrDistricts()][model.getNrDistricts()];
			// for each MC run we start the model and run its 
			model.start();
			int currentStep = 0;

			do {
				currentStep = (int) model.schedule.getSteps();

				// Check if we need to modify the properties distribution
				if (currentStep % model.getCheckoutStep() == 0 && currentStep > 0 && !parameters.isTheoreticalModel()) {
					model.modifyPropertiesDistributionFromModelData(currentStep);
					model.updateEconomicEfforts(currentStep); // Update the economic efforts
				}

				// Mutate ST properties if the current step is a mutation step
				if (currentStep % model.getMutationStep() == 0) {
					model.mutateSTProperties(currentStep);
				}

				// Fill the vacant positions reference after the ST migration phase (if it is active)
				model.fillVacantPositionsReference();
				
				if (!model.schedule.step(model)) break; // Run the model step
				model.updateMigratedProperties(currentStep); // Check if migration is planned for the current step
				model.clearOwnersMigrationOrder(); // Clean the owners migration order for the next step 
				
				// Print statistics if verbose
				if (model.getParams().getMetricsVerbose()) {
					System.out.println(model.printStatistics());
				}

				// Check if the current step is the last step considering the periodicity set in the model
				// to get the migration flow
				if (currentStep > 0 && currentStep % model.getLastStepFromPeriodicity() == 0) {
					migrationFlowMatrix = model.getMigrationFlowMatrix();
				}
			} while (model.schedule.getSteps() < model.getParametersObject().getMaxSteps());			

			model.finish();	
						
			// Store to the stats object
			int nrSteps = model.getParametersObject().getMaxSteps();
			stats.setLTForRun(i, Arrays.copyOf(model.getLTPropertiesCounterArray(), nrSteps));
			stats.setSTForRun(i, Arrays.copyOf(model.getSTPropertiesCounterArray(), nrSteps));
			stats.setVacantForRun(i, Arrays.copyOf(model.getAvailablePropertiesCounterArray(), nrSteps));
			stats.setMigrationsForRun(i, Arrays.copyOf(model.getMigrationCounterArray(), nrSteps));
			stats.setMigrationFlowForRun(i, Functions.copyInt2DArray(migrationFlowMatrix));
			for (int d = 0; d < model.getNrDistricts(); d++) {
				stats.setLTForRunAndDistrict(i, d, Arrays.copyOf(model.getLTPropertiesCounterByDistrictArray(d), nrSteps));
				stats.setSTForRunAndDistrict(i, d, Arrays.copyOf(model.getSTPropertiesCounterByDistrictArray(d), nrSteps));
				stats.setVacantForRunAndDistrict(i, d, Arrays.copyOf(model.getAvailablePropertiesCounterByDistrictArray(d), nrSteps));
				stats.setMigrationsForRunAndDistrict(i, d, Arrays.copyOf(model.getMigrationCounterByDistrictArray(d), nrSteps));
			}

			if (model.getParametersObject().getMetricsActive()) {
				stats.setSegregationCoefficientForRun(i, Arrays.copyOf(model.getSegregationCoefficientArray(), nrSteps));
				stats.setInterfaceDensityForRun(i, Arrays.copyOf(model.getInterfaceDensityArray(), nrSteps));
				stats.setShannonEntropyForRun(i, Arrays.copyOf(model.getShannonEntropyArray(), nrSteps));
				stats.setMinLTDispersionForRun(i, Arrays.copyOf(model.getMinLTDispersionArray(), nrSteps));
				stats.setGiniIndexForRun(i, Arrays.copyOf(model.getGiniIndexArray(), nrSteps));
				// District level
				for (int d = 0; d < model.getNrDistricts(); d++) {
					stats.setSegregationCoefficientForRunAndDistrict(i, d, model.getSegregationCoefficientByDistrictArray(d));
					stats.setInterfaceDensityForRunAndDistrict(i, d, model.getInterfaceDensityByDistrictArray(d));
					stats.setShannonEntropyForRunAndDistrict(i, d, model.getShannonEntropyByDistrictArray(d));
					stats.setMinLTDispersionForRunAndDistrict(i, d, model.getMinLTDispersionByDistrictArray(d));
				}
			}
			
			// Log results
			if (!model.getParametersObject().isModelEvaluation()) {
				log.log(Level.FINE, "Statistics for MC-" + (i+1) + "\n" + 
					model.printStatistics() + "\n");
				log.log(Level.FINE, "MC-" + (i+1) + "/" + 
					model.getParametersObject().getRunsMC() + " ended\n\n");
				System.out.print(".");
			}
		}						

		if (!model.getParametersObject().isModelEvaluation()) {
			System.out.println(" -> Ended!");
		}
											
		return stats;
			
	}
		
}
