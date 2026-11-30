import java.util.Arrays;
import java.util.Random;

public class TestValidation {
    public static void main(String[] args) {
        SortAlgorithm[] algorithms = {
            new SequentialMergeSort(),
            new ParallelMergeSort(4)
        };
        String[] algorithmNames = {
            "Sequential Merge Sort",
            "Parallel Merge Sort"
        };

        int[][] testCases = {
            {},
            {5},
            {1, 2, 3, 4, 5},
            {5, 4, 3, 2, 1},
            {8, 2, 6, 1},
            {3, 1, 3, 2, 1},
            {-5, 3, -1, 0},
            {Integer.MAX_VALUE, 0, Integer.MIN_VALUE, -1, 1},
            generateRandomArray(1000)
        };
        String[] testNames = {
            "Empty Array",
            "Single Element",
            "Already Sorted",
            "Reverse Sorted",
            "Random Numbers",
            "Duplicate Numbers",
            "Negative Numbers",
            "Integer Boundary Values",
            "Large Random Array"
        };

        boolean allPassed = true;
        for (int a = 0; a < algorithms.length; a++) {
            System.out.println("\nTesting: " + algorithmNames[a]);
            int passed = 0;
            int failed = 0;

            for (int i = 0; i < testCases.length; i++) {
                int[] actual = testCases[i].clone();
                int[] expected = testCases[i].clone();
                Arrays.sort(expected);
                algorithms[a].sort(actual);

                if (Arrays.equals(actual, expected)) {
                    System.out.println(testNames[i] + ": PASSED");
                    passed++;
                } else {
                    System.out.println(testNames[i] + ": FAILED");
                    System.out.println("Expected: " + Arrays.toString(expected));
                    System.out.println("Actual: " + Arrays.toString(actual));
                    failed++;
                }
            }

            System.out.println("\nTest Summary:");
            System.out.println("Passed: " + passed);
            System.out.println("Failed: " + failed);
            allPassed &= failed == 0;
        }

        if (!allPassed) {
            throw new AssertionError("One or more sorting tests failed.");
        }
        System.out.println("\nAll sorting tests passed.");
    }

    public static int[] generateRandomArray(int size) {
        int[] array = new int[size];
        Random random = new Random();
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(10000);
        }
        return array;
    }
}
