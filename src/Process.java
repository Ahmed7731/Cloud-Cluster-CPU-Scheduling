public class Process {
    public String name;
    public int arrival;
    public int burst;
    public int initialPriority;

    public int remaining;
    public int priority;
    public int firstStart;       // awl mra el CPU ran
    public int finish;
    public int tierEntryTime;  // lma td5ol Tier 2

    public Process(String name, int arrival, int burst, int initialPriority) {
        this.name = name;
        this.arrival = arrival;
        this.burst = burst;
        this.initialPriority = initialPriority;
        this.remaining = burst;
        this.priority = initialPriority;
        this.firstStart = -1;
        this.finish = -1;
        this.tierEntryTime = -1;
    }

    // 3l4an kul algorithm y start clean
    public Process copy() {
        return new Process(name, arrival, burst, initialPriority);
    }
}
