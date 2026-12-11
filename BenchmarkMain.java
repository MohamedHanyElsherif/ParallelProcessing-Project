public class BenchmarkMain {
    public static void main(String[] args) {
        SortBenchmark.RunBenchmarks(
            new SequentialMergeSort(),
            new ParallelMergeSort(1000)
        );
    }
}
