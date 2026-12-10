import java.util.Arrays;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;
public class ParallelMergeSort implements SortAlgorithm{
     private final int threshold;
     public ParallelMergeSort(int threshold){
         if(threshold<=0){
             throw new IllegalArgumentException("Threshold must be positive");
         }
         this.threshold=threshold;  
     }
     @Override
     public void sort(int[]array){
         if(array == null || array.length <= 1){
             return;
         }
         ForkJoinPool pool= new ForkJoinPool();
         pool.invoke(new MergeSortTask(array, 0, array.length-1, threshold));
         pool.shutdown();
         
     }
     private static class MergeSortTask extends RecursiveAction{
         private final int[] array;
         private final int left;
         private final int right;
         private final int threshold;
         public MergeSortTask(int[] array, int left, int right, int threshold){
             this.array = array;
             this.left = left;
             this.right = right;
             this.threshold = threshold;
         }
         @Override
         protected void compute(){
             if(right-left+1 <= threshold){
                 int[]temp = Arrays.copyOfRange(array, left, right+1);
                 SequentialMergeSort sequential = new SequentialMergeSort();
                 sequential.sort(temp);
                 System.arraycopy(temp, 0, array, left, temp.length);
                 return;
             }
             int middle = left+(right-left)/2;
             MergeSortTask leftTask = new MergeSortTask(array, left, middle, threshold);
             MergeSortTask rightTask = new MergeSortTask(array, middle+1, right, threshold);
             leftTask.fork();
             rightTask.compute();
             leftTask.join();
             SequentialMergeSort.merge(array, left, middle, right);
         }
     }  
}
