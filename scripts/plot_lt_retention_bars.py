#!/usr/bin/env python3
import os
import numpy as np
import pandas as pd
import sys
import matplotlib.pyplot as plt
from matplotlib.patches import Patch

"""
Author: Juan Francisco Robles
Email: jfrobles@ugr.es
Date: 2026-03-30

Description: Generates a two-column bar chart showing the LT retention values 
for the grouped six under-pressured districts of Lisbon (left bar) and for
 Santa Maria Maior (right bar).
"""


def load_retention_data(xlsx_path: str) -> tuple[pd.DataFrame, pd.DataFrame]:
    """
    Load retention data from Excel file.

    Args:
        xlsx_path: Path to the Excel file containing retention data

    Returns:
        Tuple of (all_df, smm_df) DataFrames
    """
    all_df = pd.read_excel(xlsx_path, sheet_name='All')
    smm_df = pd.read_excel(xlsx_path, sheet_name='Santa Maria Maior')
    return all_df, smm_df


def plot_retention_comparison(xlsx_path: str, output_path: str = '.') -> str:
    """
    Plot LT retention comparison between All and Santa Maria Maior scenarios.

    Args:
        xlsx_path: Path to the Excel file containing retention data
        output_path: Path to save the output PNG file

    Returns:
        Path to the saved PNG file
    """
    all_df, smm_df = load_retention_data(xlsx_path)

    scenarios = all_df['Scenario']
    x = np.arange(len(scenarios), dtype=float)
    width = 0.3

    # Organize the subplots
    fig, ax = plt.subplots(figsize=(8, 5))
    cmap = plt.colormaps['tab20']
    base_colors = [cmap(i) for i in range(2, 5)]

    # Assign the colors to the bars 
    left_colors = []
    right_colors = []
    for i in range(len(scenarios)):
        r, g, b, _ = base_colors[i % len(base_colors)]
        left_colors.append((r, g, b, 0.8))
        right_colors.append((r, g, b, 0.4))

    # Add the bars
    ax.bar(
        x - width / 2,
        all_df['Retention avg'],
        width=width,
        yerr=all_df['Retention std'],
        capsize=5,
        color=left_colors,
    )
    ax.bar(
        x + width / 2,
        smm_df['Retention avg'],
        width=width,
        yerr=smm_df['Retention std'],
        capsize=5,
        color=right_colors,
    )

    ax.set_ylabel('LT retention values (%)')
    ax.set_xticks(x)
    ax.set_xticklabels(scenarios)

    # Generate a custom legend joining scenarios and colors
    legend_handles = []
    legend_labels = []
    for i, scenario_name in enumerate(scenarios):
        legend_handles.extend([
            Patch(facecolor=left_colors[i], edgecolor='black'),
            Patch(facecolor=right_colors[i], edgecolor='black'),
        ])
        legend_labels.extend([
            f'{scenario_name} – All',
            f'{scenario_name} – Santa Maria Maior',
        ])

    ax.legend(
        handles=legend_handles,
        labels=legend_labels,
        loc='center left',
        bbox_to_anchor=(0.01, 0.88),
        borderaxespad=0.0,
        frameon=True,
        fontsize=8,
    )

    fig.tight_layout()
    plt.show()
    fig.savefig(output_path, dpi=300, bbox_inches='tight')
    plt.close(fig)
    print(f"Figure saved in: {output_path}")


def main():
    if len(sys.argv) != 3:
        print(
            "Usage: python plot_lt_retention_bars.py "
            "<LT_retention_scenarios.xlsx> <output_path>"
        )
        sys.exit(1)

    xlsx_path = sys.argv[1]
    out_path = sys.argv[2]

    if not os.path.isfile(xlsx_path):
        print(f"Error: file '{xlsx_path}' not found")
        sys.exit(1)
    
    plot_retention_comparison(xlsx_path, out_path)


if __name__ == '__main__':
    main()
