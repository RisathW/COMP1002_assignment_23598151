// FILE:       TestHarness3.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    Demo and tests for Module 3 (Heap scheduling): 13 valid
//             requests are inserted (heap array printed after each one),
//             every edge case from the brief is rejected cleanly, and the
//             requests are extracted in priority order (heap array printed
//             after each one).
// REFERENCE:  None.
// REQUIRES:   CollectionScheduler.java, MaxHeap.java, CollectionRequest.java,
//             HashTable.java, Graph.java, DataLoader.java
// Last Mod:   29 October 2026

public class TestHarness3
{
    public static final int FAIL_EXIT = 1;
    public static final int REQUEST_ROWS = 25;
    public static final int VALID_REQUESTS = 13;
    public static final String DELETED_FARM = "0bfa4";
    public static final double TOLERANCE = 0.05;

    private static int passed = 0;
    private static int failed = 0;

    // NAME:       main
    // PURPOSE:    Run the demo and tests; exit code 0 when all pass.
    // IMPORTS:    args (String[]) not used
    // EXPORTS:    none
    // ASSERTIONS: Pre: run from the folder that contains data/
    //             Post: results are printed
    public static void main( String[] args )
    {
        System.exit( run() == 0 ? 0 : FAIL_EXIT );
    }

    // NAME:       run
    // PURPOSE:    Run the demo and all checks for Module 3.
    // IMPORTS:    none
    // EXPORTS:    int - number of failed checks
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    public static int run()
    {
        passed = 0;
        failed = 0;
        System.out.println( "=== Module 3 - Heap scheduling ===" );
        FarmRecord[] farms = DataLoader.loadFarms( DataLoader.DATASET );
        HashTable table = DataLoader.buildTable( farms );
        Graph graph = DataLoader.buildGraph( farms, DataLoader.NETWORK );
        CollectionScheduler scheduler = new CollectionScheduler( table,
                graph );
        testPriority();
        testTieBreak();
        testRequests( scheduler, table );
        testExtraction( scheduler );
        testEmptyHeap( scheduler );
        testResubmit( scheduler );
        System.out.println( "--- Module 3 - Heap scheduling: " + passed
                + " passed, " + failed + " failed ---" );
        return failed;
    }

    // NAME:       testPriority
    // PURPOSE:    Check the priority formula P = F / ((T + 30) / 60).
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    private static void testPriority()
    {
        System.out.println( "\n--- Priority formula P = F / ((T + 30) / 60)"
                + " ---" );
        double p = CollectionScheduler.priority( 85, 88.7 );
        System.out.printf( "  F=85 t, T=88.7 min -> P=%.2f%n", p );
        check( "P(85, 88.7) is about 42.96", Math.abs( p - 42.96 )
                < TOLERANCE );
        check( "transport time of zero works: P(10, 0) = 20",
                CollectionScheduler.priority( 10, 0 ) == 20.0 );
        check( "more feedstock gives a higher priority",
                CollectionScheduler.priority( 50, 30 )
                > CollectionScheduler.priority( 20, 30 ) );
        check( "longer travel gives a lower priority",
                CollectionScheduler.priority( 50, 90 )
                < CollectionScheduler.priority( 50, 30 ) );
    }

    // NAME:       testTieBreak
    // PURPOSE:    Equal priorities: more feedstock first, then the earlier
    //             request.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    private static void testTieBreak()
    {
        System.out.println( "\n--- Heap tie-breaking ---" );
        MaxHeap heap = new MaxHeap();
        heap.insert( request( "A", 10, 1 ) );
        heap.insert( request( "B", 20, 2 ) );
        heap.insert( request( "C", 20, 3 ) );
        check( "equal priority: more feedstock first (B)",
                heap.peek().getRequestId().equals( "B" ) );
        heap.extractPriority();
        check( "equal priority and feedstock: earlier first (C)",
                heap.peek().getRequestId().equals( "C" ) );
    }

    // NAME:       request
    // PURPOSE:    A test request with priority 5 and T = 0.
    // IMPORTS:    id (String), feedstock (double), sequence (int)
    // EXPORTS:    CollectionRequest
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    private static CollectionRequest request( String id, double feedstock,
            int sequence )
    {
        return new CollectionRequest( id, "farm" + sequence, "Farm",
                feedstock, 0, 5, sequence );
    }

    // NAME:       testRequests
    // PURPOSE:    Submit every row of collection_requests.csv.
    // IMPORTS:    scheduler (CollectionScheduler), table (HashTable)
    // EXPORTS:    none
    // ASSERTIONS: Pre: the heap is empty
    //             Post: the heap holds the valid requests; results are
    //                   printed
    private static void testRequests( CollectionScheduler scheduler,
            HashTable table )
    {
        System.out.println( "\n--- Submitting the requests in "
                + "data/collection_requests.csv ---" );
        table.delete( DELETED_FARM );
        System.out.println( "(farm " + DELETED_FARM + " was deleted from "
                + "the hash table to test a deleted farm)\n" );
        String[][] requests = DataLoader.loadRequests(
                DataLoader.REQUESTS );
        int accepted = 0;
        boolean alwaysValid = true;
        for ( int i = 0; i < requests.length; i++ )
        {
            String[] r = requests[i];
            if ( scheduler.submit( r[DataLoader.COL_REQUEST_ID],
                    r[DataLoader.COL_REQUEST_FARM],
                    r[DataLoader.COL_REQUEST_TONNES] ) != null )
            {
                accepted++;
            }
            alwaysValid = alwaysValid && scheduler.getHeap().isValidHeap();
            System.out.println();
        }
        check( REQUEST_ROWS + " requests read",
                requests.length == REQUEST_ROWS );
        check( VALID_REQUESTS + " valid requests accepted (10 insertions "
                + "needed)", accepted == VALID_REQUESTS
                && scheduler.getHeap().size() == VALID_REQUESTS );
        check( "12 edge-case requests rejected without a crash",
                requests.length - accepted == REQUEST_ROWS
                - VALID_REQUESTS );
        check( "heap property held after every insertion", alwaysValid );
        System.out.println( "Heap as a tree:" );
        System.out.print( scheduler.getHeap().toTreeString() );
    }

    // NAME:       testExtraction
    // PURPOSE:    Extract every request: they must come out highest priority
    //             first.
    // IMPORTS:    scheduler (CollectionScheduler)
    // EXPORTS:    none
    // ASSERTIONS: Pre: the heap holds the valid requests
    //             Post: the heap is empty; results are printed
    private static void testExtraction( CollectionScheduler scheduler )
    {
        System.out.println( "\n--- Extraction (collection order) ---" );
        scheduler.peek();
        double last = Double.POSITIVE_INFINITY;
        boolean descending = true;
        boolean alwaysValid = true;
        int extracted = 0;
        CollectionRequest r = scheduler.extractPriority();
        while ( r != null )
        {
            extracted++;
            System.out.println( "  collection #" + extracted + ": "
                    + r.getRequestId() + " P=" + String.format( "%.2f",
                            r.getPriority() ) );
            descending = descending && r.getPriority() <= last;
            last = r.getPriority();
            alwaysValid = alwaysValid && scheduler.getHeap().isValidHeap();
            r = scheduler.extractPriority();
        }
        check( "all " + VALID_REQUESTS + " requests extracted (5 needed)",
                extracted == VALID_REQUESTS );
        check( "priorities come out highest first", descending );
        check( "heap property held after every extraction", alwaysValid );
    }

    // NAME:       testEmptyHeap
    // PURPOSE:    Peek and extract on an empty heap are safe.
    // IMPORTS:    scheduler (CollectionScheduler)
    // EXPORTS:    none
    // ASSERTIONS: Pre: the heap is empty
    //             Post: results are printed
    private static void testEmptyHeap( CollectionScheduler scheduler )
    {
        System.out.println( "\n--- Empty heap ---" );
        check( "peek on an empty heap returns null",
                scheduler.peek() == null );
        check( "extract on an empty heap returns null",
                scheduler.extractPriority() == null );
    }

    // NAME:       testResubmit
    // PURPOSE:    A farm can be requested again once it was collected.
    // IMPORTS:    scheduler (CollectionScheduler)
    // EXPORTS:    none
    // ASSERTIONS: Pre: the heap is empty
    //             Post: the heap holds one request; results are printed
    private static void testResubmit( CollectionScheduler scheduler )
    {
        System.out.println( "\n--- Re-request after collection ---" );
        check( "a farm can be requested again once collected",
                scheduler.submit( "R100", "c81cd", "50" ) != null );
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
