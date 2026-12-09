// FILE:       Sorts.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    Module 4 - Merge Sort and Quick Sort for CollectionRequests.
// REFERENCE:  Lecture 1 (Sorting), Lecture 9 (Advanced Sorting), Quick Sort
//             Step by Step, Prac 09; Cormen et al., Introduction to
//             Algorithms, 4th ed. (merge sort and quicksort chapters).
// REQUIRES:   CollectionRequest.java
// Last Mod:   25 October 2026

public class Sorts
{
    public static final int PIVOT_FIRST = 0;
    public static final int PIVOT_MEDIAN_OF_THREE = 1;
    public static final int MIN_TO_SORT = 2;
    public static final int HALVES = 2;

    private static long comparisons = 0;

    // NAME:       getComparisons
    // PURPOSE:    Number of key comparisons made by the last sort.
    // IMPORTS:    none
    // EXPORTS:    long
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public static long getComparisons()
    {
        return comparisons;
    }

    // NAME:       mergeSort
    // PURPOSE:    Sort the array by transport time with Merge Sort.
    // IMPORTS:    a (CollectionRequest[])
    // EXPORTS:    none
    // ASSERTIONS: Pre: none (null and short arrays are ignored)
    //             Post: a is sorted, equal keys keep their order (stable)
    public static void mergeSort( CollectionRequest[] a )
    {
        comparisons = 0;
        if ( a != null && a.length >= MIN_TO_SORT )
        {
            mergeSortRange( a, 0, a.length - 1 );
        }
    }

    // NAME:       quickSort
    // PURPOSE:    Sort the array by transport time with Quick Sort.
    // IMPORTS:    a (CollectionRequest[]), pivotStrategy (int) PIVOT_FIRST or
    //             PIVOT_MEDIAN_OF_THREE
    // EXPORTS:    none
    // ASSERTIONS: Pre: none (null and short arrays are ignored)
    //             Post: a is sorted (equal keys may change order)
    public static void quickSort( CollectionRequest[] a,
            int pivotStrategy )
    {
        comparisons = 0;
        if ( a != null && a.length >= MIN_TO_SORT )
        {
            quickSortRange( a, 0, a.length - 1, pivotStrategy );
        }
    }

    // NAME:       isSorted
    // PURPOSE:    Is the array in ascending order of transport time?
    // IMPORTS:    a (CollectionRequest[])
    // EXPORTS:    boolean
    // ASSERTIONS: Pre: a is not null
    //             Post: nothing changes
    public static boolean isSorted( CollectionRequest[] a )
    {
        boolean sorted = true;
        for ( int i = 1; i < a.length && sorted; i++ )
        {
            sorted = a[i - 1].getMinutes() <= a[i].getMinutes();
        }
        return sorted;
    }

    // NAME:       isStable
    // PURPOSE:    Do records with equal T keep their arrival order?
    // IMPORTS:    a (CollectionRequest[]) sorted array
    // EXPORTS:    boolean
    // ASSERTIONS: Pre: a is not null
    //             Post: nothing changes
    public static boolean isStable( CollectionRequest[] a )
    {
        boolean stable = true;
        for ( int i = 1; i < a.length && stable; i++ )
        {
            if ( a[i - 1].getMinutes() == a[i].getMinutes() )
            {
                stable = a[i - 1].getSequence() < a[i].getSequence();
            }
        }
        return stable;
    }

    // NAME:       copy
    // PURPOSE:    A new array holding the same records.
    // IMPORTS:    a (CollectionRequest[])
    // EXPORTS:    CollectionRequest[]
    // ASSERTIONS: Pre: a is not null
    //             Post: nothing changes
    public static CollectionRequest[] copy( CollectionRequest[] a )
    {
        CollectionRequest[] c = new CollectionRequest[a.length];
        for ( int i = 0; i < a.length; i++ )
        {
            c[i] = a[i];
        }
        return c;
    }

    // ----------------------------------------------------------
    // Private methods
    // ----------------------------------------------------------

    // NAME:       less
    // PURPOSE:    Is x faster to reach than y?
    // IMPORTS:    x (CollectionRequest), y (CollectionRequest)
    // EXPORTS:    boolean
    // ASSERTIONS: Pre: x and y are not null
    //             Post: the comparison counter is one higher
    private static boolean less( CollectionRequest x, CollectionRequest y )
    {
        comparisons++;
        return x.getMinutes() < y.getMinutes();
    }

    // NAME:       mergeSortRange
    // PURPOSE:    Sort a[left..right]: sort both halves, then merge.
    // IMPORTS:    a (CollectionRequest[]), left (int), right (int)
    // EXPORTS:    none
    // ASSERTIONS: Pre: 0 <= left, right < a.length
    //             Post: a[left..right] is sorted
    private static void mergeSortRange( CollectionRequest[] a, int left,
            int right )
    {
        if ( left < right )
        {
            int mid = left + ( right - left ) / HALVES;
            mergeSortRange( a, left, mid );
            mergeSortRange( a, mid + 1, right );
            merge( a, left, mid, right );
        }
    }

    // NAME:       merge
    // PURPOSE:    Merge the sorted parts a[left..mid] and a[mid+1..right].
    // IMPORTS:    a (CollectionRequest[]), left, mid, right (int)
    // EXPORTS:    none
    // ASSERTIONS: Pre: both parts are sorted
    //             Post: a[left..right] is sorted
    private static void merge( CollectionRequest[] a, int left, int mid,
            int right )
    {
        CollectionRequest[] temp = new CollectionRequest[right - left + 1];
        int i = left;
        int j = mid + 1;
        int k = 0;
        while ( i <= mid && j <= right )
        {
            if ( less( a[j], a[i] ) )
            {
                temp[k] = a[j];
                j++;
            }
            else
            {
                temp[k] = a[i];
                i++;
            }
            k++;
        }
        while ( i <= mid )
        {
            temp[k] = a[i];
            i++;
            k++;
        }
        while ( j <= right )
        {
            temp[k] = a[j];
            j++;
            k++;
        }
        for ( int n = 0; n < temp.length; n++ )
        {
            a[left + n] = temp[n];
        }
    }

    // NAME:       quickSortRange
    // PURPOSE:    Sort a[left..right].
    // IMPORTS:    a (CollectionRequest[]), left, right (int), pivotStrategy
    //             (int)
    // EXPORTS:    none
    // ASSERTIONS: Pre: 0 <= left, right < a.length
    //             Post: a[left..right] is sorted
    private static void quickSortRange( CollectionRequest[] a, int left,
            int right, int pivotStrategy )
    {
        int lo = left;
        int hi = right;
        while ( lo < hi )
        {
            int pivotIndex = lo;
            if ( pivotStrategy == PIVOT_MEDIAN_OF_THREE )
            {
                pivotIndex = medianOfThree( a, lo,
                        lo + ( hi - lo ) / HALVES, hi );
            }
            int p = partition( a, lo, hi, pivotIndex );
            if ( p - lo < hi - p )
            {
                quickSortRange( a, lo, p - 1, pivotStrategy );
                lo = p + 1;
            }
            else
            {
                quickSortRange( a, p + 1, hi, pivotStrategy );
                hi = p - 1;
            }
        }
    }

    // NAME:       partition
    // PURPOSE:    Move the pivot to the end, put every smaller item before
    //             it, then drop the pivot in its final place.
    // IMPORTS:    a (CollectionRequest[]), left, right (int), pivotIndex
    //             (int)
    // EXPORTS:    int - the final index of the pivot
    // ASSERTIONS: Pre: left <= pivotIndex <= right
    //             Post: smaller items are left of the result, others to the
    //                   right
    private static int partition( CollectionRequest[] a, int left,
            int right, int pivotIndex )
    {
        CollectionRequest pivot = a[pivotIndex];
        swap( a, pivotIndex, right );
        int store = left;
        for ( int i = left; i < right; i++ )
        {
            if ( less( a[i], pivot ) )
            {
                swap( a, i, store );
                store++;
            }
        }
        swap( a, right, store );
        return store;
    }

    // NAME:       medianOfThree
    // PURPOSE:    Index of the median of a[x], a[y] and a[z].
    // IMPORTS:    a (CollectionRequest[]), x, y, z (int) indexes
    // EXPORTS:    int
    // ASSERTIONS: Pre: x, y and z are valid indexes
    //             Post: nothing changes
    private static int medianOfThree( CollectionRequest[] a, int x, int y,
            int z )
    {
        int median;
        if ( less( a[x], a[y] ) )
        {
            median = pickMiddle( a, x, y, z );
        }
        else
        {
            median = pickMiddle( a, y, x, z );
        }
        return median;
    }

    // NAME:       pickMiddle
    // PURPOSE:    Median of three items when a[low] <= a[high] is known.
    // IMPORTS:    a (CollectionRequest[]), low, high, other (int)
    // EXPORTS:    int - index of the median
    // ASSERTIONS: Pre: a[low] <= a[high]
    //             Post: nothing changes
    private static int pickMiddle( CollectionRequest[] a, int low,
            int high, int other )
    {
        int median;
        if ( less( a[high], a[other] ) )
        {
            median = high;
        }
        else if ( less( a[low], a[other] ) )
        {
            median = other;
        }
        else
        {
            median = low;
        }
        return median;
    }

    // NAME:       swap
    // PURPOSE:    Exchange two items of the array.
    // IMPORTS:    a (CollectionRequest[]), i (int), j (int)
    // EXPORTS:    none
    // ASSERTIONS: Pre: i and j are valid indexes
    //             Post: the two items have changed places
    private static void swap( CollectionRequest[] a, int i, int j )
    {
        CollectionRequest temp = a[i];
        a[i] = a[j];
        a[j] = temp;
    }
}
