import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GUI extends JFrame {
    private final JTextField inputField = new JTextField("38, 12, 45, 7, 23, 31");
    private final JComboBox<String> algorithmBox = new JComboBox<>(
            new String[]{"Sequential Merge Sort", "Parallel Merge Sort"});
    private final JSpinner thresholdSpinner = new JSpinner(new SpinnerNumberModel(4, 1, 1000000, 1));
    private final JSpinner randomSizeSpinner = new JSpinner(new SpinnerNumberModel(12, 2, 32, 1));
    private final JButton sortButton = new JButton("Sort & Build Visualization");
    private final JButton previousButton = new JButton("Previous");
    private final JButton nextButton = new JButton("Next");
    private final JButton playButton = new JButton("Play Steps");
    private final JLabel stepLabel = new JLabel("Enter an array and start the visualization.");
    private final JLabel statusLabel = new JLabel("Ready");
    private final JLabel metricsLabel = new JLabel("Array size: —     Execution time: —");
    private final JTextArea explanationArea = new JTextArea();
    private final ArrayPanel arrayPanel = new ArrayPanel();
    private final DefaultListModel<String> stepListModel = new DefaultListModel<>();
    private final JList<String> stepList = new JList<>(stepListModel);
    private final List<Step> steps = new ArrayList<>();
    private int currentStep = -1;
    private Timer playTimer;

    public GUI() {
        super("Parallel Merge Sort | Algorithm Visualizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 700));
        setSize(1120, 760);
        setLocationRelativeTo(null);
        buildInterface();
        updateControls();
    }

    private void buildInterface() {
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 18, 14, 18));
        root.setBackground(new Color(245, 247, 250));
        setContentPane(root);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Parallel Merge Sort Visualizer");
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        JLabel subtitle = new JLabel("Explore split and merge stages, then run the selected sorting implementation.");
        subtitle.setForeground(new Color(85, 95, 110));
        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 4));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(subtitle);
        header.add(titlePanel, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBackground(Color.WHITE);
        controls.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Input & Configuration"), new EmptyBorder(7, 8, 7, 8)));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 6, 5, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; c.weightx = 0;
        controls.add(new JLabel("Array values:"), c);
        c.gridx = 1; c.weightx = 1;
        controls.add(inputField, c);
        c.gridx = 2; c.weightx = 0;
        JButton randomButton = new JButton("Generate Random");
        controls.add(randomButton, c);
        c.gridx = 3;
        controls.add(new JLabel("Number of elements:"), c);
        c.gridx = 4;
        controls.add(randomSizeSpinner, c);
        c.gridx = 5;
        JButton exampleButton = new JButton("Load Example");
        controls.add(exampleButton, c);

        c.gridx = 0; c.gridy = 1;
        controls.add(new JLabel("Algorithm:"), c);
        c.gridx = 1; c.weightx = 0.6;
        controls.add(algorithmBox, c);
        c.gridx = 2; c.weightx = 0;
        controls.add(new JLabel("Parallel threshold:"), c);
        c.gridx = 3; c.gridwidth = 3;
        controls.add(thresholdSpinner, c);
        c.gridwidth = 1;

        c.gridx = 0; c.gridy = 2; c.gridwidth = 6;
        c.fill = GridBagConstraints.HORIZONTAL;
        sortButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        controls.add(sortButton, c);
        root.add(controls, BorderLayout.CENTER);

        JPanel visualArea = new JPanel(new BorderLayout(10, 10));
        visualArea.setOpaque(false);
        arrayPanel.setPreferredSize(new Dimension(700, 250));
        arrayPanel.setBorder(BorderFactory.createTitledBorder("Array Visualization"));
        visualArea.add(arrayPanel, BorderLayout.CENTER);

        JPanel details = new JPanel(new BorderLayout(8, 8));
        details.setPreferredSize(new Dimension(300, 250));
        details.setBackground(Color.WHITE);
        details.setBorder(BorderFactory.createTitledBorder("Algorithm Steps"));
        stepList.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        stepList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        details.add(new JScrollPane(stepList), BorderLayout.CENTER);
        explanationArea.setEditable(false);
        explanationArea.setLineWrap(true);
        explanationArea.setWrapStyleWord(true);
        explanationArea.setRows(3);
        explanationArea.setBackground(new Color(248, 249, 251));
        details.add(new JScrollPane(explanationArea), BorderLayout.SOUTH);
        visualArea.add(details, BorderLayout.EAST);

        JPanel lower = new JPanel(new BorderLayout(8, 8));
        lower.setOpaque(false);
        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEFT));
        navigation.setOpaque(false);
        navigation.add(previousButton);
        navigation.add(nextButton);
        navigation.add(playButton);
        navigation.add(stepLabel);
        lower.add(navigation, BorderLayout.NORTH);
        lower.add(metricsLabel, BorderLayout.CENTER);
        lower.add(statusLabel, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        center.add(visualArea, BorderLayout.CENTER);
        center.add(lower, BorderLayout.SOUTH);
        root.add(center, BorderLayout.SOUTH);

        randomButton.addActionListener(e -> generateRandom());
        exampleButton.addActionListener(e -> inputField.setText("38, 12, 45, 7, 23, 31, 16, 4"));
        sortButton.addActionListener(e -> startSort());
        previousButton.addActionListener(e -> showStep(currentStep - 1));
        nextButton.addActionListener(e -> showStep(currentStep + 1));
        playButton.addActionListener(e -> togglePlayback());
        stepList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && stepList.getSelectedIndex() >= 0)
                showStep(stepList.getSelectedIndex());
        });
        algorithmBox.addActionListener(e -> thresholdSpinner.setEnabled(
                "Parallel Merge Sort".equals(algorithmBox.getSelectedItem())));
    }

    private void generateRandom() {
        Random random = new Random();
        StringBuilder values = new StringBuilder();
        int count = (Integer) randomSizeSpinner.getValue();
        for (int i = 0; i < count; i++) {
            if (i > 0) values.append(", ");
            values.append(random.nextInt(90) + 1);
        }
        inputField.setText(values.toString());
    }

    private void startSort() {
        stopPlayback();
        final int[] input;
        try {
            input = parseInput(inputField.getText());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid integers separated by commas or spaces.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (input.length > 32) {
            JOptionPane.showMessageDialog(this,
                    "For a readable step-by-step visualization, enter up to 32 values.",
                    "Array Too Large for Visualization", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        final boolean parallelSelected = "Parallel Merge Sort".equals(algorithmBox.getSelectedItem());
        final int selectedThreshold = (Integer) thresholdSpinner.getValue();
        sortButton.setEnabled(false);
        statusLabel.setText("Building visualization and sorting...");
        steps.clear();
        stepListModel.clear();
        currentStep = -1;
        arrayPanel.setData(input, -1, -1);
        long start = System.nanoTime();
        SwingWorker<SortResult, Void> worker = new SwingWorker<SortResult, Void>() {
            @Override
            protected SortResult doInBackground() {
                List<Step> trace = new ArrayList<>();
                int[] traceArray = input.clone();
                String mode = parallelSelected ? "Parallel Merge Sort" : "Sequential Merge Sort";
                trace.add(new Step("Original array", "Selected algorithm: " + mode + ". The array before sorting.", traceArray.clone(), 0, input.length - 1));
                if (input.length > 1) {
                    if (parallelSelected)
                        buildParallelTrace(traceArray, 0, traceArray.length - 1, selectedThreshold, trace);
                    else
                        buildTrace(traceArray, 0, traceArray.length - 1, 0, trace);
                }
                int[] sorted = input.clone();
                long before = System.nanoTime();
                if (parallelSelected)
                    new ParallelMergeSort(selectedThreshold).Sort(sorted);
                else
                    new SequentialMergeSort().Sort(sorted);
                long elapsed = System.nanoTime() - before;
                return new SortResult(trace, sorted, elapsed);
            }
        };
        worker.execute();
        new Timer(100, e -> {
            if (!worker.isDone()) return;
            ((Timer) e.getSource()).stop();
            try {
                SortResult result = worker.get();
                steps.addAll(result.steps);
                for (int i = 0; i < steps.size(); i++) stepListModel.addElement(String.format("%02d  %s", i + 1, steps.get(i).title));
                metricsLabel.setText("Algorithm: " + (parallelSelected ? "Parallel" : "Sequential") +
                        "     Array size: " + input.length +
                        (parallelSelected ? "     Threshold: " + selectedThreshold : "") +
                        "     Execution time: " + String.format("%.3f ms", result.elapsedNanos / 1_000_000.0) +
                        "     Result: " + format(result.sorted));
                showStep(0);
                statusLabel.setText("Completed. Use Previous / Next or Play Steps to explore the process.");
            } catch (Exception ex) {
                statusLabel.setText("Sorting failed: " + ex.getMessage());
            } finally {
                sortButton.setEnabled(true);
            }
        }).start();
    }

    private static void buildTrace(int[] array, int left, int right, int depth, List<Step> trace) {
        if (left >= right) return;
        int middle = left + (right - left) / 2;
        trace.add(new Step("Split range " + left + "–" + right,
                "Divide the current range into [" + left + "–" + middle + "] and [" + (middle + 1) + "–" + right + "].",
                array.clone(), left, right));
        buildTrace(array, left, middle, depth + 1, trace);
        buildTrace(array, middle + 1, right, depth + 1, trace);
        merge(array, left, middle, right);
        trace.add(new Step("Merge range " + left + "–" + right,
                "Merge the two sorted halves into one sorted range.", array.clone(), left, right));
    }

    private static void buildParallelTrace(int[] array, int left, int right, int threshold, List<Step> trace) {
        if (left >= right) return;
        if (right - left + 1 <= threshold) {
            trace.add(new Step("Sequential fallback " + left + "–" + right,
                    "This range contains " + (right - left + 1) + " elements, so it is sorted sequentially because it does not exceed the threshold (" + threshold + ").",
                    array.clone(), left, right));
            mergeSortRangeForTrace(array, left, right, trace);
            return;
        }
        int middle = left + (right - left) / 2;
        trace.add(new Step("Fork tasks " + left + "–" + right,
                "ParallelMergeSort creates two subtasks: left [" + left + "–" + middle + "] and right [" + (middle + 1) + "–" + right + "]. The implementation forks the left task while computing the right task; both branches can make progress concurrently in the ForkJoinPool.",
                array.clone(), left, right));
        buildParallelTrace(array, left, middle, threshold, trace);
        buildParallelTrace(array, middle + 1, right, threshold, trace);
        merge(array, left, middle, right);
        trace.add(new Step("Join & merge " + left + "–" + right,
                "After both subtasks finish, the parent task joins them and merges their sorted ranges.",
                array.clone(), left, right));
    }

    private static void mergeSortRangeForTrace(int[] array, int left, int right, List<Step> trace) {
        if (left >= right) return;
        int middle = left + (right - left) / 2;
        mergeSortRangeForTrace(array, left, middle, trace);
        mergeSortRangeForTrace(array, middle + 1, right, trace);
        merge(array, left, middle, right);
        trace.add(new Step("Sequentially sort range " + left + "–" + right,
                "The range is below the parallel threshold, so this small part is completed sequentially.",
                array.clone(), left, right));
    }

    private static void merge(int[] array, int left, int middle, int right) {
        int[] temp = new int[right - left + 1];
        int i = left, j = middle + 1, k = 0;
        while (i <= middle && j <= right) temp[k++] = array[i] <= array[j] ? array[i++] : array[j++];
        while (i <= middle) temp[k++] = array[i++];
        while (j <= right) temp[k++] = array[j++];
        System.arraycopy(temp, 0, array, left, temp.length);
    }

    private void showStep(int index) {
        if (index < 0 || index >= steps.size()) return;
        currentStep = index;
        Step step = steps.get(index);
        arrayPanel.setData(step.values, step.left, step.right);
        stepLabel.setText("Step " + (index + 1) + " of " + steps.size());
        explanationArea.setText(step.description);
        stepList.setSelectedIndex(index);
        stepList.ensureIndexIsVisible(index);
        updateControls();
    }

    private void togglePlayback() {
        if (playTimer != null && playTimer.isRunning()) {
            stopPlayback();
            return;
        }
        if (steps.isEmpty()) return;
        if (currentStep >= steps.size() - 1) showStep(0);
        playButton.setText("Pause");
        playTimer = new Timer(850, e -> {
            if (currentStep >= steps.size() - 1) stopPlayback();
            else showStep(currentStep + 1);
        });
        playTimer.start();
    }

    private void stopPlayback() {
        if (playTimer != null) playTimer.stop();
        playButton.setText("Play Steps");
    }

    private void updateControls() {
        previousButton.setEnabled(currentStep > 0);
        nextButton.setEnabled(currentStep >= 0 && currentStep < steps.size() - 1);
        playButton.setEnabled(!steps.isEmpty());
        thresholdSpinner.setEnabled("Parallel Merge Sort".equals(algorithmBox.getSelectedItem()));
    }

    private static int[] parseInput(String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return new int[0];
        String[] parts = trimmed.split("[,\\s]+");
        int[] values = new int[parts.length];
        for (int i = 0; i < parts.length; i++) values[i] = Integer.parseInt(parts[i]);
        return values;
    }

    private static String format(int[] values) {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < values.length; i++) {
            if (i > 0) result.append(", ");
            result.append(values[i]);
        }
        return result.append(']').toString();
    }

    private static class Step {
        final String title, description;
        final int[] values;
        final int left, right;
        Step(String title, String description, int[] values, int left, int right) {
            this.title = title; this.description = description; this.values = values; this.left = left; this.right = right;
        }
    }

    private static class SortResult {
        final List<Step> steps; final int[] sorted; final long elapsedNanos;
        SortResult(List<Step> steps, int[] sorted, long elapsedNanos) {
            this.steps = steps; this.sorted = sorted; this.elapsedNanos = elapsedNanos;
        }
    }

    private static class ArrayPanel extends JPanel {
        private int[] values = new int[0];
        private int left = -1, right = -1;
        ArrayPanel() { setBackground(Color.WHITE); }
        void setData(int[] values, int left, int right) {
            this.values = values.clone(); this.left = left; this.right = right; repaint();
        }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (values.length == 0) {
                g.setColor(new Color(100, 110, 125));
                g.drawString("Enter values to visualize the sorting process.", 25, getHeight() / 2);
                g.dispose(); return;
            }
            int max = 1;
            for (int value : values) max = Math.max(max, Math.abs(value));
            int gap = 6, margin = 24;
            int barWidth = Math.max(8, (getWidth() - margin * 2 - gap * (values.length - 1)) / values.length);
            int baseY = getHeight() - 45;
            int availableHeight = getHeight() - 100;
            for (int i = 0; i < values.length; i++) {
                int x = margin + i * (barWidth + gap);
                int height = Math.max(5, (int) (Math.abs((double) values[i]) / max * availableHeight));
                boolean active = i >= left && i <= right;
                g.setColor(active ? new Color(48, 119, 190) : new Color(174, 190, 208));
                g.fillRoundRect(x, baseY - height, barWidth, height, 7, 7);
                g.setColor(new Color(45, 52, 65));
                g.setFont(new Font("SansSerif", Font.PLAIN, values.length > 20 ? 9 : 11));
                String label = String.valueOf(values[i]);
                FontMetrics fm = g.getFontMetrics();
                if (barWidth >= fm.stringWidth(label) + 2)
                    g.drawString(label, x + (barWidth - fm.stringWidth(label)) / 2, baseY - height - 5);
                g.setColor(new Color(115, 125, 140));
                g.drawString(String.valueOf(i), x + Math.max(0, (barWidth - 8) / 2), baseY + 17);
            }
            g.setColor(new Color(100, 110, 125));
            g.drawString("Highlighted bars show the range currently being split or merged.", margin, getHeight() - 12);
            g.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GUI().setVisible(true));
    }
}
