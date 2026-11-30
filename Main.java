import java.util.Arrays;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            System.out.print("Enter number of elements: ");
            int n = input.nextInt();
            if (n < 0) {
                System.out.println("Number of elements cannot be negative.");
                return;
            }

            int[] numbers = new int[n];
            System.out.println("Enter " + n + " numbers:");
            for (int i = 0; i < n; i++) {
                numbers[i] = input.nextInt();
            }

            System.out.println("\nChoose sorting algorithm:");
            System.out.println("1. Sequential Merge Sort");
            System.out.println("2. Parallel Merge Sort");
            System.out.print("Choice: ");
            int choice = input.nextInt();

            SortAlgorithm sorter;
            if (choice == 1) {
                sorter = new SequentialMergeSort();
            } else if (choice == 2) {
                System.out.print("Enter parallel threshold (positive integer): ");
                int threshold = input.nextInt();
                sorter = new ParallelMergeSort(threshold);
            } else {
                System.out.println("Invalid choice. Please select 1 or 2.");
                return;
            }

            System.out.println("\nBefore sorting:");
            System.out.println(Arrays.toString(numbers));
            sorter.sort(numbers);
            System.out.println("After sorting:");
            System.out.println(Arrays.toString(numbers));
        } catch (InputMismatchException ex) {
            System.out.println("Invalid input. Please enter integers only.");
        } catch (IllegalArgumentException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
}
