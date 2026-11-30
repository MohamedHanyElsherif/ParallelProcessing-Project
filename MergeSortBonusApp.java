import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.Random;

public class MergeSortBonusApp extends JFrame {
    private final JTextField InputField;
    private final JSpinner ArraySizeSpinner;
    private final JTextArea ResultArea;
    private final JComboBox<String> AlgorithmChoice;
    private final JSpinner ThresholdSpinner;
    private final JLabel ThresholdLabel;
    private final JLabel StatusLabel;

    public MergeSortBonusApp() {
        setTitle("Merge Sort");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 420);
        setLocationRelativeTo(null);

        JPanel MainPanel = new JPanel(new BorderLayout(10, 10));
        MainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        setContentPane(MainPanel);

        JLabel TitleLabel = new JLabel("Merge Sort", SwingConstants.CENTER);
        TitleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        MainPanel.add(TitleLabel, BorderLayout.NORTH);

        JPanel CenterPanel = new JPanel();
        CenterPanel.setLayout(new BoxLayout(CenterPanel, BoxLayout.Y_AXIS));
        MainPanel.add(CenterPanel, BorderLayout.CENTER);

        JPanel InputPanel = new JPanel(new BorderLayout(8, 8));
        InputPanel.setBorder(BorderFactory.createTitledBorder("Enter numbers separated by commas"));
        InputField = new JTextField("70, 38, 78, 39, 70, 10, 73, 79, 68, 22");
        InputPanel.add(InputField, BorderLayout.CENTER);

        JPanel RandomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        ArraySizeSpinner = new JSpinner(new SpinnerNumberModel(10, 1, 10000, 1));
        JButton GenerateButton = new JButton("Generate Random Array");
        GenerateButton.addActionListener(Event -> GenerateNumbers());
        RandomPanel.add(new JLabel("Number of Elements:"));
        RandomPanel.add(ArraySizeSpinner);
        RandomPanel.add(GenerateButton);
        InputPanel.add(RandomPanel, BorderLayout.EAST);
        CenterPanel.add(InputPanel);

        JPanel OptionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        OptionsPanel.setBorder(BorderFactory.createTitledBorder("Sorting Options"));

        AlgorithmChoice = new JComboBox<>(new String[]{"Sequential Merge Sort", "Parallel Merge Sort"});
        ThresholdSpinner = new JSpinner(new SpinnerNumberModel(100, 1, 1000000, 1));
        ThresholdLabel = new JLabel("Threshold:");

        OptionsPanel.add(new JLabel("Algorithm:"));
        OptionsPanel.add(AlgorithmChoice);
        OptionsPanel.add(ThresholdLabel);
        OptionsPanel.add(ThresholdSpinner);

        AlgorithmChoice.addActionListener(Event -> UpdateThresholdVisibility());
        CenterPanel.add(OptionsPanel);

        JPanel ActionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton SortButton = new JButton("Sort Numbers");
        JButton ClearButton = new JButton("Clear");

        SortButton.addActionListener(Event -> SortNumbers());
        ClearButton.addActionListener(Event -> ClearResults());

        ActionPanel.add(SortButton);
        ActionPanel.add(ClearButton);
        CenterPanel.add(ActionPanel);

        ResultArea = new JTextArea(7, 50);
        ResultArea.setEditable(false);
        ResultArea.setLineWrap(true);
        ResultArea.setWrapStyleWord(true);
        ResultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        JScrollPane ResultScroll = new JScrollPane(ResultArea);
        ResultScroll.setBorder(BorderFactory.createTitledBorder("Results"));
        CenterPanel.add(ResultScroll);

        StatusLabel = new JLabel("Ready");
        MainPanel.add(StatusLabel, BorderLayout.SOUTH);

        UpdateThresholdVisibility();
    }

    private void UpdateThresholdVisibility() {
        boolean IsParallel = AlgorithmChoice.getSelectedIndex() == 1;
        ThresholdLabel.setVisible(IsParallel);
        ThresholdSpinner.setVisible(IsParallel);
    }

    private void GenerateNumbers() {
        Random Generator = new Random();
        StringBuilder Numbers = new StringBuilder();

        int ArraySize = (Integer) ArraySizeSpinner.getValue();

        for (int Index = 0; Index < ArraySize; Index++) {
            if (Index > 0) {
                Numbers.append(", ");
            }
            Numbers.append(Generator.nextInt(100));
        }

        InputField.setText(Numbers.toString());
        ResultArea.setText("");
        StatusLabel.setText("Random numbers generated.");
    }

    private void SortNumbers() {
        try {
            int[] Numbers = ReadNumbers(InputField.getText());
            int[] Original = Numbers.clone();
            SortAlgorithm Algorithm;
            String AlgorithmName;

            if (AlgorithmChoice.getSelectedIndex() == 0) {
                Algorithm = new SequentialMergeSort();
                AlgorithmName = "Sequential Merge Sort";
            } else {
                int Threshold = (Integer) ThresholdSpinner.getValue();
                Algorithm = new ParallelMergeSort(Threshold);
                AlgorithmName = "Parallel Merge Sort";
            }

            long StartTime = System.nanoTime();
            Algorithm.Sort(Numbers);
            long EndTime = System.nanoTime();
            double ExecutionTime = (EndTime - StartTime) / 1_000_000.0;

            ResultArea.setText("Original Array:\n" + Arrays.toString(Original)
                    + "\n\nSorted Array:\n" + Arrays.toString(Numbers)
                    + String.format("\n\nAlgorithm: %s\nExecution Time: %.3f ms", AlgorithmName, ExecutionTime));
            StatusLabel.setText("Sorting completed successfully.");
        } catch (NumberFormatException Exception) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid integers separated by commas.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            StatusLabel.setText("Invalid input.");
        }
    }

    private int[] ReadNumbers(String Text) {
        String CleanText = Text.trim();
        if (CleanText.isEmpty()) {
            return new int[0];
        }

        String[] Values = CleanText.split(",");
        int[] Numbers = new int[Values.length];

        for (int Index = 0; Index < Values.length; Index++) {
            Numbers[Index] = Integer.parseInt(Values[Index].trim());
        }

        return Numbers;
    }

    private void ClearResults() {
        InputField.setText("");
        ResultArea.setText("");
        StatusLabel.setText("Ready");
    }

    public static void main(String[] Args) {
        SwingUtilities.invokeLater(() -> new MergeSortBonusApp().setVisible(true));
    }
}
