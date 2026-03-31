#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import sys
import os
import pandas as pd
import matplotlib.pyplot as plt
import seaborn as sns

"""
Author: Juan Francisco Robles
Email: jfrobles@ugr.es
Date: 2026-02-18

Description: Generates a gainers and losers bar plot based on LT retention 
rates across Lisbon’s districts for three simulation scenarios results.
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

# Same stressed-district palette as in the provided script
STRESSED_DISTRICTS_PALETTE = [
    "#0F4392", "#0F4392", "#0F4392", "#0F4392", "#FF4949",
    "#0F4392", "#0F4392", "#0F4392", "#0F4392", "#0F4392",
    "#0F4392", "#0F4392", "#FF4949", "#0F4392", "#0F4392",
    "#FF4949", "#0F4392", "#0F4392", "#0F4392", "#0F4392",
    "#FF4949", "#FF4949", "#0F4392", "#FF4949"
]

UNDER_PRESSURED = {
    "Arroios",
    "Estrela",
    "Misericórdia",
    "Sta. M. Maior",
    "Sto. António",
    "S. Vicente",
}


def normalize_name(s: str) -> str:
    """Strip whitespace, keep as-is to match DISTRICT_NAMES with accents."""
    return s.strip()


def order_districts(labels):
    """
    Return labels ordered with under-pressured first (alphabetical),
    then non-under-pressured (alphabetical).
    """
    ups = sorted([d for d in labels if d in UNDER_PRESSURED], reverse=True)
    non_ups = sorted(
        [d for d in labels if d not in UNDER_PRESSURED], reverse=True)
    return ups + non_ups


def build_color_mapping():
    """
    Build a dict {district_name: color} using the stressed palette
    from the reference script.
    """
    if len(DISTRICT_NAMES) != len(STRESSED_DISTRICTS_PALETTE):
        raise ValueError(
            "DISTRICT_NAMES and STRESSED_DISTRICTS_PALETTE length mismatch")
    return {d: c for d, c in zip(DISTRICT_NAMES, STRESSED_DISTRICTS_PALETTE)}


def plot_multiplot_sa_results(xlsx_path: str, output_path: str) -> None:
    """
    Create a multi-plot chart with 6 subplots (2 rows x 3 columns) from an Excel file.
    
    Args:
        xlsx_path: Path to the Excel file containing the data
    """
    xls = pd.ExcelFile(xlsx_path)
    sheet_names = xls.sheet_names
    n_sheets = len(sheet_names)
    if n_sheets == 0:
        print("No sheets found in file.")
        return

    sns.set_theme(style="whitegrid")
    plt.rcParams["axes.edgecolor"] = "black"
    plt.rcParams["axes.linewidth"] = 0.8

    colors_by_district = build_color_mapping()
    global_order = order_districts(DISTRICT_NAMES)

    nrows, ncols = 1, 3
    fig, axes = plt.subplots(
        nrows=nrows,
        ncols=ncols,
        figsize=(10, 7),
        sharey=False,
    )

    # Flatten axes and skip the hidden one when assigning sheets
    axes_flat = axes.ravel()

    sheet_idx = 0
    for ax in axes_flat:
        # Skip the hidden slot
        if not ax.get_visible():
            continue
        if sheet_idx >= n_sheets:
            ax.set_visible(False)
            continue

        sheet = sheet_names[sheet_idx]
        sheet_idx += 1

        df = pd.read_excel(xlsx_path, sheet_name=sheet)

        df["district"] = df["district"].astype(str).apply(normalize_name)
        df["Retention avg"] = pd.to_numeric(df["Retention avg"], errors="coerce")
        df["Retention std"] = pd.to_numeric(df["Retention std"], errors="coerce")

        df = (
            df.set_index("district")
              .reindex(global_order)
              .dropna(subset=["Retention avg", "Retention std"])
              .reset_index()
        )

        if df.empty:
            ax.set_visible(False)
            continue

        x_vals = df["Retention avg"].values
        y_labels = df["district"].tolist()
        y_errs = df["Retention std"].tolist()
        y_pos = range(len(y_labels))

        # Map colors to districts and set bars
        bar_colors = [colors_by_district.get(d, "#0F4392") for d in y_labels]
        bars = ax.barh(y_pos, x_vals, color=bar_colors, xerr=y_errs)

        # Calculate min and max values for x-axis
        if len(x_vals) > 0:
            min_val = x_vals.min()
            max_val = x_vals.max()
        else:
            min_val = max_val = 0.0

        axis_span = max_val - min_val if max_val != min_val else 1.0
        offset = 0.03 * axis_span

        # Add value labels to bars
        for bar, value in zip(bars, x_vals):
            width = bar.get_width()
            y_center = bar.get_y() + bar.get_height() / 2.0
            label = f"{value:.2f}"

            if width >= 0:
                x = -offset
                ha = "right"
            else:
                x = offset
                ha = "left"

            ax.text(
                x,
                y_center,
                label,
                va="center",
                ha=ha,
                fontsize=9,
                color="black",
                fontweight="bold",
            )

        ax.set_xlim(-0.5, 2.0)
        ax.set_yticks(list(y_pos))

        ax.axvline(0, color="black", linewidth=1)
        ax.grid(False, axis="x")
        ax.grid(False, axis="y")

        ax.set_xlabel(sheet, fontsize=9)

    # Y-labels only for first column of each row
    for row in range(nrows):
        for col in range(ncols):
            # Change this by axes[row * ncols + col] 
            # if using a multi-dimensional array
            ax = axes[row * ncols + col] 
            if not ax.get_visible():
                continue
            if col == 0:
                ax.set_yticks(range(len(global_order)))
                ax.set_yticklabels(global_order, fontsize=10)
                ax.set_ylabel("Districts", fontsize=10)
            else:
                ax.set_yticklabels([])
                ax.set_ylabel("")
                ax.tick_params(axis="y", length=0)

    fig.text(0.5, 0.02, "LT retention (%)", va="center", fontsize=10)
    fig.tight_layout(rect=[0.02, 0.02, 0.98, 0.94])

    fig.savefig(output_path, dpi=300, bbox_inches="tight")
    plt.show()
    plt.close(fig)
    print(f"Figure saved in: {output_path}")


def main():
    if len(sys.argv) != 3:
        print("Usage: python plot_sa_multiplot.py <sa_results.xlsx> <output_path.png>")
        sys.exit(1)

    xlsx_path = sys.argv[1]
    output_file = sys.argv[2]

    if not os.path.isfile(xlsx_path):
        print(f"Error: file '{xlsx_path}' not found")
        sys.exit(1)

    plot_multiplot_sa_results(xlsx_path, output_file)


if __name__ == "__main__":
    main()
