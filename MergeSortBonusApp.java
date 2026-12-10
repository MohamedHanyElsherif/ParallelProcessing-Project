import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

public class MergeSortBonusApp extends JFrame {

    // =========================================================================
    // 1. DATA STRUCTURES FOR SPLIT & MERGE VISUALIZATION
    // =========================================================================

    public enum StepKind {
        SPLIT,
        FORK_SPLIT,
        THRESHOLD_SORT,
        MERGE_COMPARE,
        MERGE_WRITE,
        DONE
    }

    public static final class SortStep {
        private final StepKind kind;
        private final int[] snapshot;
        private final int left;
        private final int mid;
        private final int right;
        private final int primaryIndex;
        private final int secondaryIndex;
        private final int depth;
        private final long comparisons;
        private final long merges;
        private final long forkTasks;
        private final String description;

        public SortStep(StepKind kind, int[] snapshot, int left, int mid, int right,
                int primaryIndex, int secondaryIndex, int depth,
                long comparisons, long merges, long forkTasks, String description) {
            this.kind = kind;
            this.snapshot = snapshot.clone();
            this.left = left;
            this.mid = mid;
            this.right = right;
            this.primaryIndex = primaryIndex;
            this.secondaryIndex = secondaryIndex;
            this.depth = depth;
            this.comparisons = comparisons;
            this.merges = merges;
            this.forkTasks = forkTasks;
            this.description = description;
        }

        public StepKind getKind() {
            return kind;
        }

        public int[] getSnapshot() {
            return snapshot.clone();
        }

        public int getLeft() {
            return left;
        }

        public int getMid() {
            return mid;
        }

        public int getRight() {
            return right;
        }

        public int getPrimaryIndex() {
            return primaryIndex;
        }

        public int getSecondaryIndex() {
            return secondaryIndex;
        }

        public int getDepth() {
            return depth;
        }

        public long getComparisons() {
            return comparisons;
        }

        public long getMerges() {
            return merges;
        }

        public long getForkTasks() {
            return forkTasks;
        }

        public String getDescription() {
            return description;
        }
    }

    private static final class TraceMetrics {
        long comparisons = 0;
        long merges = 0;
        long forkTasks = 0;
    }

    // =========================================================================
    // 2. BONUS FEATURE: GENERIC PARALLEL MERGE SORT WITH COMPARATOR
    // =========================================================================

    public static final class StudentRecord {
        private final int id;
        private final String name;
        private final int score;

        public StudentRecord(int id, String name, int score) {
            this.id = id;
            this.name = name;
            this.score = score;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public int getScore() {
            return score;
        }
    }

    public static final class GenericParallelMergeSort<T> {
        private final Comparator<? super T> comparator;
        private final int threshold;

        public GenericParallelMergeSort(Comparator<? super T> comparator, int threshold) {
            if (comparator == null) {
                throw new IllegalArgumentException("Comparator must not be null");
            }
            if (threshold <= 0) {
                throw new IllegalArgumentException("Threshold must be positive");
            }
            this.comparator = comparator;
            this.threshold = threshold;
        }

        public void sort(T[] items) {
            if (items == null || items.length <= 1) {
                return;
            }
            ForkJoinPool pool = new ForkJoinPool();
            try {
                pool.invoke(new GenericMergeSortTask<>(items, 0, items.length - 1, comparator, threshold));
            } finally {
                pool.shutdown();
            }
        }

        private static final class GenericMergeSortTask<T> extends RecursiveAction {
            private final T[] items;
            private final int left;
            private final int right;
            private final Comparator<? super T> comparator;
            private final int threshold;

            GenericMergeSortTask(T[] items, int left, int right, Comparator<? super T> comparator, int threshold) {
                this.items = items;
                this.left = left;
                this.right = right;
                this.comparator = comparator;
                this.threshold = threshold;
            }

            @Override
            protected void compute() {
                if (right - left + 1 <= threshold) {
                    sequentialSort(items, left, right, comparator);
                    return;
                }
                int mid = left + (right - left) / 2;
                GenericMergeSortTask<T> leftTask = new GenericMergeSortTask<>(items, left, mid, comparator, threshold);
                GenericMergeSortTask<T> rightTask = new GenericMergeSortTask<>(items, mid + 1, right, comparator,
                        threshold);
                leftTask.fork();
                rightTask.compute();
                leftTask.join();
                merge(items, left, mid, right, comparator);
            }

            private static <T> void sequentialSort(T[] items, int left, int right, Comparator<? super T> comparator) {
                if (left >= right) {
                    return;
                }
                int mid = left + (right - left) / 2;
                sequentialSort(items, left, mid, comparator);
                sequentialSort(items, mid + 1, right, comparator);
                merge(items, left, mid, right, comparator);
            }

            @SuppressWarnings("unchecked")
            private static <T> void merge(T[] items, int left, int mid, int right, Comparator<? super T> comparator) {
                T[] temp = (T[]) new Object[right - left + 1];
                int i = left;
                int j = mid + 1;
                int k = 0;

                while (i <= mid && j <= right) {
                    if (comparator.compare(items[i], items[j]) <= 0) {
                        temp[k++] = items[i++];
                    } else {
                        temp[k++] = items[j++];
                    }
                }
                while (i <= mid) {
                    temp[k++] = items[i++];
                }
                while (j <= right) {
                    temp[k++] = items[j++];
                }
                System.arraycopy(temp, 0, items, left, temp.length);
            }
        }
    }

    // =========================================================================
    // 3. BONUS FEATURE: COMPARISON & MERGE COUNTER INSTRUMENTATION
    // =========================================================================

    public static final class ComparisonCounterSort implements SortAlgorithm {
        private long comparisonCount;
        private long mergeCount;

        public long getComparisonCount() {
            return comparisonCount;
        }

        public long getMergeCount() {
            return mergeCount;
        }

        @Override
        public void Sort(int[] array) {
            comparisonCount = 0;
            mergeCount = 0;
            if (array == null || array.length <= 1) {
                return;
            }
            mergeSort(array, 0, array.length - 1);
        }

        private void mergeSort(int[] array, int left, int right) {
            if (left >= right) {
                return;
            }
            int mid = left + (right - left) / 2;
            mergeSort(array, left, mid);
            mergeSort(array, mid + 1, right);
            merge(array, left, mid, right);
        }

        private void merge(int[] array, int left, int mid, int right) {
            mergeCount++;
            int[] temp = new int[right - left + 1];
            int i = left;
            int j = mid + 1;
            int k = 0;

            while (i <= mid && j <= right) {
                comparisonCount++;
                if (array[i] <= array[j]) {
                    temp[k++] = array[i++];
                } else {
                    temp[k++] = array[j++];
                }
            }
            while (i <= mid) {
                temp[k++] = array[i++];
            }
            while (j <= right) {
                temp[k++] = array[j++];
            }
            System.arraycopy(temp, 0, array, left, temp.length);
        }
    }

    // =========================================================================
    // 4. MAIN GUI STATE & COMPONENTS
    // =========================================================================

    private final ArrayCanvasPanel arrayCanvasPanel = new ArrayCanvasPanel();
    private final RecursionTreePanel recursionTreePanel = new RecursionTreePanel();
    private final JTextArea traceLogArea = new JTextArea(5, 45);
    private final JLabel statusBannerLabel = new JLabel("Ready.");
    private final JLabel liveMetricsLabel = new JLabel("Comparisons: 0 | Merges: 0 | Fork Tasks: 0 | Step: 0/0");

    private final JComboBox<String> modeSelector = new JComboBox<>(new String[] {
            "Parallel Fork/Join",
            "Sequential"
    });
    private final JComboBox<String> patternSelector = new JComboBox<>(new String[] {
            "Random",
            "Reverse Sorted",
            "Nearly Sorted",
            "Many Duplicates",
            "Custom Input"
    });
    private final JSpinner sizeSpinner = new JSpinner(new SpinnerNumberModel(12, 2, 32, 1));
    private final JSpinner thresholdSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 16, 1));
    private final JSlider delaySlider = new JSlider(40, 900, 220);
    private final JTextField numbersInputField = new JTextField(28);

    private final JButton playButton = new JButton("Play");
    private final JButton pauseButton = new JButton("Pause");
    private final JButton prevStepButton = new JButton("< Back");
    private final JButton nextStepButton = new JButton("Step >");
    private final JButton resetButton = new JButton("Reset");

    // Bonus Tab Components
    private final List<StudentRecord> studentList = new ArrayList<>();
    private final DefaultTableModel studentTableModel = new DefaultTableModel(
            new Object[] { "Student ID", "Student Name", "Score" }, 0);
    private final JComboBox<String> comparatorCriteriaSelector = new JComboBox<>(new String[] {
            "Score (High -> Low), then Name (A-Z)",
            "Name (A-Z), then Score (High -> Low)",
            "Student ID (Low -> High)"
    });
    private final JTextField newIdField = new JTextField("106", 5);
    private final JTextField newNameField = new JTextField("Kareem", 10);
    private final JTextField newScoreField = new JTextField("91", 5);

    private final DefaultTableModel patternMetricsTableModel = new DefaultTableModel(
            new Object[] { "Input Pattern", "Comparisons", "Merge Operations", "SequentialMergeSort (ms)",
                    "ParallelMergeSort (ms)", "Arrays.sort (ms)" },
            0);
    private final JComboBox<Integer> patternSizeSelector = new JComboBox<>(
            new Integer[] { 10000, 50000, 100000, 500000 });

    // Benchmark & Validation Tab Components
    private final DefaultTableModel benchmarkTableModel = new DefaultTableModel(
            new Object[] { "Array Size", "Input Pattern", "Threshold", "SequentialMergeSort (ms)",
                    "ParallelMergeSort (ms)", "Arrays.sort (ms)", "Speedup (Seq/Par)" },
            0);
    private final JSpinner benchmarkThresholdSpinner = new JSpinner(new SpinnerNumberModel(2048, 1, 65536, 256));
    private final JTextArea validationOutputArea = new JTextArea(10, 50);

    private int[] sourceArray;
    private List<SortStep> recordedSteps = new ArrayList<>();
    private int currentStepIdx = -1;
    private Timer animationTimer;
    private final Random random = new Random(42);

    public MergeSortBonusApp() {
        super("Project 2: Parallel Merge Sort - GUI Visualizer & Bonus Suite");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1260, 880);
        setLocationRelativeTo(null);

        initDefaultStudents();
        sourceArray = generatePatternArray((Integer) sizeSpinner.getValue(),
                (String) patternSelector.getSelectedItem());
        syncNumbersField(sourceArray);
        rebuildVisualizationSteps();

        initUi();
        bindEvents();
        refreshStudentTable();
        runPatternComparisonMetrics();
        refreshVisualizationFrame();
    }

    private void initUi() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabs.addTab("1. Split & Merge Visualizer (GUI)", buildVisualizerTab());
        tabs.addTab("2. Extra Bonus: Comparator & Comparison Metrics", buildBonusFeaturesTab());
        tabs.addTab("3. Project Classes Integration (Benchmark & Validation)", buildIntegrationTab());
        setContentPane(tabs);
    }

    private JPanel buildVisualizerTab() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(new EmptyBorder(8, 8, 8, 8));
        root.setBackground(new Color(245, 247, 250));

        JPanel settingsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        settingsRow.setBackground(Color.WHITE);
        settingsRow.setBorder(BorderFactory.createTitledBorder("Algorithm & Input Configuration"));

        settingsRow.add(new JLabel("Execution Mode:"));
        settingsRow.add(modeSelector);
        settingsRow.add(new JLabel("Input Pattern:"));
        settingsRow.add(patternSelector);
        settingsRow.add(new JLabel("Array Size:"));
        settingsRow.add(sizeSpinner);
        settingsRow.add(new JLabel("Fork/Join Threshold:"));
        settingsRow.add(thresholdSpinner);

        JButton generateBtn = new JButton("Generate Data");
        generateBtn.addActionListener(e -> onGenerateData());
        settingsRow.add(generateBtn);

        JButton verifyWithProjectBtn = new JButton("Verify Output vs Project Classes");
        verifyWithProjectBtn.addActionListener(e -> onVerifyWithProjectClasses());
        settingsRow.add(verifyWithProjectBtn);

        JPanel customRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        customRow.setBackground(Color.WHITE);
        customRow.add(new JLabel("Current / Custom Elements (comma-separated):"));
        customRow.add(numbersInputField);
        JButton applyNumbersBtn = new JButton("Apply Numbers");
        applyNumbersBtn.addActionListener(e -> onApplyCustomNumbers());
        customRow.add(applyNumbersBtn);

        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.add(settingsRow, BorderLayout.NORTH);
        topHeader.add(customRow, BorderLayout.SOUTH);

        JSplitPane centerSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, arrayCanvasPanel, recursionTreePanel);
        centerSplit.setResizeWeight(0.46);
        centerSplit.setDividerSize(6);

        JPanel playbackRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        playbackRow.setBackground(Color.WHITE);
        playbackRow.setBorder(BorderFactory.createTitledBorder("Animation Controls & Live Counters"));

        pauseButton.setEnabled(false);
        playbackRow.add(playButton);
        playbackRow.add(pauseButton);
        playbackRow.add(prevStepButton);
        playbackRow.add(nextStepButton);
        playbackRow.add(resetButton);

        playbackRow.add(new JLabel("Speed:"));
        delaySlider.setInverted(true);
        delaySlider.setPreferredSize(new Dimension(115, 24));
        playbackRow.add(delaySlider);
        playbackRow.add(liveMetricsLabel);

        JPanel bottomFooter = new JPanel(new BorderLayout(5, 5));
        bottomFooter.setBackground(new Color(245, 247, 250));
        statusBannerLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        statusBannerLabel.setBorder(new EmptyBorder(3, 6, 3, 6));

        traceLogArea.setEditable(false);
        traceLogArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane traceScroll = new JScrollPane(traceLogArea);
        traceScroll.setBorder(BorderFactory.createTitledBorder("Step-by-Step Split & Merge Log"));

        bottomFooter.add(statusBannerLabel, BorderLayout.NORTH);
        bottomFooter.add(playbackRow, BorderLayout.CENTER);
        bottomFooter.add(traceScroll, BorderLayout.SOUTH);

        root.add(topHeader, BorderLayout.NORTH);
        root.add(centerSplit, BorderLayout.CENTER);
        root.add(bottomFooter, BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildBonusFeaturesTab() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        root.setBackground(new Color(245, 247, 250));

        // Top section: Custom Objects Sorting with Comparator
        JPanel comparatorPanel = new JPanel(new BorderLayout(6, 6));
        comparatorPanel.setBackground(Color.WHITE);
        comparatorPanel.setBorder(BorderFactory.createTitledBorder(
                "Bonus Feature A: Parallel Merge Sort on Custom Objects using Comparator<StudentRecord>"));

        JPanel comparatorControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        comparatorControls.setBackground(Color.WHITE);
        comparatorControls.add(new JLabel("Sort By:"));
        comparatorControls.add(comparatorCriteriaSelector);

        JButton sortObjectsBtn = new JButton("Sort Objects (Parallel Fork/Join)");
        sortObjectsBtn.addActionListener(e -> onSortStudentsWithComparator());
        comparatorControls.add(sortObjectsBtn);

        comparatorControls.add(new JLabel(" | Add Student -> ID:"));
        comparatorControls.add(newIdField);
        comparatorControls.add(new JLabel("Name:"));
        comparatorControls.add(newNameField);
        comparatorControls.add(new JLabel("Score:"));
        comparatorControls.add(newScoreField);

        JButton addStudentBtn = new JButton("Add & Sort");
        addStudentBtn.addActionListener(e -> onAddStudentRecord());
        comparatorControls.add(addStudentBtn);

        JButton resetStudentsBtn = new JButton("Reset Sample");
        resetStudentsBtn.addActionListener(e -> {
            initDefaultStudents();
            refreshStudentTable();
        });
        comparatorControls.add(resetStudentsBtn);

        JTable studentTable = new JTable(studentTableModel);
        studentTable.setRowHeight(24);
        JScrollPane studentScroll = new JScrollPane(studentTable);
        studentScroll.setPreferredSize(new Dimension(0, 185));

        comparatorPanel.add(comparatorControls, BorderLayout.NORTH);
        comparatorPanel.add(studentScroll, BorderLayout.CENTER);

        // Bottom section: Comparison Count & Input Patterns
        JPanel patternsPanel = new JPanel(new BorderLayout(6, 6));
        patternsPanel.setBackground(Color.WHITE);
        patternsPanel.setBorder(BorderFactory
                .createTitledBorder("Bonus Feature B: Comparison Count, Merge Operations & Input Patterns Analysis"));

        JPanel patternControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        patternControls.setBackground(Color.WHITE);
        patternControls.add(new JLabel("Test Array Size:"));
        patternControls.add(patternSizeSelector);

        JButton runPatternsBtn = new JButton("Run Pattern & Comparison Analysis");
        runPatternsBtn.addActionListener(e -> runPatternComparisonMetrics());
        patternControls.add(runPatternsBtn);

        JTable metricsTable = new JTable(patternMetricsTableModel);
        metricsTable.setRowHeight(24);
        JScrollPane metricsScroll = new JScrollPane(metricsTable);

        patternsPanel.add(patternControls, BorderLayout.NORTH);
        patternsPanel.add(metricsScroll, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, comparatorPanel, patternsPanel);
        splitPane.setResizeWeight(0.45);
        root.add(splitPane, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildIntegrationTab() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        root.setBackground(new Color(245, 247, 250));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createTitledBorder(
                "Direct Execution of Project Classes (SequentialMergeSort, ParallelMergeSort, SortBenchmark, TestValidation)"));

        topBar.add(new JLabel("Parallel Threshold:"));
        topBar.add(benchmarkThresholdSpinner);

        JButton runBenchmarkBtn = new JButton("Run Full Benchmark (10K, 100K, 500K, 1M)");
        JButton runValidationBtn = new JButton("Run Unit Validation Suite");

        runBenchmarkBtn.addActionListener(e -> onRunFullBenchmark(runBenchmarkBtn, runValidationBtn));
        runValidationBtn.addActionListener(e -> onRunValidationSuite(runBenchmarkBtn, runValidationBtn));

        topBar.add(runBenchmarkBtn);
        topBar.add(runValidationBtn);

        JTable benchmarkTable = new JTable(benchmarkTableModel);
        benchmarkTable.setRowHeight(24);
        JScrollPane benchmarkScroll = new JScrollPane(benchmarkTable);
        benchmarkScroll.setBorder(BorderFactory.createTitledBorder(
                "Benchmark Results Table (Using Project's SortBenchmark.measureTime & measureJavaSort)"));

        validationOutputArea.setEditable(false);
        validationOutputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane validationScroll = new JScrollPane(validationOutputArea);
        validationScroll.setBorder(BorderFactory.createTitledBorder("Correctness & Edge-Case Verification Log"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, benchmarkScroll, validationScroll);
        split.setResizeWeight(0.6);

        root.add(topBar, BorderLayout.NORTH);
        root.add(split, BorderLayout.CENTER);
        return root;
    }

    // =========================================================================
    // 5. VISUALIZER LOGIC & STEP RECORDING
    // =========================================================================

    private void bindEvents() {
        animationTimer = new Timer(delaySlider.getValue(), (ActionEvent e) -> {
            if (currentStepIdx + 1 < recordedSteps.size()) {
                currentStepIdx++;
                refreshVisualizationFrame();
            } else {
                stopAnimation();
            }
        });

        delaySlider.addChangeListener(e -> animationTimer.setDelay(delaySlider.getValue()));

        playButton.addActionListener(e -> {
            if (recordedSteps.isEmpty()) {
                return;
            }
            if (currentStepIdx >= recordedSteps.size() - 1) {
                currentStepIdx = 0;
                traceLogArea.setText("");
            }
            playButton.setEnabled(false);
            pauseButton.setEnabled(true);
            animationTimer.start();
        });

        pauseButton.addActionListener(e -> stopAnimation());

        nextStepButton.addActionListener(e -> {
            stopAnimation();
            if (currentStepIdx + 1 < recordedSteps.size()) {
                currentStepIdx++;
                refreshVisualizationFrame();
            }
        });

        prevStepButton.addActionListener(e -> {
            stopAnimation();
            if (currentStepIdx > 0) {
                currentStepIdx--;
                rebuildLogUpTo(currentStepIdx);
                refreshVisualizationFrameWithoutAppend();
            }
        });

        resetButton.addActionListener(e -> {
            stopAnimation();
            currentStepIdx = recordedSteps.isEmpty() ? -1 : 0;
            traceLogArea.setText("");
            refreshVisualizationFrame();
        });

        modeSelector.addActionListener(e -> {
            stopAnimation();
            rebuildVisualizationSteps();
            traceLogArea.setText("");
            refreshVisualizationFrame();
        });

        thresholdSpinner.addChangeListener(e -> {
            stopAnimation();
            rebuildVisualizationSteps();
            traceLogArea.setText("");
            refreshVisualizationFrame();
        });

        patternSelector.addActionListener(e -> {
            if (!"Custom Input".equals(patternSelector.getSelectedItem())) {
                onGenerateData();
            }
        });
    }

    private void stopAnimation() {
        animationTimer.stop();
        playButton.setEnabled(true);
        pauseButton.setEnabled(false);
    }

    private void onGenerateData() {
        stopAnimation();
        int size = (Integer) sizeSpinner.getValue();
        String pattern = (String) patternSelector.getSelectedItem();
        sourceArray = generatePatternArray(size, pattern);
        syncNumbersField(sourceArray);
        rebuildVisualizationSteps();
        traceLogArea.setText("");
        refreshVisualizationFrame();
    }

    private void onApplyCustomNumbers() {
        stopAnimation();
        String text = numbersInputField.getText().trim();
        if (text.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter at least one integer.", "Input Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        String[] parts = text.split(",");
        int[] parsed = new int[parts.length];
        try {
            for (int i = 0; i < parts.length; i++) {
                parsed[i] = Integer.parseInt(parts[i].trim());
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid integer format. Example: 38, 27, 43, 3, 9", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        patternSelector.setSelectedItem("Custom Input");
        sizeSpinner.setValue(parsed.length);
        sourceArray = parsed;
        rebuildVisualizationSteps();
        traceLogArea.setText("");
        refreshVisualizationFrame();
    }

    private void onVerifyWithProjectClasses() {
        int[] seqCopy = sourceArray.clone();
        int[] parCopy = sourceArray.clone();
        int[] expected = sourceArray.clone();

        SortAlgorithm seqSorter = new SequentialMergeSort();
        SortAlgorithm parSorter = new ParallelMergeSort((Integer) thresholdSpinner.getValue());

        seqSorter.Sort(seqCopy);
        parSorter.Sort(parCopy);
        Arrays.sort(expected);

        boolean seqOk = Arrays.equals(seqCopy, expected);
        boolean parOk = Arrays.equals(parCopy, expected);

        JOptionPane.showMessageDialog(
                this,
                "Original: " + Arrays.toString(sourceArray) + "\n"
                        + "SequentialMergeSort: " + Arrays.toString(seqCopy) + " -> " + (seqOk ? "MATCH" : "MISMATCH")
                        + "\n"
                        + "ParallelMergeSort:   " + Arrays.toString(parCopy) + " -> " + (parOk ? "MATCH" : "MISMATCH"),
                "Project Classes Verification",
                (seqOk && parOk) ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private void syncNumbersField(int[] arr) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < arr.length; i++) {
            sb.append(arr[i]);
            if (i < arr.length - 1) {
                sb.append(", ");
            }
        }
        numbersInputField.setText(sb.toString());
    }

    private int[] generatePatternArray(int size, String pattern) {
        int[] arr = new int[size];
        if ("Reverse Sorted".equals(pattern)) {
            for (int i = 0; i < size; i++) {
                arr[i] = (size - i) * 5 + 10;
            }
        } else if ("Nearly Sorted".equals(pattern)) {
            for (int i = 0; i < size; i++) {
                arr[i] = i * 5 + 10;
            }
            if (size >= 4) {
                int tmp = arr[1];
                arr[1] = arr[size - 2];
                arr[size - 2] = tmp;
            }
        } else if ("Many Duplicates".equals(pattern)) {
            int[] values = { 15, 30, 45, 60 };
            for (int i = 0; i < size; i++) {
                arr[i] = values[random.nextInt(values.length)];
            }
        } else {
            for (int i = 0; i < size; i++) {
                arr[i] = random.nextInt(85) + 10;
            }
        }
        return arr;
    }

    private void rebuildVisualizationSteps() {
        recordedSteps.clear();
        if (sourceArray == null || sourceArray.length == 0) {
            currentStepIdx = -1;
            return;
        }
        int[] working = sourceArray.clone();
        TraceMetrics metrics = new TraceMetrics();
        boolean isParallel = modeSelector.getSelectedIndex() == 0;
        int threshold = (Integer) thresholdSpinner.getValue();

        recordedSteps.add(new SortStep(
                StepKind.SPLIT, working, 0, working.length / 2, working.length - 1,
                -1, -1, 0, 0, 0, 0,
                "Initial array loaded (" + (isParallel ? "Parallel Fork/Join, threshold=" + threshold : "Sequential")
                        + ")"));

        if (isParallel) {
            recordParallelSteps(working, 0, working.length - 1, threshold, 0, metrics);
        } else {
            recordSequentialSteps(working, 0, working.length - 1, 0, metrics);
        }

        recordedSteps.add(new SortStep(
                StepKind.DONE, working, 0, working.length / 2, working.length - 1,
                -1, -1, 0, metrics.comparisons, metrics.merges, metrics.forkTasks,
                "Sorting completed! Array is fully sorted."));
        currentStepIdx = 0;
    }

    private void recordSequentialSteps(int[] arr, int left, int right, int depth, TraceMetrics metrics) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        recordedSteps.add(new SortStep(
                StepKind.SPLIT, arr, left, mid, right, mid, -1, depth,
                metrics.comparisons, metrics.merges, metrics.forkTasks,
                "SPLIT [" + left + ".." + right + "] at mid=" + mid + " -> [" + left + ".." + mid + "] & [" + (mid + 1)
                        + ".." + right + "]"));

        recordSequentialSteps(arr, left, mid, depth + 1, metrics);
        recordSequentialSteps(arr, mid + 1, right, depth + 1, metrics);
        recordMergeSteps(arr, left, mid, right, depth, metrics);
    }

    private void recordParallelSteps(int[] arr, int left, int right, int threshold, int depth, TraceMetrics metrics) {
        if (left >= right) {
            return;
        }
        int segmentSize = right - left + 1;
        if (segmentSize <= threshold) {
            metrics.forkTasks++;
            recordedSteps.add(new SortStep(
                    StepKind.THRESHOLD_SORT, arr, left, (left + right) / 2, right, -1, -1, depth,
                    metrics.comparisons, metrics.merges, metrics.forkTasks,
                    "THRESHOLD REACHED (size=" + segmentSize + " <= " + threshold + "): sorting [" + left + ".." + right
                            + "] sequentially"));
            recordSequentialSteps(arr, left, right, depth + 1, metrics);
            return;
        }

        int mid = left + (right - left) / 2;
        metrics.forkTasks += 2;
        recordedSteps.add(new SortStep(
                StepKind.FORK_SPLIT, arr, left, mid, right, mid, -1, depth,
                metrics.comparisons, metrics.merges, metrics.forkTasks,
                "FORK TASK [" + left + ".." + right + "] -> leftTask [" + left + ".." + mid + "] & rightTask ["
                        + (mid + 1) + ".." + right + "]"));

        recordParallelSteps(arr, left, mid, threshold, depth + 1, metrics);
        recordParallelSteps(arr, mid + 1, right, threshold, depth + 1, metrics);
        recordMergeSteps(arr, left, mid, right, depth, metrics);
    }

    private void recordMergeSteps(int[] arr, int left, int mid, int right, int depth, TraceMetrics metrics) {
        metrics.merges++;
        int[] temp = new int[right - left + 1];
        int i = left;
        int j = mid + 1;
        int k = 0;

        while (i <= mid && j <= right) {
            metrics.comparisons++;
            recordedSteps.add(new SortStep(
                    StepKind.MERGE_COMPARE, arr, left, mid, right, i, j, depth,
                    metrics.comparisons, metrics.merges, metrics.forkTasks,
                    "MERGE COMPARE [" + left + ".." + right + "]: arr[" + i + "]=" + arr[i] + " vs arr[" + j + "]="
                            + arr[j]));
            if (arr[i] <= arr[j]) {
                temp[k++] = arr[i++];
            } else {
                temp[k++] = arr[j++];
            }
        }

        while (i <= mid) {
            temp[k++] = arr[i++];
        }
        while (j <= right) {
            temp[k++] = arr[j++];
        }

        for (int x = 0; x < temp.length; x++) {
            arr[left + x] = temp[x];
            recordedSteps.add(new SortStep(
                    StepKind.MERGE_WRITE, arr, left, mid, right, left + x, -1, depth,
                    metrics.comparisons, metrics.merges, metrics.forkTasks,
                    "MERGE WRITE [" + left + ".." + right + "]: placed " + temp[x] + " at index " + (left + x)));
        }
    }

    private void refreshVisualizationFrame() {
        if (currentStepIdx < 0 || currentStepIdx >= recordedSteps.size()) {
            arrayCanvasPanel.setStep(null);
            recursionTreePanel.updateHistory(recordedSteps, -1);
            statusBannerLabel.setText("No steps available.");
            liveMetricsLabel.setText("Comparisons: 0 | Merges: 0 | Fork Tasks: 0 | Step: 0/0");
            return;
        }
        SortStep step = recordedSteps.get(currentStepIdx);
        arrayCanvasPanel.setStep(step);
        recursionTreePanel.updateHistory(recordedSteps, currentStepIdx);
        statusBannerLabel.setText(step.getDescription());
        liveMetricsLabel.setText(String.format(
                "Comparisons: %d | Merges: %d | Fork Tasks: %d | Depth: %d | Step: %d/%d",
                step.getComparisons(), step.getMerges(), step.getForkTasks(),
                step.getDepth(), currentStepIdx + 1, recordedSteps.size()));
        traceLogArea.append(
                String.format("[%03d | Depth %d] %s%n", currentStepIdx + 1, step.getDepth(), step.getDescription()));
        traceLogArea.setCaretPosition(traceLogArea.getDocument().getLength());
    }

    private void refreshVisualizationFrameWithoutAppend() {
        SortStep step = recordedSteps.get(currentStepIdx);
        arrayCanvasPanel.setStep(step);
        recursionTreePanel.updateHistory(recordedSteps, currentStepIdx);
        statusBannerLabel.setText(step.getDescription());
        liveMetricsLabel.setText(String.format(
                "Comparisons: %d | Merges: %d | Fork Tasks: %d | Depth: %d | Step: %d/%d",
                step.getComparisons(), step.getMerges(), step.getForkTasks(),
                step.getDepth(), currentStepIdx + 1, recordedSteps.size()));
    }

    private void rebuildLogUpTo(int targetIdx) {
        traceLogArea.setText("");
        for (int i = 0; i <= targetIdx; i++) {
            SortStep s = recordedSteps.get(i);
            traceLogArea.append(String.format("[%03d | Depth %d] %s%n", i + 1, s.getDepth(), s.getDescription()));
        }
    }

    // =========================================================================
    // 6. BONUS & INTEGRATION ACTIONS
    // =========================================================================

    private void initDefaultStudents() {
        studentList.clear();
        studentList.add(new StudentRecord(104, "Omar", 88));
        studentList.add(new StudentRecord(101, "Salma", 95));
        studentList.add(new StudentRecord(102, "Youssef", 95));
        studentList.add(new StudentRecord(105, "Nour", 76));
        studentList.add(new StudentRecord(103, "Mariam", 88));
    }

    private void refreshStudentTable() {
        studentTableModel.setRowCount(0);
        for (StudentRecord s : studentList) {
            studentTableModel.addRow(new Object[] { s.getId(), s.getName(), s.getScore() });
        }
    }

    private void onSortStudentsWithComparator() {
        StudentRecord[] array = studentList.toArray(new StudentRecord[0]);
        int criteria = comparatorCriteriaSelector.getSelectedIndex();
        String criteriaName = (String) comparatorCriteriaSelector.getSelectedItem();

        Comparator<StudentRecord> comparator;
        if (criteria == 0) {
            comparator = Comparator.comparingInt(StudentRecord::getScore).reversed()
                    .thenComparing(StudentRecord::getName);
        } else if (criteria == 1) {
            comparator = Comparator.comparing(StudentRecord::getName)
                    .thenComparing(Comparator.comparingInt(StudentRecord::getScore).reversed());
        } else {
            comparator = Comparator.comparingInt(StudentRecord::getId);
        }

        long startNs = System.nanoTime();
        GenericParallelMergeSort<StudentRecord> sorter = new GenericParallelMergeSort<>(comparator, 2);
        sorter.sort(array);
        long elapsedNs = System.nanoTime() - startNs;

        studentList.clear();
        studentList.addAll(Arrays.asList(array));
        refreshStudentTable();

        validationOutputArea.append(String.format(
                "[Comparator Parallel Sort] Criteria: %s | Items: %d | Threshold: 2 | Time: %.4f ms%n",
                criteriaName, array.length, elapsedNs / 1_000_000.0));
        validationOutputArea.setCaretPosition(validationOutputArea.getDocument().getLength());
    }

    private void onAddStudentRecord() {
        try {
            int id = Integer.parseInt(newIdField.getText().trim());
            String name = newNameField.getText().trim();
            int score = Integer.parseInt(newScoreField.getText().trim());
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name cannot be empty.", "Input Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            studentList.add(new StudentRecord(id, name, score));
            newIdField.setText(String.valueOf(id + 1));
            onSortStudentsWithComparator();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID and Score must be valid integers.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void runPatternComparisonMetrics() {
        patternMetricsTableModel.setRowCount(0);
        int size = (Integer) patternSizeSelector.getSelectedItem();
        String[] patterns = { "Random", "Already Sorted", "Reverse Sorted", "Nearly Sorted", "Many Duplicates" };

        ComparisonCounterSort counterSort = new ComparisonCounterSort();
        SortAlgorithm seqSorter = new SequentialMergeSort();
        SortAlgorithm parSorter = new ParallelMergeSort(2048);

        for (String pattern : patterns) {
            int[] base = generateLargePattern(size, pattern);

            int[] copyMetrics = base.clone();
            counterSort.Sort(copyMetrics);

            double seqTime = SortBenchmark.MeasureTime(seqSorter, base);
            double parTime = SortBenchmark.MeasureTime(parSorter, base);
            double javaTime = SortBenchmark.MeasureJavaSort(base);

            patternMetricsTableModel.addRow(new Object[] {
                    pattern,
                    counterSort.getComparisonCount(),
                    counterSort.getMergeCount(),
                    String.format("%.3f", seqTime),
                    String.format("%.3f", parTime),
                    String.format("%.3f", javaTime)
            });
        }
    }

    private int[] generateLargePattern(int size, String pattern) {
        if ("Random".equals(pattern)) {
            return SortBenchmark.GenerateRandomArray(size);
        }
        if ("Reverse Sorted".equals(pattern)) {
            return SortBenchmark.GenerateReverseArray(size);
        }
        int[] arr = new int[size];
        Random rng = new Random(123);
        if ("Already Sorted".equals(pattern)) {
            for (int i = 0; i < size; i++) {
                arr[i] = i + 1;
            }
        } else if ("Nearly Sorted".equals(pattern)) {
            for (int i = 0; i < size; i++) {
                arr[i] = i + 1;
            }
            for (int i = 0; i < Math.max(1, size / 20); i++) {
                int a = rng.nextInt(size);
                int b = rng.nextInt(size);
                int tmp = arr[a];
                arr[a] = arr[b];
                arr[b] = tmp;
            }
        } else {
            int[] pool = { 10, 20, 30, 40, 50 };
            for (int i = 0; i < size; i++) {
                arr[i] = pool[rng.nextInt(pool.length)];
            }
        }
        return arr;
    }

    private void onRunFullBenchmark(JButton runBenchmarkBtn, JButton runValidationBtn) {
        benchmarkTableModel.setRowCount(0);
        int threshold = (Integer) benchmarkThresholdSpinner.getValue();
        int[] sizes = { 10000, 100000, 500000, 1000000 };

        runBenchmarkBtn.setEnabled(false);
        runValidationBtn.setEnabled(false);
        String originalText = runBenchmarkBtn.getText();
        runBenchmarkBtn.setText("Running Benchmark...");

        validationOutputArea.append("Starting full benchmark (Threshold = " + threshold + ")...\n");
        validationOutputArea.setCaretPosition(validationOutputArea.getDocument().getLength());

        SwingWorker<Void, Object[]> worker = new SwingWorker<Void, Object[]>() {
            @Override
            protected Void doInBackground() {
                SortAlgorithm sequential = new SequentialMergeSort();
                SortAlgorithm parallel = new ParallelMergeSort(threshold);

                for (int size : sizes) {
                    int[][] datasets = {
                            SortBenchmark.GenerateRandomArray(size),
                            SortBenchmark.GenerateReverseArray(size)
                    };
                    String[] names = { "Random", "Reverse Sorted" };

                    for (int i = 0; i < datasets.length; i++) {
                        double seqMs = SortBenchmark.MeasureTime(sequential, datasets[i]);
                        double parMs = SortBenchmark.MeasureTime(parallel, datasets[i]);
                        double javaMs = SortBenchmark.MeasureJavaSort(datasets[i]);
                        double speedup = parMs > 0 ? (seqMs / parMs) : 0.0;

                        publish(new Object[] {
                                size,
                                names[i],
                                threshold,
                                String.format("%.3f", seqMs),
                                String.format("%.3f", parMs),
                                String.format("%.3f", javaMs),
                                String.format("%.2fx", speedup)
                        });
                    }
                }
                return null;
            }

            @Override
            protected void process(List<Object[]> chunks) {
                for (Object[] row : chunks) {
                    benchmarkTableModel.addRow(row);
                    validationOutputArea.append(String.format(
                            "  -> Row added: Size=%s | Pattern=%s | Seq=%s ms | Par=%s ms | Speedup=%s%n",
                            row[0], row[1], row[3], row[4], row[6]));
                    validationOutputArea.setCaretPosition(validationOutputArea.getDocument().getLength());
                }
            }

            @Override
            protected void done() {
                try {
                    get();
                    validationOutputArea.append("Full benchmark completed.\n\n");
                } catch (Exception ex) {
                    validationOutputArea.append("Benchmark failed: " + ex.getMessage() + "\n\n");
                } finally {
                    runBenchmarkBtn.setText(originalText);
                    runBenchmarkBtn.setEnabled(true);
                    runValidationBtn.setEnabled(true);
                    validationOutputArea.setCaretPosition(validationOutputArea.getDocument().getLength());
                }
            }
        };

        worker.execute();
    }

    private void onRunValidationSuite(JButton runBenchmarkBtn, JButton runValidationBtn) {
        validationOutputArea.setText("");
        runBenchmarkBtn.setEnabled(false);
        runValidationBtn.setEnabled(false);
        String originalValidationText = runValidationBtn.getText();
        runValidationBtn.setText("Running Validation...");

        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                StringBuilder sb = new StringBuilder();
                SortAlgorithm[] algorithms = {
                        new SequentialMergeSort(),
                        new ParallelMergeSort(4)
                };
                String[] algoNames = { "SequentialMergeSort", "ParallelMergeSort(threshold=4)" };

                int[][] edgeCases = {
                        {},
                        { 5 },
                        { 1, 2, 3, 4, 5 },
                        { 5, 4, 3, 2, 1 },
                        { 8, 2, 6, 1 },
                        { 3, 1, 3, 2, 1 },
                        { -5, 3, -1, 0 },
                        SortBenchmark.GenerateRandomArray(5000)
                };
                String[] caseNames = {
                        "Empty Array", "Single Element", "Already Sorted", "Reverse Sorted",
                        "Random Numbers", "Duplicates", "Negative Numbers", "Large Random (5,000)"
                };

                for (int a = 0; a < algorithms.length; a++) {
                    sb.append("=== Testing ").append(algoNames[a]).append(" ===\n");
                    int passed = 0;
                    for (int c = 0; c < edgeCases.length; c++) {
                        int[] actual = edgeCases[c].clone();
                        int[] expected = edgeCases[c].clone();
                        Arrays.sort(expected);
                        algorithms[a].Sort(actual);
                        boolean ok = Arrays.equals(actual, expected);
                        if (ok) {
                            passed++;
                        }
                        sb.append(String.format("  %-22s : %s%n", caseNames[c], ok ? "PASSED" : "FAILED"));
                    }
                    sb.append("Summary: ").append(passed).append("/").append(edgeCases.length).append(" PASSED\n\n");
                }
                return sb.toString();
            }

            @Override
            protected void done() {
                try {
                    validationOutputArea.setText(get());
                    validationOutputArea.setCaretPosition(0);
                } catch (Exception ex) {
                    validationOutputArea.setText("Error running validation: " + ex.getMessage());
                } finally {
                    runValidationBtn.setText(originalValidationText);
                    runBenchmarkBtn.setEnabled(true);
                    runValidationBtn.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    // =========================================================================
    // 7. CUSTOM SWING CANVASES (BARS + RECURSION TREE)
    // =========================================================================

    private static final class ArrayCanvasPanel extends JPanel {
        private SortStep step;

        ArrayCanvasPanel() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createTitledBorder(
                    "1. Array Bars & Active Segment (Blue=Left Half, Teal=Right Half, Orange/Red=Compare/Write, Green=Sorted)"));
        }

        void setStep(SortStep step) {
            this.step = step;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (step == null) {
                return;
            }
            int[] values = step.getSnapshot();
            if (values.length == 0) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int maxVal = 1;
            for (int v : values) {
                if (v > maxVal) {
                    maxVal = v;
                }
            }

            int padX = 36;
            int padTop = 32;
            int padBottom = 34;
            int areaW = Math.max(100, getWidth() - padX * 2);
            int areaH = Math.max(60, getHeight() - padTop - padBottom);

            int slotW = areaW / values.length;
            int barW = Math.max(8, slotW - 6);

            int leftBound = Math.max(0, step.getLeft());
            int rightBound = Math.min(values.length - 1, Math.max(leftBound, step.getRight()));

            int boxX = padX + leftBound * slotW - 2;
            int boxW = Math.max(12, (rightBound - leftBound + 1) * slotW);
            g2.setColor(new Color(227, 242, 253));
            g2.fillRoundRect(boxX, padTop - 10, boxW, areaH + 18, 10, 10);
            g2.setColor(new Color(33, 150, 243));
            g2.drawRoundRect(boxX, padTop - 10, boxW, areaH + 18, 10, 10);

            for (int i = 0; i < values.length; i++) {
                int barH = Math.max(12, (int) (((double) values[i] / maxVal) * (areaH - 22)));
                int x = padX + i * slotW + Math.max(1, (slotW - barW) / 2);
                int y = padTop + areaH - barH;

                Color color = new Color(144, 164, 174);
                if (step.getKind() == StepKind.DONE) {
                    color = new Color(46, 125, 50);
                } else if (i >= leftBound && i <= rightBound) {
                    color = (i <= step.getMid()) ? new Color(66, 165, 245) : new Color(38, 166, 154);
                }

                if (i == step.getPrimaryIndex()) {
                    color = new Color(255, 167, 38);
                } else if (i == step.getSecondaryIndex()) {
                    color = new Color(239, 83, 80);
                }

                g2.setColor(color);
                g2.fillRoundRect(x, y, barW, barH, 6, 6);
                g2.setColor(Color.DARK_GRAY);
                g2.drawRoundRect(x, y, barW, barH, 6, 6);

                g2.setColor(Color.BLACK);
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                String valText = String.valueOf(values[i]);
                g2.drawString(valText, x + Math.max(0, (barW - g2.getFontMetrics().stringWidth(valText)) / 2), y - 4);

                g2.setFont(new Font("Monospaced", Font.PLAIN, 10));
                String idxText = String.valueOf(i);
                g2.drawString(idxText, x + Math.max(0, (barW - g2.getFontMetrics().stringWidth(idxText)) / 2),
                        padTop + areaH + 14);
            }
        }
    }

    private static final class TreeNodeState {
        final int left;
        final int right;
        final int depth;
        StepKind latestKind;
        String label;

        TreeNodeState(int left, int right, int depth, StepKind latestKind, String label) {
            this.left = left;
            this.right = right;
            this.depth = depth;
            this.latestKind = latestKind;
            this.label = label;
        }
    }

    private static final class RecursionTreePanel extends JPanel {
        private final Map<String, TreeNodeState> nodesByKey = new LinkedHashMap<>();
        private int totalElements = 1;
        private int maxDepthSeen = 0;
        private String activeNodeKey = "";

        RecursionTreePanel() {
            setBackground(new Color(252, 253, 255));
            setBorder(BorderFactory.createTitledBorder(
                    "2. Divide-and-Conquer Recursion Tree (Blue=Split/Fork, Orange=Threshold Sequential, Green=Merged)"));
        }

        void updateHistory(List<SortStep> allSteps, int currentIdx) {
            nodesByKey.clear();
            maxDepthSeen = 0;
            activeNodeKey = "";

            if (allSteps == null || currentIdx < 0 || currentIdx >= allSteps.size()) {
                repaint();
                return;
            }

            int[] firstArr = allSteps.get(0).getSnapshot();
            totalElements = Math.max(1, firstArr.length);

            for (int i = 0; i <= currentIdx; i++) {
                SortStep s = allSteps.get(i);
                int[] snap = s.getSnapshot();
                if (snap.length == 0) {
                    continue;
                }
                int l = Math.max(0, s.getLeft());
                int r = Math.min(snap.length - 1, Math.max(l, s.getRight()));
                int d = Math.max(0, s.getDepth());
                maxDepthSeen = Math.max(maxDepthSeen, d);

                String key = d + ":" + l + "-" + r;
                String slicePreview = formatSlice(snap, l, r);

                TreeNodeState existing = nodesByKey.get(key);
                if (existing == null) {
                    nodesByKey.put(key, new TreeNodeState(l, r, d, s.getKind(), slicePreview));
                } else {
                    existing.latestKind = s.getKind();
                    existing.label = slicePreview;
                }

                if (i == currentIdx) {
                    activeNodeKey = key;
                }
            }
            repaint();
        }

        private String formatSlice(int[] arr, int l, int r) {
            StringBuilder sb = new StringBuilder("[");
            int count = r - l + 1;
            if (count <= 5) {
                for (int i = l; i <= r; i++) {
                    sb.append(arr[i]);
                    if (i < r) {
                        sb.append(",");
                    }
                }
            } else {
                sb.append(arr[l]).append(",").append(arr[l + 1]).append("..").append(arr[r]);
            }
            sb.append("]");
            return sb.toString();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (nodesByKey.isEmpty()) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padX = 24;
            int padTop = 30;
            int padBottom = 18;
            int usableW = Math.max(120, getWidth() - padX * 2);
            int usableH = Math.max(80, getHeight() - padTop - padBottom);

            int levels = Math.max(1, maxDepthSeen + 1);
            int levelHeight = Math.max(36, usableH / levels);
            int nodeH = Math.min(28, levelHeight - 10);

            for (TreeNodeState child : nodesByKey.values()) {
                if (child.depth == 0) {
                    continue;
                }
                TreeNodeState parent = findParent(child);
                if (parent != null) {
                    int px = computeCenterX(parent.left, parent.right, padX, usableW);
                    int py = padTop + parent.depth * levelHeight + nodeH;
                    int cx = computeCenterX(child.left, child.right, padX, usableW);
                    int cy = padTop + child.depth * levelHeight;

                    g2.setColor(new Color(176, 190, 197));
                    g2.setStroke(new BasicStroke(1.3f));
                    g2.drawLine(px, py, cx, cy);
                }
            }

            g2.setFont(new Font("Monospaced", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();

            for (Map.Entry<String, TreeNodeState> entry : nodesByKey.entrySet()) {
                String key = entry.getKey();
                TreeNodeState node = entry.getValue();

                int centerX = computeCenterX(node.left, node.right, padX, usableW);
                int y = padTop + node.depth * levelHeight;
                int textW = fm.stringWidth(node.label);
                int nodeW = Math.max(46, textW + 14);
                int x = Math.max(6, Math.min(getWidth() - nodeW - 6, centerX - nodeW / 2));

                g2.setColor(getNodeFillColor(node.latestKind));
                g2.fillRoundRect(x, y, nodeW, nodeH, 8, 8);

                if (key.equals(activeNodeKey)) {
                    g2.setColor(new Color(211, 47, 47));
                    g2.setStroke(new BasicStroke(2.2f));
                } else {
                    g2.setColor(new Color(69, 90, 100));
                    g2.setStroke(new BasicStroke(1.1f));
                }
                g2.drawRoundRect(x, y, nodeW, nodeH, 8, 8);

                g2.setColor(Color.BLACK);
                int textX = x + (nodeW - textW) / 2;
                int textY = y + ((nodeH - fm.getHeight()) / 2) + fm.getAscent();
                g2.drawString(node.label, textX, textY);
            }
        }

        private TreeNodeState findParent(TreeNodeState child) {
            int targetDepth = child.depth - 1;
            for (TreeNodeState candidate : nodesByKey.values()) {
                if (candidate.depth == targetDepth && candidate.left <= child.left && candidate.right >= child.right) {
                    return candidate;
                }
            }
            return null;
        }

        private int computeCenterX(int left, int right, int padX, int usableW) {
            double midIdx = (left + right + 1) / 2.0;
            return padX + (int) ((midIdx / totalElements) * usableW);
        }

        private Color getNodeFillColor(StepKind kind) {
            switch (kind) {
                case FORK_SPLIT:
                    return new Color(187, 222, 251);
                case SPLIT:
                    return new Color(225, 245, 254);
                case THRESHOLD_SORT:
                    return new Color(255, 236, 179);
                case MERGE_COMPARE:
                case MERGE_WRITE:
                case DONE:
                    return new Color(200, 230, 201);
                default:
                    return Color.WHITE;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MergeSortBonusApp().setVisible(true));
    }
}