// FILE:       DataLoader.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    Reads the CSV files in data/ and builds the structures the four
//             modules use: the farm hash table (Module 2) and the transport
//             graph (Module 1).
// REFERENCE:  None.
// REQUIRES:   FarmRecord.java, HashTable.java, Graph.java
// Last Mod:   18 October 2026

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class DataLoader
{
    public static final String DATASET = "data/dataset.csv";
    public static final String NETWORK = "data/network_edges.csv";
    public static final String REQUESTS = "data/collection_requests.csv";
    public static final String HUB_ID = "HUB";

    private static final String BOM = "﻿";
    private static final int START_ROWS = 64;
    private static final int START_CELLS = 8;
    private static final int GROWTH_FACTOR = 2;

    // columns of dataset.csv
    private static final int COL_ID = 0;
    private static final int COL_NAME = 1;
    private static final int COL_SPECIES = 3;
    private static final int COL_LAT = 4;
    private static final int COL_LNG = 5;
    private static final int COL_STREET_NUM = 8;
    private static final int COL_STREET = 9;
    private static final int COL_SUBURB = 10;
    private static final int COL_STATE = 11;
    private static final int COL_POSTCODE = 12;
    private static final int COL_COUNTRY = 13;
    private static final int COL_STATUS = 14;

    // columns of network_edges.csv and collection_requests.csv
    private static final int COL_FROM = 0;
    private static final int COL_TO = 1;
    private static final int COL_MINUTES = 3;
    public static final int COL_REQUEST_ID = 0;
    public static final int COL_REQUEST_FARM = 1;
    public static final int COL_REQUEST_TONNES = 2;

    // NAME:       readCsv
    // PURPOSE:    Read a CSV file into rows of cells (row 0 is the header).
    // IMPORTS:    path (String)
    // EXPORTS:    String[][] - the rows (empty when the file cannot be read;
    //             the problem is printed)
    // ASSERTIONS: Pre: none
    //             Post: nothing changes on disk
    public static String[][] readCsv( String path )
    {
        String[][] rows = new String[START_ROWS][];
        int count = 0;
        try ( BufferedReader in = new BufferedReader(
                new FileReader( path ) ) )
        {
            String line = in.readLine();
            while ( line != null )
            {
                if ( !line.trim().isEmpty() )
                {
                    if ( count == rows.length )
                    {
                        rows = growRows( rows );
                    }
                    rows[count] = parseLine( line );
                    count++;
                }
                line = in.readLine();
            }
        }
        catch ( IOException e )
        {
            System.out.println( "Cannot read '" + path + "': "
                    + e.getMessage() );
        }
        return trimRows( rows, count );
    }

    // NAME:       parseLine
    // PURPOSE:    Split one CSV line into cells.
    // IMPORTS:    line (String)
    // EXPORTS:    String[]
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public static String[] parseLine( String line )
    {
        String[] cells = new String[START_CELLS];
        int count = 0;
        String cell = "";
        boolean quoted = false;
        String text = line.startsWith( BOM ) ? line.substring( 1 ) : line;
        int i = 0;
        while ( i <= text.length() )
        {
            char c = i < text.length() ? text.charAt( i ) : ',';
            if ( c == '"' && quoted && i + 1 < text.length()
                    && text.charAt( i + 1 ) == '"' )
            {
                cell += '"';
                i++;
            }
            else if ( c == '"' )
            {
                quoted = !quoted;
            }
            else if ( c == ',' && !quoted )
            {
                if ( count == cells.length )
                {
                    cells = growCells( cells );
                }
                cells[count] = cell;
                count++;
                cell = "";
            }
            else
            {
                cell += c;
            }
            i++;
        }
        return trimCells( cells, count );
    }

    // NAME:       loadFarms
    // PURPOSE:    Read every valid farm in the dataset file.
    // IMPORTS:    path (String)
    // EXPORTS:    FarmRecord[]
    // ASSERTIONS: Pre: none
    //             Post: nothing changes on disk
    public static FarmRecord[] loadFarms( String path )
    {
        String[][] rows = readCsv( path );
        FarmRecord[] farms = new FarmRecord[rows.length];
        int count = 0;
        for ( int i = 1; i < rows.length; i++ )
        {
            try
            {
                farms[count] = makeFarm( rows[i] );
                count++;
            }
            catch ( IllegalArgumentException e )
            {
                System.out.println( "  dataset row " + ( i + 1 )
                        + " skipped: " + e.getMessage() );
            }
        }
        FarmRecord[] result = new FarmRecord[count];
        for ( int i = 0; i < count; i++ )
        {
            result[i] = farms[i];
        }
        return result;
    }

    // NAME:       buildTable
    // PURPOSE:    Put every farm into a new hash table (Module 2).
    // IMPORTS:    farms (FarmRecord[])
    // EXPORTS:    HashTable
    // ASSERTIONS: Pre: none
    //             Post: the table holds every farm with a unique FarmID
    public static HashTable buildTable( FarmRecord[] farms )
    {
        HashTable table = new HashTable();
        for ( int i = 0; i < farms.length; i++ )
        {
            if ( !table.insert( farms[i] ) )
            {
                System.out.println( "  duplicate FarmID ignored: "
                        + farms[i].getFarmId() );
            }
        }
        return table;
    }

    // NAME:       buildGraph
    // PURPOSE:    Build the transport graph (Module 1): the hub, one location
    //             per farm, then the edges from the network file.
    // IMPORTS:    farms (FarmRecord[]), edgesPath (String)
    // EXPORTS:    Graph
    // ASSERTIONS: Pre: none
    //             Post: bad edge rows are reported and skipped
    public static Graph buildGraph( FarmRecord[] farms, String edgesPath )
    {
        Graph graph = new Graph();
        graph.addNode( HUB_ID );
        for ( int i = 0; i < farms.length; i++ )
        {
            graph.addNode( farms[i].getFarmId() );
        }
        String[][] rows = readCsv( edgesPath );
        for ( int i = 1; i < rows.length; i++ )
        {
            int result = graph.addEdge( cell( rows[i], COL_FROM ),
                    cell( rows[i], COL_TO ), minutesOf( rows[i] ) );
            if ( result != Graph.OK )
            {
                System.out.println( "  edge row " + ( i + 1 ) + " "
                        + Graph.describe( result ) );
            }
        }
        return graph;
    }

    // NAME:       loadRequests
    // PURPOSE:    The collection requests as text rows (RequestID, FarmID,
    //             tonnes).
    // IMPORTS:    path (String)
    // EXPORTS:    String[][] - one row per request
    // ASSERTIONS: Pre: none
    //             Post: nothing changes on disk
    public static String[][] loadRequests( String path )
    {
        String[][] rows = readCsv( path );
        String[][] requests = new String[Math.max( 0, rows.length - 1 )][];
        for ( int i = 1; i < rows.length; i++ )
        {
            requests[i - 1] = new String[]{
                    cell( rows[i], COL_REQUEST_ID ),
                    cell( rows[i], COL_REQUEST_FARM ),
                    cell( rows[i], COL_REQUEST_TONNES ) };
        }
        return requests;
    }

    // ----------------------------------------------------------
    // Private methods
    // ----------------------------------------------------------

    // NAME:       makeFarm
    // PURPOSE:    Build a FarmRecord from one dataset row.
    // IMPORTS:    row (String[])
    // EXPORTS:    FarmRecord
    // ASSERTIONS: Pre: none
    //             Post: a valid record, or an exception was thrown
    private static FarmRecord makeFarm( String[] row )
    {
        return new FarmRecord( cell( row, COL_ID ), cell( row, COL_NAME ),
                cell( row, COL_SPECIES ), cell( row, COL_LAT ),
                cell( row, COL_LNG ), cell( row, COL_STREET_NUM ),
                cell( row, COL_STREET ), cell( row, COL_SUBURB ),
                cell( row, COL_STATE ), cell( row, COL_POSTCODE ),
                cell( row, COL_COUNTRY ), cell( row, COL_STATUS ) );
    }

    // NAME:       minutesOf
    // PURPOSE:    The travel time of one network row (NaN when it is not a
    //             number, so that addEdge rejects it).
    // IMPORTS:    row (String[])
    // EXPORTS:    double
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    private static double minutesOf( String[] row )
    {
        double minutes;
        try
        {
            minutes = Double.parseDouble( cell( row, COL_MINUTES ) );
        }
        catch ( NumberFormatException e )
        {
            minutes = Double.NaN;
        }
        return minutes;
    }

    // NAME:       cell
    // PURPOSE:    One cell of a row, or "" when the row is too short.
    // IMPORTS:    row (String[]), index (int)
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    private static String cell( String[] row, int index )
    {
        return index < row.length ? row[index] : "";
    }

    // NAME:       growRows
    // PURPOSE:    A copy of the row array with twice the room.
    // IMPORTS:    rows (String[][])
    // EXPORTS:    String[][]
    // ASSERTIONS: Pre: none
    //             Post: the old rows are kept
    private static String[][] growRows( String[][] rows )
    {
        String[][] bigger = new String[rows.length * GROWTH_FACTOR][];
        for ( int i = 0; i < rows.length; i++ )
        {
            bigger[i] = rows[i];
        }
        return bigger;
    }

    // NAME:       growCells
    // PURPOSE:    A copy of the cell array with twice the room.
    // IMPORTS:    cells (String[])
    // EXPORTS:    String[]
    // ASSERTIONS: Pre: none
    //             Post: the old cells are kept
    private static String[] growCells( String[] cells )
    {
        String[] bigger = new String[cells.length * GROWTH_FACTOR];
        for ( int i = 0; i < cells.length; i++ )
        {
            bigger[i] = cells[i];
        }
        return bigger;
    }

    // NAME:       trimRows
    // PURPOSE:    A copy of the first count rows.
    // IMPORTS:    rows (String[][]), count (int)
    // EXPORTS:    String[][]
    // ASSERTIONS: Pre: count <= rows.length
    //             Post: nothing changes
    private static String[][] trimRows( String[][] rows, int count )
    {
        String[][] result = new String[count][];
        for ( int i = 0; i < count; i++ )
        {
            result[i] = rows[i];
        }
        return result;
    }

    // NAME:       trimCells
    // PURPOSE:    A copy of the first count cells.
    // IMPORTS:    cells (String[]), count (int)
    // EXPORTS:    String[]
    // ASSERTIONS: Pre: count <= cells.length
    //             Post: nothing changes
    private static String[] trimCells( String[] cells, int count )
    {
        String[] result = new String[count];
        for ( int i = 0; i < count; i++ )
        {
            result[i] = cells[i];
        }
        return result;
    }
}
