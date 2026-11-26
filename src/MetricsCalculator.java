import java.util.List;

public class MetricsCalculator {

    public static int turnaround(Process p) {
        return p.finish - p.arrival;
    }

    public static int waiting(Process p) {
        return turnaround(p) - p.burst;
    }

    public static int response(Process p) {
        return p.firstStart - p.arrival;
    }

    public static double averageWaiting(List<Process> ps) {
        double sum = 0;
        for (Process p : ps) sum += waiting(p);
        if (ps.isEmpty()) return 0;
        return sum / ps.size();
    }

    public static double averageTurnaround(List<Process> ps) {
        double sum = 0;
        for (Process p : ps) sum += turnaround(p);
        if (ps.isEmpty()) return 0;
        return sum / ps.size();
    }

    public static double averageResponse(List<Process> ps) {
        double sum = 0;
        for (Process p : ps) sum += response(p);
        if (ps.isEmpty()) return 0;
        return sum / ps.size();
    }

    public static int totalTime(List<Process> ps) {
        int last = 0;
        for (Process p : ps) {
            if (p.finish > last) last = p.finish;
        }
        return last;
    }

    // percentage= (sum of bursts/total time)*100
    public static double cpuUtilization(List<Process> ps) {
        int busy = 0;
        for (Process p : ps) busy += p.burst;
        int total = totalTime(ps);
        if (total == 0) return 0;
        return busy * 100.0 / total;
    }
}
