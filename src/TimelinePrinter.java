import java.util.List;

public class TimelinePrinter {

    private static String tierText(String label, List<String> items) {
        if (items == null || items.isEmpty()) {
            return label + ": [Empty]";
        }
        return label + ": [" + String.join(", ", items) + "]";
    }

    public static void printTimeline(Result r, boolean showTiers) {
        System.out.println();
        System.out.println("Time | Process | Tier");
        System.out.println("-----+---------+-----------------------------------------");
        for (Step s : r.steps) {
            if (showTiers) {
                System.out.println(String.format("%-4d | %-7s | %s", s.time, s.running, tierText("Tier 1", s.tier1)));
                System.out.println(String.format("%-4s | %-7s | %s", "", "", tierText("Tier 2", s.tier2)));
            } else {
                System.out.println(String.format("%-4d | %-7s |", s.time, s.running));
            }
        }
        if (!r.steps.isEmpty()) {
            int endTime = r.steps.get(r.steps.size() - 1).time + 1;
            if (showTiers) {
                System.out.println(String.format("%-4d | %-7s | %s", endTime, "", "Tier 1: [Empty]"));
                System.out.println(String.format("%-4s | %-7s | %s", "", "", "Tier 2: [Empty]"));
            } else {
                System.out.println(String.format("%-4d | %-7s |", endTime, ""));
            }
        }
    }

    public static void printSummary(Result r) {
        List<Process> ps = r.processes;
        System.out.println();
        System.out.println(String.format("%-8s %-8s %-8s %-11s %-9s %-9s",
                "Process", "Arrival", "Finish", "Turnaround", "Waiting", "Response"));
        for (Process p : ps) {
            System.out.println(String.format("%-8s %-8d %-8d %-11d %-9d %-9d",
                    p.name, p.arrival, p.finish,
                    MetricsCalculator.turnaround(p),
                    MetricsCalculator.waiting(p),
                    MetricsCalculator.response(p)));
        }
        System.out.println();
        System.out.println(String.format("Average Turnaround Time: %.2f time units", MetricsCalculator.averageTurnaround(ps)));
        System.out.println(String.format("Average Waiting Time:    %.2f time units", MetricsCalculator.averageWaiting(ps)));
        System.out.println(String.format("Average Response Time:   %.2f time units", MetricsCalculator.averageResponse(ps)));
        System.out.println(String.format("CPU Utilization:         %.2f%%", MetricsCalculator.cpuUtilization(ps)));
    }
}
