package ugr.research.calibration;

import java.util.logging.Logger;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import org.uma.jmetal.util.observable.Observable;
import org.uma.jmetal.util.observer.Observer;
import org.uma.jmetal.solution.integersolution.IntegerSolution;

/**
 * Observer designed to track convergence of jMetal algorithms.
 * 
 * It receives Map<String, Object> with algorithm information and logs the best
 * objective value at regular evaluation intervals.
 * 
 * Expected keys in the map:
 * 
 * - "EVALUATIONS" -> Integer
 * 
 * - "POPULATION" -> List<IntegerSolution>
 */
public class ConvergenceObserver implements Observer<Map<String, Object>> {

    private final int frequency;
    private final Logger logger = Logger.getLogger(ConvergenceObserver.class.getName());

    /**
     * Constructor for the ConvergenceObserver.
     * 
     * @param frequency The frequency at which to log convergence information.
     */
    public ConvergenceObserver(int frequency) {
        this.frequency = frequency;
        logger.setLevel(Level.INFO);
    }

    /**
     * Updates the observer with the latest algorithm data.
     * 
     * @param observable The observable object that triggered the update.
     * @param data The data containing the algorithm information.
     */
    @Override
    public void update(Observable<Map<String, Object>> observable, Map<String, Object> data) {

        if (data == null) {
            return;
        }

        Object evalsObj = data.get("EVALUATIONS");
        if (!(evalsObj instanceof Integer)) {
            return;
        }
        int evals = (Integer) evalsObj;

        if (evals <= 0 || evals % frequency != 0) {
            return;
        }

        @SuppressWarnings("unchecked")
        List<IntegerSolution> population = (List<IntegerSolution>) data.get("POPULATION");

        if (population == null || population.isEmpty()) {
            return;
        }

        // Best solution according to the first objective (minimization of -MAPE)
        IntegerSolution best = population.stream().min(Comparator.comparingDouble(s -> s.objectives()[0]))
                .orElse(population.get(0));

        double objective = -best.objectives()[0]; // -MAPE (since the original problem is maximization)
        logger.info(String.format("GA progress - evaluations: %d | best objective: %.4f | best vars: %s", evals,
                objective, best.variables()));
    }
}
