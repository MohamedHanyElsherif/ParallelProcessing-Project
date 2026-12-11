import java.util.Arrays;
import java.util.Random;

public class TestValidation {
    private static int passed;
    private static int failed;

    public static void main(String[] args) {
        SortAlgorithm[] algorithms = {new SequentialMergeSort(), new ParallelMergeSort(4)};
        String[] names = {"Sequential Merge Sort", "Parallel Merge Sort"};
        int[][] cases = {
            {}, {7}, {1,2,3,4,5}, {5,4,3,2,1}, {8,2,6,1},
            {3,1,3,2,1}, {-5,3,-1,0},
            {Integer.MIN_VALUE, 0, Integer.MAX_VALUE, -1, 1},
            generateRandomArray(100000)
        };
        String[] caseNames = {"Empty array", "Single element", "Already sorted", "Reverse sorted",
            "Random values", "Duplicates", "Negative values", "Integer boundaries", "Large random array"};

        for (int a = 0; a < algorithms.length; a++) {
            System.out.println("\nTesting " + names[a]);
            for (int i = 0; i < cases.length; i++) runTest(names[a] + " - " + caseNames[i], algorithms[a], cases[i]);
            runTest(names[a] + " - Null input", algorithms[a], null);
        }
        System.out.printf("\nTOTAL: %d passed, %d failed%n", passed, failed);
        if (failed > 0) System.exit(1);
    }

    private static void runTest(String name, SortAlgorithm algorithm, int[] input) {
        try {
            if (input == null) {
                algorithm.Sort(null);
                System.out.println(name + ": PASSED (null handled without exception)");
                passed++;
                return;
            }
            int[] expected = input.clone();
            int[] actual = input.clone();
            Arrays.sort(expected);
            algorithm.Sort(actual);
            if (Arrays.equals(expected, actual)) {
                System.out.println(name + ": PASSED");
                passed++;
            } else {
                System.out.println(name + ": FAILED");
                System.out.println("Expected: " + Arrays.toString(expected));
                System.out.println("Actual: " + Arrays.toString(actual));
                failed++;
            }
        } catch (Throwable error) {
            System.out.println(name + ": FAILED - " + error);
            failed++;
        }
    }

    private static int[] generateRandomArray(int size) {
        int[] array = new int[size];
        Random random = new Random(42);
        for (int i = 0; i < size; i++) array[i] = random.nextInt();
        return array;
    }
}
