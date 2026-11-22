import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {
        Scanner console = new Scanner(System.in);

        String fileName;
        if (args.length > 0) {
            fileName = args[0];
        } else {
            System.out.print("Input file name (example: test1.txt): ");
            fileName = console.nextLine().trim();
        }

        File inputFile = new File("tests", fileName);
        if (!inputFile.exists()) {
            inputFile = new File(fileName);
        }
        if (!inputFile.exists()) {
            System.out.println("File not found: " + fileName);
            System.out.println("Put it in the tests folder (next to the src folder) and try again.");
            return;
        }

        Scanner file = new Scanner(inputFile);
        int n = file.nextInt();
        List<Process> original = new ArrayList<Process>();
        for (int i = 0; i < n; i++) {
            String name = file.next();
            int arrival = file.nextInt();
            int burst = file.nextInt();
            int priority = file.nextInt();
            original.add(new Process(name, arrival, burst, priority));
        }
        int quantum = file.nextInt();
        int cs = file.nextInt();
        file.close();

        System.out.println("Which algorithm?");
        System.out.println("1) Preemptive SJF");
        System.out.println("2) Adaptive Container Scheduler (ACS)");
        System.out.println("3) Both");
        System.out.print("Choice: ");
        int choice = console.nextInt();

        if (choice == 1 || choice == 3) {
            System.out.println();
            System.out.println("===== Preemptive SJF (CS = " + cs + ") =====");
            runOne(new SJFScheduler(), original, quantum, cs, false);
        }
        if (choice == 2 || choice == 3) {
            System.out.println();
            System.out.println("===== ACS (Q = " + quantum + ", CS = " + cs + ") =====");
            runOne(new ACSScheduler(), original, quantum, cs, true);
        }
    }

    private static void runOne(Scheduler s, List<Process> original, int q, int cs, boolean showTiers) {
        List<Process> copies = new ArrayList<Process>();
        for (Process p : original) copies.add(p.copy());
        Result r = s.run(copies, q, cs);
        TimelinePrinter.printTimeline(r, showTiers);
        TimelinePrinter.printSummary(r);
    }
}