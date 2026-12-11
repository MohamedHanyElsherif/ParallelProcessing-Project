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
                "Large Random Array"
        };
        for (int a = 0; a < algorithms.length; a++) {

            System.out.println("\nTesting: " + algorithmNames[a]);

            int passed = 0;
            int failed = 0;

            for (int i = 0; i < testCases.length; i++) {
                int[] original = testCases[i].clone();
                int[] expected = testCases[i].clone();


                Arrays.sort(expected);

                algorithms[a].Sort(original);


                if (Arrays.equals(original, expected)) {

                    System.out.println(
                            testNames[i] + ": PASSED"
                    );

                    passed++;

                } else {

                    System.out.println(
                            testNames[i] + ": FAILED"
                    );

                    System.out.println(
                            "Expected: " + Arrays.toString(expected)
                    );

                    System.out.println(
                            "Actual: " + Arrays.toString(original)
                    );

                    failed++;
                }
            }

            System.out.println("\nTest Summary:");
            System.out.println("Passed: " + passed);
            System.out.println("Failed: " + failed);
        }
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
