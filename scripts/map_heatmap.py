#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import sys
import json
import os

import numpy as np
import pandas as pd
import matplotlib.pyplot as plt
from matplotlib.colors import LinearSegmentedColormap, Normalize
import matplotlib.patheffects as path_effects

"""
Author: Juan Francisco Robles
Email: jfrobles@ugr.es
Date: 2026-03-30

Description: Plot heatmap of district deltas from JSON and Excel files.
"""

# Full district list in correct spelling/order to map colors
DISTRICT_NAMES = [
    "Ajuda", "Alcântara", "Alvalade", "Areeiro", "Arroios",
    "Avdas. Novas", "Beato", "Belém", "Benfica", "C. de Ourique",
    "Campolide", "Carnide", "Estrela", "Lumiar", "Marvila",
    "Misericórdia", "Olivais", "Pq. das Nações", "P. de França",
    "Sta. Clara", "Sta. M. Maior", "Sto. António",
    "S. D. Benfica", "S. Vicente"
]


def load_city_matrix(json_path: str) -> np.ndarray:
    """
    Load the city map JSON file and return the 2D matrix of district IDs.
    Assumes there is a field 'districtInfo' with the districts 'matrix' inside.
    """
    with open(json_path, "r", encoding="utf-8") as f:
        data = json.load(f)

    # Try common structures
    if "districtInfo" in data and "matrix" in data["districtInfo"]:
        mat = np.array(data["districtInfo"]["matrix"], dtype=int)
    elif "matrix" in data:
        mat = np.array(data["matrix"], dtype=int)
    else:
        raise KeyError(
            "Could not find a 'matrix' of district IDs in the JSON. "
            "Expected data['districtInfo']['matrix'] or data['matrix']."
        )

    return mat


def build_colored_matrix(matrix_ids: np.ndarray,
                         delta_by_district: dict,
                         low_color: str = "#FF4949",
                         high_color: str = "#0F4392",
                         clip_percentiles=(4, 96)) -> (np.ndarray, LinearSegmentedColormap):
    """
    Map district IDs to delta values, building a float matrix to feed imshow
    and a custom colormap from low_color (min) to high_color (max).
    Cells with value -1 are used as mask (white background).
    """
    # Build matrix of deltas with same shape as matrix_ids
    delta_mat = np.full(matrix_ids.shape, np.nan, dtype=float)

    for d, val in delta_by_district.items():
        mask = (matrix_ids == int(d))
        delta_mat[mask] = float(val)

    # We will mask the -1 cells separately
    # Compute min/max ignoring NaN
    valid_vals = delta_mat[~np.isnan(delta_mat)]
    if valid_vals.size == 0:
        raise ValueError("No valid delta values found to build gradient.")

    # Option 1: full range
    # vmin = float(valid_vals.min())
    # vmax = float(valid_vals.max())

    # Option 2: clip extremes to focus contrast
    # p_low, p_high = clip_percentiles
    # vmin = np.percentile(valid_vals, p_low)
    # vmax = np.percentile(valid_vals, p_high)
    vmin = -2.0
    vmax = 2.0
    # Custom colormap from low_color to high_color
    colors = ['#5D2E8C', '#F0F0F0', '#F1C40F']
    cmap = LinearSegmentedColormap.from_list("moderna_continua", colors)

    norm = Normalize(vmin=vmin, vmax=vmax)
    #norm = mcolors.TwoSlopeNorm(vmin=delta_mat.min(), vcenter=0, vmax=delta_mat.max())

    # Map delta values to [0,1] via norm, then to colors if needed
    return delta_mat, cmap, norm


import matplotlib.patches as mpatches

def plot_lisbon_map(xlsx_path: str,
                    json_path: str,
                    output_path: str = None) -> None:
    """
    Plots a city map, where each district is represented by a color gradient,
    reflecting the loss in long-term properties.
    """
    # Load delta per district from the XLSX file
    df = pd.ExcelFile(xlsx_path)
    sheet_names = df.sheet_names
    n_sheets = len(sheet_names)
    if n_sheets == 0:
        print("No sheets found in file.")
        return

    delta_by_district = df.parse(sheet_names[0]).iloc[:, 1].to_dict()

    # Load city matrix from JSON
    matrix_ids = load_city_matrix(json_path)

    # Build gradient matrix and colormap
    delta_mat, cmap, norm = build_colored_matrix(matrix_ids, delta_by_district)

    # 4Mask
    mask_invalid = (matrix_ids == -1) | np.isnan(delta_mat)
    delta_plot = np.ma.array(delta_mat, mask=mask_invalid)

    fig, ax = plt.subplots(figsize=(10, 10))

    ax.set_facecolor("white")

    im = ax.imshow(delta_plot, cmap=cmap, norm=norm, origin="upper")

    ax.set_xticks([])
    ax.set_yticks([])

    # Remove spines
    for spine in ax.spines.values():
        spine.set_visible(False)

    # Get the position of the main axes
    pos = ax.get_position()

    # Axes for the colorbar (left of the main axes)
    cax = fig.add_axes([
        pos.x0 + 0,         
        pos.y0 + pos.height * 0.25,
        0.02,
        pos.height * 0.5,
    ])
    
    cbar = fig.colorbar(im, ax=ax, cax=cax, fraction=0.046, pad=0.04, shrink=0.75)
    cbar.ax.yaxis.set_label_position("left")   # move label to left side
    cbar.ax.yaxis.set_ticks_position("left")
    cbar.set_label("LT average variation (%) 2025–2018")

    # Add numeric label on each district at its centroid
    nrows, ncols = matrix_ids.shape
    for d, delta in delta_by_district.items():
        d = int(d)
        # positions (row, col)
        rows, cols = np.where(matrix_ids == d)
        if len(rows) == 0:
            continue
        r_center = rows.mean()
        c_center = cols.mean()
        txt = ax.text(
            c_center,
            r_center,
            f"{DISTRICT_NAMES[d]}\n({delta:.2f})",
            ha="center",
            va="center",
            fontsize=8,
            fontweight="bold",
            color="black",
        )

        txt.set_path_effects([
            path_effects.Stroke(linewidth=2, foreground="white"),
            path_effects.Normal(),
        ])

    plt.show()
    fig.savefig(output_path, dpi=300, bbox_inches="tight")
    plt.close(fig)
    print(f"Figure saved to: {output_path}")


def main():
    if len(sys.argv) != 4:
        print(
            "Usage: python plot_lisbon_delta_map.py "
            "<TimeSeriesMCruns_file> <city_map_json> <output_path>"
        )
        sys.exit(1)

    results_file = sys.argv[1]
    json_file = sys.argv[2]
    output_path = sys.argv[3] 

    if not os.path.isfile(results_file):
        print(f"Error: LT variation file '{results_file}' not found")
        sys.exit(1)
    if not os.path.isfile(json_file):
        print(f"Error: JSON map file '{json_file}' not found")
        sys.exit(1)

    plot_lisbon_map(results_file, json_file, output_path)


if __name__ == "__main__":
    main()