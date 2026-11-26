import java.util.ArrayList;
import java.util.List;

public class PriorityTier {

    private final int agingInterval;
    private final List<Process> waitingList = new ArrayList<>();

    public PriorityTier(int agingInterval) {
        if (agingInterval <= 0) {
            throw new IllegalArgumentException("Aging interval must be greater than zero");
        }

        this.agingInterval = agingInterval;
    }

    private int getEffectivePriority(Process p, int time) {
        int waitingTime = time - p.tierEntryTime;
        return p.initialPriority - (waitingTime / agingInterval);
    }

    public void add(Process p, int time) {
        p.tierEntryTime = time;
        p.priority = p.initialPriority;
        waitingList.add(p);
    }

    public boolean isEmpty() {
        return waitingList.isEmpty();
    }

    public Process peekNext(int time) {
        if (waitingList.isEmpty()) {
            return null;
        }

        Process bestProcess = null;
        int bestPriority = Integer.MAX_VALUE;

        for (Process p : waitingList) {
            int priority = getEffectivePriority(p, time);
            p.priority = priority;

            if (priority < bestPriority) {
                bestPriority = priority;
                bestProcess = p;
            }
        }

        return bestProcess;
    }

    public void remove(Process p) {
        waitingList.remove(p);
    }

    public Process pickNext(int time) {
        Process bestProcess = peekNext(time);

        if (bestProcess != null) {
            waitingList.remove(bestProcess);
        }

        return bestProcess;
    }

    public List<String> snapshot(int time) {
        List<String> lines = new ArrayList<>();

        for (Process p : waitingList) {
            p.priority = getEffectivePriority(p, time);
            lines.add(p.name + " (remaining: " + p.remaining
                    + ", Priority: " + p.priority + ")");
        }

        return lines;
    }
}
