import sys
from pathlib import Path

import matplotlib.pyplot as plt
import pandas as pd

"""
Author: Juan Francisco Robles
Email: jfrobles@ugr.es
Date: 2026-01-20
Description: Plots fitness values for sensitivity analysis scenarios over the calibration parameters.
"""

def plot_calibration_fitness_from_excel(excel_file: str, output_path: str) -> None:
    """
    Plots fitness values for sensitivity analysis scenarios over the calibration parameters.
    
    Args:
        excel_file (str): Path to the Excel file containing the data.
        output_path (str): Path to save the output plot.
    """
    df = pd.read_excel(excel_file)

    if df.shape[1] < 4:
        raise ValueError("The Excel file must contain at least 4 columns.")

    param1_col = df.columns[0]
    param2_col = df.columns[1]
    fitness_col = df.columns[2]
    stdev_col = df.columns[3]

    data = df[[param1_col, param2_col, fitness_col, stdev_col]].copy()
    data = data.dropna(subset=[param1_col, param2_col, fitness_col, stdev_col])

    data[fitness_col] = pd.to_numeric(data[fitness_col], errors="coerce")
    data[stdev_col] = pd.to_numeric(data[stdev_col], errors="coerce")
    data = data.dropna(subset=[fitness_col, stdev_col])

    data["x_label"] = data[param1_col].astype(str) + " | " + data[param2_col].astype(str)
    x = range(len(data))

    plt.figure(figsize=(max(10, len(data) * 0.6), 6))
    plt.errorbar(
        x,
        data[fitness_col],
        yerr=data[stdev_col],
        fmt="o-",
        capsize=4,
        linewidth=1.8,
        markersize=5,
        color="tab:blue",
        ecolor="tab:gray",
    )

    if param1_col == "alpha":
        param1_label = "$\\alpha$"
    elif param1_col == "phi":
        param1_label = "$\\phi$"
    elif param1_col == "delta":
        param1_label = "$\\delta$"
    else:
        param1_label = param1_col

    if param2_col == "alpha":
        param2_label = "$\\alpha$"
    elif param2_col == "phi":
        param2_label = "$\\phi$"
    elif param2_col == "delta":
        param2_label = "$\\delta$"
    else:
        param2_label = param2_col

    plt.xticks(x, data["x_label"], rotation=45, ha="right", fontsize=10)
    plt.xlabel(f"Combinations of {param1_label} | {param2_label}", fontsize=10)
    plt.ylabel("Fitness value (%)", fontsize=10)
    plt.tight_layout()

    plt.savefig(output_path, dpi=300, bbox_inches="tight")
    plt.show()
    plt.close()


def main():
    if len(sys.argv) != 3:
        print("Usage: python plot_calibration_fitness_multivariate_SA_simplified.py <excel_file> <output_path>")
        sys.exit(1)

    excel_file = sys.argv[1]
    output_path = sys.argv[2]

    plot_calibration_fitness_from_excel(excel_file, output_path)


if __name__ == "__main__":
    main()