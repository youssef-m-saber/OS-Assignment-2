import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Simple Swing front end for the existing CPU scheduling simulators. */
public class SchedulerGUI extends JFrame {
    private static final Color INK = new Color(28, 43, 66);
    private static final Color MUTED = new Color(98, 113, 133);
    private static final Color SURFACE = Color.WHITE;
    private static final Color CANVAS = new Color(243, 247, 252);
    private static final Color PRIMARY = new Color(43, 99, 190);
    private static final Color PRIMARY_DARK = new Color(30, 74, 148);
    private static final Color BORDER = new Color(218, 226, 237);
    private final JRadioButton sjfButton = new JRadioButton("Preemptive SJF", true);
    private final JRadioButton acsButton = new JRadioButton("Adaptive Container Scheduler (ACS)");
    private final JTextField nameField = new JTextField(10);
    private final JTextField arrivalField = new JTextField(5);
    private final JTextField burstField = new JTextField(5);
    private final JTextField priorityField = new JTextField(5);
    private final JTextField quantumField = new JTextField(5);
    private final JTextField contextField = new JTextField("0", 5);
    private final JLabel priorityLabel = new JLabel("Priority:");
    private final JLabel quantumLabel = new JLabel("Time Quantum:");
    private final List<ProcessSpec> processSpecs = new ArrayList<>();
    private DefaultTableModel processModel;
    private final JTable processTable = new JTable();
    private final DefaultTableModel resultModel = new DefaultTableModel(
            new String[] {"Process", "Arrival", "Burst", "Finish", "Waiting", "Turnaround", "Response"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTextArea timelineArea = new JTextArea();
    private final GanttPanel ganttPanel = new GanttPanel();
    private final JLabel averageLabel = new JLabel("Average Waiting Time: -     Average Turnaround Time: -");

    public SchedulerGUI() {
        super("Cloud-Cluster CPU Scheduling Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 790);
        setMinimumSize(new Dimension(900, 640));
        setLocationRelativeTo(null);
        add(createContent());
        updateAlgorithmFields();
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBackground(CANVAS);
        content.setBorder(BorderFactory.createEmptyBorder(16, 18, 18, 18));
        content.add(createHeader(), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(12, 12));
        body.setOpaque(false);
        body.add(createInputPanel(), BorderLayout.NORTH);
        body.add(createResultsPanel(), BorderLayout.CENTER);
        content.add(body, BorderLayout.CENTER);
        return content;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(INK);
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JLabel title = new JLabel("Cloud-Cluster CPU Scheduling Simulator");
        title.setForeground(Color.WHITE);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        JLabel subtitle = new JLabel("Configure processes, run a scheduler, and compare performance at a glance");
        subtitle.setForeground(new Color(207, 220, 241));
        subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        JPanel words = new JPanel(new GridLayout(2, 1, 0, 3));
        words.setOpaque(false); words.add(title); words.add(subtitle);
        JLabel badge = new JLabel("CPU LAB", JLabel.CENTER);
        badge.setOpaque(true); badge.setBackground(new Color(59, 126, 220)); badge.setForeground(Color.WHITE);
        badge.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        badge.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        header.add(words, BorderLayout.CENTER); header.add(badge, BorderLayout.EAST);
        return header;
    }

    private JPanel createInputPanel() {
        JPanel outer = titledPanel("Simulation Setup");
        outer.setLayout(new BorderLayout(10, 10));
        JPanel algorithmPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        algorithmPanel.setOpaque(false);
        JLabel chooseLabel = new JLabel("Choose algorithm"); chooseLabel.setForeground(MUTED); chooseLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        algorithmPanel.add(chooseLabel);
        ButtonGroup group = new ButtonGroup(); group.add(sjfButton); group.add(acsButton);
        styleRadio(sjfButton); styleRadio(acsButton);
        algorithmPanel.add(sjfButton); algorithmPanel.add(acsButton);
        sjfButton.addActionListener(e -> updateAlgorithmFields());
        acsButton.addActionListener(e -> updateAlgorithmFields());
        outer.add(algorithmPanel, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10)); center.setOpaque(false);
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints c = constraints();
        addField(fields, c, 0, "Process Name:", nameField, 0);
        addField(fields, c, 1, "Arrival Time:", arrivalField, 0);
        addField(fields, c, 2, "Burst Time:", burstField, 0);
        c.gridx = 4; c.gridy = 0; fields.add(priorityLabel, c);
        c.gridx = 5; fields.add(priorityField, c);
        c.gridx = 4; c.gridy = 1; fields.add(quantumLabel, c);
        c.gridx = 5; fields.add(quantumField, c);
        addField(fields, c, 2, "Context Switch Time:", contextField, 4);
        JButton addButton = new JButton("Add Process");
        styleButton(addButton, false);
        addButton.addActionListener(e -> addProcess());
        c.gridx = 6; c.gridy = 0; c.gridheight = 2; c.fill = GridBagConstraints.VERTICAL; fields.add(addButton, c);
        center.add(fields, BorderLayout.NORTH);
        processTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); styleTable(processTable);
        JScrollPane inputScroll = new JScrollPane(processTable); styleScroll(inputScroll); inputScroll.setPreferredSize(new Dimension(400, 112));
        center.add(inputScroll, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); buttons.setOpaque(false);
        JButton removeButton = new JButton("Remove Selected Process");
        removeButton.addActionListener(e -> removeSelectedProcess());
        JButton runButton = new JButton("Run Simulation");
        runButton.addActionListener(e -> runSimulation());
        styleButton(removeButton, false); styleButton(runButton, true);
        buttons.add(removeButton); buttons.add(runButton); center.add(buttons, BorderLayout.SOUTH);
        outer.add(center, BorderLayout.CENTER);
        return outer;
    }

    private JPanel createResultsPanel() {
        JPanel results = titledPanel("Simulation Results"); results.setLayout(new BorderLayout(10, 10));
        averageLabel.setForeground(PRIMARY_DARK); averageLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        averageLabel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(205, 222, 249)), BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        averageLabel.setOpaque(true); averageLabel.setBackground(new Color(235, 244, 255)); results.add(averageLabel, BorderLayout.NORTH);
        JPanel chartHolder = new JPanel(new BorderLayout());
        chartHolder.setBackground(SURFACE); chartHolder.setBorder(sectionBorder("Execution Timeline"));
        JScrollPane ganttScroll = new JScrollPane(ganttPanel); styleScroll(ganttScroll); chartHolder.add(ganttScroll, BorderLayout.CENTER);
        JPanel lower = new JPanel(new GridLayout(1, 2, 6, 6));
        JPanel tableHolder = new JPanel(new BorderLayout()); tableHolder.setBackground(SURFACE); tableHolder.setBorder(sectionBorder("Process Results"));
        JTable resultTable = new JTable(resultModel); styleTable(resultTable);
        JScrollPane resultScroll = new JScrollPane(resultTable); styleScroll(resultScroll); tableHolder.add(resultScroll, BorderLayout.CENTER);
        JPanel timelineHolder = new JPanel(new BorderLayout()); timelineHolder.setBackground(SURFACE); timelineHolder.setBorder(sectionBorder("Detailed Timeline"));
        timelineArea.setEditable(false); timelineArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane timelineScroll = new JScrollPane(timelineArea); styleScroll(timelineScroll); timelineHolder.add(timelineScroll, BorderLayout.CENTER);
        lower.add(tableHolder); lower.add(timelineHolder);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, chartHolder, lower); split.setResizeWeight(.36); split.setBorder(null); split.setOpaque(false);
        results.add(split, BorderLayout.CENTER);
        return results;
    }

    private void updateAlgorithmFields() {
        boolean acs = acsButton.isSelected();
        priorityLabel.setVisible(acs); priorityField.setVisible(acs);
        quantumLabel.setVisible(acs); quantumField.setVisible(acs);
        rebuildProcessTable(); clearResults(); revalidate(); repaint();
    }

    private void rebuildProcessTable() {
        String[] columns = acsButton.isSelected() ? new String[] {"Process", "Arrival", "Burst", "Priority"}
                : new String[] {"Process", "Arrival", "Burst"};
        processModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        for (ProcessSpec spec : processSpecs) addSpecToTable(spec);
        processTable.setModel(processModel);
    }

    private void addProcess() {
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) throw new IllegalArgumentException("Process name is required.");
            int arrival = readNumber(arrivalField, "Arrival time", 0);
            int burst = readNumber(burstField, "Burst time", 1);
            int priority = acsButton.isSelected() ? readNumber(priorityField, "Priority", 1) : 1;
            ProcessSpec spec = new ProcessSpec(name, arrival, burst, priority);
            processSpecs.add(spec); addSpecToTable(spec);
            nameField.setText(""); arrivalField.setText(""); burstField.setText(""); priorityField.setText("");
            nameField.requestFocusInWindow(); clearResults();
        } catch (IllegalArgumentException ex) { showError(ex.getMessage()); }
    }

    private void addSpecToTable(ProcessSpec spec) {
        if (acsButton.isSelected()) processModel.addRow(new Object[] {spec.name, spec.arrival, spec.burst, spec.priority});
        else processModel.addRow(new Object[] {spec.name, spec.arrival, spec.burst});
    }

    private void removeSelectedProcess() {
        int row = processTable.getSelectedRow();
        if (row < 0) { showError("Select a process to remove."); return; }
        processSpecs.remove(row); processModel.removeRow(row); clearResults();
    }

    private void runSimulation() {
        try {
            if (processSpecs.isEmpty()) throw new IllegalArgumentException("Add at least one process before running the simulation.");
            int contextSwitch = readNumber(contextField, "Context switch time", 0);
            int quantum = acsButton.isSelected() ? readNumber(quantumField, "Time quantum", 1) : 1;
            List<Process> processes = new ArrayList<>();
            for (ProcessSpec spec : processSpecs) processes.add(new Process(spec.name, spec.arrival, spec.burst, spec.priority));
            Scheduler scheduler = acsButton.isSelected() ? new ACSScheduler() : new SJFScheduler();
            Result result = scheduler.run(processes, quantum, contextSwitch);
            Metrics.calculate(result.processes); displayResult(result);
        } catch (IllegalArgumentException ex) { showError(ex.getMessage()); }
    }

    private void displayResult(Result result) {
        resultModel.setRowCount(0);
        for (Process p : result.processes) resultModel.addRow(new Object[] {p.name, p.arrival, p.burst, p.finish, p.waiting, p.turnaround, p.response});
        averageLabel.setText(String.format("Average Waiting Time: %.2f     Average Turnaround Time: %.2f",
                Metrics.averageWaiting(result.processes), Metrics.averageTurnaround(result.processes)));
        timelineArea.setText(String.join(System.lineSeparator(), result.timeline)); timelineArea.setCaretPosition(0);
        ganttPanel.setTimeline(result.timeline);
    }

    private void clearResults() {
        resultModel.setRowCount(0); timelineArea.setText(""); ganttPanel.setTimeline(new ArrayList<>());
        averageLabel.setText("Average Waiting Time: -     Average Turnaround Time: -");
    }

    private int readNumber(JTextField field, String label, int minimum) {
        try {
            int value = Integer.parseInt(field.getText().trim());
            if (value < minimum) throw new NumberFormatException();
            return value;
        } catch (NumberFormatException ex) { throw new IllegalArgumentException(label + " must be a whole number of at least " + minimum + "."); }
    }

    private void addField(JPanel panel, GridBagConstraints c, int row, String label, JTextField field, int column) {
        c.gridx = column; c.gridy = row; c.gridheight = 1; c.fill = GridBagConstraints.NONE; panel.add(new JLabel(label), c);
        c.gridx = column + 1; panel.add(field, c);
    }
    private GridBagConstraints constraints() {
        GridBagConstraints c = new GridBagConstraints(); c.insets = new Insets(3, 4, 3, 4); c.anchor = GridBagConstraints.WEST; return c;
    }
    private JPanel titledPanel(String title) {
        JPanel panel = new JPanel(); panel.setBackground(SURFACE); panel.setBorder(sectionBorder(title)); return panel;
    }
    private javax.swing.border.Border sectionBorder(String title) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDER), title, 0, 0,
                        new Font(Font.SANS_SERIF, Font.BOLD, 13), INK),
                BorderFactory.createEmptyBorder(7, 10, 9, 10));
    }
    private void styleRadio(JRadioButton button) {
        button.setOpaque(false); button.setForeground(INK); button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        button.setFocusPainted(false);
    }
    private void styleButton(JButton button, boolean primary) {
        button.setFocusPainted(false); button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 13, 8, 13));
        if (primary) {
            button.setBackground(PRIMARY); button.setForeground(Color.WHITE); button.setBorderPainted(false);
        } else {
            button.setBackground(new Color(238, 243, 251)); button.setForeground(PRIMARY_DARK);
            button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(202, 217, 239)),
                    BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        }
    }
    private void styleTable(JTable table) {
        table.setRowHeight(27); table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12)); table.setForeground(INK);
        table.setGridColor(new Color(231, 236, 243)); table.setSelectionBackground(new Color(215, 231, 255));
        table.setSelectionForeground(INK); table.setShowVerticalLines(false);
        table.getTableHeader().setBackground(INK); table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12)); table.getTableHeader().setReorderingAllowed(false);
    }
    private void styleScroll(JScrollPane scroll) {
        scroll.setBorder(BorderFactory.createLineBorder(BORDER)); scroll.getViewport().setBackground(SURFACE);
    }
    private void showError(String message) { JOptionPane.showMessageDialog(this, message, "Input Error", JOptionPane.ERROR_MESSAGE); }

    private static class ProcessSpec {
        final String name; final int arrival; final int burst; final int priority;
        ProcessSpec(String name, int arrival, int burst, int priority) { this.name = name; this.arrival = arrival; this.burst = burst; this.priority = priority; }
    }

    /** Draws one box for each actual time slot in the scheduler timeline. */
    private static class GanttPanel extends JPanel {
        private final List<String> slots = new ArrayList<>();
        private static final int SLOT_WIDTH = 98;
        GanttPanel() { setBackground(SURFACE); }
        void setTimeline(List<String> timeline) {
            slots.clear();
            for (String line : timeline) {
                int colon = line.indexOf(": ");
                if (!line.startsWith("T=") || colon < 0) continue;
                String event = line.substring(colon + 2);
                int queueInfo = event.indexOf(" | "); if (queueInfo >= 0) event = event.substring(0, queueInfo);
                if (!event.startsWith("Tier 1:")) slots.add(event); // Ignore ACS's final queue summary.
            }
            setPreferredSize(new Dimension(Math.max(600, slots.size() * SLOT_WIDTH + 30), 118)); revalidate(); repaint();
        }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(MUTED); g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
            g2.drawString("Time", 12, 21);
            for (int i = 0; i < slots.size(); i++) {
                String event = slots.get(i); int x = 14 + i * SLOT_WIDTH;
                g2.setColor(colorFor(event)); g2.fillRoundRect(x, 42, SLOT_WIDTH - 5, 38, 9, 9);
                g2.setColor(new Color(180, 195, 214)); g2.drawRoundRect(x, 42, SLOT_WIDTH - 5, 38, 9, 9);
                g2.setColor(MUTED); g2.drawString(String.valueOf(i), x, 36);
                String label = event.startsWith("CONTEXT SWITCH") ? "CONTEXT" : event.startsWith("IDLE") ? "IDLE" : processName(event);
                g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11)); g2.setColor(INK);
                g2.drawString(label, x + Math.max(3, ((SLOT_WIDTH - 5) - g2.getFontMetrics().stringWidth(label)) / 2), 65);
            }
            if (!slots.isEmpty()) { g2.setColor(MUTED); g2.drawString(String.valueOf(slots.size()), 14 + slots.size() * SLOT_WIDTH, 36); }
            if (slots.isEmpty()) {
                g2.setColor(MUTED); g2.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 13));
                g2.drawString("Run a simulation to view its execution timeline.", 18, 65);
            }
            g2.dispose();
        }
        private Color colorFor(String event) {
            if (event.startsWith("IDLE")) return new Color(220, 220, 220);
            if (event.startsWith("CONTEXT SWITCH")) return new Color(255, 210, 120);
            return new Color(145, 205, 245);
        }
        private String processName(String event) { int space = event.indexOf(' '); return space < 0 ? event : event.substring(0, space); }
    }
}
