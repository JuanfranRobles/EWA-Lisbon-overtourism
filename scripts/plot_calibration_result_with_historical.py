#!/usr/bin/env python3
# -*- coding: utf-8 -*-

import os
import sys
import pandas as pd
import matplotlib.pyplot as plt
import seaborn as sns
from matplotlib.lines import Line2D


def load_real_data(path):
    """
    Lisbon_Real_LT_Data_by_District.txt
    Columns (semicolon-separated):
    keyNameExp;district;step;LT (%)
    """
    df = pd.read_csv(path, sep=r";", engine="python")
    df = df[["district", "step", "LT (%)"]]
    df["district"] = df["district"].astype(int)
    df["step"] = df["step"].astype(int)
    return df


def load_sim_data(path):
    """
    TimeSeriesMCruns_LISBON_MAP_CALIBRATION.txt
    Columns (semicolon-separated):
    keyNameExp;district;step;LTAvg (%);LTMin (%);LTMax (%);...
    """
    df = pd.read_csv(path, sep=r";", engine="python")
    df = df[["district", "step", "LTAvg (%)", "LTMin (%)", "LTMax (%)"]]
    df["district"] = df["district"].astype(int)
    df["step"] = df["step"].astype(int)
    return df


def build_plot(real_path, sim_path, fitting_value, selected_district_names=None, output_path=None):
    """
    Build a plot comparing real and simulated data for a given fitting value.
    """
    # Load data
    real_df = load_real_data(real_path)
    sim_df = load_sim_data(sim_path)

    # Map step → year
    real_step_to_year = {0: 2018, 1: 2019, 2: 2022, 3: 2023, 4: 2024, 5: 2025}
    sim_step_to_year = {0: 2018, 12: 2019, 24: 2022, 36: 2023, 48: 2024, 60: 2025}

    real_df["year"] = real_df["step"].map(real_step_to_year)
    sim_df["year"] = sim_df["step"].map(sim_step_to_year)

    # District index → name
    district_names = [
        "Ajuda", "Alcântara", "Alvalade", "Areeiro", "Arroios",
        "Avenidas Novas", "Beato", "Belém", "Benfica", "Campo de Ourique",
        "Campolide", "Carnide", "Estrela", "Lumiar", "Marvila",
        "Misericórdia", "Olivais", "Parque das Nações", "Penha de França",
        "Santa Clara", "Santa Maria Maior", "Santo António",
        "São Domingos de Benfica", "São Vicente"
    ]

    n_districts_total = len(district_names)

    # Map normalized name → index
    name_to_index = {name.lower(): i for i, name in enumerate(district_names)}

    # Decide which indices to use based on provided names
    if not selected_district_names:
        out_name = "all"
        district_indices = list(range(n_districts_total))
    else:
        out_name = "by_district"
        district_indices = []
        for name in selected_district_names:
            key = name.lower()
            if key in name_to_index:
                district_indices.append(name_to_index[key])
        # if none matched, fall back to all
        if not district_indices:
            district_indices = list(range(n_districts_total))

    print(f"Selected districts: {district_indices}")
    palette = sns.color_palette("tab20", n_districts_total)
    district_to_color = {i: palette[i % len(palette)] for i in range(n_districts_total)}

    fig, ax = plt.subplots(figsize=(16, 7))

    legend_lines_real = []   # dashed model line
    legend_lines_sim = []    # continuous historical line
    legend_labels = []       # district names

    # Plot per district
    for d_idx in district_indices:
        name = district_names[d_idx]
        color = district_to_color[d_idx]

        real_d = real_df[real_df["district"] == d_idx].dropna(subset=["year"]).sort_values("year")
        sim_d = sim_df[sim_df["district"] == d_idx].dropna(subset=["year"]).sort_values("year")

        # Historical real: dashed
        if len(real_d) > 0:
            x_real = real_d["year"].values
            y_real = real_d["LT (%)"].values
            line_hist, = ax.plot(
                x_real, y_real,
                linestyle="--",
                linewidth=1.8,
                color=color,
                alpha=0.9
            )
        else:
            line_hist = None

        # Simulated model: continuous + band
        if len(sim_d) > 0:
            x_sim = sim_d["year"].values
            y_sim = sim_d["LTAvg (%)"].values
            y_min = sim_d["LTMin (%)"].values
            y_max = sim_d["LTMax (%)"].values

            line_model, = ax.plot(
                x_sim, y_sim,
                linestyle="-",
                linewidth=2.2,
                color=color,
                alpha=0.9
            )
            ax.fill_between(
                x_sim, y_min, y_max,
                facecolor=color,
                alpha=0.2,
                linewidth=0
            )
        else:
            line_model = None

        if line_model is not None and line_hist is not None:
            legend_lines_real.append(line_model)
            legend_lines_sim.append(line_hist)
            legend_labels.append(name)

    # Axes labels and title
    ax.set_xlabel("Year")
    ax.set_ylabel("LT (%)")
    ax.set_xticks([2018, 2019, 2022, 2023, 2024, 2025])
    ax.grid(True, linestyle=":", alpha=0.4)
    ax.set_title(f"LT(%) calibrated vs historical data by district and year ({fitting_value} fitting)")

    # Legend drawn in figure coordinates
    old_legend = ax.get_legend()
    if old_legend is not None:
        old_legend.remove()

    fig.canvas.draw()

    x0 = 0.78
    y0 = 0.93
    row_h = 0.035

    x_col_district = x0
    x_col_real = x0 + 0.10
    x_col_sim = x0 + 0.16

    fig.text(x_col_district, y0, "District", ha="left", va="top", fontsize=9, fontweight="bold")
    fig.text(x_col_real,     y0, "Real",     ha="left", va="top", fontsize=9, fontweight="bold")
    fig.text(x_col_sim,      y0, "Simulated",ha="left", va="top", fontsize=9, fontweight="bold")

    for i, (name, h_real, h_sim) in enumerate(zip(legend_labels, legend_lines_real, legend_lines_sim), start=1):
        y = y0 - i * row_h
        fig.text(x_col_district, y, name, ha="left", va="center", fontsize=8)

        fig.lines.append(Line2D(
            [x_col_real, x_col_real + 0.03],
            [y, y],
            transform=fig.transFigure,
            color=h_real.get_color(),
            linestyle="--",
            linewidth=2
        ))

        fig.lines.append(Line2D(
            [x_col_sim, x_col_sim + 0.03],
            [y, y],
            transform=fig.transFigure,
            color=h_sim.get_color(),
            linestyle="-",
            linewidth=2
        ))

    plt.tight_layout(rect=[0.0, 0.0, 0.75, 1.0])
    plt.show()
    fig.savefig(output_path, dpi=300, bbox_inches='tight')
    plt.close(fig)
    print(f"Figure saved to {output_path}")


def parse_district_name_list(arg_value):
    """
    Parse a comma-separated list like 'Ajuda,Alcântara'
    into ['Ajuda','Alcântara'].
    Empty or None -> [] (meaning 'all districts').
    """
    if arg_value is None or arg_value.strip() == "":
        return []
    parts = [p.strip() for p in arg_value.split(",")]
    # remove empty entries
    return [p for p in parts if p]


def main():
    if len(sys.argv) < 5:
        print(
            "Usage: python plot_calibration_result_with_historical.py "
            "<real_file> <sim_file> <fitting_value> <output_path> [--districts \"district1,district2,...\"]"
        )
        print('Example: python plot_calibration_result_with_historical.py '
              'Lisbon_Real_LT_Data_by_District.txt '
              'TimeSeriesMCruns_LISBON_MAP_CALIBRATION.txt '
              '0.95 "Ajuda,Alcântara,Marvila"')
        print("If the last argument is omitted, all districts are plotted.")
        sys.exit(1)

    # Positional arguments
    real_file = sys.argv[1]
    sim_file = sys.argv[2]
    fitting_value = sys.argv[3]
    output_path = sys.argv[4]

    # Optional 5th positional argument: comma-separated district names
    if len(sys.argv) >= 6:
        districts_arg = sys.argv[5]
    else:
        districts_arg = None

    selected_names = parse_district_name_list(districts_arg)
    build_plot(real_file, sim_file, fitting_value, selected_names, output_path)


if __name__ == "__main__":
    main()