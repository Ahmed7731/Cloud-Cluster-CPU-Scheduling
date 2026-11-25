import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.*;
import java.util.List;

public class SimulatorGUI extends JFrame {

    private List<Process> processes = new ArrayList<>();
    private JTextField qField = new JTextField("3", 4);
    private JTextField csField = new JTextField("1", 4);
    private JLabel statusLabel = new JLabel("Load a file to start.");
    private DefaultTableModel tableModel;
    private GanttPanel ganttPanel = new GanttPanel();

    public SimulatorGUI() {
        setTitle("CPU Scheduler Simulator");
        setSize(950, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel = new JPanel();
        JButton loadBtn = new JButton("Load File");
        JButton sjfBtn = new JButton("Run SJF");
        JButton acsBtn = new JButton("Run ACS");

        topPanel.add(loadBtn);
        topPanel.add(new JLabel("Q:"));
        topPanel.add(qField);
        topPanel.add(new JLabel("CS:"));
        topPanel.add(csField);
        topPanel.add(sjfBtn);
        topPanel.add(acsBtn);

        String[] cols = {"Process", "Arrival", "Burst", "Priority", "Finish", "Turnaround", "Waiting", "Response"};
        tableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(tableModel);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(ganttPanel), new JScrollPane(table));
        splitPane.setDividerLocation(180);

        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        loadBtn.addActionListener(e -> loadFile());
        sjfBtn.addActionListener(e -> runAlgo(new SJFScheduler(), "Preemptive SJF"));
        acsBtn.addActionListener(e -> runAlgo(new ACSScheduler(), "ACS"));
    }

    private void loadFile() {
        JFileChooser chooser = new JFileChooser(".");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (Scanner sc = new Scanner(file)) {
                int n = sc.nextInt();
                processes.clear();
                for (int i = 0; i < n; i++) {
                    processes.add(new Process(sc.next(), sc.nextInt(), sc.nextInt(), sc.nextInt()));
                }
                if (sc.hasNextInt()) qField.setText(String.valueOf(sc.nextInt()));
                if (sc.hasNextInt()) csField.setText(String.valueOf(sc.nextInt()));
                statusLabel.setText("Loaded: " + file.getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error reading file!");
            }
        }
    }

    private void runAlgo(Scheduler scheduler, String name) {
        if (processes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please load a file first!");
            return;
        }
        try {
            int q = Integer.parseInt(qField.getText().trim());
            int cs = Integer.parseInt(csField.getText().trim());

            List<Process> copyList = new ArrayList<>();
            for (Process p : processes) {
                copyList.add(p.copy());
            }

            Result res = scheduler.run(copyList, q, cs);
            showResults(res, name);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void showResults(Result res, String name) {
        ganttPanel.setSteps(res.steps);
        tableModel.setRowCount(0);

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

            tableModel.addRow(new Object[]{p.name, p.arrival, p.burst, p.initialPriority, p.finish, tat, wt, rt});
        }

        int n = res.processes.size();
        int totalTime = res.steps.size();
        double util = totalTime > 0 ? (sumBurst * 100.0) / totalTime : 0;

        statusLabel.setText(String.format(" [%s]  Avg Turnaround: %.2f | Avg Waiting: %.2f | Avg Response: %.2f | CPU Utilization: %.2f%%",
                name, sumTAT / n, sumWT / n, sumRT / n, util));
    }

    private static class GanttPanel extends JPanel {
        private List<Step> steps = new ArrayList<>();
        private Map<String, Color> colors = new HashMap<>();
        private Color[] palette = {Color.CYAN, Color.GREEN, Color.ORANGE, Color.PINK, Color.YELLOW, Color.MAGENTA};
        private int idx = 0;

        public void setSteps(List<Step> steps) {
            this.steps = steps;
            setPreferredSize(new Dimension(Math.max(900, steps.size() * 45 + 50), 120));
            revalidate();
            repaint();
        }

        private Color getColor(String name) {
            if (name.equals("CS")) return Color.RED;
            if (name.equals("IDLE")) return Color.LIGHT_GRAY;
            if (!colors.containsKey(name)) {
                colors.put(name, palette[idx++ % palette.length]);
            }
            return colors.get(name);
        }
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int w = 40, h = 50, x0 = 20, y0 = 30;

            for (int i = 0; i < steps.size(); i++) {
                Step s = steps.get(i);
                int x = x0 + i * w;

                g.setColor(getColor(s.running));
                g.fillRect(x, y0, w, h);

                g.setColor(Color.BLACK);
                g.drawRect(x, y0, w, h);
                g.drawString(s.running, x + 8, y0 + 30);
                g.drawString(String.valueOf(s.time), x, y0 + h + 15);
            }
            if (!steps.isEmpty()) {
                g.drawString(String.valueOf(steps.size()), x0 + steps.size() * w, y0 + h + 15);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimulatorGUI().setVisible(true));
    }
}
