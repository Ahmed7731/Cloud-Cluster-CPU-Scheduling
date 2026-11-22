import java.util.ArrayList;
import java.util.List;

public class ACSScheduler implements Scheduler {
    public Result run(List<Process> ps, int quantum, int cs) {
        return new Result(new ArrayList<Step>(), ps);
    }
}
