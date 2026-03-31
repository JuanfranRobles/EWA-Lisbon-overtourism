#!/usr/bin/env python3
# -*- coding: utf-8 -*-

from turtle import title
import numpy as np
import seaborn as sns
import matplotlib.pyplot as plt
import os
import sys
from matplotlib.colors import ListedColormap, BoundaryNorm
from matplotlib.patches import Patch

"""
Author: Juan Francisco Robles
Email: jfrobles@ugr.es
Date: 2025-12-15

Description: Plot the properties distribution in a grid format.
"""

NAME_TO_YEAR = {
    0: "January, 2018",
    6: "June, 2018",
    12: "January, 2019",
    18: "June, 2019",
    24: "January, 2022",
    30: "June, 2022",
    36: "January, 2023",
    42: "June, 2023",
    48: "January, 2024",
    54: "June, 2024",
    60: "January, 2025",
    66: "June, 2025",
}

sns.set_theme(style="white")

# Fixed colormap
colors = [
    "#d3d3d3",  # 0 Vacant  (light grey)
    "#ff0000",  # 1 ST      (red)
    "#0000ff",  # 2 LT      (blue)
    "#ffffff",  # 3 Out of Lisbon (white)
    "#000000",  # 4 Blocked (black)
]
cmap = ListedColormap(colors)
boundaries = [-0.5, 0.5, 1.5, 2.5, 3.5, 4.5]
norm = BoundaryNorm(boundaries, ncolors=cmap.N, clip=True)


def plot_lattice_file(input_file: str, output_path: str) -> None:
    if not os.path.isfile(input_file):
        print(f"Error: '{input_file}' not found")
        sys.exit(1)

    data = np.loadtxt(input_file, delimiter=';')

    plt.figure(figsize=(10, 10))
    ax = sns.heatmap(
        data,
        cmap=cmap,
        norm=norm,
        cbar=False,
        square=True,
        linewidths=0.0,
        linecolor='white',
        xticklabels=False,
        yticklabels=False,
    )

    legend_elements = [
        Patch(facecolor=colors[2], edgecolor='black', label='LT'),      # blue
        Patch(facecolor=colors[1], edgecolor='black', label='ST'),      # red
        Patch(facecolor=colors[0], edgecolor='black', label='Vacant'),  # grey
        Patch(facecolor=colors[4], edgecolor='black', label='Blocked'), # black
        Patch(facecolor=colors[3], edgecolor='black', label='Out of bounds'), # white
    ]
    ax.legend(
        title="Housing type",
        handles=legend_elements,
        loc='upper left',
        bbox_to_anchor=(0.01, 0.99),
        frameon=True,
        fontsize=12,
        framealpha=0.9,
    )

    filename = os.path.splitext(os.path.basename(input_file))[0]
    try:
        step = int(filename.split("_")[-1])
        year = NAME_TO_YEAR.get(step, str(step))
    except ValueError:
        year = filename

    """ plt.title(
        f"Lisbon map accommodation distribution in {year}",
        fontsize=16,
        fontweight='bold',
        pad=12,
    ) """
    plt.axis('off')

    plt.show()
    plt.savefig(output_path, bbox_inches='tight', pad_inches=0.1, dpi=300)
    plt.close()
    print(f"Figure saved in: {output_path}")


def main():
    if len(sys.argv) != 3:
        print("Usage: python plot_lattice_map.py <input_file.txt> <output_path>")
        sys.exit(1)

    input_file = sys.argv[1]
    output_path = sys.argv[2]
    plot_lattice_file(input_file, output_path)


if __name__ == "__main__":
    main()