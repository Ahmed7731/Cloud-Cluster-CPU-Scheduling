import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public class ACSScheduler implements Scheduler {

    public Result run(List<Process> ps, int quantum, int cs) {

        if (quantum <= 0 || cs < 0) {
            throw new IllegalArgumentException("Invalid quantum or context switch");
        }

        int time = 0;

        ArrayDeque<Process> tier1 = new ArrayDeque<Process>();

        PriorityTier tier2 = new PriorityTier(4);

        List<Step> steps = new ArrayList<Step>();

        boolean[] arrived = new boolean[ps.size()];

        Process last = null;

        while (true) {

            // Add newly arrived processes
            for (int i = 0; i < ps.size(); i++) {
                Process p = ps.get(i);

                if (!arrived[i] && p.arrival <= time) {
                    tier1.addLast(p);
                    arrived[i] = true;
                }
            }

            // Check if all processes are finished
            boolean done = true;

            for (Process p : ps) {
                if (p.remaining > 0) {
                    done = false;
                    break;
                }
            }

            if (done) {
                break;
            }

            Process current = null;
            boolean fromTier2 = false;

            // Tier 2 has higher priority
            if (!tier2.isEmpty()) {
                current = tier2.pickNext(time);
                fromTier2 = true;
            }
            else if (!tier1.isEmpty()) {
                current = tier1.pollFirst();
            }

            // Handle IDLE time
            if (current == null) {

                steps.add(new Step(
                        time,
                        "IDLE",
                        new ArrayList<String>(tier1.stream()
                                .map(p -> p.name + " (remaining: " + p.remaining + ", Priority: " + p.priority + ")")
                                .toList()),
                        tier2.snapshot(time)
                ));

                time++;
                continue;
            }

            // Context Switch
            if (last != null && !last.name.equals(current.name)) {

                for (int i = 0; i < cs; i++) {

                    for (int j = 0; j < ps.size(); j++) {
                        Process p = ps.get(j);

                        if (!arrived[j] && p.arrival <= time) {
                            tier1.addLast(p);
                            arrived[j] = true;
                        }
                    }

                    List<String> q1 = new ArrayList<String>();

                    for (Process p : tier1) {
                        q1.add(p.name + " (remaining: " + p.remaining
                                + ", Priority: " + p.priority + ")");
                    }

                    steps.add(new Step(
                            time,
                            "CS",
                            q1,
                            tier2.snapshot(time)
                    ));

                    time++;
                }
            }

            // Run the selected process
            int runTime;

            if (fromTier2) {
                runTime = current.remaining;
            }
            else {
                runTime = Math.min(quantum, current.remaining);
            }

            if (current.firstStart == -1) {
                current.firstStart = time;
            }

            for (int i = 0; i < runTime; i++) {

                // Add arrivals during execution
                for (int j = 0; j < ps.size(); j++) {
                    Process p = ps.get(j);

                    if (!arrived[j] && p.arrival <= time) {
                        tier1.addLast(p);
                        arrived[j] = true;
                    }
                }

                List<String> q1 = new ArrayList<String>();

                for (Process p : tier1) {
                    q1.add(p.name + " (remaining: " + p.remaining
                            + ", Priority: " + p.priority + ")");
                }

                steps.add(new Step(
                        time,
                        current.name,
                        q1,
                        tier2.snapshot(time)
                ));

                current.remaining--;
                time++;
            }

            // Check what happens after execution
            if (current.remaining == 0) {

                current.finish = time;

            }
            else if (!fromTier2) {

                // Move process from Tier 1 to Tier 2
                tier2.add(current, time);

            }

            last = current;
        }

        return new Result(steps, ps);
    }
}