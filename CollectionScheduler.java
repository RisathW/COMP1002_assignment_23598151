// FILE:       CollectionScheduler.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    Module 3 - joins the other modules.
// REFERENCE:  Lecture 8 (Heaps).
// REQUIRES:   MaxHeap.java, CollectionRequest.java, HashTable.java,
//             FarmRecord.java, Graph.java, ShortestPaths.java
// Last Mod:   17 October 2026

public class CollectionScheduler
{
    public static final String HUB_ID = "HUB";
    public static final double LOADING_MINUTES = 30.0;
    public static final double MINUTES_PER_HOUR = 60.0;
    public static final double MAX_FEEDSTOCK = 200.0;

    private HashTable farms;
    private Graph graph;
    private MaxHeap heap;
    private ShortestPaths hubPaths;
    private int sequence;
    private boolean verbose;

    // NAME:       CollectionScheduler (constructor)
    // PURPOSE:    Create a scheduler with an empty heap.
    // IMPORTS:    farms (HashTable), graph (Graph)
    // EXPORTS:    none
    // ASSERTIONS: Pre: farms and graph are not null
    //             Post: the heap is empty and messages are printed
    public CollectionScheduler( HashTable farms, Graph graph )
    {
        this.farms = farms;
        this.graph = graph;
        this.heap = new MaxHeap();
        this.hubPaths = null;
        this.sequence = 0;
        this.verbose = true;
    }

    // NAME:       getHeap
    // PURPOSE:    The heap (used to print it).
    // IMPORTS:    none
    // EXPORTS:    MaxHeap
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public MaxHeap getHeap()
    {
        return heap;
    }

    // NAME:       setVerbose
    // PURPOSE:    Switch the log messages on or off.
    // IMPORTS:    verbose (boolean)
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the setting is stored
    public void setVerbose( boolean verbose )
    {
        this.verbose = verbose;
    }

    // NAME:       priority
    // PURPOSE:    P = F / ((T + 30) / 60).
    // IMPORTS:    feedstock (double) tonnes, minutes (double) T
    // EXPORTS:    double, tonnes per truck-hour
    // ASSERTIONS: Pre: feedstock > 0, minutes >= 0
    //             Post: nothing changes
    public static double priority( double feedstock, double minutes )
    {
        return feedstock / ( ( minutes + LOADING_MINUTES )
                / MINUTES_PER_HOUR );
    }

    // NAME:       refreshRoutes
    // PURPOSE:    Forget the saved routes (call after the graph changes).
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the next request recalculates the routes
    public void refreshRoutes()
    {
        hubPaths = null;
    }

    // NAME:       submit
    // PURPOSE:    Validate a request and, if it is fine, add it to the heap.
    // IMPORTS:    requestId (String), farmId (String), feedstockText (String)
    //             tonnes as typed
    // EXPORTS:    CollectionRequest - the request added, or null when it was
    //             rejected
    // ASSERTIONS: Pre: none
    //             Post: the heap has one more request only when one is
    //                   returned
    public CollectionRequest submit( String requestId, String farmId,
            String feedstockText )
    {
        CollectionRequest added = null;
        log( "REQUEST " + requestId + "  FarmID='" + farmId + "'  F='"
                + feedstockText + "'" );
        try
        {
            added = process( requestId, farmId, feedstockText );
        }
        catch ( IllegalArgumentException e )
        {
            log( "  REJECTED: " + e.getMessage() );
        }
        return added;
    }

    // NAME:       peek
    // PURPOSE:    Show the next request to collect, without removing it.
    // IMPORTS:    none
    // EXPORTS:    CollectionRequest (null when the heap is empty)
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public CollectionRequest peek()
    {
        CollectionRequest top = heap.peek();
        if ( top == null )
        {
            log( "PEEK    heap is empty - no requests waiting" );
        }
        else
        {
            log( "PEEK    next collection: " + top );
        }
        return top;
    }

    // NAME:       extractPriority
    // PURPOSE:    Remove the next request to collect and print the heap.
    // IMPORTS:    none
    // EXPORTS:    CollectionRequest (null when the heap is empty)
    // ASSERTIONS: Pre: none
    //             Post: the request is removed and the heap property holds
    public CollectionRequest extractPriority()
    {
        CollectionRequest top = heap.extractPriority();
        if ( top == null )
        {
            log( "EXTRACT heap is empty - nothing to collect" );
        }
        else
        {
            log( "EXTRACT " + top );
            log( "  heap after extraction (percolate down):" );
            log( "    " + heap.toArrayString() );
        }
        return top;
    }

    // ----------------------------------------------------------
    // Private methods
    // ----------------------------------------------------------

    // NAME:       process
    // PURPOSE:    Do all the checks, calculate P and insert the request.
    // IMPORTS:    requestId, farmId, feedstockText (all String)
    // EXPORTS:    CollectionRequest
    // ASSERTIONS: Pre: none
    //             Post: the request is in the heap
    private CollectionRequest process( String requestId, String farmId,
            String feedstockText )
    {
        String reqId = checkRequestId( requestId );
        String id = FarmRecord.checkId( farmId );
        double feedstock = parseFeedstock( feedstockText );
        checkNotPending( id );
        FarmRecord farm = findFarm( id );                      // Module 2
        double minutes = routeMinutes( id );                   // Module 1
        double p = priority( feedstock, minutes );
        log( String.format( "  Dijkstra   : T = %.1f min", minutes ) );
        log( String.format( "  priority   : P = %.1f / ((%.1f + %.0f) / "
                + "60) = %.2f", feedstock, minutes, LOADING_MINUTES, p ) );
        sequence++;
        CollectionRequest request = new CollectionRequest( reqId, id,
                farm.getName(), feedstock, minutes, p, sequence );
        heap.insert( request );                                // Module 3
        log( "  ACCEPTED -> heap insert (percolate up). Heap array:" );
        log( "    " + heap.toArrayString() );
        return request;
    }

    // NAME:       checkRequestId
    // PURPOSE:    The RequestID must be present and not already waiting.
    // IMPORTS:    requestId (String)
    // EXPORTS:    String - the trimmed id
    // ASSERTIONS: Pre: none
    //             Post: the id is usable, or an exception was thrown
    private String checkRequestId( String requestId )
    {
        if ( requestId == null || requestId.trim().isEmpty() )
        {
            throw new IllegalArgumentException( "RequestID is missing" );
        }
        if ( heap.findById( requestId.trim() ) != null )
        {
            throw new IllegalArgumentException( "duplicate RequestID "
                    + requestId.trim() );
        }
        return requestId.trim();
    }

    // NAME:       checkNotPending
    // PURPOSE:    A farm may only have one waiting request.
    // IMPORTS:    farmId (String)
    // EXPORTS:    none
    // ASSERTIONS: Pre: farmId is a valid id
    //             Post: the farm has no waiting request, or an exception was
    //                   thrown
    private void checkNotPending( String farmId )
    {
        CollectionRequest waiting = heap.findByFarm( farmId );
        if ( waiting != null )
        {
            throw new IllegalArgumentException( "duplicate - farm "
                    + farmId + " already has pending request "
                    + waiting.getRequestId() );
        }
    }

    // NAME:       parseFeedstock
    // PURPOSE:    Convert typed feedstock to a number between 0 (not
    //             included) and MAX_FEEDSTOCK.
    // IMPORTS:    text (String)
    // EXPORTS:    double
    // ASSERTIONS: Pre: none
    //             Post: a valid number, or an exception was thrown
    private double parseFeedstock( String text )
    {
        double value;
        try
        {
            value = Double.parseDouble( text.trim() );
        }
        catch ( NumberFormatException | NullPointerException e )
        {
            throw new IllegalArgumentException( "EstimatedFeedstock '"
                    + text + "' is not a number" );
        }
        if ( Double.isNaN( value ) || value <= 0.0 )
        {
            throw new IllegalArgumentException( "EstimatedFeedstock must "
                    + "be greater than 0 (got " + text.trim() + ")" );
        }
        if ( value > MAX_FEEDSTOCK )
        {
            throw new IllegalArgumentException( "EstimatedFeedstock "
                    + text.trim() + " t is above the limit of "
                    + MAX_FEEDSTOCK + " t" );
        }
        return value;
    }

    // NAME:       findFarm
    // PURPOSE:    Get the farm record from the hash table (Module 2).
    // IMPORTS:    farmId (String)
    // EXPORTS:    FarmRecord
    // ASSERTIONS: Pre: farmId is a valid id
    //             Post: the record, or an exception was thrown
    private FarmRecord findFarm( String farmId )
    {
        FarmRecord farm = farms.search( farmId );
        if ( farm == null )
        {
            throw new IllegalArgumentException( "farm " + farmId + " is "
                    + "not in the hash table (missing or deleted record)" );
        }
        log( "  hash table : found " + farm.getFarmId() + " = "
                + farm.getName() + " (" + farm.getSpecies() + ")" );
        return farm;
    }

    // NAME:       routeMinutes
    // PURPOSE:    Shortest travel time from the hub to a farm, using Dijkstra
    //             (Module 1).
    // IMPORTS:    farmId (String)
    // EXPORTS:    double (minutes)
    // ASSERTIONS: Pre: farmId is a valid id
    //             Post: the time, or an exception was thrown
    private double routeMinutes( String farmId )
    {
        int location = graph.nodeIndex( farmId );
        if ( location == Graph.NOT_FOUND )
        {
            throw new IllegalArgumentException( "farm " + farmId
                    + " is not a location in the network" );
        }
        if ( hubPaths == null )
        {
            hubPaths = graph.dijkstra( HUB_ID );
        }
        if ( hubPaths == null || !hubPaths.reaches( location ) )
        {
            throw new IllegalArgumentException( "NO ROUTE - farm "
                    + farmId + " is not connected to the hub; a valid "
                    + "collection route cannot currently be calculated" );
        }
        return hubPaths.getMinutes( location );
    }

    // NAME:       log
    // PURPOSE:    Print a message when verbose is on.
    // IMPORTS:    message (String)
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the message is printed when verbose
    private void log( String message )
    {
        if ( verbose )
        {
            System.out.println( message );
        }
    }
}
