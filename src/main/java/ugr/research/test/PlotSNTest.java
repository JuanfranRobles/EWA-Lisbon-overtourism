package ugr.research.test;

import java.io.PrintWriter;

import sim.util.Bag;
import ugr.research.model.Model;
import ugr.research.model.ModelParameters;
import ugr.research.model.OwnerAgent;

public class PlotSNTest {
    
    public static void main(String[] args) {
        // Initialization of the agents
		Bag owners = new Bag();

        ModelParameters modelParameters = new ModelParameters();
		modelParameters.readParameters(args[0]);
		PrintWriter out = new PrintWriter(System.out, true);
		modelParameters.printParameters(out);

		Model model = new Model(modelParameters);
		model.generatePropertiesForDistricts();

		for (int i = 0; i < modelParameters.getNrAgents(); i++) {

			// Initialize the agents properties
			 
			// generate the agent, push in the bag, and schedule
			OwnerAgent cl = new OwnerAgent(i);

			// Add agent to the list and schedule
			owners.add(cl);

		}

        model.distributeOccupiedPropertiesConsideringAvg(owners);
        model.plotSaveAdditionalInfo(100);
    }
}
