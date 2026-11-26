import java.util.ArrayList;
import java.util.List;

public class SJFScheduler implements Scheduler {
    public Result run(List<Process> ps, int quantum, int cs) {
        if (cs < 0) {
            throw new IllegalArgumentException("Invalid context switch value");
        }
        List<Process> processes = new ArrayList<>();
        for (Process p : ps) {
            processes.add(p.copy());
        }
        List<Step> steps = new ArrayList<>();
        int time = 0;
        int completed = 0;
        int n = processes.size();
        Process last = null;

        while (completed < n) {
            Process shortest = selectShortest(processes, time);
            if (shortest == null) {
                steps.add(new Step(time, "IDLE"));
                time++;
                last = null; 
                continue;
            }
            if (last != null && !last.name.equals(shortest.name) && cs > 0) {
                for (int i = 0; i < cs; i++) {
                    steps.add(new Step(time, "CS"));
                    time++;
                }
                shortest = selectShortest(processes, time);
            }
            if (shortest.firstStart == -1) {
                shortest.firstStart = time;
            }
            steps.add(new Step(time, shortest.name));
            shortest.remaining--;
            time++;
            last = shortest;

            if (shortest.remaining == 0) {
                shortest.finish = time;
                completed++;
            }
        }

        return new Result(steps, processes);
    }
    private Process selectShortest(List<Process> processes, int currentTime) {
        Process shortest = null;
        for (Process p : processes) {
            if (p.arrival <= currentTime && p.remaining > 0) {
                if (shortest == null) {
                    shortest = p;
                } else if (p.remaining < shortest.remaining) {
                    shortest = p;
                } else if (p.remaining == shortest.remaining) {
                    if (p.arrival < shortest.arrival) {
                        shortest = p;
                    }
                }
            }
        }
        return shortest;
    }
}
