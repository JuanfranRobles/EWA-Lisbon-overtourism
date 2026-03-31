#!/usr/bin/env python3
# -*- coding: utf-8 -*-

"""
Author: Juan Francisco Robles
Email: jfrobles@ugr.es
Date: 2026-01-20
Description: plots Sankey diagrams of migration flows between Lisbon districts.
             It supports both ungrouped (district level) and grouped (UIT level) visualizations.

Usage:
    python plot_Sankey_diagram.py Migrations_LISBON_MAP_CALIBRATION.txt --mode both 
"""

import os
import sys
import pandas as pd
import plotly.graph_objects as go

# District names (alphabetical order)
DISTRICT_NAMES = [
    "Ajuda", "Alcântara", "Alvalade", "Areeiro", "Arroios",
    "Avenidas Novas", "Beato", "Belém", "Benfica", "Campo de Ourique",
    "Campolide", "Carnide", "Estrela", "Lumiar", "Marvila",
    "Misericórdia", "Olivais", "Parque das Nações", "Penha de França",
    "Santa Clara", "Santa Maria Maior", "Santo António",
    "São Domingos de Benfica", "São Vicente"
]

# UIT groups (alphabetical order)
UIT_GROUPS = {
    "UIT Centro": [
        "Campolide", "Avenidas Novas", "Santo António",
        "Arroios", "Areeiro", "Alvalade", "Avenidas Novas"
    ],
    "UIT Centro Histórico": [
        "Campo de Ourique", "Estrela", "Misericórdia",
        "Santa Maria Maior", "São Vicente", "Penha de França"
    ],
    "UIT Norte": ["Benfica", "São Domingos de Benfica", "Carnide", "Lumiar"],
    "UIT Occidental": ["Ajuda", "Alcântara", "Belém"],
    "UIT Oriental": ["Beato", "Marvila", "Parque das Nações", "Olivais"]
}

# Base and stressed district-related palettes
BASE_DISTRICTS_PALETTE = [
    "#636EFA", "#EF553B", "#00CC96", "#AB63FA", "#FFA15A",
    "#19D3F3", "#FF6692", "#B6E880", "#FF97FF", "#FECB52",
    "#2E91E5", "#E15F99", "#1CA71C", "#FB0D0D", "#DA16FF",
    "#222A2A", "#B68100", "#750D86", "#EB663B", "#511CFB",
    "#00A08B", "#FB00D1", "#FC0080", "#B2828B", "#6C7C32",
]

STRESSED_DISTRICTS_PALETTE = [
    "#0F4392", "#0F4392", "#0F4392", "#0F4392", "#FF4949",
    "#0F4392", "#0F4392", "#0F4392", "#0F4392", "#0F4392",
    "#0F4392", "#0F4392", "#FF4949", "#0F4392", "#0F4392",
    "#FF4949", "#0F4392", "#0F4392", "#0F4392", "#0F4392",
    "#FF4949", "#FF4949", "#0F4392", "#FF4949", "#0F4392",
]

BASE_UIT_PALETTE = ["#636EFA", "#EF553B", "#00CC96", "#AB63FA", "#FFA15A"]

STRESSED_UIT_PALETTE = ["#FF4949", "#FF4949", "#0F4392", "#0F4392", "#0F4392"]


def load_migrations(path: str) -> pd.DataFrame:
    """
    Load migration data from CSV file.
    """
    df = pd.read_csv(path, sep=";")
    df = df[["districtOut", "districtIn", "avgMigrationsFlow"]]
    return df


# --------------------------------------------------
# UNGROUPED (district level)
# --------------------------------------------------
def build_ungrouped_sankey(
    df: pd.DataFrame,
    consider_same_group: bool = True,
    data_mode: str = "raw",
    palette: str = "default",
    filename: str | None = None,
    output_folder: str | None = ".",
):
    """
    Build a Sankey diagram for ungrouped districts.
    """
    df["source_name"] = df["districtOut"].astype(int).map(lambda i: DISTRICT_NAMES[i])
    df["target_name"] = df["districtIn"].astype(int).map(lambda i: DISTRICT_NAMES[i])

    df_pairs = df.groupby(
        ["source_name", "target_name"], as_index=False
    )["avgMigrationsFlow"].sum()

    if data_mode == "net":
        pair_net = {}
        for _, row in df_pairs.iterrows():
            s = row["source_name"]
            t = row["target_name"]
            v = row["avgMigrationsFlow"]
            if s == t and consider_same_group == "False":
                continue
            key = tuple(sorted((s, t)))
            sign = 1 if s == key[0] else -1
            pair_net[key] = pair_net.get(key, 0.0) + sign * v

        records = []
        for (a, b), net in pair_net.items():
            if net > 0:
                records.append((a, b, net))
            elif net < 0:
                records.append((b, a, -net))
        df_pairs = pd.DataFrame(
            records,
            columns=["source_name", "target_name", "avgMigrationsFlow"],
        )

    # Base labels: districts sorted alphabetically
    base_labels = sorted(DISTRICT_NAMES)
    n = len(base_labels)

    # Two sides: left (out), right (in) with same names, different indices
    left_labels = base_labels[:]
    right_labels = base_labels[:]
    all_labels = left_labels + right_labels

    left_index = {name: i for i, name in enumerate(left_labels)}
    right_index = {name: i + n for i, name in enumerate(right_labels)}

    sources, targets, values = [], [], []
    for _, row in df_pairs.iterrows():
        s_name = row["source_name"]
        t_name = row["target_name"]
        if s_name in left_index and t_name in right_index:
            s_idx = left_index[s_name]
            t_idx = right_index[t_name]
            if (
                data_mode == "raw"
                and consider_same_group == "False"
                and s_name == t_name
            ):
                continue
            sources.append(s_idx)
            targets.append(t_idx)
            values.append(row["avgMigrationsFlow"])

    # Color palette: same color for left/right copy of each district
    base_palette = BASE_DISTRICTS_PALETTE
    if palette != "default":
        # Palette based on stressed districts
        base_palette = STRESSED_DISTRICTS_PALETTE

    while len(base_palette) < len(base_labels):
        base_palette = base_palette + base_palette

    node_colors = []
    for name in base_labels:
        c = base_palette[base_labels.index(name)]
        node_colors.append(c)  # left
    for name in base_labels:
        c = base_palette[base_labels.index(name)]
        node_colors.append(c)  # right

    fig = go.Figure(
        data=[
            go.Sankey(
                arrangement="snap",
                node=dict(
                    pad=15,
                    thickness=18,
                    line=dict(color="black", width=0.4),
                    label=all_labels,
                    color=node_colors,
                ),
                link=dict(
                    source=sources,
                    target=targets,
                    value=values,
                    color="rgba(100, 100, 100, 0.3)",
                ),
                textfont=dict(
                    family="Arial", 
                    size=12,
                    color="black",
                ),
            )
        ]
    )

    suffix = " (net out minus in)" if data_mode == "net" else ""
    """ fig.update_layout(
        title=dict(
            text="Migrations flow between districts in the Lisbon city from 2018 to 2025"
            + suffix,
            x=0.5,
            xanchor="center",
        ),
        font=dict(size=14),
        margin=dict(l=10, r=10, t=40, b=60),
        width=fig_width,
        height=fig_height,
    ) """
    fig.update_layout(
        font=dict(size=14),
        margin=dict(l=10, r=10, t=10, b=60),
        width=1400,
        height=600,
    )

    fig.add_annotation(
        x=0.0,
        y=-0.05,
        xref="paper",
        yref="paper",
        text="Departure districts (2018)",
        showarrow=False,
        xanchor="left",
        font=dict(
            family="Arial",
            size=12,
        ),
    )
    fig.add_annotation(
        x=1.0,
        y=-0.05,
        xref="paper",
        yref="paper",
        text="Arrival districts (2025)",
        showarrow=False,
        xanchor="right",
        font=dict(
            family="Arial",
            size=12,
        ),
    )

    fig.show()
    fig.write_image(os.path.join(output_folder, filename + ".png"), scale=2)


# --------------------------------------------------
# GROUPED (UIT level)
# --------------------------------------------------
def build_grouped_sankey(
    df: pd.DataFrame,
    consider_same_group: bool = True,
    data_mode: str = "raw",
    palette: str = "default",
    filename: str = "Sankey",
    output_folder: str | None = ".",
):
    """
    Build a Sankey diagram for grouped UITs.
    """
    df["source_name"] = df["districtOut"].astype(int).map(lambda i: DISTRICT_NAMES[i])
    df["target_name"] = df["districtIn"].astype(int).map(lambda i: DISTRICT_NAMES[i])

    district_to_uit = {}
    for uit, members in UIT_GROUPS.items():
        for d in members:
            district_to_uit[d] = uit

    df["source_group"] = df["source_name"].map(district_to_uit)
    df["target_group"] = df["target_name"].map(district_to_uit)
    df = df.dropna(subset=["source_group", "target_group"])

    df_pairs = df.groupby(
        ["source_group", "target_group"], as_index=False
    )["avgMigrationsFlow"].sum()

    if data_mode == "net":
        pair_net = {}
        for _, row in df_pairs.iterrows():
            g_out = row["source_group"]
            g_in = row["target_group"]
            v = row["avgMigrationsFlow"]
            if consider_same_group == "False" and g_out == g_in:
                continue
            key = tuple(sorted((g_out, g_in)))
            sign = 1 if g_out == key[0] else -1
            pair_net[key] = pair_net.get(key, 0.0) + sign * v

        records = []
        for (a, b), net in pair_net.items():
            if net > 0:
                records.append((a, b, net))
            elif net < 0:
                records.append((b, a, -net))
        df_pairs = pd.DataFrame(
            records,
            columns=["source_group", "target_group", "avgMigrationsFlow"],
        )

    base_labels = sorted(UIT_GROUPS.keys())
    n = len(base_labels)

    left_labels = base_labels[:]
    right_labels = base_labels[:]
    all_labels = left_labels + right_labels

    left_index = {name: i for i, name in enumerate(left_labels)}
    right_index = {name: i + n for i, name in enumerate(right_labels)}

    sources, targets, values = [], [], []
    for _, row in df_pairs.iterrows():
        s_name = row["source_group"]
        t_name = row["target_group"]
        if s_name in left_index and t_name in right_index:
            s_idx = left_index[s_name]
            t_idx = right_index[t_name]
            if (
                data_mode == "raw"
                and consider_same_group == "False"
                and s_name == t_name
            ):
                continue
            sources.append(s_idx)
            targets.append(t_idx)
            values.append(row["avgMigrationsFlow"])

    # Palette: same color for left/right copy of each UIT
    base_palette = BASE_UIT_PALETTE
    if palette != "default":
        # Palette based on stressed UITs
        base_palette = STRESSED_UIT_PALETTE

    while len(base_palette) < len(base_labels):
        base_palette = base_palette + base_palette

    node_colors = []
    for name in base_labels:
        c = base_palette[base_labels.index(name)]
        node_colors.append(c)  # left UIT
    for name in base_labels:
        c = base_palette[base_labels.index(name)]
        node_colors.append(c)  # right UIT

    fig = go.Figure(
        data=[
            go.Sankey(
                arrangement="snap",
                node=dict(
                    pad=20,
                    thickness=24,
                    line=dict(color="black", width=0.6),
                    label=all_labels,
                    color=node_colors,
                ),
                link=dict(
                    source=sources,
                    target=targets,
                    value=values,
                    color="rgba(80, 80, 80, 0.35)",
                ),
                textfont=dict(
                    family="Arial", 
                    size=12,
                    color="black",
                ),
            )
        ]
    )

    suffix = " (net out minus in)" if data_mode == "net" else ""
    """ fig.update_layout(
        title=dict(
            text="Migrations flow between territorial intervention units in the Lisbon city from 2018 to 2025"
            + suffix,
            x=0.5,
            xanchor="center",
        ),
        font=dict(size=14),
        margin=dict(l=10, r=10, t=40, b=60),
        width=fig_width,
        height=fig_height,
    ) """

    fig.update_layout(
        font=dict(size=14),
        margin=dict(l=10, r=10, t=10, b=60),
        width=1400,
        height=600,
    )

    fig.add_annotation(
        x=0.0,
        y=-0.05,
        xref="paper",
        yref="paper",
        text="Departure UITs (2018)",
        showarrow=False,
        xanchor="left",
        font=dict(
            family="Arial",
            size=12,
            color="black"
        ),
    )
    fig.add_annotation(
        x=1.0,
        y=-0.05,
        xref="paper",
        yref="paper",
        text="Arrival UITs (2025)",
        showarrow=False,
        xanchor="right",
        font=dict(
            family="Arial",
            size=12,
            color="black"
        ),
    )

    fig.show()
    fig.write_image(os.path.join(output_folder, filename + ".png"), scale=2)


# ---------------------------------------------------------------------
# Main
# ---------------------------------------------------------------------
def main() -> None:
    """
    Main function to plot Sankey diagrams.
    """
    if len(sys.argv) != 8:
        print(
            "Usage: python plot_sankey.py "
            "<Migrations.txt> <mode> <consider_same_group> <data_mode> <palette> <filename> <output_folder>"
        )
        print("  mode: ungrouped | grouped | both")
        print("  consider_same_group: True | False")
        print("  data_mode: raw | net")
        print("  palette: default | stressed")
        print("  output_folder: path to output folder")
        sys.exit(1)

    (
        migrations_file,
        mode,
        consider_same_group,
        data_mode,
        palette,
        filename,
        output_folder,
    ) = sys.argv[1:8]

    if not os.path.isfile(migrations_file):
        print(f"Error: migrations file '{migrations_file}' not found")
        sys.exit(1)

    if mode not in ("ungrouped", "grouped", "both"):
        print("Error: mode must be 'ungrouped', 'grouped' or 'both'")
        sys.exit(1)

    if consider_same_group not in ("True", "False"):
        print("Error: consider_same_group must be 'True' or 'False'")
        sys.exit(1)

    if data_mode not in ("raw", "net"):
        print("Error: data_mode must be 'raw' or 'net'")
        sys.exit(1)

    if palette not in ("default", "stressed"):
        print("Error: palette must be 'default' or 'stressed'")
        sys.exit(1)

    if not os.path.isdir(output_folder):
        print(f"Error: output folder '{output_folder}' not found")
        sys.exit(1)

    # Treat "None" as no prefix
    filename = None if filename == "Sankey" else filename

    df = load_migrations(migrations_file)
    
    # Ungrouped Sankey
    if mode in ("ungrouped", "both"):
        filename_ungrouped = f"{filename}_ungrouped"
        build_ungrouped_sankey(
            df,
            consider_same_group=consider_same_group,
            data_mode=data_mode,
            palette=palette,
            filename=filename_ungrouped,
            output_folder=output_folder,
        )

    # Grouped (UITs) Sankey
    if mode in ("grouped", "both"):
        filename_grouped = f"{filename}_grouped"
        build_grouped_sankey(
            df,
            consider_same_group=consider_same_group,
            data_mode=data_mode,
            palette=palette,
            filename=filename_grouped,
            output_folder=output_folder,
        )


if __name__ == "__main__":
    main()