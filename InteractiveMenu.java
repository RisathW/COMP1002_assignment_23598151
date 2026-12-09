// FILE:       InteractiveMenu.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    Interactive menu for the Biogas Feedstock Collection Network.
// REFERENCE:  None.
// REQUIRES:   Graph.java, HashTable.java, FarmRecord.java, MaxHeap.java,
//             CollectionScheduler.java, CollectionRequest.java, Sorts.java,
//             DataLoader.java, TestHarness1.java to TestHarness4.java
// Last Mod:   21 October 2026

import java.util.Scanner;

public class InteractiveMenu
{
    public static final String BACK = "0";
    public static final String UNKNOWN = "  Unknown option.";
    public static final int SHOWN_RECORDS = 10;
    public static final int MAX_RECORDS = 5000;
    public static final double NANOS_PER_MICRO = 1000.0;

    private Scanner keyboard;
    private HashTable table;
    private Graph graph;
    private CollectionScheduler scheduler;

    // NAME:       InteractiveMenu (constructor)
    // PURPOSE:    Prepare the keyboard reader and load the data.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: data/ files exist
    //             Post: the three structures are loaded
    public InteractiveMenu()
    {
        keyboard = new Scanner( System.in );
        load();
    }

    // NAME:       main
    // PURPOSE:    Start the menu.
    // IMPORTS:    args (String[]) not used
    // EXPORTS:    none
    // ASSERTIONS: Pre: run from the folder that contains data/
    //             Post: the program ends when the user chooses Exit
    public static void main( String[] args )
    {
        new InteractiveMenu().run();
    }

    // NAME:       run
    // PURPOSE:    The main menu loop.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: returns when the user chooses 0
    public void run()
    {
        boolean running = true;
        while ( running )
        {
            printMainMenu();
            switch ( ask( "Choice" ) )
            {
                case "1":
                    graphMenu();
                    break;
                case "2":
                    hashMenu();
                    break;
                case "3":
                    heapMenu();
                    break;
                case "4":
                    sortMenu();
                    break;
                case "5":
                    runAll();
                    break;
                case "6":
                    load();
                    break;
                case BACK:
                    running = false;
                    break;
                default:
                    System.out.println( UNKNOWN );
                    break;
            }
        }
        System.out.println( "Goodbye." );
    }

    // ----------------------------------------------------------
    // Private methods - main menu
    // ----------------------------------------------------------

    // NAME:       load
    // PURPOSE:    (Re)load the farms, the hash table, the graph and the
    //             scheduler from the files in data/.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: every change made through the menu is undone
    private void load()
    {
        FarmRecord[] farms = DataLoader.loadFarms( DataLoader.DATASET );
        table = DataLoader.buildTable( farms );
        graph = DataLoader.buildGraph( farms, DataLoader.NETWORK );
        scheduler = new CollectionScheduler( table, graph );
        System.out.println( "Loaded " + table.size() + " farms into the "
                + "hash table and a network of " + graph.nodeCount()
                + " locations with " + graph.edgeCount()
                + " connections." );
    }

    // NAME:       printMainMenu
    // PURPOSE:    Show the main menu.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the menu is printed
    private void printMainMenu()
    {
        System.out.println( "\n=========== Biogas Feedstock Collection "
                + "Network ===========" );
        System.out.println( " 1  Module 1 - Graph (farm transport "
                + "network)" );
        System.out.println( " 2  Module 2 - Hash table (farm lookup)" );
        System.out.println( " 3  Module 3 - Heap (collection scheduling)" );
        System.out.println( " 4  Module 4 - Sorting (collection records)" );
        System.out.println( " 5  Run ALL demos and tests" );
        System.out.println( " 6  Reload data (undo changes)" );
        System.out.println( " 0  Exit" );
    }

    // NAME:       runAll
    // PURPOSE:    Run the demo and tests of all four modules.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    private void runAll()
    {
        int failures = TestHarness1.run() + TestHarness2.run()
                + TestHarness3.run() + TestHarness4.run();
        System.out.println( "\n" + ( failures == 0 ? "ALL TESTS PASSED"
                : failures + " TEST(S) FAILED" ) );
    }

    // ----------------------------------------------------------
    // Private methods - Module 1 (Graph)
    // ----------------------------------------------------------

    // NAME:       printGraphMenu
    // PURPOSE:    Show the Module 1 menu.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the menu is printed
    private void printGraphMenu()
    {
        System.out.println( "\n=========== Module 1 - Graph (hub ID = "
                + DataLoader.HUB_ID + ") ===========" );
        System.out.println( " 1  Show adjacency list" );
        System.out.println( " 2  BFS from a location" );
        System.out.println( " 3  DFS cycle detection" );
        System.out.println( " 4  Shortest path (Dijkstra)" );
        System.out.println( " 5  Add connection" );
        System.out.println( " 6  Full demo" );
        System.out.println( " 0  Back" );
    }

    // NAME:       graphMenu
    // PURPOSE:    The Module 1 menu loop.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: returns when the user chooses 0
    private void graphMenu()
    {
        boolean inMenu = true;
        while ( inMenu )
        {
            printGraphMenu();
            switch ( ask( "Choice" ) )
            {
                case "1":
                    System.out.print( graph );
                    break;
                case "2":
                    System.out.print( graph.bfsToString( askOr(
                            "Source location", DataLoader.HUB_ID ) ) );
                    break;
                case "3":
                    System.out.print( graph.cycleToString( askOr(
                            "Source location", DataLoader.HUB_ID ) ) );
                    break;
                case "4":
                    shortestPath();
                    break;
                case "5":
                    addConnection();
                    break;
                case "6":
                    TestHarness1.run();
                    break;
                case BACK:
                    inMenu = false;
                    break;
                default:
                    System.out.println( UNKNOWN );
                    break;
            }
        }
    }

    // NAME:       shortestPath
    // PURPOSE:    Ask for two locations and print the Dijkstra result.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the result is printed
    private void shortestPath()
    {
        String from = askOr( "From", DataLoader.HUB_ID );
        String to = ask( "To" );
        System.out.print( graph.shortestPathToString( from, to ) );
    }

    // NAME:       addConnection
    // PURPOSE:    Ask for a new road and add it to the graph.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the road is added when it is valid
    private void addConnection()
    {
        String a = ask( "From" );
        String b = ask( "To" );
        double minutes = askNumber( "Transport time (minutes)" );
        int result = graph.addEdge( a, b, minutes );
        System.out.println( "  addEdge -> " + Graph.describe( result ) );
        scheduler.refreshRoutes();
    }

    // ----------------------------------------------------------
    // Private methods - Module 2 (Hash table)
    // ----------------------------------------------------------

    // NAME:       printHashMenu
    // PURPOSE:    Show the Module 2 menu with the table statistics.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the menu is printed
    private void printHashMenu()
    {
        System.out.println( "\n=========== Module 2 - Hash table "
                + "(farm lookup) ===========" );
        System.out.println( " [" + table.statistics() + "]" );
        System.out.println( " 1  Search FarmID" );
        System.out.println( " 2  Insert farm" );
        System.out.println( " 3  Delete FarmID" );
        System.out.println( " 4  Show bucket of a FarmID" );
        System.out.println( " 5  List all FarmIDs" );
        System.out.println( " 6  Full demo" );
        System.out.println( " 0  Back" );
    }

    // NAME:       hashMenu
    // PURPOSE:    The Module 2 menu loop.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: returns when the user chooses 0
    private void hashMenu()
    {
        boolean inMenu = true;
        while ( inMenu )
        {
            printHashMenu();
            switch ( ask( "Choice" ) )
            {
                case "1":
                    searchFarm();
                    break;
                case "2":
                    insertFarm();
                    break;
                case "3":
                    deleteFarm();
                    break;
                case "4":
                    showBucket();
                    break;
                case "5":
                    listFarms();
                    break;
                case "6":
                    TestHarness2.run();
                    break;
                case BACK:
                    inMenu = false;
                    break;
                default:
                    System.out.println( UNKNOWN );
                    break;
            }
        }
    }

    // NAME:       searchFarm
    // PURPOSE:    Ask for a FarmID and show the farm, or a not-found message.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the result is printed
    private void searchFarm()
    {
        String id = ask( "FarmID" );
        FarmRecord found = table.search( id );
        if ( found == null )
        {
            System.out.println( "  Not found: no farm with FarmID '" + id
                    + "'." );
        }
        else
        {
            System.out.println( found.toDetailedString() );
        }
    }

    // NAME:       insertFarm
    // PURPOSE:    Ask for a new farm and insert it.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the farm is stored when it is valid and new
    private void insertFarm()
    {
        try
        {
            FarmRecord record = new FarmRecord( ask( "FarmID" ),
                    ask( "Name" ), ask( "Species" ), ask( "Latitude" ),
                    ask( "Longitude" ) );
            if ( table.insert( record ) )
            {
                graph.addNode( record.getFarmId() );
                System.out.println( "  Inserted " + record.getFarmId()
                        + " (added to the network as an isolated "
                        + "location)." );
            }
            else
            {
                System.out.println( "  Rejected: FarmID "
                        + record.getFarmId() + " already exists." );
            }
        }
        catch ( IllegalArgumentException e )
        {
            System.out.println( "  Invalid farm: " + e.getMessage() );
        }
    }

    // NAME:       deleteFarm
    // PURPOSE:    Ask for a FarmID and delete it from the hash table.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the farm is gone when it existed
    private void deleteFarm()
    {
        String id = ask( "FarmID to delete" );
        if ( table.delete( id ) )
        {
            System.out.println( "  Deleted " + id );
        }
        else
        {
            System.out.println( "  Cannot delete: FarmID '" + id
                    + "' is not in the table." );
        }
    }

    // NAME:       showBucket
    // PURPOSE:    Show the hash value and the chain of a FarmID.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the result is printed
    private void showBucket()
    {
        String id = ask( "FarmID" );
        int bucket = table.hash( id );
        System.out.println( "  hash('" + id + "') = " + bucket );
        System.out.println( "  " + table.chainToString( bucket ) );
    }

    // NAME:       listFarms
    // PURPOSE:    Print every stored farm.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the farms are printed
    private void listFarms()
    {
        FarmRecord[] all = table.allRecords();
        for ( int i = 0; i < all.length; i++ )
        {
            System.out.println( "  " + all[i] );
        }
        System.out.println( "  (" + all.length + " farms)" );
    }

    // ----------------------------------------------------------
    // Private methods - Module 3 (Heap)
    // ----------------------------------------------------------

    // NAME:       printHeapMenu
    // PURPOSE:    Show the Module 3 menu.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the menu is printed
    private void printHeapMenu()
    {
        System.out.println( "\n=========== Module 3 - Heap "
                + "(collection scheduling) ===========" );
        System.out.println( " [" + scheduler.getHeap().size()
                + " pending request(s)]" );
        System.out.println( " 1  Submit request" );
        System.out.println( " 2  Load requests from CSV" );
        System.out.println( " 3  peek()" );
        System.out.println( " 4  extract_priority()" );
        System.out.println( " 5  Show heap (array + tree)" );
        System.out.println( " 6  Full demo" );
        System.out.println( " 0  Back" );
    }

    // NAME:       heapMenu
    // PURPOSE:    The Module 3 menu loop.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: returns when the user chooses 0
    private void heapMenu()
    {
        boolean inMenu = true;
        while ( inMenu )
        {
            printHeapMenu();
            switch ( ask( "Choice" ) )
            {
                case "1":
                    submitRequest();
                    break;
                case "2":
                    loadRequests();
                    break;
                case "3":
                    scheduler.peek();
                    break;
                case "4":
                    scheduler.extractPriority();
                    break;
                case "5":
                    System.out.println( "  "
                            + scheduler.getHeap().toArrayString() );
                    System.out.print( scheduler.getHeap().toTreeString() );
                    break;
                case "6":
                    TestHarness3.run();
                    break;
                case BACK:
                    inMenu = false;
                    break;
                default:
                    System.out.println( UNKNOWN );
                    break;
            }
        }
    }

    // NAME:       submitRequest
    // PURPOSE:    Ask for one request and submit it to the scheduler.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the request is in the heap when it is valid
    private void submitRequest()
    {
        String requestId = ask( "RequestID" );
        String farmId = ask( "FarmID" );
        String tonnes = ask( "Estimated feedstock (tonnes)" );
        scheduler.submit( requestId, farmId, tonnes );
    }

    // NAME:       loadRequests
    // PURPOSE:    Submit every request in data/collection_requests.csv.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the valid requests are in the heap
    private void loadRequests()
    {
        String[][] requests = DataLoader.loadRequests(
                DataLoader.REQUESTS );
        int accepted = 0;
        for ( int i = 0; i < requests.length; i++ )
        {
            String[] r = requests[i];
            if ( scheduler.submit( r[DataLoader.COL_REQUEST_ID],
                    r[DataLoader.COL_REQUEST_FARM],
                    r[DataLoader.COL_REQUEST_TONNES] ) != null )
            {
                accepted++;
            }
        }
        System.out.println( "  accepted " + accepted + " of "
                + requests.length + " request(s)" );
    }

    // ----------------------------------------------------------
    // Private methods - Module 4 (Sorting)
    // ----------------------------------------------------------

    // NAME:       sortMenu
    // PURPOSE:    The Module 4 menu loop.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: returns when the user chooses 0
    private void sortMenu()
    {
        boolean inMenu = true;
        while ( inMenu )
        {
            System.out.println( "\n=========== Module 4 - Sorting "
                    + "(collection records) ===========" );
            System.out.println( " 1  Sort N generated records "
                    + "(choose algorithm and input condition)" );
            System.out.println( " 2  Full correctness demo + benchmark" );
            System.out.println( " 0  Back" );
            switch ( ask( "Choice" ) )
            {
                case "1":
                    sortGenerated();
                    break;
                case "2":
                    TestHarness4.run();
                    break;
                case BACK:
                    inMenu = false;
                    break;
                default:
                    System.out.println( UNKNOWN );
                    break;
            }
        }
    }

    // NAME:       sortGenerated
    // PURPOSE:    Generate N records, sort them and show the result.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the result is printed
    private void sortGenerated()
    {
        int n = ( int ) askNumber( "How many records (1 - " + MAX_RECORDS
                + ")" );
        int condition = ( int ) askNumber( "Input: 1 random, 2 nearly "
                + "sorted, 3 reversed" ) - 1;
        int algorithm = ( int ) askNumber( "Algorithm: 1 Merge Sort, "
                + "2 Quick Sort (median-of-3), 3 Quick Sort (first "
                + "pivot)" ) - 1;
        if ( n < 1 || n > MAX_RECORDS || condition < TestHarness4.RANDOM
                || condition > TestHarness4.REVERSED
                || algorithm < TestHarness4.MERGE
                || algorithm > TestHarness4.QUICK_FIRST )
        {
            System.out.println( "  Invalid choice." );
        }
        else
        {
            sortAndShow( TestHarness4.arrange( TestHarness4.generateRecords(
                    graph, n, TestHarness4.SEED ), condition ), algorithm );
        }
    }

    // NAME:       sortAndShow
    // PURPOSE:    Sort the records, time it and print the first ones.
    // IMPORTS:    data (CollectionRequest[]), algorithm (int) 0 Merge Sort, 1
    //             Quick Sort median-of-3, 2 Quick Sort first pivot
    // EXPORTS:    none
    // ASSERTIONS: Pre: data is not null
    //             Post: data is sorted; the result is printed
    private void sortAndShow( CollectionRequest[] data, int algorithm )
    {
        long start = System.nanoTime();
        if ( algorithm == TestHarness4.MERGE )
        {
            Sorts.mergeSort( data );
        }
        else
        {
            Sorts.quickSort( data, algorithm == TestHarness4.QUICK_MEDIAN
                    ? Sorts.PIVOT_MEDIAN_OF_THREE : Sorts.PIVOT_FIRST );
        }
        double micros = ( System.nanoTime() - start ) / NANOS_PER_MICRO;
        for ( int i = 0; i < Math.min( SHOWN_RECORDS, data.length ); i++ )
        {
            System.out.println( "  " + data[i] );
        }
        System.out.println( "  sorted correctly: " + Sorts.isSorted( data )
                + ", " + Sorts.getComparisons() + " comparisons, "
                + String.format( "%.1f", micros ) + " microseconds" );
    }

    // ----------------------------------------------------------
    // Private methods - keyboard helpers
    // ----------------------------------------------------------

    // NAME:       ask
    // PURPOSE:    Print a prompt and read one line.
    // IMPORTS:    prompt (String)
    // EXPORTS:    String - the trimmed line; BACK at the end of input
    // ASSERTIONS: Pre: none
    //             Post: one line has been read
    private String ask( String prompt )
    {
        String line = BACK;
        System.out.print( prompt + ": " );
        if ( keyboard.hasNextLine() )
        {
            line = keyboard.nextLine().trim();
        }
        else
        {
            System.out.println();
        }
        return line;
    }

    // NAME:       askOr
    // PURPOSE:    Like ask(), but an empty answer gives a default.
    // IMPORTS:    prompt (String), fallback (String)
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: one line has been read
    private String askOr( String prompt, String fallback )
    {
        String answer = ask( prompt + " [" + fallback + "]" );
        return answer.isEmpty() ? fallback : answer;
    }

    // NAME:       askNumber
    // PURPOSE:    Read a number.
    // IMPORTS:    prompt (String)
    // EXPORTS:    double
    // ASSERTIONS: Pre: none
    //             Post: one line has been read
    private double askNumber( String prompt )
    {
        double value;
        try
        {
            value = Double.parseDouble( ask( prompt ) );
        }
        catch ( NumberFormatException e )
        {
            System.out.println( "  That is not a number." );
            value = Double.NaN;
        }
        return value;
    }
}
