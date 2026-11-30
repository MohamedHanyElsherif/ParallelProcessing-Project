import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

public class ParallelMergeSort implements SortAlgorithm {
    private final int Threshold;
    private final int Parallelism;

    public ParallelMergeSort(int Threshold) {
        this(Threshold, Runtime.getRuntime().availableProcessors());
    }

    public ParallelMergeSort(int Threshold, int Parallelism) {
        if (Threshold < 1) {
            throw new IllegalArgumentException("Threshold must be greater than zero.");
        }
        if (Parallelism < 1) {
            throw new IllegalArgumentException("Parallelism must be greater than zero.");
        }
        this.Threshold = Threshold;
        this.Parallelism = Parallelism;
    }

    public int GetThreshold() {
        return Threshold;
    }

    public int GetParallelism() {
        return Parallelism;
    }

    @Override
    public void Sort(int[] Array) {
        if (Array == null || Array.length < 2) {
            return;
        }

        ForkJoinPool Pool = new ForkJoinPool(Parallelism);
        try {
            Pool.invoke(new MergeSortTask(Array, 0, Array.length - 1, Threshold));
        } finally {
            Pool.shutdown();
        }
    }

    private static class MergeSortTask extends RecursiveAction {
        private final int[] Array;
        private final int Left;
        private final int Right;
        private final int Threshold;

        private MergeSortTask(int[] Array, int Left, int Right, int Threshold) {
            this.Array = Array;
            this.Left = Left;
            this.Right = Right;
            this.Threshold = Threshold;
        }

        @Override
        protected void compute() {
            if (Right - Left + 1 <= Threshold) {
                SequentialMergeSort.SortRange(Array, Left, Right);
                return;
            }

            int Middle = Left + (Right - Left) / 2;
            MergeSortTask LeftTask = new MergeSortTask(Array, Left, Middle, Threshold);
            MergeSortTask RightTask = new MergeSortTask(Array, Middle + 1, Right, Threshold);

            LeftTask.fork();
            RightTask.compute();
            LeftTask.join();

            SequentialMergeSort.Merge(Array, Left, Middle, Right);
        }
    }
}
