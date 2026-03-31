#!/usr/bin/env python3
import os
import sys
from pathlib import Path

import matplotlib.pyplot as plt
import pandas as pd

"""
Author: Juan Francisco Robles
Email: jfrobles@ugr.es
Date: 2026-03-30

Description: Plot LT variation grouped lines from Excel file.
"""

def load_data(xlsx_path: str) -> tuple[pd.DataFrame, str, str, str, str]:
    """
    Load data from an Excel file and return a DataFrame with the first 4 columns.
    
    Args:
        xlsx_path (str): Path to the Excel file.
        
    Returns:
        tuple[pd.DataFrame, str, str, str, str]: A tuple containing the DataFrame and the names of the first 4 columns.
    """
    df = pd.read_excel(xlsx_path)
    if df.shape[1] < 4:
        raise ValueError('The Excel file must contain at least 4 columns.')

    df = df.iloc[:, :4].copy()
    parameter_col, parameter2_col, value_col, error_col = df.columns[:4]
    df.columns = ['parameter', 'parameter2', 'value', 'error']

    for col in ['parameter', 'parameter2', 'value', 'error']:
        df[col] = pd.to_numeric(df[col], errors='coerce')
    df = df.dropna(subset=['parameter', 'parameter2', 'value', 'error'])

    return df, parameter_col, parameter2_col, value_col, error_col


def plot_grouped_lines(xlsx_path: str, output_path: str) -> None:
    df, parameter_name, parameter2_name, value_name, error_name = load_data(xlsx_path)
    df = df.sort_values(['parameter', 'parameter2'])

    fig, ax = plt.subplots(figsize=(10, 6))

    for param_value, sub in df.groupby('parameter'):
        sub = sub.sort_values('parameter2')
        x = sub['parameter2'].to_numpy()
        y = sub['value'].to_numpy()
        y_err = sub['error'].to_numpy()

        ax.plot(x, y, linestyle='-', label=f'{param_value:g}')
        ax.fill_between(x, y - y_err, y + y_err, alpha=0.1)


    if parameter2_name == "alpha":
        parameter2_name = "$\\alpha$"
    elif parameter2_name == "phi":
        parameter2_name = "$\\phi$"
    elif parameter2_name == "delta":
        parameter2_name = "$\\delta$"

    ax.set_xlabel(parameter2_name)
    ax.set_ylabel("LT average variation (%) last-first steps")

    box = ax.get_position()
    ax.set_position([box.x0, box.y0, box.width * 0.75, box.height])

    if parameter_name == "alpha":
        parameter_name = "$\\alpha$"
    elif parameter_name == "phi":
        parameter_name = "$\\phi$"
    elif parameter_name == "delta":
        parameter_name = "$\\delta$"

    ax.legend(
        loc='center right',
        bbox_to_anchor=(0.085, 0.15),
        borderaxespad=0.0,
        title=f'{parameter_name} values',
    )

    output_path = Path(output_path)
    if output_path.suffix.lower() == '.png':
        output_path.parent.mkdir(parents=True, exist_ok=True)
        final_path = output_path
    else:
        output_path.mkdir(parents=True, exist_ok=True)
        base_name = Path(xlsx_path).stem
        final_path = output_path / f'{base_name}_grouped_lines.png'

    fig.tight_layout()
    plt.show()
    fig.savefig(final_path, dpi=300, bbox_inches='tight')
    plt.close(fig)
    print(f"Figure saved in: {output_path}")


if __name__ == '__main__':
    if len(sys.argv) != 3:
        print('Usage: python plot_grouped_lines_from_excel.py <excel_file> <output_path>')
        sys.exit(1)

    excel_file = sys.argv[1]
    output_path = sys.argv[2]

    if not os.path.isfile(excel_file):
        print(f"Error: file '{excel_file}' not found")
        sys.exit(1)

    plot_grouped_lines(excel_file, output_path)
