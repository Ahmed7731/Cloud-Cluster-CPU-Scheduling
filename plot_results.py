import os
import pandas as pd
import matplotlib.pyplot as plt

os.makedirs("plots", exist_ok=True)
df = pd.read_csv("results.csv")
plt.style.use("seaborn-v0_8-whitegrid")

acs_df = df[df["algorithm"] == "ACS"]

# 1. Avg Waiting Time vs Q (different lines for each CS)
plt.figure(figsize=(8, 5))
for cs in sorted(acs_df["CS"].unique()):
    sub = acs_df[acs_df["CS"] == cs].groupby("Q")["avgWaiting"].mean()
    plt.plot(sub.index, sub.values, marker="o", linewidth=2, label=f"CS = {cs}")

plt.title("ACS Average Waiting Time vs. Time Quantum (Q) across CS", fontsize=12, fontweight="bold")
plt.xlabel("Time Quantum (Q)", fontsize=11)
plt.ylabel("Average Waiting Time", fontsize=11)
plt.xticks(sorted(acs_df["Q"].unique()))
plt.legend()
plt.tight_layout()
plt.savefig("plots/1_waiting_vs_Q_by_CS.png", dpi=300)
plt.close()

# 2. Avg Turnaround Time vs Q (different lines for each CS)
plt.figure(figsize=(8, 5))
for cs in sorted(acs_df["CS"].unique()):
    sub = acs_df[acs_df["CS"] == cs].groupby("Q")["avgTurnaround"].mean()
    plt.plot(sub.index, sub.values, marker="s", linewidth=2, label=f"CS = {cs}")

plt.title("ACS Average Turnaround Time vs. Time Quantum (Q) across CS", fontsize=12, fontweight="bold")
plt.xlabel("Time Quantum (Q)", fontsize=11)
plt.ylabel("Average Turnaround Time", fontsize=11)
plt.xticks(sorted(acs_df["Q"].unique()))
plt.legend()
plt.tight_layout()
plt.savefig("plots/2_turnaround_vs_Q_by_CS.png", dpi=300)
plt.close()

# 3. Impact of CS on Avg Waiting Time & CPU Utilization (SJF vs ACS Q=3)
fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(12, 5))

sjf_cs = df[df["algorithm"] == "SJF"].groupby("CS")[["avgWaiting", "cpuUtilization"]].mean()
acs_q3_cs = df[(df["algorithm"] == "ACS") & (df["Q"] == 3)].groupby("CS")[["avgWaiting", "cpuUtilization"]].mean()

ax1.plot(sjf_cs.index, sjf_cs["avgWaiting"], marker="o", linewidth=2, label="SJF")
ax1.plot(acs_q3_cs.index, acs_q3_cs["avgWaiting"], marker="s", linewidth=2, label="ACS (Q=3)")
ax1.set_title("Avg Waiting Time vs. CS", fontweight="bold")
ax1.set_xlabel("Context Switch Cost (CS)")
ax1.set_ylabel("Average Waiting Time")
ax1.set_xticks(sjf_cs.index)
ax1.legend()

ax2.plot(sjf_cs.index, sjf_cs["cpuUtilization"], marker="o", linewidth=2, label="SJF")
ax2.plot(acs_q3_cs.index, acs_q3_cs["cpuUtilization"], marker="s", linewidth=2, label="ACS (Q=3)")
ax2.set_title("CPU Utilization (%) vs. CS", fontweight="bold")
ax2.set_xlabel("Context Switch Cost (CS)")
ax2.set_ylabel("CPU Utilization (%)")
ax2.set_xticks(sjf_cs.index)
ax2.set_ylim(0, 105)
ax2.legend()

plt.tight_layout()
plt.savefig("plots/3_impact_of_CS.png", dpi=300)
plt.close()

# 4. SJF vs ACS (Q=3, CS=1) across all Test Cases (Waiting & Response)
comp_df = df[(df["CS"] == 1) & ((df["algorithm"] == "SJF") | ((df["algorithm"] == "ACS") & (df["Q"] == 3)))]
pivot_wt = comp_df.pivot(index="testcase", columns="algorithm", values="avgWaiting")

pivot_wt.plot(kind="bar", figsize=(10, 5), width=0.7, color=["#2b5c8f", "#d95f02"])
plt.title("Average Waiting Time per Test Case: SJF vs ACS (Q=3, CS=1)", fontsize=12, fontweight="bold")
plt.xlabel("Test Case", fontsize=11)
plt.ylabel("Average Waiting Time", fontsize=11)
plt.xticks(rotation=25, ha="right")
plt.legend(title="Algorithm")
plt.tight_layout()
plt.savefig("plots/4_testcase_comparison.png", dpi=300)
plt.close()

print("Updated plots saved successfully!")

# 5 and 6. Per test case: Avg Waiting / Avg Turnaround vs Q, one line for each CS (ACS)
test_names = sorted(acs_df["testcase"].unique())

for metric, label, filename in [
    ("avgWaiting", "Average Waiting Time", "5_waiting_per_testcase.png"),
    ("avgTurnaround", "Average Turnaround Time", "6_turnaround_per_testcase.png"),
]:
    fig, axes = plt.subplots(2, 4, figsize=(16, 8))
    axes = axes.flatten()
    for i, name in enumerate(test_names):
        ax = axes[i]
        sub_test = acs_df[acs_df["testcase"] == name]
        for cs in sorted(sub_test["CS"].unique()):
            sub = sub_test[sub_test["CS"] == cs].sort_values("Q")
            ax.plot(sub["Q"], sub[metric], marker="o", linewidth=2, label=f"CS = {cs}")
        ax.set_title(name, fontweight="bold")
        ax.set_xlabel("Time Quantum (Q)")
        ax.set_ylabel(label)
        ax.set_xticks(sorted(sub_test["Q"].unique()))
        ax.legend(fontsize=8)
    for j in range(len(test_names), len(axes)):
        axes[j].axis("off")
    fig.suptitle(f"ACS {label} vs. Q for every test case (one line per CS)", fontsize=14, fontweight="bold")
    plt.tight_layout()
    plt.savefig("plots/" + filename, dpi=200)
    plt.close()
