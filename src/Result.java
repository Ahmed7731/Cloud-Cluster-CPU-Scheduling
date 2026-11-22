import java.util.List;

public class Result {
    public List<Step> steps;
    public List<Process> processes;

    public Result(List<Step> steps, List<Process> processes) {
        this.steps = steps;
        this.processes = processes;
    }
}
