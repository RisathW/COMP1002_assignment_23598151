// FILE:       TestHarness1.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    Demo and tests for Module 1 (Graph): graph structure, BFS by
//             level, DFS cycle detection, Dijkstra and the edge cases.
// REFERENCE:  None.
// REQUIRES:   Graph.java, ShortestPaths.java, DataLoader.java,
//             FarmRecord.java
// Last Mod:   28 October 2026

public class TestHarness1
{
    public static final int FAIL_EXIT = 1;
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
    // PURPOSE:    Run the demo and all checks for Module 1.
    // IMPORTS:    none
    // EXPORTS:    int - number of failed checks
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    public static int run()
    {
        passed = 0;
        failed = 0;
        System.out.println( "=== Module 1 - Graph ===" );
        Graph g = buildTestGraph();
        System.out.println( "\n--- Test graph: " + g.nodeCount()
                + " locations, " + g.edgeCount() + " edges ---" );
        System.out.print( g );
        testConstruction( g );
        testBfs( g );
        testDfs( g );
        testDijkstra( g );
        testEdgeCases( g );
        testRealNetwork();
        System.out.println( "--- Module 1 - Graph: " + passed
                + " passed, " + failed + " failed ---" );
        return failed;
    }

    // NAME:       buildTestGraph
    // PURPOSE:    The 12-location test graph.
    // IMPORTS:    none
    // EXPORTS:    Graph
    // ASSERTIONS: Pre: none
    //             Post: nothing else changes
    private static Graph buildTestGraph()
    {
        Graph g = new Graph();
        String[] names = { "H", "A", "B", "C", "D", "E", "F", "G", "L",
                "I", "J", "K" };
        for ( int i = 0; i < names.length; i++ )
        {
            g.addNode( names[i] );
        }
        g.addEdge( "H", "A", 10 );
        g.addEdge( "H", "B", 15 );
        g.addEdge( "A", "C", 12 );
        g.addEdge( "B", "C", 8 );
        g.addEdge( "C", "D", 5 );
        g.addEdge( "D", "E", 9 );
        g.addEdge( "E", "F", 7 );
        g.addEdge( "D", "F", 20 );
        g.addEdge( "A", "G", 30 );
        g.addEdge( "G", "L", 11 );
        g.addEdge( "F", "G", 6 );
        g.addEdge( "I", "J", 4 );
        return g;
    }

    // NAME:       testConstruction
    // PURPOSE:    Check the graph was built correctly.
    // IMPORTS:    g (Graph)
    // EXPORTS:    none
    // ASSERTIONS: Pre: g is the test graph
    //             Post: results are printed
    private static void testConstruction( Graph g )
    {
        System.out.println( "\n--- Construction ---" );
        check( "12 locations inserted", g.nodeCount() == 12 );
        check( "12 undirected edges inserted", g.edgeCount() == 12 );
        check( "edge stored H->A", g.edgeWeight( "H", "A" ) == 10 );
        check( "edge stored A->H (undirected)",
                g.edgeWeight( "A", "H" ) == 10 );
        check( "K is the only isolated location", g.isolatedCount() == 1
                && g.degree( g.nodeIndex( "K" ) ) == 0 );
    }

    // NAME:       testBfs
    // PURPOSE:    Check BFS levels and unreachable locations.
    // IMPORTS:    g (Graph)
    // EXPORTS:    none
    // ASSERTIONS: Pre: g is the test graph
    //             Post: results are printed
    private static void testBfs( Graph g )
    {
        System.out.println( "\n--- BFS from H ---" );
        System.out.print( g.bfsToString( "H" ) );
        int[] level = g.bfs( "H" );
        check( "levels: H=0, A and B=1, C and G=2, F=3, E=4",
                level[g.nodeIndex( "H" )] == 0
                && level[g.nodeIndex( "A" )] == 1
                && level[g.nodeIndex( "C" )] == 2
                && level[g.nodeIndex( "F" )] == 3
                && level[g.nodeIndex( "E" )] == 4 );
        check( "I, J, K are not reachable from H",
                level[g.nodeIndex( "I" )] == Graph.NOT_REACHED
                && level[g.nodeIndex( "J" )] == Graph.NOT_REACHED
                && level[g.nodeIndex( "K" )] == Graph.NOT_REACHED );
        System.out.print( g.bfsToString( "K" ) );
        check( "BFS from isolated K reaches only K",
                g.bfs( "K" )[g.nodeIndex( "K" )] == 0
                && g.bfs( "K" )[g.nodeIndex( "H" )] == Graph.NOT_REACHED );
        System.out.print( g.bfsToString( "ZZZ" ) );
        check( "BFS from an invalid location gives null",
                g.bfs( "ZZZ" ) == null );
    }

    // NAME:       testDfs
    // PURPOSE:    Check DFS cycle detection.
    // IMPORTS:    g (Graph)
    // EXPORTS:    none
    // ASSERTIONS: Pre: g is the test graph
    //             Post: results are printed
    private static void testDfs( Graph g )
    {
        System.out.println( "\n--- DFS cycle detection ---" );
        System.out.print( g.cycleToString( "H" ) );
        String[] cycle = g.findCycle( "H" );
        check( "a cycle is found", cycle.length > Graph.MIN_CYCLE_NODES );
        check( "the cycle is closed (first id repeated at the end)",
                cycle[0].equals( cycle[cycle.length - 1] ) );
        check( "every step of the cycle is a real edge",
                isRealCycle( g, cycle ) );
        check( "DFS from an invalid location gives null",
                g.findCycle( "ZZZ" ) == null );
        testNoCycle();
        testCycleElsewhere();
    }

    // NAME:       testNoCycle
    // PURPOSE:    A path X-Y-Z has no cycle.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    private static void testNoCycle()
    {
        Graph tree = new Graph();
        tree.addNode( "X" );
        tree.addNode( "Y" );
        tree.addNode( "Z" );
        tree.addEdge( "X", "Y", 1 );
        tree.addEdge( "Y", "Z", 1 );
        System.out.print( tree.cycleToString( "X" ) );
        check( "a path has no cycle", tree.findCycle( "X" ).length == 0 );
    }

    // NAME:       testCycleElsewhere
    // PURPOSE:    Start DFS at an isolated location: the cycle in another
    //             part of the graph must still be found.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    private static void testCycleElsewhere()
    {
        Graph islands = new Graph();
        String[] names = { "P", "Q", "R", "S" };
        for ( int i = 0; i < names.length; i++ )
        {
            islands.addNode( names[i] );
        }
        islands.addEdge( "Q", "R", 1 );
        islands.addEdge( "R", "S", 1 );
        islands.addEdge( "S", "Q", 1 );
        check( "cycle in another part is found from isolated P",
                islands.findCycle( "P" ).length == names.length );
    }

    // NAME:       isRealCycle
    // PURPOSE:    Is every step of the cycle an edge of the graph?
    // IMPORTS:    g (Graph), cycle (String[])
    // EXPORTS:    boolean
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    private static boolean isRealCycle( Graph g, String[] cycle )
    {
        boolean real = cycle.length > Graph.MIN_CYCLE_NODES;
        for ( int i = 0; i + 1 < cycle.length && real; i++ )
        {
            real = g.edgeWeight( cycle[i], cycle[i + 1] ) > 0;
        }
        return real;
    }

    // NAME:       testDijkstra
    // PURPOSE:    Check shortest times, routes and error messages.
    // IMPORTS:    g (Graph)
    // EXPORTS:    none
    // ASSERTIONS: Pre: g is the test graph
    //             Post: results are printed
    private static void testDijkstra( Graph g )
    {
        System.out.println( "\n--- Dijkstra ---" );
        System.out.print( g.shortestPathToString( "H", "F" ) );
        System.out.print( g.shortestPathToString( "H", "L" ) );
        ShortestPaths paths = g.dijkstra( "H" );
        check( "H -> C = 22 (via A, not via B = 23)",
                paths.getMinutes( g.nodeIndex( "C" ) ) == 22 );
        check( "H -> F = 43 (H A C D E F)",
                paths.getMinutes( g.nodeIndex( "F" ) ) == 43 );
        check( "H -> G = 40 (direct A-G, not via F = 49)",
                paths.getMinutes( g.nodeIndex( "G" ) ) == 40 );
        check( "H -> L = 51 (H A G L)",
                paths.getMinutes( g.nodeIndex( "L" ) ) == 51 );
        String[] route = g.pathIds( paths, g.nodeIndex( "L" ) );
        check( "route to L is H, A, G, L", route.length == 4
                && route[1].equals( "A" ) && route[2].equals( "G" ) );
        System.out.print( g.shortestPathToString( "H", "I" ) );
        check( "H -> I is unreachable",
                !paths.reaches( g.nodeIndex( "I" ) ) );
        System.out.print( g.shortestPathToString( "H", "ZZZ" ) );
        System.out.print( g.shortestPathToString( "ZZZ", "H" ) );
        check( "Dijkstra from an invalid location gives null",
                g.dijkstra( "ZZZ" ) == null );
    }

    // NAME:       testEdgeCases
    // PURPOSE:    Duplicate, invalid and isolated input is rejected.
    // IMPORTS:    g (Graph)
    // EXPORTS:    none
    // ASSERTIONS: Pre: g is the test graph
    //             Post: g is unchanged; results are printed
    private static void testEdgeCases( Graph g )
    {
        System.out.println( "\n--- Edge cases (insertion) ---" );
        int edges = g.edgeCount();
        check( "duplicate location rejected",
                g.addNode( "H" ) == Graph.DUPLICATE );
        check( "blank location id rejected",
                g.addNode( "  " ) == Graph.INVALID );
        check( "duplicate edge rejected",
                g.addEdge( "H", "A", 99 ) == Graph.DUPLICATE );
        check( "reverse duplicate edge rejected",
                g.addEdge( "A", "H", 99 ) == Graph.DUPLICATE );
        check( "edge to an unknown location rejected",
                g.addEdge( "H", "ZZZ", 5 ) == Graph.UNKNOWN_LOCATION );
        check( "self loop rejected",
                g.addEdge( "H", "H", 5 ) == Graph.SELF_LOOP );
        check( "zero weight rejected",
                g.addEdge( "H", "K", 0 ) == Graph.BAD_WEIGHT );
        check( "negative weight rejected",
                g.addEdge( "H", "K", -3 ) == Graph.BAD_WEIGHT );
        check( "NaN weight rejected",
                g.addEdge( "H", "K", Double.NaN ) == Graph.BAD_WEIGHT );
        check( "rejected edges do not change the edge count",
                g.edgeCount() == edges );
        testGrowth();
    }

    // NAME:       testGrowth
    // PURPOSE:    The graph grows past its first capacity.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    private static void testGrowth()
    {
        final int many = 100;
        Graph big = new Graph();
        for ( int i = 0; i < many; i++ )
        {
            big.addNode( "N" + i );
        }
        check( "graph grows past its first capacity (100 locations)",
                big.nodeCount() == many
                && big.nodeIndex( "N99" ) == many - 1 );
    }

    // NAME:       testRealNetwork
    // PURPOSE:    The real data set: 92 farms and the hub, 179 roads.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: data/ files exist
    //             Post: results are printed
    private static void testRealNetwork()
    {
        System.out.println( "\n--- Real network (data/ files) ---" );
        FarmRecord[] farms = DataLoader.loadFarms( DataLoader.DATASET );
        Graph g = DataLoader.buildGraph( farms, DataLoader.NETWORK );
        ShortestPaths hub = g.dijkstra( DataLoader.HUB_ID );
        System.out.println( "  " + g.nodeCount() + " locations, "
                + g.edgeCount() + " connections, " + g.isolatedCount()
                + " isolated" );
        System.out.print( g.shortestPathToString( "HUB", "c81cd" ) );
        System.out.print( g.shortestPathToString( "HUB", "5e564" ) );
        check( "93 locations (92 farms + hub)", g.nodeCount() == 93 );
        check( "179 connections", g.edgeCount() == 179 );
        check( "closed farms are isolated", g.isolatedCount() >= 1 );
        check( "HUB -> c81cd takes 88.7 min", Math.abs(
                hub.getMinutes( g.nodeIndex( "c81cd" ) ) - 88.7 )
                < TOLERANCE );
        check( "an isolated farm has no route from the hub",
                !hub.reaches( g.nodeIndex( "5e564" ) ) );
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
