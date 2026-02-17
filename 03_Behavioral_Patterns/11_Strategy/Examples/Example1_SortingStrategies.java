/**
 * Example 1: Sorting Strategies
 * Demonstrates Strategy pattern with different sorting algorithms
 */

import java.util.*;
import java.util.function.Consumer;

interface SortStrategy {
    void sort(int[] array);
    String getName();
}

class BubbleSortStrategy implements SortStrategy {
    public void sort(int[] array) {
        int n = array.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (array[j] > array[j + 1]) {
                    int temp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = temp;
                }
            }
        }
    }
    
    public String getName() { return "Bubble Sort"; }
}

class QuickSortStrategy implements SortStrategy {
    public void sort(int[] array) {
        quickSort(array, 0, array.length - 1);
    }
    
    private void quickSort(int[] array, int low, int high) {
        if (low < high) {
            int pi = partition(array, low, high);
            quickSort(array, low, pi - 1);
            quickSort(array, pi + 1, high);
        }
    }
    
    private int partition(int[] array, int low, int high) {
        int pivot = array[high];
        int i = (low - 1);
        
        for (int j = low; j < high; j++) {
            if (array[j] < pivot) {
                i++;
                swap(array, i, j);
            }
        }
        swap(array, i + 1, high);
        return i + 1;
    }
    
    private void swap(int[] array, int i, int j) {
        int temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }
    
    public String getName() { return "Quick Sort"; }
}

class MergeSortStrategy implements SortStrategy {
    public void sort(int[] array) {
        mergeSort(array, 0, array.length - 1);
    }
    
    private void mergeSort(int[] array, int left, int right) {
        if (left < right) {
            int mid = left + (right - left) / 2;
            mergeSort(array, left, mid);
            mergeSort(array, mid + 1, right);
            merge(array, left, mid, right);
        }
    }
    
    private void merge(int[] array, int left, int mid, int right) {
        int[] leftArray = Arrays.copyOfRange(array, left, mid + 1);
        int[] rightArray = Arrays.copyOfRange(array, mid + 1, right + 1);
        
        int i = 0, j = 0, k = left;
        
        while (i < leftArray.length && j < rightArray.length) {
            if (leftArray[i] <= rightArray[j]) {
                array[k++] = leftArray[i++];
            } else {
                array[k++] = rightArray[j++];
            }
        }
        
        while (i < leftArray.length) array[k++] = leftArray[i++];
        while (j < rightArray.length) array[k++] = rightArray[j++];
    }
    
    public String getName() { return "Merge Sort"; }
}

class SortContext {
    private SortStrategy strategy;
    
    public void setStrategy(SortStrategy strategy) {
        this.strategy = strategy;
    }
    
    public void sort(int[] array) {
        if (strategy == null) {
            throw new IllegalStateException("Sort strategy not set");
        }
        
        long startTime = System.nanoTime();
        strategy.sort(array);
        long endTime = System.nanoTime();
        
        System.out.printf("%s completed in %.2f ms%n", 
            strategy.getName(), (endTime - startTime) / 1_000_000.0);
    }
}

public class SortingStrategiesExample {
    public static void main(String[] args) {
        // Test data
        int[] originalArray = {64, 34, 25, 12, 22, 11, 90, 88, 76, 50, 42};
        
        SortContext context = new SortContext();
        SortStrategy[] strategies = {
            new BubbleSortStrategy(),
            new QuickSortStrategy(),
            new MergeSortStrategy()
        };
        
        System.out.println("Original array: " + Arrays.toString(originalArray));
        System.out.println();
        
        for (SortStrategy strategy : strategies) {
            int[] testArray = originalArray.clone();
            context.setStrategy(strategy);
            
            System.out.print("Using " + strategy.getName() + ": ");
            context.sort(testArray);
            System.out.println("Result: " + Arrays.toString(testArray));
            System.out.println();
        }
        
        // Performance comparison with larger dataset
        System.out.println("=== Performance Comparison (10,000 elements) ===");
        Random random = new Random();
        int[] largeArray = random.ints(10000, 1, 1000).toArray();
        
        for (SortStrategy strategy : strategies) {
            int[] testArray = largeArray.clone();
            context.setStrategy(strategy);
            context.sort(testArray);
        }
    }
}