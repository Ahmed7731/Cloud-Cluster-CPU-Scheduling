import java.io.*;
import java.util.*;

public class Experiments {

    public static void main(String[] args) {
        String[] testFiles = {
            "tests/test1.txt",
            "tests/test2.txt",
            "tests/test3_same_arrival.txt",
            "tests/test4_convoy.txt",
            "tests/test5_starvation.txt",
            "tests/test6_idle.txt",
            "tests/test7_exact_q.txt"
        };

        int[] quantums = {1, 2, 3, 4, 5, 6, 8};
        int[] contextSwitches = {0, 1, 2, 3};

        try (PrintWriter writer = new PrintWriter(new FileWriter("results.csv"))) {
            writer.println("testcase,algorithm,Q,CS,avgWaiting,avgTurnaround,avgResponse,cpuUtilization");

            for (String filePath : testFiles) {
                File f = new File(filePath);
                if (!f.exists()) continue;

                List<Process> baseProcesses = readProcesses(f);
                if (baseProcesses.isEmpty()) continue;

                String testName = f.getName().replace(".txt", "");

                for (int cs : contextSwitches) {
                    Result sjfRes = new SJFScheduler().run(copyList(baseProcesses), 1, cs);
                    writeRow(writer, testName, "SJF", 0, cs, sjfRes);

                    for (int q : quantums) {
                        Result acsRes = new ACSScheduler().run(copyList(baseProcesses), q, cs);
                        writeRow(writer, testName, "ACS", q, cs, acsRes);
                    }
                }
            }
            System.out.println("Done! results.csv generated successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static List<Process> readProcesses(File file) throws FileNotFoundException {
        List<Process> list = new ArrayList<>();
        try (Scanner sc = new Scanner(file)) {
            if (!sc.hasNextInt()) {
                System.out.println("Warning: Empty or invalid file -> " + file.getName());
                return list;
            }
            int n = sc.nextInt();
            for (int i = 0; i < n; i++) {
                list.add(new Process(sc.next(), sc.nextInt(), sc.nextInt(), sc.nextInt()));
            }
        } catch (Exception e) {
            System.out.println("Error reading file: " + file.getName());
            return new ArrayList<>();
        }
        return list;
    }

    private static List<Process> copyList(List<Process> original) {
        List<Process> copy = new ArrayList<>();
        for (Process p : original) {
            copy.add(p.copy());
        }
        return copy;
    }

    private static void writeRow(PrintWriter writer, String testName, String algo, int q, int cs, Result res) {
        double sumTAT = 0, sumWT = 0, sumRT = 0;
        int sumBurst = 0;

        for (Process p : res.processes) {
            int tat = p.finish - p.arrival;
            int wt = tat - p.burst;
            int rt = p.firstStart - p.arrival;

            sumTAT += tat;
            sumWT += wt;
            sumRT += rt;
            sumBurst += p.burst;
        }

        int n = res.processes.size();
        int totalTime = res.steps.size();
        double util = totalTime > 0 ? (sumBurst * 100.0) / totalTime : 0;

        writer.printf(Locale.US, "%s,%s,%d,%d,%.2f,%.2f,%.2f,%.2f%n",
                testName, algo, q, cs, sumWT / n, sumTAT / n, sumRT / n, util);
    }
}