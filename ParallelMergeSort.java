import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

public class ParallelMergeSort implements SortAlgorithm {
    private final int threshold;
    private final int parallelism;

    public ParallelMergeSort(int threshold) {
        this(threshold, Runtime.getRuntime().availableProcessors());
    }

    public ParallelMergeSort(int threshold, int parallelism) {
        if (threshold <= 0) throw new IllegalArgumentException("Threshold must be positive");
        if (parallelism <= 0) throw new IllegalArgumentException("Parallelism must be positive");
        this.threshold = threshold;
        this.parallelism = parallelism;
    }

    public int getThreshold() { return threshold; }

    @Override
    public void Sort(int[] array) {
        if (array == null || array.length <= 1) return;
        int[] auxiliary = new int[array.length];
        ForkJoinPool pool = new ForkJoinPool(parallelism);
        try {
            pool.invoke(new MergeSortTask(array, auxiliary, 0, array.length - 1, threshold));
        } finally {
            pool.shutdown();
        }
    }

    private static class MergeSortTask extends RecursiveAction {
        private final int[] array;
        private final int[] auxiliary;
        private final int left, right, threshold;

        MergeSortTask(int[] array, int[] auxiliary, int left, int right, int threshold) {
            this.array = array;
            this.auxiliary = auxiliary;
            this.left = left;
            this.right = right;
            this.threshold = threshold;
        }

        @Override
        protected void compute() {
            if (right - left + 1 <= threshold) {
                sequentialSort(array, auxiliary, left, right);
                return;
            }
            int middle = left + (right - left) / 2;
            MergeSortTask leftTask = new MergeSortTask(array, auxiliary, left, middle, threshold);
            MergeSortTask rightTask = new MergeSortTask(array, auxiliary, middle + 1, right, threshold);
            invokeAll(leftTask, rightTask);
            SequentialMergeSort.merge(array, auxiliary, left, middle, right);
        }

        private static void sequentialSort(int[] array, int[] auxiliary, int left, int right) {
            if (left >= right) return;
            int middle = left + (right - left) / 2;
            sequentialSort(array, auxiliary, left, middle);
            sequentialSort(array, auxiliary, middle + 1, right);
            SequentialMergeSort.merge(array, auxiliary, left, middle, right);
        }
    }
}
