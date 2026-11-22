import java.util.List;

public interface Scheduler {
    Result run(List<Process> ps, int quantum, int cs);
}
