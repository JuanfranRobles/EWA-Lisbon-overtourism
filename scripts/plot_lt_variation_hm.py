import sys
from pathlib import Path

import matplotlib.pyplot as plt
import pandas as pd
import seaborn as sns


def plot_heatmap_from_excel(excel_file, output_path):
    df = pd.read_excel(excel_file)

    if df.shape[1] < 3:
        raise ValueError("The Excel file must contain at least 3 columns.")

    param1_col = df.columns[0]
    param2_col = df.columns[1]
    value_col = df.columns[2]

    data = df[[param1_col, param2_col, value_col]].copy()
    data = data.dropna()

    heatmap_data = data.pivot(index=param1_col, columns=param2_col, values=value_col).sort_index(ascending=False)
    pivot = heatmap_data[sorted(heatmap_data.columns)]

    plt.figure(figsize=(10, 8))

    vmin = data[value_col].min()
    vmax = data[value_col].max()

    im = sns.heatmap(
        pivot,
        ax=plt.gca(),
        annot=False,
        cmap="viridis",
        vmin=vmin,
        vmax=vmax,
        cbar=False,
        square=True,
    )

    mappable = im.collections[0]
    cbar = plt.colorbar(mappable, shrink=0.7)
    cbar.set_label("LT average variation (%) last-first steps")

    if param2_col == "alpha":
        param2_col = "$\\alpha$"
    elif param2_col == "phi":
        param2_col = "$\\phi$"
    elif param2_col == "delta":
        param2_col = "$\\delta$"

    plt.xlabel(param2_col)

    if param1_col == "alpha":
        param1_col = "$\\alpha$"
    elif param1_col == "phi":
        param1_col = "$\\phi$"
    elif param1_col == "delta":
        param1_col = "$\\delta$"

    plt.ylabel(param1_col)
    plt.tight_layout()
    plt.show()
    plt.savefig(output_path, dpi=300, bbox_inches="tight")
    plt.close()


def main():
    if len(sys.argv) != 3:
        print("Usage: python plot_lt_variation_hm_simplified.py <excel_file> <output_plot_path>")
        sys.exit(1)

    excel_file = sys.argv[1]
    output_file = sys.argv[2]

    plot_heatmap_from_excel(excel_file, output_file)


if __name__ == "__main__":
    main()