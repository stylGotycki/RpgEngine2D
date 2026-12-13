import sys
from pathlib import Path

import matplotlib.pyplot as plt
import numpy as np
import pandas as pd
from matplotlib.lines import Line2D
from matplotlib.ticker import FuncFormatter

HERE = Path(__file__).resolve().parent
OUT = Path(sys.argv[1]) if len(sys.argv) > 1 else HERE
OUT.mkdir(parents=True, exist_ok=True)

plt.rcParams.update({"font.size": 9, "axes.labelsize": 9, "axes.titlesize": 9, "xtick.labelsize": 7,
                     "ytick.labelsize": 7, "legend.fontsize": 8, "axes.spines.top": False,
                     "axes.spines.right": False, "savefig.dpi": 400, "savefig.bbox": "tight",
                     "axes.unicode_minus": True})
comma = FuncFormatter(lambda v, _: f"{v:g}".replace(".", ",").replace("-", "−"))
AXES = [("COMBAT", "Walka", "#D55E00", "o"), ("EXPLORATION", "Eksploracja", "#3366FF", "s"),
        ("CAUTION", "Ostrożność", "#009E73", "^"), ("PUZZLES", "Zagadki", "#9C27B0", "D"),
        ("SKILL", "Umiejętność", "#E69F00", "v")]


def letter(ax, text, dx):
    ax.text(dx, 1.02, text, transform=ax.transAxes, fontweight="bold", fontsize=10, va="bottom")


S = pd.read_csv(HERE / "maps-floor1" / "maps-summary-catacombs.csv")
panels = [("rooms", "Liczba pokoi"), ("criticalShare", "Udział ścieżki krytycznej\nw liczbie pokoi"),
          ("enemiesPerRoom", "Przeciwnicy na pokój"), ("potions", "Liczba mikstur na piętrze"),
          ("questRooms", "Liczba pokoi w zadaniach"), ("roomsMiniboss", "Liczba minibossów")]
fig, axs = plt.subplots(2, 3, figsize=(7.2, 5.0), sharex=True)
for ax, (m, title), let in zip(axs.flat, panels, "abcdef"):
    for st, _, col, mk in AXES:
        d = S[(S["style"] == st) & (S.measure == m)].sort_values("value")
        ax.fill_between(d.value, d["mean"] - d.ci95, d["mean"] + d.ci95, color=col, alpha=0.25, lw=0)
        ax.plot(d.value, d["mean"], color=col, lw=1.1, marker=mk, ms=2.6, mew=0)
    ax.axvline(0, color="#BBBBBB", lw=0.6, zorder=0)
    ax.set_title(title, loc="left", fontsize=8.5)
    ax.yaxis.set_major_formatter(comma)
    ax.xaxis.set_major_formatter(comma)
    ax.margins(0.04)
    letter(ax, let, -0.26 if let in "ad" else -0.2)
for ax in axs[1]:
    ax.set_xlabel("Wartość osi profilu")
fig.legend(handles=[Line2D([], [], color=c, lw=1.1, marker=mk, ms=3, label=l) for _, l, c, mk in AXES],
           loc="upper center", ncol=5, frameon=False, bbox_to_anchor=(0.5, 1.03))
fig.subplots_adjust(top=0.88, hspace=0.45, wspace=0.42, left=0.09, right=0.99, bottom=0.09)
fig.savefig(OUT / "adapt_empiryczne.png")
plt.close(fig)

R = pd.read_csv(HERE / "maps-floor1" / "maps-raw-catacombs.csv")
R = R[R["style"] != "BASE"]
rng = np.random.default_rng(1)
B = [("SKILL", "rooms", "umiejętność", "Liczba pokoi", "#E69F00", 0.45, True),
     ("SKILL", "enemies", "umiejętność", "Liczba przeciwników", "#E69F00", 0.45, True),
     ("COMBAT", "enemiesPerRoom", "walka", "Przeciwnicy na pokój", "#D55E00", 0, False)]
fig, axs = plt.subplots(1, 3, figsize=(7.2, 2.6))
for ax, (st, m, xl, yl, col, jit, fit), let in zip(axs, B, "abc"):
    d = R[R["style"] == st]
    ax.scatter(d.value + rng.uniform(-0.03, 0.03, len(d)), d[m] + (rng.uniform(-jit, jit, len(d)) if jit else 0),
               s=1.2, color=col, alpha=0.22, lw=0, rasterized=True)
    g = d.groupby("value")[m].mean()
    ax.plot(g.index, g.values, color="black", lw=1.0)
    if fit:  # regresja ln(y) po wartości osi, narysowana z powrotem w skali liczby
        b, a = np.polyfit(d.value, np.log(d[m]), 1)
        xs = np.linspace(-1, 1, 100)
        ax.plot(xs, np.exp(a + b * xs), color="#3366FF", lw=1.0, ls="--")
    ax.set_xlabel(f"Wartość osi: {xl}")
    ax.set_ylabel(yl)
    ax.yaxis.set_major_formatter(comma)
    ax.xaxis.set_major_formatter(comma)
    ax.margins(0.03)
    letter(ax, let, -0.3 if let == "a" else -0.28)
fig.legend(handles=[Line2D([], [], color="#888888", marker="o", ls="", ms=3, alpha=0.7, label="pojedyncze piętro"),
                    Line2D([], [], color="black", lw=1.0, label="średnia z 300 pięter"),
                    Line2D([], [], color="#3366FF", lw=1.0, ls="--", label="dopasowanie wykładnicze")],
           loc="upper center", ncol=3, frameon=False, bbox_to_anchor=(0.5, 1.07))
fig.subplots_adjust(wspace=0.5, left=0.08, right=0.99, bottom=0.2, top=0.88)
fig.savefig(OUT / "adapt_rozrzut.png")
plt.close(fig)

# --- Rysunek 7.10: czas generowania ---
T = pd.read_csv(HERE / "timing" / "timing-raw-catacombs.csv")
TS = pd.read_csv(HERE / "timing" / "timing-summary-catacombs.csv")
b, a = np.polyfit(T.rooms, T.totalMs, 1)
print(f"czas = {a:.3f} + {b:.4f} * pokoje ms; R2 = {np.corrcoef(T.rooms, T.totalMs)[0, 1] ** 2:.3f}; "
      f"n = {len(T)}; mediana {T.totalMs.median():.1f} ms; P99 {T.totalMs.quantile(.99):.1f} ms; maks {T.totalMs.max():.1f} ms")
fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(7.2, 2.9), gridspec_kw={"width_ratios": [1.15, 1]})
ax1.scatter(T.rooms + rng.uniform(-.3, .3, len(T)), T.totalMs, s=1.5, color="#3366FF", alpha=0.2, lw=0, rasterized=True)
xs = np.array([T.rooms.min(), T.rooms.max()])
ax1.plot(xs, a + b * xs, color="black", lw=1.0)
ax1.set_xlabel("Liczba pokoi na piętrze")
ax1.set_ylabel("Czas generowania piętra (ms)")
ax1.set_title("Czas rośnie liniowo z liczbą pokoi", loc="left", fontsize=8.5)
ax1.set_ylim(0, None)
ax1.margins(0.03)
ax1.yaxis.set_major_formatter(comma)
letter(ax1, "a", -0.2)
ax1.legend(handles=[Line2D([], [], color="black", lw=1, label="prosta regresji"),
                    Line2D([], [], color="#3366FF", marker="o", ls="", ms=3, alpha=.6, label="pojedyncze piętro")],
           loc="upper left", frameon=False, fontsize=7)
rows = [(f"Piętro {f}", TS[(TS.case == "BASE") & (TS.floor == f)]) for f in (1, 2, 3, 4)]
rows.append(("Piętro 4,\numiejętność 1", TS[(TS.case == "SKILL") & (TS.value == 1) & (TS.floor == 4)]))
stages = [("layoutMean", "Układ piętra", "#E69F00"), ("interiorsMean", "Wnętrza pokoi (WFC)", "#3366FF"),
          ("restMean", "Zadania i treść", "#009E73")]
y = np.arange(len(rows))[::-1]
left = np.zeros(len(rows))
vals = []
for _, d in rows:
    r = d.iloc[0]
    vals.append({"layoutMean": r.layoutMean, "interiorsMean": r.interiorsMean,
                 "restMean": r.questsMean + r.contentMean, "tot": r.totalMean})
for key, lab, col in stages:
    w = np.array([v[key] for v in vals])
    ax2.barh(y, w, left=left, color=col, height=0.62, label=lab)
    left += w
for yi, v in zip(y, vals):
    ax2.text(v["tot"] + 0.6, yi, f'{v["tot"]:.0f}', va="center", fontsize=8)
ax2.set_yticks(y)
ax2.set_yticklabels([r[0] for r in rows])
ax2.set_xlabel("Średni czas generowania (ms)")
ax2.set_title("Wnętrza to ok. 80% czasu", loc="left", fontsize=8.5)
ax2.set_xlim(0, 48)
ax2.legend(loc="upper right", frameon=False, fontsize=7)
letter(ax2, "b", -0.5)
fig.subplots_adjust(wspace=0.65, left=0.08, right=0.99, bottom=0.17, top=0.9)
fig.savefig(OUT / "gen_czas.png")
plt.close(fig)
