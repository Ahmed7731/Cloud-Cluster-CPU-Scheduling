import java.util.ArrayList;
import java.util.List;

public class Step {
    public int time;
    public String running;
    public List<String> tier1;
    public List<String> tier2;

    public Step(int time, String running, List<String> tier1, List<String> tier2) {
        this.time = time;
        this.running = running;
        this.tier1 = tier1;
        this.tier2 = tier2;
    }

    public Step(int time, String running) {
        this(time, running, new ArrayList<String>(), new ArrayList<String>());
    }
}
