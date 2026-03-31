# Instructions for generating the paper plots

---

## LT retention in scenarios (double bar plot)

- Arguments:
  - 1) Result file (`.xlsx`)
  - 2) Output file

To generate the plot used in the paper:

```bash
python.exe .\scripts\plot_lt_retention_bars.py .\results\LT_retention_scenarios_result.xlsx LT_retention_comparison.png
```

---

## Gainers & losers with LT retention for all districts and scenarios

- Arguments:
  - 1) Result file (`.xlsx`)
  - 2) Output file

To generate the plot used in the paper:

```bash
python.exe .\scripts\plot_gainers_and_losers.py .\results\gainers_and_losers_result.xlsx gainers_and_losers_comparison.png
```

---

## SA comparison across scenarios

- Arguments:
  - 1) Result file
  - 2) Output file

To generate the plot used in the paper:

```bash
python.exe .\scripts\plot_scenarios_sa.py .\results\sa_scenarios_results.xlsx scenarios_sa_comparison.png
```

---

## Lisbon map with districts colored by LT variation between 2025 and 2018

- Arguments:
  - 1) Result file
  - 2) JSON file with the map grid
  - 3) Output file

To generate the plot used in the paper:

```bash
python.exe .\scripts\map_heatmap.py .\results\LT_variation_by_district.xlsx .\data\LisbonData.json map_gradient.png
```

---

## Map with property distribution (LT, ST, empty, and blocked) on the Lisbon grid

- Arguments:
  - 1) File with grid and housing distribution
  - 2) Output file

To generate the plot used in the paper:

```bash
python.exe .\scripts\plot_properties_distribution.py .\data\properties_distribution_2025.txt base_props_distrib_2025.png
```

---

## Theoretical map

- Arguments:
  - 1) Result file
  - 2) JSON file with the map grid
  - 3) Output file

To generate the plot used in the paper:

```bash
python.exe .\scripts\plot_theoretical_map.py .\data\Six_Districts_Concentric.json .\images\theoretical_map.png
```

---

## Time series of SA on the theoretical model

- Arguments:
  - 1) Result file
  - 2) Output file

To generate the plots used in the paper:

```bash
python.exe .\scripts\plot_lt_variation_grouped_lines.py .\results\LT_variation_T_delta.xlsx lt_variation_T_delta.png
python.exe .\scripts\plot_lt_variation_grouped_lines.py .\results\LT_variation_alpha_delta.xlsx lt_variation_alpha_delta.png
```

---

## Heatmap of SA on the theoretical model

- Arguments:
  - 1) Result file
  - 2) Output file

To generate the plot used in the paper:

```bash
python.exe .\scripts\plot_lt_variation_hm.py .\results\LT_variation_heatmap.xlsx lt_variation_hm.png
```

---

## Calibration results (simulated model vs historical data)

- Arguments:
  - 1) File with real data
  - 2) File with simulated data
  - 3) Fitting value (for plot title)
  - 4) Output file

To generate the plots used in the paper (for the calibrated model):

- To show the fitting result for all districts:

```bash
python.exe .\scripts\plot_calibration_result_with_historical.py .\data\Lisbon_Real_LT_Data_by_District.txt .\results\calibrated_model_result.txt "99.26" Calibration_result_all_districts.png
```

- To show the fitting result for a subset of districts:

```bash
python.exe .\scripts\plot_calibration_result_with_historical.py .\data\Lisbon_Real_LT_Data_by_District.txt .\results\calibrated_model_result.txt "99.26" Calibration_result_und_press_districts.png "Arroios,Estrela,Misericórdia,Sta. M. Maior,Sto. António,S. Vicente"
```

To generate the plots used in the paper (low-fitting model):

- To show the fitting result for all districts:

```bash
python.exe .\scripts\plot_calibration_result_with_historical.py .\data\Lisbon_Real_LT_Data_by_District.txt .\results\low_fitting_model_result.txt "90.03" Calibration_result_worst_all_districts.png
```

- To show the fitting result for a subset of districts:

```bash
python.exe .\scripts\plot_calibration_result_with_historical.py .\data\Lisbon_Real_LT_Data_by_District.txt .\results\low_fitting_model_result.txt "90.03" Calibration_result_worst_und_press_districts.png "Arroios,Estrela,Misericórdia,Sta. M. Maior,Sto. António,S. Vicente"
```

---

## Sankey diagrams

- Arguments:
  - 1) Result file
  - 2) Mode `[ungrouped, grouped, both]` (districts ungrouped, grouped into UIT, or both)
  - 3) Consider migrations from/to the same district `[True, False]`
  - 4) Migration counts `[raw, net]` (`net` subtracts outflows from inflows)
  - 5) Color palette `[default, stressed]` (`stressed` uses a two-color palette: red for districts under high tourist pressure, blue for the rest)
  - 6) Output filename (if `mode` is `both`, two files will be generated: `name_grouped.png` and `name_ungrouped.png`)
  - 7) Path to the folder where the files will be stored

To generate the plot used in the paper:

```bash
python.exe .\scripts\plot_Sankey_diagram.py .\results\migration_flow_calibrated_model ungrouped False raw stressed sankey_districts .\images\
```

---

## Calibration convergence curves

- Arguments:
  - 1) Result file
  - 2) Output file

To generate the plot:

```bash
python scripts\plot_calibration_convergence_curves.py .\results\calibration_results.xlsx convergence_curves.png
```

---

## SA time series over calibration parameters

- Arguments:
  - 1) Result file
  - 2) File with simulated data

To generate the plots used in the paper:

- `alpha` vs `delta`:

```bash
python scripts\plot_calibration_fitness_multivariate_sa.py results\calibration_sa_result_alpha_delta.xlsx alpha_delta_sa.png
```

- `alpha` vs `T`:

```bash
python scripts\plot_calibration_fitness_multivariate_sa.py results\calibration_sa_result_alpha_T.xlsx alpha_T_sa.png
```

- `delta` vs `phi`:

```bash
python scripts\plot_calibration_fitness_multivariate_sa.py results\calibration_sa_result_delta_phi.xlsx delta_phi_sa.png
```