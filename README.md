# Cloud-Cluster CPU Scheduling (CS241 - Assignment 2)

Java simulator for two CPU schedulers:

1. Preemptive Shortest Job First (SRTF) with context-switch (CS) cost
2. Adaptive Container Scheduler (ACS)
   - Tier 1: Round Robin with a fixed quantum Q (all new processes start here, always served first)
   - Tier 2: Non-preemptive priority queue (a process that uses its whole quantum without finishing is demoted here)
   - Tier 3 (aging): effective priority = initial priority - floor(time waiting in Tier 2 / 4). A smaller number means a higher priority.

## Folders

- `src/` - all Java source files
- `tests/` - input files (test1 and test2 come from the assignment PDF, test3 to test7 are our own)
- `plots/`, `results.csv`, `plot_results.py` - experiment results and graphs
- `OS_Project_Report_ACS_vs_SJF.pdf` - the report

## Input file format

```
N
name arrival burst priority      (N lines)
Q CS
```

## How to run (from the project folder, next to `src` and `tests`)

```
javac -d out src/*.java
java -cp out Main test1.txt         (CLI: asks which algorithm to run)
java -cp out SimulatorGUI           (GUI bonus)
java -cp out Experiments            (writes results.csv, needs the tests folder)
python plot_results.py              (writes the graphs into plots/, needs pandas and matplotlib)
```

If no file name is given, `Main` asks for one. It looks inside the `tests` folder first.

## Rules used by the simulator

- A context switch happens when the CPU moves to a different process, including after a process finishes. There is no CS at t=0 and none after an idle gap.
- The next process is chosen at the start of the CS.
- A process whose burst ends exactly at the end of its quantum finishes and is not demoted.
- Tier 2 tie-break: lowest effective priority, then the process that entered Tier 2 first.
