package ugr.research.test;

import java.io.PrintWriter;

import ugr.research.model.Model;
import ugr.research.model.ModelParameters;

public class PropertyDistribution {
    public static void main(String[] args) {
        ModelParameters modelParameters = new ModelParameters();
		modelParameters.readParameters(args[0]);
		PrintWriter out = new PrintWriter(System.out, true);
		modelParameters.printParameters(out);

		Model model = new Model(modelParameters);
		model.launchPropertyDistribution();
    }
}
