// FILE:       TestHarness4.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    Demo, tests and benchmark for Module 4 (Sorting).
// REFERENCE:  None.
// REQUIRES:   Sorts.java, CollectionRequest.java, CollectionScheduler.java,
//             Graph.java, ShortestPaths.java, DataLoader.java
// Last Mod:   29 October 2026

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

public class TestHarness4
{
    public static final int FAIL_EXIT = 1;
    public static final long SEED = 1002L;
    public static final int[] SIZES = { 100, 500, 1000 };
    public static final int[] BENCH_SIZES = { 100, 500, 1000, 5000, 10000 };
    public static final String[] CONDITIONS = { "random", "nearly sorted",
            "reversed" };
    public static final int RANDOM = 0;
    public static final int NEARLY_SORTED = 1;
    public static final int REVERSED = 2;
    public static final int MERGE = 0;
    public static final int QUICK_MEDIAN = 1;
    public static final int QUICK_FIRST = 2;

    public static final double TRAFFIC_EXTRA = 0.25;
    public static final double ROUND_SCALE = 10.0;
    public static final double MIN_TONNES = 5.0;
    public static final double TONNE_STEP = 0.5;
    public static final int TONNE_CHOICES = 231;
    public static final int SWAP_DIVISOR = 20;      // 5% pairs = 10% items
    public static final int WARM_UP_RUNS = 200;
    public static final int TIMED_RUNS = 51;
    public static final double NANOS_PER_MICRO = 1000.0;
    public static final String SORTED_FILE =
            "sample_output/sorted_collection_records.csv";
    public static final String BENCHMARK_FILE =
            "sample_output/sorting_benchmark.csv";

    private static int passed = 0;
    private static int failed = 0;

    // NAME:       main
    // PURPOSE:    Run the demo and tests; exit code 0 when all pass.
    // IMPORTS:    args (String[]) not used
    // EXPORTS:    none
    // ASSERTIONS: Pre: run from the folder that contains data/
    //             Post: results are printed and saved
    public static void main( String[] args )
    {
        System.exit( run() == 0 ? 0 : FAIL_EXIT );
    }

    // NAME:       run
    // PURPOSE:    Run the demo, the checks and the benchmark.
    // IMPORTS:    none
    // EXPORTS:    int - number of failed checks
    // ASSERTIONS: Pre: none
    //             Post: results are printed and saved
    public static int run()
    {
        passed = 0;
        failed = 0;
        System.out.println( "=== Module 4 - Sorting ===" );
        FarmRecord[] farms = DataLoader.loadFarms( DataLoader.DATASET );
        Graph graph = DataLoader.buildGraph( farms, DataLoader.NETWORK );
        testCorrectness( graph );
        testSmallInputs();
        testPivotStrategy( graph );
        benchmark( graph );
        System.out.println( "--- Module 4 - Sorting: " + passed
                + " passed, " + failed + " failed ---" );
        return failed;
    }

    // NAME:       generateRecords
    // PURPOSE:    Make n collection records from the graph (see the file
    //             comment).
    // IMPORTS:    graph (Graph), n (int), seed (long)
    // EXPORTS:    CollectionRequest[]
    // ASSERTIONS: Pre: the hub can reach at least one farm
    //             Post: the same seed gives the same records
    public static CollectionRequest[] generateRecords( Graph graph, int n,
            long seed )
    {
        ShortestPaths paths = graph.dijkstra( DataLoader.HUB_ID );
        int[] reachable = new int[graph.nodeCount()];
        int count = 0;
        for ( int i = 0; i < graph.nodeCount(); i++ )
        {
            if ( i != paths.getSource() && paths.reaches( i ) )
            {
                reachable[count] = i;
                count++;
            }
        }
        Random random = new Random( seed );
        CollectionRequest[] records = new CollectionRequest[n];
        for ( int i = 0; i < n; i++ )
        {
            int farm = reachable[random.nextInt( count )];
            double t = Math.round( paths.getMinutes( farm ) * ( 1.0
                    + TRAFFIC_EXTRA * random.nextDouble() ) * ROUND_SCALE )
                    / ROUND_SCALE;
            double f = MIN_TONNES + random.nextInt( TONNE_CHOICES )
                    * TONNE_STEP;
            records[i] = new CollectionRequest( String.format( "C%05d",
                    i + 1 ), graph.idAt( farm ), graph.idAt( farm ), f, t,
                    CollectionScheduler.priority( f, t ), i + 1 );
        }
        return records;
    }

    // NAME:       arrange
    // PURPOSE:    Put the records in an input condition.
    // IMPORTS:    records (CollectionRequest[]), condition (int)
    // EXPORTS:    CollectionRequest[] - a new array
    // ASSERTIONS: Pre: condition is RANDOM, NEARLY_SORTED or REVERSED
    //             Post: the input array is not changed
    public static CollectionRequest[] arrange( CollectionRequest[] records,
            int condition )
    {
        CollectionRequest[] a = Sorts.copy( records );
        if ( condition != RANDOM )
        {
            Sorts.mergeSort( a );
            if ( condition == REVERSED )
            {
                reverse( a );
            }
            else
            {
                displace( a );
            }
        }
        return a;
    }

    // ----------------------------------------------------------
    // Private methods
    // ----------------------------------------------------------

    // NAME:       reverse
    // PURPOSE:    Reverse an array in place.
    // IMPORTS:    a (CollectionRequest[])
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the order is reversed
    private static void reverse( CollectionRequest[] a )
    {
        for ( int i = 0; i < a.length / 2; i++ )
        {
            CollectionRequest temp = a[i];
            a[i] = a[a.length - 1 - i];
            a[a.length - 1 - i] = temp;
        }
    }

    // NAME:       displace
    // PURPOSE:    Swap length / 20 random pairs (fixed seed).
    // IMPORTS:    a (CollectionRequest[])
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: at most 10% of the records have moved
    private static void displace( CollectionRequest[] a )
    {
        Random random = new Random( SEED );
        for ( int k = 0; k < a.length / SWAP_DIVISOR; k++ )
        {
            int i = random.nextInt( a.length );
            int j = random.nextInt( a.length );
            CollectionRequest temp = a[i];
            a[i] = a[j];
            a[j] = temp;
        }
    }

    // NAME:       testCorrectness
    // PURPOSE:    Both sorts must sort every size and condition, lose no
    //             record, and Merge Sort must be stable.
    // IMPORTS:    graph (Graph)
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    private static void testCorrectness( Graph graph )
    {
        System.out.println( "\n--- Correctness (all sizes and conditions) "
                + "---" );
        boolean mergeOk = true;
        boolean quickOk = true;
        boolean firstOk = true;
        boolean keptAll = true;
        boolean stableOk = true;
        for ( int s = 0; s < SIZES.length; s++ )
        {
            CollectionRequest[] base = generateRecords( graph, SIZES[s],
                    SEED );
            for ( int c = 0; c < CONDITIONS.length; c++ )
            {
                CollectionRequest[] in = arrange( base, c );
                CollectionRequest[] m = sortedCopy( in, MERGE );
                mergeOk = mergeOk && Sorts.isSorted( m );
                quickOk = quickOk && Sorts.isSorted( sortedCopy( in,
                        QUICK_MEDIAN ) );
                firstOk = firstOk && Sorts.isSorted( sortedCopy( in,
                        QUICK_FIRST ) );
                keptAll = keptAll && sequenceSum( m ) == sequenceSum( in );
                stableOk = stableOk && ( c != RANDOM
                        || Sorts.isStable( m ) );
            }
        }
        check( "Merge Sort sorts every size and condition", mergeOk );
        check( "Quick Sort (median-of-three) sorts every size and "
                + "condition", quickOk );
        check( "Quick Sort (first pivot) sorts every size and condition",
                firstOk );
        check( "no record is lost or duplicated", keptAll );
        check( "Merge Sort is stable (equal T keep arrival order)",
                stableOk );
        showSample( graph );
    }

    // NAME:       sortedCopy
    // PURPOSE:    A sorted copy of the input, made with one algorithm.
    // IMPORTS:    in (CollectionRequest[]), algorithm (int) MERGE,
    //             QUICK_MEDIAN or QUICK_FIRST
    // EXPORTS:    CollectionRequest[]
    // ASSERTIONS: Pre: none
    //             Post: the input is not changed
    private static CollectionRequest[] sortedCopy( CollectionRequest[] in,
            int algorithm )
    {
        CollectionRequest[] a = Sorts.copy( in );
        if ( algorithm == MERGE )
        {
            Sorts.mergeSort( a );
        }
        else if ( algorithm == QUICK_MEDIAN )
        {
            Sorts.quickSort( a, Sorts.PIVOT_MEDIAN_OF_THREE );
        }
        else
        {
            Sorts.quickSort( a, Sorts.PIVOT_FIRST );
        }
        return a;
    }

    // NAME:       showSample
    // PURPOSE:    Print 8 sorted records, report whether Quick Sort kept the
    //             order of equal keys, and save all 1000 sorted records to a
    //             CSV file.
    // IMPORTS:    graph (Graph)
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: results are printed; the CSV file is written
    private static void showSample( Graph graph )
    {
        final int shown = 8;
        CollectionRequest[] sample = sortedCopy( generateRecords( graph,
                shown, SEED ), MERGE );
        System.out.println( "  sample of " + shown
                + " records sorted by T:" );
        for ( int i = 0; i < sample.length; i++ )
        {
            System.out.println( "    " + sample[i] );
        }
        CollectionRequest[] all = generateRecords( graph,
                SIZES[SIZES.length - 1], SEED );
        System.out.println( "  (Quick Sort keeps the arrival order of "
                + "equal T on " + all.length + " records: "
                + Sorts.isStable( sortedCopy( all, QUICK_MEDIAN ) )
                + " - it is not a stable sort)" );
        writeSortedRecords( sortedCopy( all, MERGE ) );
    }

    // NAME:       writeSortedRecords
    // PURPOSE:    Save sorted records to sample_output/ as a CSV file.
    // IMPORTS:    records (CollectionRequest[])
    // EXPORTS:    none
    // ASSERTIONS: Pre: records are sorted
    //             Post: the file is written (an error is only printed)
    private static void writeSortedRecords( CollectionRequest[] records )
    {
        try ( PrintWriter out = new PrintWriter( SORTED_FILE ) )
        {
            out.println( "RecordID,FarmID,FeedstockTonnes,TransportMinutes,"
                    + "Priority" );
            for ( int i = 0; i < records.length; i++ )
            {
                out.println( records[i].getRequestId() + ","
                        + records[i].getFarmId() + ","
                        + records[i].getFeedstock() + ","
                        + records[i].getMinutes() + ","
                        + String.format( "%.2f", records[i].getPriority() ) );
            }
            System.out.println( "  saved " + records.length
                    + " sorted records to " + SORTED_FILE );
        }
        catch ( IOException e )
        {
            System.out.println( "  could not write " + SORTED_FILE + ": "
                    + e.getMessage() );
        }
    }

    // NAME:       sequenceSum
    // PURPOSE:    Sum of the sequence numbers (to see no record was lost).
    // IMPORTS:    a (CollectionRequest[])
    // EXPORTS:    long
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    private static long sequenceSum( CollectionRequest[] a )
    {
        long sum = 0;
        for ( int i = 0; i < a.length; i++ )
        {
            sum += a[i].getSequence();
        }
        return sum;
    }

    // NAME:       testSmallInputs
    // PURPOSE:    Empty, null and all-equal input.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    private static void testSmallInputs()
    {
        System.out.println( "\n--- Small and special inputs ---" );
        final int equalCount = 200;
        CollectionRequest[] empty = new CollectionRequest[0];
        Sorts.mergeSort( empty );
        Sorts.quickSort( empty, Sorts.PIVOT_MEDIAN_OF_THREE );
        check( "empty array is fine", empty.length == 0 );
        Sorts.mergeSort( null );
        Sorts.quickSort( null, Sorts.PIVOT_FIRST );
        check( "null array is ignored without a crash", true );
        CollectionRequest[] same = new CollectionRequest[equalCount];
        for ( int i = 0; i < same.length; i++ )
        {
            same[i] = new CollectionRequest( "S" + i, "f", "f", 1, 7.0, 1,
                    i + 1 );
        }
        Sorts.quickSort( same, Sorts.PIVOT_MEDIAN_OF_THREE );
        check( equalCount + " records with the same T are handled",
                Sorts.isSorted( same ) );
    }

    // NAME:       testPivotStrategy
    // PURPOSE:    Count comparisons on reversed input to show why the pivot
    //             choice matters.
    // IMPORTS:    graph (Graph)
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    private static void testPivotStrategy( Graph graph )
    {
        System.out.println( "\n--- Pivot strategy on reversed input ---" );
        final int n = SIZES[SIZES.length - 1];
        CollectionRequest[] reversed = arrange( generateRecords( graph, n,
                SEED ), REVERSED );
        sortedCopy( reversed, QUICK_FIRST );
        long first = Sorts.getComparisons();
        sortedCopy( reversed, QUICK_MEDIAN );
        long median = Sorts.getComparisons();
        sortedCopy( reversed, MERGE );
        long merge = Sorts.getComparisons();
        System.out.println( "  comparisons for " + n + " reversed "
                + "records:" );
        System.out.println( "    Quick Sort, first pivot    : " + first );
        System.out.println( "    Quick Sort, median-of-three: " + median );
        System.out.println( "    Merge Sort                 : " + merge );
        check( "first-pivot Quick Sort degrades towards O(n^2)",
                first > 10 * median );
        check( "Merge Sort uses at most n log2 n comparisons",
                merge <= n * ( Math.log( n ) / Math.log( 2 ) ) );
    }

    // NAME:       benchmark
    // PURPOSE:    Time both sorts for every size and condition, print the
    //             table and save it as a CSV file.
    // IMPORTS:    graph (Graph)
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: results are printed and saved
    private static void benchmark( Graph graph )
    {
        System.out.println( "\n--- Benchmark (median of " + TIMED_RUNS
                + " runs, microseconds, seed " + SEED + ") ---" );
        System.out.println( "Records  Condition      Merge Sort  "
                + "Quick (median-of-3)  Quick (first pivot)" );
        warmUp( graph );
        String csv = "Records,Condition,MergeSortMicros,"
                + "QuickMedianOf3Micros,QuickFirstPivotMicros,"
                + "MergeComparisons,QuickMedianOf3Comparisons,"
                + "QuickFirstPivotComparisons\n";
        String counts = "";
        for ( int s = 0; s < BENCH_SIZES.length; s++ )
        {
            CollectionRequest[] base = generateRecords( graph, BENCH_SIZES[s],
                    SEED );
            for ( int c = 0; c < CONDITIONS.length; c++ )
            {
                CollectionRequest[] in = arrange( base, c );
                double[] t = { timeSort( in, MERGE ),
                        timeSort( in, QUICK_MEDIAN ),
                        timeSort( in, QUICK_FIRST ) };
                long[] n = { countComparisons( in, MERGE ),
                        countComparisons( in, QUICK_MEDIAN ),
                        countComparisons( in, QUICK_FIRST ) };
                System.out.printf( "%-8d %-14s %10.1f  %19.1f  %19.1f%n",
                        BENCH_SIZES[s], CONDITIONS[c], t[0], t[1], t[2] );
                counts += String.format( "%-8d %-14s %10d  %19d  %19d%n",
                        BENCH_SIZES[s], CONDITIONS[c], n[0], n[1], n[2] );
                csv += BENCH_SIZES[s] + "," + CONDITIONS[c] + ","
                        + String.format( "%.1f,%.1f,%.1f,%d,%d,%d%n", t[0],
                        t[1], t[2], n[0], n[1], n[2] );
            }
        }
        System.out.println( "\n--- Key comparisons (exact) ---" );
        System.out.println( "Records  Condition      Merge Sort  "
                + "Quick (median-of-3)  Quick (first pivot)" );
        System.out.print( counts );
        writeBenchmark( csv );
        check( "benchmark finished for 5 sizes x 3 conditions", true );
    }

    // NAME:       countComparisons
    // PURPOSE:    Number of key comparisons one algorithm makes on the input
    //             (exact and repeatable, unlike timings).
    // IMPORTS:    input (CollectionRequest[]), algorithm (int)
    // EXPORTS:    long
    // ASSERTIONS: Pre: none
    //             Post: the input is not changed
    private static long countComparisons( CollectionRequest[] input,
            int algorithm )
    {
        sortedCopy( input, algorithm );
        return Sorts.getComparisons();
    }

    // NAME:       writeBenchmark
    // PURPOSE:    Save the benchmark table as a CSV file.
    // IMPORTS:    csv (String)
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the file is written (an error is only printed)
    private static void writeBenchmark( String csv )
    {
        try ( PrintWriter out = new PrintWriter( BENCHMARK_FILE ) )
        {
            out.print( csv );
            System.out.println( "  saved the table to " + BENCHMARK_FILE );
        }
        catch ( IOException e )
        {
            System.out.println( "  could not write " + BENCHMARK_FILE
                    + ": " + e.getMessage() );
        }
    }

    // NAME:       warmUp
    // PURPOSE:    Sort a few times first so the Java JIT compiler has warmed
    //             up and the first rows are not unfairly slow.
    // IMPORTS:    graph (Graph)
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: nothing visible changes
    private static void warmUp( Graph graph )
    {
        CollectionRequest[] in = generateRecords( graph,
                SIZES[SIZES.length - 1], SEED );
        for ( int i = 0; i < WARM_UP_RUNS; i++ )
        {
            timeSort( in, MERGE );
            timeSort( in, QUICK_MEDIAN );
            timeSort( in, QUICK_FIRST );
        }
    }

    // NAME:       timeSort
    // PURPOSE:    Time one algorithm; the array is copied before the timer
    //             starts.
    // IMPORTS:    input (CollectionRequest[]), algorithm (int)
    // EXPORTS:    double - the median of the runs, in microseconds
    // ASSERTIONS: Pre: none
    //             Post: the input is not changed
    private static double timeSort( CollectionRequest[] input,
            int algorithm )
    {
        double[] micros = new double[TIMED_RUNS];
        for ( int run = 0; run < TIMED_RUNS; run++ )
        {
            CollectionRequest[] work = Sorts.copy( input );
            long start = System.nanoTime();
            if ( algorithm == MERGE )
            {
                Sorts.mergeSort( work );
            }
            else
            {
                Sorts.quickSort( work, algorithm == QUICK_MEDIAN
                        ? Sorts.PIVOT_MEDIAN_OF_THREE
                        : Sorts.PIVOT_FIRST );
            }
            micros[run] = ( System.nanoTime() - start ) / NANOS_PER_MICRO;
        }
        return median( micros );
    }

    // NAME:       median
    // PURPOSE:    The middle value (insertion sort, then the middle).
    // IMPORTS:    values (double[])
    // EXPORTS:    double
    // ASSERTIONS: Pre: values is not empty
    //             Post: values is sorted
    private static double median( double[] values )
    {
        for ( int i = 1; i < values.length; i++ )
        {
            double key = values[i];
            int j = i - 1;
            while ( j >= 0 && values[j] > key )
            {
                values[j + 1] = values[j];
                j--;
            }
            values[j + 1] = key;
        }
        return values[values.length / 2];
    }

    // NAME:       check
    // PURPOSE:    Count and print one PASS or FAIL line.
    // IMPORTS:    name (String), ok (boolean)
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the pass or fail counter is one higher
    private static void check( String name, boolean ok )
    {
        if ( ok )
        {
            passed++;
            System.out.println( "  PASS  " + name );
        }
        else
        {
            failed++;
            System.out.println( "  FAIL  " + name );
        }
    }
}
