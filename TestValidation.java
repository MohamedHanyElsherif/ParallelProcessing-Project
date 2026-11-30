import java.util.Arrays;
import java.util.Random;

public class TestValidation {
    public static void main(String[] Args) {
        SortAlgorithm[] Algorithms = {
            new SequentialMergeSort(),
            new ParallelMergeSort(32),
            new ParallelMergeSort(64, 2)
        };

        String[] AlgorithmNames = {
            "Sequential Merge Sort",
            "Parallel Merge Sort (Default Parallelism)",
            "Parallel Merge Sort (2 Workers)"
        };

        int[][] TestCases = {
            {},
            {7},
            {1, 2, 3, 4, 5},
            {5, 4, 3, 2, 1},
            {8, 2, 6, 1},
            {3, 1, 3, 2, 1},
            {-5, 3, -1, 0},
            {Integer.MAX_VALUE, 0, Integer.MIN_VALUE, -1, 1},
            GenerateRandomArray(1000),
            GenerateRandomArray(100000)
        };

        String[] TestNames = {
            "Empty Array",
            "Single Element",
            "Already Sorted",
            "Reverse Sorted",
            "Random Values",
            "Duplicate Values",
            "Negative Values",
            "Integer Boundary Values",
            "1,000 Random Elements",
            "100,000 Random Elements"
        };

        boolean AllPassed = true;
        for (int AlgorithmIndex = 0; AlgorithmIndex < Algorithms.length; AlgorithmIndex++) {
            int Passed = 0;
            int Failed = 0;
            System.out.println();
            System.out.println("Testing: " + AlgorithmNames[AlgorithmIndex]);

            for (int TestIndex = 0; TestIndex < TestCases.length; TestIndex++) {
                int[] Actual = TestCases[TestIndex].clone();
                int[] Expected = TestCases[TestIndex].clone();
                Arrays.sort(Expected);
                Algorithms[AlgorithmIndex].Sort(Actual);

                if (Arrays.equals(Actual, Expected)) {
                    Passed++;
                    System.out.println(TestNames[TestIndex] + ": PASSED");
                } else {
                    Failed++;
                    AllPassed = false;
                    System.out.println(TestNames[TestIndex] + ": FAILED");
                    System.out.println("Expected: " + Arrays.toString(Expected));
                    System.out.println("Actual: " + Arrays.toString(Actual));
                }
            }

            int[] NullArray = null;
            Algorithms[AlgorithmIndex].Sort(NullArray);
            Passed++;
            System.out.println("Null Array: PASSED");

            System.out.println("Passed: " + Passed + " / " + (Passed + Failed));
            System.out.println("Failed: " + Failed);
        }

        if (!AllPassed) {
            throw new AssertionError("One or more sorting tests failed.");
        }
        System.out.println();
        System.out.println("All validation tests passed.");
    }

    private static int[] GenerateRandomArray(int Size) {
        int[] Array = new int[Size];
        Random Generator = new Random(42);
        for (int Index = 0; Index < Size; Index++) {
            Array[Index] = Generator.nextInt();
        }
        return Array;
    }
}
