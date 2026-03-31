#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import json
import os
import sys
import numpy as np
import matplotlib.pyplot as plt
import matplotlib.patheffects as path_effects

"""
Author: Juan Francisco Robles
Email: jfrobles@ugr.es
Date: 2026-03-30

Description: Plot theoretical map from JSON file.
"""

def _label_district_center(ax, matrix, did, text, **text_kwargs):
    """Place a label at the geometric center of all cells with id == did."""
    ys, xs = np.where(matrix == did)
    if len(xs) == 0:
        return
    x_center = xs.mean()
    y_center = ys.mean()
    txt = ax.text(x_center, y_center, text, ha="center", va="center", **text_kwargs)
    txt.set_path_effects([
        path_effects.Stroke(linewidth=1, foreground="white"),
        path_effects.Normal(),
    ])


def _label_district_peripheral(ax, matrix, did, text, **text_kwargs):
    """Place a label at the geometric center of all cells with id == did."""
    ys, xs = np.where(matrix == did)
    if len(xs) == 0:
        return
    x_center = xs.mean()
    y_center = ys.max() - 1.5
    ax.text(x_center, y_center, text, ha="center", va="center", **text_kwargs)


def plot_city_map(json_path: str, output_path: str = ".") -> None:
    # Load JSON
    with open(json_path, "r", encoding="utf-8") as f:
        data = json.load(f)

    district_info = data["districtInfo"]
    names = district_info["names"]
    ids = district_info["ids"]
    matrix = np.array(district_info["matrix"])

    fig, ax = plt.subplots(figsize=(6, 6))

    # Continuous variable map (average STPercentage and annualRent) with colorbar
    base_social = np.array(data["STPercentage"]) 
    base_economic = np.array(data["annualRent"])
    base_composed = base_social + base_economic
    value_matrix = np.zeros_like(matrix, dtype=float)

    for did in ids:
        mask = (matrix == did)
        row_val = np.mean(base_composed[did])
        value_matrix[mask] = row_val

    im = ax.imshow(value_matrix, origin="upper", cmap="viridis")
    cbar = fig.colorbar(im, ax=ax, fraction=0.046, pad=0.04)
    cbar.set_label("ST pressure / Economic effort")

    # Two labels: Central Core (id 0) and Peripheral Ring (id 5)
    try:
        central_id = ids[names.index("Central Core")]
    except ValueError:
        central_id = 0

    try:
        peripheral_id = ids[names.index("Peripheral Ring")]
    except ValueError:
        peripheral_id = ids[-1]

    _label_district_center(
        ax,
        matrix,
        central_id,
        "Central Core",
        fontsize=8,
        fontweight="bold",
        color="black",
    )

    _label_district_peripheral(
        ax,
        matrix,
        peripheral_id,
        "Peripheral Ring",
        fontsize=9,
        fontweight="bold",
        color="white",
    )

    ax.set_xticks([])
    ax.set_yticks([])

    plt.tight_layout()
    plt.show()
    plt.savefig(output_path, dpi=300, bbox_inches="tight")
    plt.close()

# ---------------------------------------------------------------------
# Main
# ---------------------------------------------------------------------
def main():
    if len(sys.argv) != 3:
        print("Usage: python plot_theoretical_map.py <json_path> <output_folder>")
        sys.exit(1)
    
    json_path = sys.argv[1]
    output_path = sys.argv[2]

    plot_city_map(json_path, output_path=output_path)


if __name__ == "__main__":
    main()