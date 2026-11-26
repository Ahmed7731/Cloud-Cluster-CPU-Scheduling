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

            addArrivals(ps, arrived, tier1, time);

            if (allFinished(ps)) {
                break;
            }
            Process current = null;
            boolean fromTier2 = false;

            if (!tier1.isEmpty()) {
                current = tier1.peekFirst();
            } else if (!tier2.isEmpty()) {
                current = tier2.peekNext(time);
                fromTier2 = true;
            }

            if (current == null) {
                steps.add(new Step(time, "IDLE", tier1Snapshot(tier1), tier2.snapshot(time)));
                time++;
                last = null;
                continue;
            }

            boolean hadCS = false;

            if (last != null && !last.name.equals(current.name) && cs > 0) {
                hadCS = true;

                for (int i = 0; i < cs; i++) {
                    addArrivals(ps, arrived, tier1, time);
                    steps.add(new Step(time, "CS", tier1Snapshot(tier1), tier2.snapshot(time)));
                    time++;
                }

                removeFromQueue(current, fromTier2, tier1, tier2);
            }
            int runTime;

            if (fromTier2) {
                runTime = current.remaining;
            } else {
                runTime = Math.min(quantum, current.remaining);
            }

            if (current.firstStart == -1) {
                current.firstStart = time;
            }

            for (int i = 0; i < runTime; i++) {

                addArrivals(ps, arrived, tier1, time);

                steps.add(new Step(time, current.name, tier1Snapshot(tier1), tier2.snapshot(time)));

                if (i == 0 && !hadCS) {
                    removeFromQueue(current, fromTier2, tier1, tier2);
                }

                current.remaining--;
                time++;
            }

            if (current.remaining == 0) {
                current.finish = time;
            } else if (!fromTier2) {
                tier2.add(current, time);
            }

            last = current;
        }

        return new Result(steps, ps);
    }

    private void addArrivals(List<Process> ps, boolean[] arrived, ArrayDeque<Process> tier1, int time) {
        for (int i = 0; i < ps.size(); i++) {
            Process p = ps.get(i);

            if (!arrived[i] && p.arrival <= time) {
                tier1.addLast(p);
                arrived[i] = true;
            }
        }
    }

    private boolean allFinished(List<Process> ps) {
        for (Process p : ps) {
            if (p.remaining > 0) {
                return false;
            }
        }
        return true;
    }

    private void removeFromQueue(Process p, boolean fromTier2, ArrayDeque<Process> tier1, PriorityTier tier2) {
        if (fromTier2) {
            tier2.remove(p);
        } else {
            tier1.pollFirst();
        }
    }

    private List<String> tier1Snapshot(ArrayDeque<Process> tier1) {
        List<String> lines = new ArrayList<String>();

        for (Process p : tier1) {
            lines.add(p.name + " (remaining: " + p.remaining
                    + ", Priority: " + p.priority + ")");
        }

        return lines;
    }
}
