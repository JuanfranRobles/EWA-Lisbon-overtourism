# Tourism gentrification and resident displacement in cities: a data-driven spatial agent-based model

This repository contains the code of the agent-based model framework used to study the dynamics of overtourism and its impact on social segregation in the Lisbon city municipality. This model simulates the complex interactions between residents, tourists, and property owners, focusing on how short-term rental accommodations and economic factors affect long-term housing availability and social patterns.

## 1. Project Overview

This research project implements an agent-based model to analyze:
- **Overtourism dynamics** and their impact on urban housing markets
- **Social segregation patterns** emerging from tourism pressure
- **Property market dynamics** with short-term (ST), long-term (LT), vacant and blocked accommodations
- **Resident migration patterns** based on satisfaction thresholds and touristic pressure

The model has been calibrated using real data from Lisbon, Portugal, and includes both empirical and theoretical scenarios for comprehensive analysis.

The data used to feed the **Lisbon scenario** can be found in the [data](/data) folder.
- Housing distribution data is available in the `housing_distribution.xlsx` file.
- Economical data is available in the `economical_data.xlsx` file.
- Scenario data is available in the `base_scenarios_data.xlsx` file.
- The sensitivity analysis performed on each scenario can be found in `sa_scenarios_data.xlsx` file.
- The initialization data for the Lisbon model, including the grid representation of the city’s districts, is stored in the `LisbonData.json` file.
- The initialization data for the six-districts theoretical model is stored in the `Six_Districts_Concentric.json` file.

## 2. Architecture

### Core Components

- **Model Engine**: Built on [MASON Multi-Agent Simulation framework](https://github.com/eclab/mason)
- **Agent System**: Owner agents (LT) with decision-making capabilities
- **Spatial Representation**: Grid-based urban environment with a district-level structure generated in [GeoPandas](https://geopandas.org/en/stable/) (see [tutorial](https://dmnfarrell.github.io/plotting/geopandas-grids)) from [Lisbon’s municipal GIS district data](https://geodados-cml.hub.arcgis.com/datasets/7322f3fe2a574a97a9accfd4dcec81e0/explore?layer=0&location=38.738396%2C-9.162245%2C12).
- **Social Networks**: Graph-based social interactions using [GraphStream](https://graphstream-project.org/)
- **Calibration Framework**: Automated parameter optimization using [jMetal](https://jmetal.github.io/jMetal/)
- **Statistical Analysis**: Comprehensive metrics and sensitivity analysis tools

### Key Features

- **Multiple Scenario Support**: Real-world (Lisbon) and theoretical configurations

The figures below show the GIS data of the Lisbon city districts and its grid representation:

![Lisbon_districts_GIS](/images/Lisbon_districts_GIS.png "Lisbon city districts GIS data")

![Lisbon_districts_grid](/images/Lisbon_districts_grid.png "Lisbon city districts grid representation")

- **Monte Carlo Simulations**: Statistical robustness through multiple runs
- **Sensitivity Analysis**: Comprehensive parameter space exploration
- **Calibration System**: Automated fitting to historical data

The figure below shows the calibration results over time for the Lisbon scenario, comparing historical and simulated values:

![Lisbon_calibration_result](/images/calibration_result_all_districts.png "Lisbon calibration result data")

- **Visualization Tools**: Extensive plotting and mapping capabilities
- **Migration Modeling**: Complex agent movement patterns with satisfaction thresholds

## 3. Key Parameters

The model includes numerous configurable parameters:

### Experience-based weighted attraction (EWA) model Parameters
- `alpha (α)`: Weight for economic and social pressures
- `delta (δ)`: Weight for destination cell payoff
- `phi (φ)`: Weight for attraction of past cells
- `initialAttraction (d)`: the value of initial attraction for destination cells

### Behavioral Parameters
- `satisfactionThreshold (T)`: Schelling-like tolerance parameter
- `numMigrationAlternatives (M)`: Choice options for migrants

### Housing Market Parameters
- `rateSTProperties`: Short-term rental ratio
- `densityHousing`: Housing density distribution
- `rateBlockedCells`: Unavailable property percentage

## 4. Getting Started

### Prerequisites

- **Java 25** or higher
- **Apache Maven** for dependency management
- **Python 3.x** for plotting scripts (optional, for visualization)

### Dependencies

### Core Java Dependencies
- **MASON 20**: Multi-agent simulation framework
- **GraphStream 2.0**: Graph visualization and analysis
- **Apache Commons**: Utilities and mathematical functions
- **Google Guava**: Additional utilities
- **jMetal 6.10**: Single and Multi-objective optimization

### Python Dependencies (for plotting)
- **pandas**: Data manipulation
- **matplotlib**: Basic plotting
- **seaborn**: Statistical visualization
- **plotly**: Interactive plots
- **geopandas**: Geospatial analysis

### Installation

1. Clone the repository:
```bash
git clone https://github.com/JuanfranRobles/abm-overtourism-segregation.git
cd abm-overtourism-segregation
```

2. Build the project using Maven:
```bash
mvn clean package
```

3. The executable JAR will be created as `OvertourismModel.jar`

### Basic Usage

Run a parameterized simulation (from command line):
```java -jar OvertourismModel.jar \
  -paramsFile "./config/model/Lisbon/config/params_Lisbon_base.properties" \
  -outputFile "Lisbon_base" \
  -modelDataFile "./config/model/Lisbon/data/LisbonData.json" \
  -MCRuns 30 \
  -alpha 0.36 \
  -delta 0.2 \
  -phi 0.5 \
  -numMigrationAlternatives 60 \
  -satisfactionThreshold 4 \
  -initialAttraction 0.93 \
  -moveOnlyLT true \
  -considerSameOwner true \
  -speedOfMigration 1.0 \
  -outputLattice false \
  -outputLatticeStep 6 \
  -metricsActive true \
  -metricsVerbose false \
  -metricsTimeStep 6 \
  -modelEvaluation false \
  -printFitness false \
  -periodicity MONTHLY \
  -theoreticalModel false
```

Run a simple simulation for a theoretical scenario using a configuration file:
```bash
java -jar OvertourismModel.jar -paramsFile config/model/Theoretical/config/params_4900agents_REGULAR_Moore_nbhd_6Districts_Concentric_Ring.properties -outputFile Theoretical_base
```

Run a simple simulation for the Lisbon scenario using a configuration file:
```bash
java -jar OvertourismModel.jar -paramsFile config/model/Lisbon/config/params_Lisbon_base.properties -outputFile Lisbon_base
```

Run with sensitivity analysis:
```bash
java -jar OvertourismModel.jar -paramsFile config/model/Theoretical/config/params_4900agents_REGULAR_Moore_nbhd_6Districts_Concentric_Ring.properties -outputFile Theoretical_base -SA_ALPHA
```

**OPTIONAL**: If you're using Visual Studio Code or a variant, the launch configurations are already defined in `.vscode/launch.json`. Simply run the desired configuration from the debug panel.

## 5. Project Structure

```
├── src/main/java/ugr/research/     # Core Java source code
│   ├── model/                       # Model engine and agents
│   ├── calibration/                 # Parameter optimization
│   ├── view/                        # Console interface and SA
│   ├── socialnetwork/              # Social network components
│   └── util/                        # Utility classes
├── config/model/                    # Configuration files
├── data/                           # Input data (Lisbon datasets)
├── scripts/                        # Python plotting scripts
├── results/                        # Simulation outputs
├── calibration/                    # Calibration results
└── networks/                       # Social network files
```

## 6. Running Experiments

### Configuration Files

Model parameters are specified in configuration files located in `config/model/`. These files define:
- Simulation parameters (steps, runs, random seeds)
- Agent behavior parameters
- Spatial configuration

An example of the initial spatial configuration of the Lisbon scenario is shown in the figure below:

![Initial_properties_distribution](/images/Lisbon_properties_distribution_2018.png "Lisbon properties distribution (2018)")

- Output settings

### Supported Analyses

1. **Standard Simulations**: Basic model runs with specified parameters
2. **Sensitivity Analysis**: Systematic parameter variation
3. **Calibration**: Automated parameter fitting to historical data
4. **Monte Carlo Studies**: Statistical analysis across multiple runs

### Example Commands

```bash
# Standard run
java -jar OvertourismModel.jar -paramsFile config/model/Lisbon/config/params_Lisbon_base.properties -outputFile Lisbon_base

# Sensitivity analysis on alpha parameter
java -jar OvertourismModel.jar -paramsFile config/model/Lisbon/config/params_Lisbon_base.properties -outputFile sa_alpha -SA_ALPHA

# Model evaluation for calibration
java -jar OvertourismModel.jar -paramsFile config/model/Lisbon/config/params_Lisbon_base.properties -outputFile eval -modelEvaluation true
```

### Automated Runs (.bat files)

Both sensitivity analysis and the calibration process can be automatically run through .bat files:

- To run the sensitivity analysis on theoretical 6-districts model parameters:

Execute the file `call_theoretical_sa_scenario_6_dist.bat`

- To run the sensitivity analysis on calibration parameters:

Execute the file `call_calib_main_params_sa.bat` (for multivariate sensitivity analysis on the parameters of the model: α, δ, φ, and T.)

or 

Execute the file `call_calib_all_params_sa.bat` (for both univariate and multivariate sensitivity analysis on all parameters of the model: α, δ, φ, and T.)

- To run the calibration process:

Execute the file `call_model_calibration.bat`


## 7. Visualization and Analysis

### Python Plotting Scripts

The project includes comprehensive Python scripts for generating publication-quality plots:

- **LT retention analysis**: `plot_lt_retention_bars.py`
- **Gainers and losers**: `plot_gainers_and_losers.py`
- **Spatial heatmaps**: `map_heatmap.py`
- **Time series analysis**: `plot_lt_variation_grouped_lines.py`
- **Calibration results**: `plot_calibration_result_with_historical.py`
- **Migration flows**: `plot_Sankey_diagram.py`

### Generating Plots

```bash
# Example: Generate LT retention comparison
python.exe .\scripts\plot_lt_retention_bars.py .\results\LT_retention_scenarios_result.xlsx LT_retention_comparison.png

# Example: Generate spatial heatmap
python.exe .\scripts\map_heatmap.py .\results\LT_variation_by_district.xlsx .\data\LisbonData.json map_gradient.png
```

### Generating a grid representation of a map using GIS data

See the [map_to_grid.ipynb](scripts/map_to_grid.ipynb) Jupyter notebook for details.

## 8. Calibration Process

The model supports automated calibration using evolutionary algorithms:

1. **Objective Function**: Minimize Mean Absolute Percentage Error (MAPE) against historical data
2. **Optimization Algorithm**: Steady-state Genetic Algorithm from jMetal framework
3. **Parameters**: Optimizes both EWA model and social and economic parameters
4. **Validation**: Cross-validation against multiple districts and time periods

### Running a single Calibration process

```bash
# Run calibration engine
java -jar OvertourismModel.jar -calibrationOptions \
    -calibrationSeed 182521213001 \
    -calibrationConfigFile "./config/model/Lisbon/config/params_GA_calibration.properties" \
  -simulationOptions \
    -paramsFile "./config/model/Lisbon/config/params_Lisbon_base.properties" \
    -outputFile "Calibration_process" \
    -modelDataFile "./config/model/Lisbon/data/LisbonData.json" \
    -periodicity MONTHLY \
    -MCRuns 30 \
    -STmutProb 0.0 \
    -satisfactionThreshold 4 \
    -moveOnlyLT true \
    -considerSameOwner true \
    -speedOfMigration 1.0 \
    -outputLattice false \
    -outputLatticeStep 6 \
    -metricsVerbose false \
    -metricsTimeStep 6 \
    -modelEvaluation true \
    -printFitness false
```

## 9. Key Metrics

The model computes numerous metrics for analysis:

### Segregation Metrics
- **Dissimilarity Index**: Measure of uniformity
- **LT/ST Balance**: Housing market equilibrium

### Economic Metrics
- **Property distribution**: LT vs ST ratios
- **Migration flows**: Inter-district movement patterns
- **Satisfaction levels**: Agent welfare measures

## 10. Sensitivity Analysis

The model supports extensive sensitivity analysis:

### Single-Parameter Analysis
- EWA weights (alpha, delta, phi)
- Behavioral thresholds (satisfaction, migration)
- Market parameters (ST rates, density)

### Multi-Parameter Analysis
- Interaction effects between parameters
- Parameter landscapes and fitness surfaces
- Robustness analysis across parameter space

## 11. Contributing

We welcome contributions! Please follow these guidelines:

1. **Code Style**: Follow Java conventions and existing code patterns
2. **Testing**: Include unit tests for new functionality
3. **Documentation**: Update README and code comments
4. **Pull Requests**: Provide clear descriptions of changes

### Development Setup

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## 12. Citation

If you use this model in your research, please cite:

```
Overtourism ABM: Agent-Based Model for Social Segregation
Authors: Manuel Chica, Juan F. Robles
Institution: University of Granada
Year: 2026
```

## 13. License

This project is licensed under the MIT License - see the LICENSE file for details.

## 14. Support

For questions and support:

- **Issues**: Report bugs or request features via GitHub Issues
- **Documentation**: Check the `Paper_Plots_Instructions.md` for detailed plotting instructions
- **Configuration**: Refer to example files in `config/model/`

---

**Note**: This is a research tool designed for academic use. The model parameters and assumptions should be carefully considered when applying to real-world policy decisions.
