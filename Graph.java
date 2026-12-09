// FILE:       Graph.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    Module 1 - weighted, undirected graph stored as an adjacency
//             list (each location has a linked list of Edge objects).
// REFERENCE:  Lecture 6 (Graphs), Prac 06; Cormen, Leiserson, Rivest and
//             Stein, Introduction to Algorithms, 4th ed. (BFS, DFS and
//             Dijkstra chapters).
// REQUIRES:   Edge.java, ShortestPaths.java
// Last Mod:   27 October 2026

public class Graph
{
    // results of addNode / addEdge
    public static final int OK = 0;
    public static final int DUPLICATE = 1;
    public static final int INVALID = 2;
    public static final int UNKNOWN_LOCATION = 3;
    public static final int SELF_LOOP = 4;
    public static final int BAD_WEIGHT = 5;

    public static final int NOT_FOUND = -1;
    public static final int NOT_REACHED = -1;
    public static final int FIRST_LEVEL = 0;
    public static final int START_CAPACITY = 16;
    public static final int GROWTH_FACTOR = 2;
    public static final int MIN_CYCLE_NODES = 3;

    private static final int UNSEEN = 0;           // DFS colours
    private static final int ON_PATH = 1;
    private static final int DONE = 2;

    private String[] ids;
    private Edge[] adjacency;
    private int nodeCount;
    private int edgeCount;

    private int[] colour;                // used only while a DFS runs
    private int[] parent;
    private int[] cycleFound;

    // NAME:       Graph (constructor)
    // PURPOSE:    Create an empty graph.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the graph has 0 locations and 0 edges
    public Graph()
    {
        ids = new String[START_CAPACITY];
        adjacency = new Edge[START_CAPACITY];
        nodeCount = 0;
        edgeCount = 0;
    }

    // NAME:       addNode
    // PURPOSE:    Add a location (grows the arrays when full).
    // IMPORTS:    id (String)
    // EXPORTS:    int - OK, DUPLICATE or INVALID
    // ASSERTIONS: Pre: none
    //             Post: the location exists once when OK is returned
    public int addNode( String id )
    {
        int result = OK;
        if ( id == null || id.trim().isEmpty() )
        {
            result = INVALID;
        }
        else if ( nodeIndex( id ) != NOT_FOUND )
        {
            result = DUPLICATE;
        }
        else
        {
            if ( nodeCount == ids.length )
            {
                grow();
            }
            ids[nodeCount] = id.trim();
            adjacency[nodeCount] = null;
            nodeCount++;
        }
        return result;
    }

    // NAME:       addEdge
    // PURPOSE:    Add an undirected edge: it is stored in both lists.
    // IMPORTS:    idA (String), idB (String), minutes (double)
    // EXPORTS:    int - OK, DUPLICATE, UNKNOWN_LOCATION, SELF_LOOP or
    //             BAD_WEIGHT
    // ASSERTIONS: Pre: none
    //             Post: the edge is in both lists when OK is returned
    public int addEdge( String idA, String idB, double minutes )
    {
        int result = OK;
        int a = nodeIndex( idA );
        int b = nodeIndex( idB );
        if ( a == NOT_FOUND || b == NOT_FOUND )
        {
            result = UNKNOWN_LOCATION;
        }
        else if ( a == b )
        {
            result = SELF_LOOP;
        }
        else if ( !( minutes > 0.0 ) || Double.isInfinite( minutes ) )
        {
            result = BAD_WEIGHT;
        }
        else if ( findEdge( a, b ) != null )
        {
            result = DUPLICATE;
        }
        else
        {
            adjacency[a] = new Edge( b, minutes, adjacency[a] );
            adjacency[b] = new Edge( a, minutes, adjacency[b] );
            edgeCount++;
        }
        return result;
    }

    // NAME:       describe
    // PURPOSE:    Plain-English text for an addNode / addEdge result.
    // IMPORTS:    code (int)
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: text is returned
    public static String describe( int code )
    {
        String text;
        switch ( code )
        {
            case OK:
                text = "added";
                break;
            case DUPLICATE:
                text = "rejected: already exists";
                break;
            case INVALID:
                text = "rejected: invalid id";
                break;
            case UNKNOWN_LOCATION:
                text = "rejected: unknown location";
                break;
            case SELF_LOOP:
                text = "rejected: a location cannot connect to itself";
                break;
            case BAD_WEIGHT:
                text = "rejected: time must be a positive number";
                break;
            default:
                text = "rejected";
                break;
        }
        return text;
    }

    // NAME:       nodeIndex
    // PURPOSE:    Position of a location.
    // IMPORTS:    id (String)
    // EXPORTS:    int (NOT_FOUND when there is no such location)
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public int nodeIndex( String id )
    {
        int found = NOT_FOUND;
        if ( id != null )
        {
            for ( int i = 0; i < nodeCount && found == NOT_FOUND; i++ )
            {
                if ( ids[i].equals( id.trim() ) )
                {
                    found = i;
                }
            }
        }
        return found;
    }

    // NAME:       edgeWeight
    // PURPOSE:    Travel time of the edge between two locations.
    // IMPORTS:    idA (String), idB (String)
    // EXPORTS:    double (-1 when there is no such edge)
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public double edgeWeight( String idA, String idB )
    {
        double weight = NOT_FOUND;
        int a = nodeIndex( idA );
        int b = nodeIndex( idB );
        if ( a != NOT_FOUND && b != NOT_FOUND )
        {
            Edge e = findEdge( a, b );
            if ( e != null )
            {
                weight = e.getMinutes();
            }
        }
        return weight;
    }

    // NAME:       nodeCount
    // PURPOSE:    Number of locations.
    // IMPORTS:    none
    // EXPORTS:    int
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public int nodeCount()
    {
        return nodeCount;
    }

    // NAME:       edgeCount
    // PURPOSE:    Number of undirected edges.
    // IMPORTS:    none
    // EXPORTS:    int
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public int edgeCount()
    {
        return edgeCount;
    }

    // NAME:       idAt
    // PURPOSE:    Id of the location at a position.
    // IMPORTS:    index (int)
    // EXPORTS:    String
    // ASSERTIONS: Pre: 0 <= index < nodeCount()
    //             Post: nothing changes
    public String idAt( int index )
    {
        return ids[index];
    }

    // NAME:       degree
    // PURPOSE:    Number of connections of a location.
    // IMPORTS:    index (int)
    // EXPORTS:    int
    // ASSERTIONS: Pre: 0 <= index < nodeCount()
    //             Post: nothing changes
    public int degree( int index )
    {
        int n = 0;
        for ( Edge e = adjacency[index]; e != null; e = e.getNext() )
        {
            n++;
        }
        return n;
    }

    // NAME:       isolatedCount
    // PURPOSE:    Number of locations with no connections.
    // IMPORTS:    none
    // EXPORTS:    int
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public int isolatedCount()
    {
        int n = 0;
        for ( int i = 0; i < nodeCount; i++ )
        {
            if ( adjacency[i] == null )
            {
                n++;
            }
        }
        return n;
    }

    // NAME:       bfs
    // PURPOSE:    Breadth-first search from a source.
    // IMPORTS:    sourceId (String)
    // EXPORTS:    int[] - level of every location (NOT_REACHED when it cannot
    //             be reached), or null for an invalid source
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public int[] bfs( String sourceId )
    {
        int[] level = null;
        int source = nodeIndex( sourceId );
        if ( source != NOT_FOUND )
        {
            level = new int[nodeCount];
            for ( int i = 0; i < nodeCount; i++ )
            {
                level[i] = NOT_REACHED;
            }
            level[source] = FIRST_LEVEL;
            bfsVisit( source, level );
        }
        return level;
    }

    // NAME:       bfsToString
    // PURPOSE:    BFS result as text, one line per level.
    // IMPORTS:    sourceId (String)
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String bfsToString( String sourceId )
    {
        String text;
        int[] level = bfs( sourceId );
        if ( level == null )
        {
            text = "  BFS: location '" + sourceId + "' does not exist.\n";
        }
        else
        {
            int reachable = 0;
            text = "  BFS from " + sourceId + "\n";
            for ( int d = FIRST_LEVEL; d < nodeCount; d++ )
            {
                String line = levelLine( level, d );
                if ( !line.isEmpty() )
                {
                    text += "    Level " + d + ": " + line + "\n";
                }
            }
            for ( int i = 0; i < nodeCount; i++ )
            {
                reachable += level[i] == NOT_REACHED ? 0 : 1;
            }
            text += "    Reachable: " + reachable + " of " + nodeCount
                    + notReachedList( level );
        }
        return text;
    }

    // NAME:       findCycle
    // PURPOSE:    DFS (from the source first, then every other part of the
    //             graph) to find a cycle.
    // IMPORTS:    sourceId (String)
    // EXPORTS:    String[] - ids on the cycle, first id repeated at the end;
    //             empty when there is no cycle; null when the source does not
    //             exist
    // ASSERTIONS: Pre: none
    //             Post: nothing changes (only the DFS work arrays are
    //                   replaced)
    public String[] findCycle( String sourceId )
    {
        String[] cycle = null;
        int source = nodeIndex( sourceId );
        if ( source != NOT_FOUND )
        {
            colour = new int[nodeCount];
            parent = new int[nodeCount];
            cycleFound = null;
            dfs( source, NOT_FOUND );
            for ( int i = 0; i < nodeCount && cycleFound == null; i++ )
            {
                if ( colour[i] == UNSEEN )
                {
                    dfs( i, NOT_FOUND );
                }
            }
            cycle = cycleIds();
        }
        return cycle;
    }

    // NAME:       cycleToString
    // PURPOSE:    Cycle detection result as text.
    // IMPORTS:    sourceId (String)
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String cycleToString( String sourceId )
    {
        String text;
        String[] cycle = findCycle( sourceId );
        if ( cycle == null )
        {
            text = "  DFS: location '" + sourceId + "' does not exist.\n";
        }
        else if ( cycle.length == 0 )
        {
            text = "  DFS from " + sourceId + ": no cycle found.\n";
        }
        else
        {
            text = "  DFS from " + sourceId + ": CYCLE FOUND\n    ";
            for ( int i = 0; i < cycle.length; i++ )
            {
                text += cycle[i] + ( i < cycle.length - 1 ? " -> " : "" );
            }
            text += "\n";
        }
        return text;
    }

    // NAME:       dijkstra
    // PURPOSE:    Shortest time from a source to every location: repeatedly
    //             settle the unsettled location with the smallest distance
    //             and relax its edges.
    // IMPORTS:    sourceId (String)
    // EXPORTS:    ShortestPaths (null for an invalid source)
    // ASSERTIONS: Pre: all edge weights are positive (addEdge guarantees
    //                  this)
    //             Post: nothing changes
    public ShortestPaths dijkstra( String sourceId )
    {
        ShortestPaths paths = null;
        int source = nodeIndex( sourceId );
        if ( source != NOT_FOUND )
        {
            paths = new ShortestPaths( source, nodeCount );
            boolean[] settled = new boolean[nodeCount];
            for ( int round = 0; round < nodeCount; round++ )
            {
                int u = closestUnsettled( paths, settled );
                if ( u != NOT_FOUND )
                {
                    settled[u] = true;
                    relaxEdges( u, paths, settled );
                }
            }
        }
        return paths;
    }

    // NAME:       pathIds
    // PURPOSE:    Ids on the shortest route from the source to a target.
    // IMPORTS:    paths (ShortestPaths), target (int)
    // EXPORTS:    String[] - source first, target last
    // ASSERTIONS: Pre: paths.reaches( target )
    //             Post: nothing changes
    public String[] pathIds( ShortestPaths paths, int target )
    {
        int length = 0;
        for ( int x = target; x != NOT_FOUND; x = paths.getPrevious( x ) )
        {
            length++;
        }
        String[] route = new String[length];
        int position = length - 1;
        for ( int x = target; x != NOT_FOUND; x = paths.getPrevious( x ) )
        {
            route[position] = ids[x];
            position--;
        }
        return route;
    }

    // NAME:       shortestPathToString
    // PURPOSE:    Shortest path between two ids as text, including messages
    //             for invalid and unreachable locations.
    // IMPORTS:    fromId (String), toId (String)
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String shortestPathToString( String fromId, String toId )
    {
        String text;
        int from = nodeIndex( fromId );
        int to = nodeIndex( toId );
        if ( from == NOT_FOUND )
        {
            text = "  Dijkstra: source '" + fromId + "' does not exist.\n";
        }
        else if ( to == NOT_FOUND )
        {
            text = "  Dijkstra: destination '" + toId
                    + "' does not exist.\n";
        }
        else
        {
            text = routeText( dijkstra( fromId ), fromId, toId, to );
        }
        return text;
    }

    // NAME:       toString
    // PURPOSE:    The adjacency list, one location per line.
    // IMPORTS:    none
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String toString()
    {
        String text = "";
        for ( int i = 0; i < nodeCount; i++ )
        {
            text += String.format( "  %-6s : ", ids[i] );
            if ( adjacency[i] == null )
            {
                text += "(isolated - no connections)";
            }
            for ( Edge e = adjacency[i]; e != null; e = e.getNext() )
            {
                text += ids[e.getTo()] + "[" + e.getMinutes() + "] ";
            }
            text += "\n";
        }
        return text;
    }

    // ----------------------------------------------------------
    // Private methods
    // ----------------------------------------------------------

    // NAME:       grow
    // PURPOSE:    Double the size of the location arrays.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: the arrays are full
    //             Post: the arrays are twice as long, contents unchanged
    private void grow()
    {
        int size = ids.length * GROWTH_FACTOR;
        String[] newIds = new String[size];
        Edge[] newAdjacency = new Edge[size];
        for ( int i = 0; i < nodeCount; i++ )
        {
            newIds[i] = ids[i];
            newAdjacency[i] = adjacency[i];
        }
        ids = newIds;
        adjacency = newAdjacency;
    }

    // NAME:       findEdge
    // PURPOSE:    The edge from location a to location b, if any.
    // IMPORTS:    a (int), b (int)
    // EXPORTS:    Edge (null when not connected)
    // ASSERTIONS: Pre: a and b are valid positions
    //             Post: nothing changes
    private Edge findEdge( int a, int b )
    {
        Edge found = null;
        Edge e = adjacency[a];
        while ( e != null && found == null )
        {
            if ( e.getTo() == b )
            {
                found = e;
            }
            e = e.getNext();
        }
        return found;
    }

    // NAME:       bfsVisit
    // PURPOSE:    The BFS loop, using an array as the queue.
    // IMPORTS:    source (int), level (int[]) filled with NOT_REACHED
    // EXPORTS:    none
    // ASSERTIONS: Pre: level[source] is FIRST_LEVEL, all others NOT_REACHED
    //             Post: level holds the distance in edges from the source
    private void bfsVisit( int source, int[] level )
    {
        int[] queue = new int[nodeCount];
        int head = 0;
        int tail = 0;
        queue[tail] = source;
        tail++;
        while ( head < tail )
        {
            int u = queue[head];
            head++;
            for ( Edge e = adjacency[u]; e != null; e = e.getNext() )
            {
                if ( level[e.getTo()] == NOT_REACHED )
                {
                    level[e.getTo()] = level[u] + 1;
                    queue[tail] = e.getTo();
                    tail++;
                }
            }
        }
    }

    // NAME:       levelLine
    // PURPOSE:    Ids of the locations on one BFS level, with a count.
    // IMPORTS:    level (int[]), depth (int)
    // EXPORTS:    String ("" when the level is empty)
    // ASSERTIONS: Pre: level comes from bfs()
    //             Post: nothing changes
    private String levelLine( int[] level, int depth )
    {
        String line = "";
        int count = 0;
        for ( int i = 0; i < nodeCount; i++ )
        {
            if ( level[i] == depth )
            {
                line += ( count > 0 ? ", " : "" ) + ids[i];
                count++;
            }
        }
        return count == 0 ? "" : "(" + count + ") " + line;
    }

    // NAME:       notReachedList
    // PURPOSE:    Text listing the locations BFS could not reach.
    // IMPORTS:    level (int[])
    // EXPORTS:    String ("\n" when every location is reached)
    // ASSERTIONS: Pre: level comes from bfs()
    //             Post: nothing changes
    private String notReachedList( int[] level )
    {
        String list = "";
        for ( int i = 0; i < nodeCount; i++ )
        {
            if ( level[i] == NOT_REACHED )
            {
                list += ( list.isEmpty() ? "" : ", " ) + ids[i];
            }
        }
        return list.isEmpty() ? "\n" : "\n    Not reachable: " + list
                + "\n";
    }

    // NAME:       dfs
    // PURPOSE:    Recursive DFS.
    // IMPORTS:    u (int) current location, from (int) its parent
    // EXPORTS:    none
    // ASSERTIONS: Pre: colour and parent have been created by findCycle()
    //             Post: u is DONE; cycleFound is set if a cycle was met
    private void dfs( int u, int from )
    {
        colour[u] = ON_PATH;
        parent[u] = from;
        for ( Edge e = adjacency[u]; e != null && cycleFound == null;
                e = e.getNext() )
        {
            if ( colour[e.getTo()] == UNSEEN )
            {
                dfs( e.getTo(), u );
            }
            else if ( colour[e.getTo()] == ON_PATH && e.getTo() != from )
            {
                recordCycle( u, e.getTo() );
            }
        }
        colour[u] = DONE;
    }

    // NAME:       recordCycle
    // PURPOSE:    Walk back from u to w along the DFS parents and store the
    //             cycle (w ...
    // IMPORTS:    u (int), w (int) an ancestor of u on the DFS path
    // EXPORTS:    none
    // ASSERTIONS: Pre: w is on the DFS path above u
    //             Post: cycleFound holds the closed cycle
    private void recordCycle( int u, int w )
    {
        int length = 1;
        for ( int x = u; x != w; x = parent[x] )
        {
            length++;
        }
        cycleFound = new int[length + 1];
        int position = length - 1;
        for ( int x = u; x != w; x = parent[x] )
        {
            cycleFound[position] = x;
            position--;
        }
        cycleFound[0] = w;
        cycleFound[length] = w;
    }

    // NAME:       cycleIds
    // PURPOSE:    Turn the stored cycle positions into location ids.
    // IMPORTS:    none
    // EXPORTS:    String[] (empty when no cycle was found)
    // ASSERTIONS: Pre: a DFS has finished
    //             Post: nothing changes
    private String[] cycleIds()
    {
        String[] cycle = new String[0];
        if ( cycleFound != null )
        {
            cycle = new String[cycleFound.length];
            for ( int i = 0; i < cycle.length; i++ )
            {
                cycle[i] = ids[cycleFound[i]];
            }
        }
        return cycle;
    }

    // NAME:       closestUnsettled
    // PURPOSE:    The unsettled, reachable location with the smallest
    //             distance so far.
    // IMPORTS:    paths (ShortestPaths), settled (boolean[])
    // EXPORTS:    int (NOT_FOUND when none is left)
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    private int closestUnsettled( ShortestPaths paths, boolean[] settled )
    {
        int best = NOT_FOUND;
        for ( int i = 0; i < nodeCount; i++ )
        {
            if ( !settled[i] && paths.reaches( i ) && ( best == NOT_FOUND
                    || paths.getMinutes( i ) < paths.getMinutes( best ) ) )
            {
                best = i;
            }
        }
        return best;
    }

    // NAME:       relaxEdges
    // PURPOSE:    Try to improve the distance of every neighbour of u.
    // IMPORTS:    u (int), paths (ShortestPaths), settled (boolean[])
    // EXPORTS:    none
    // ASSERTIONS: Pre: u has just been settled
    //             Post: neighbours have the best time found so far
    private void relaxEdges( int u, ShortestPaths paths, boolean[] settled )
    {
        for ( Edge e = adjacency[u]; e != null; e = e.getNext() )
        {
            double candidate = paths.getMinutes( u ) + e.getMinutes();
            if ( !settled[e.getTo()]
                    && candidate < paths.getMinutes( e.getTo() ) )
            {
                paths.setMinutes( e.getTo(), candidate );
                paths.setPrevious( e.getTo(), u );
            }
        }
    }

    // NAME:       routeText
    // PURPOSE:    Text for one shortest route (or "no route").
    // IMPORTS:    paths (ShortestPaths), fromId (String), toId (String), to
    //             (int) position of the destination
    // EXPORTS:    String
    // ASSERTIONS: Pre: paths was calculated from fromId
    //             Post: nothing changes
    private String routeText( ShortestPaths paths, String fromId,
            String toId, int to )
    {
        String text;
        if ( paths.reaches( to ) )
        {
            String[] route = pathIds( paths, to );
            text = String.format( "  Dijkstra %s -> %s: %.1f min "
                    + "(%d hops)\n    Path: ", fromId, toId,
                    paths.getMinutes( to ), route.length - 1 );
            for ( int i = 0; i < route.length; i++ )
            {
                text += route[i] + ( i < route.length - 1 ? " -> "
                        : "\n" );
            }
        }
        else
        {
            text = "  Dijkstra " + fromId + " -> " + toId
                    + ": NO ROUTE (not connected).\n";
        }
        return text;
    }
}
