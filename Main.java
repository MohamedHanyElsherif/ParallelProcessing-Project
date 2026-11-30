import java.util.Arrays;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static void main(String[] Args) {
        try (Scanner Input = new Scanner(System.in)) {
            System.out.print("Enter number of elements: ");
            int Size = Input.nextInt();
            if (Size < 0) {
                System.out.println("Number of elements cannot be negative.");
                return;
            }

            int[] Numbers = new int[Size];
            System.out.println("Enter " + Size + " numbers:");
            for (int Index = 0; Index < Size; Index++) {
                Numbers[Index] = Input.nextInt();
            }

            System.out.println();
            System.out.println("Choose sorting algorithm:");
            System.out.println("1. Sequential Merge Sort");
            System.out.println("2. Parallel Merge Sort");
            System.out.print("Choice: ");
            int Choice = Input.nextInt();

            SortAlgorithm Sorter;
            if (Choice == 1) {
                Sorter = new SequentialMergeSort();
            } else if (Choice == 2) {
                System.out.print("Enter threshold: ");
                int Threshold = Input.nextInt();
                System.out.print("Enter parallelism (0 for available processors): ");
                int Parallelism = Input.nextInt();
                if (Parallelism == 0) {
                    Sorter = new ParallelMergeSort(Threshold);
                } else {
                    Sorter = new ParallelMergeSort(Threshold, Parallelism);
                }
            } else {
                System.out.println("Invalid choice.");
                return;
            }

            System.out.println("Before sorting:");
            System.out.println(Arrays.toString(Numbers));
            Sorter.Sort(Numbers);
            System.out.println("After sorting:");
            System.out.println(Arrays.toString(Numbers));
        } catch (InputMismatchException Exception) {
            System.out.println("Invalid input. Please enter integers only.");
        } catch (IllegalArgumentException Exception) {
            System.out.println("Error: " + Exception.getMessage());
        }
    }
}
