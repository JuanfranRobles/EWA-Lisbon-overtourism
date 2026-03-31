#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import sys
import os
import numpy as np
import pandas as pd
import matplotlib.pyplot as plt

"""
Author: Juan Francisco Robles
Email: jfrobles@ugr.es
Date: 2026-03-30

Description: Plot scenario analysis results from Excel file.
"""

def plot_sa(xlsx_path: str, output_path: str) -> None:
    """
    Plot scenario analysis results from Excel file.
    
    Args:
        xlsx_path: Path to the Excel file containing scenario data
        output_path: Path where the output PNG will be saved
    """
    sheets = pd.ExcelFile(xlsx_path).sheet_names
    colors = "#FF4949"
    linestyles = ["-", "--"]

    fig, ax = plt.subplots(figsize=(6, 4))

    for sheet, ls in zip(sheets, linestyles):
        df = pd.read_excel(xlsx_path, sheet_name=sheet)

        x = df["Values"].values
        y = df["Retention avg"].values
        yerr = df["Retention std"].values

        # Sort by x to avoid zig-zag
        order = np.argsort(x)
        x = x[order]
        y = y[order]
        yerr = yerr[order]

        ax.plot(x, y, color=colors, linestyle=ls, linewidth=2, label=f"{sheet}")
        ax.fill_between(x, y - yerr, y + yerr, color=colors, alpha=0.1)

    ax.set_xlabel("Variation (%)")
    ax.set_ylabel("LT retention (%)")

    ax.set_xticks(x)
    ax.set_xticklabels([str(int(v * 100.0)) for v in x])

    # No title, no grid
    # ax.set_title("")
    ax.grid(False)

    ax.legend(loc="best", frameon=True)

    fig.tight_layout()
    plt.show()
    fig.savefig(output_path, dpi=300, bbox_inches="tight")
    plt.close(fig)
    print(f"Figure saved in: {output_path}")


def main():
    if len(sys.argv) != 3:
        print(
            "Usage: python plot_results.py <results.xlsx> <output_path.png>"
        )
        sys.exit(1)

    xlsx_path = sys.argv[1]
    output_path = sys.argv[2]

    if not os.path.isfile(xlsx_path):
        print(f"Error: file '{xlsx_path}' not found")
        sys.exit(1)

    plot_sa(xlsx_path, output_path)

if __name__ == "__main__":
    main()