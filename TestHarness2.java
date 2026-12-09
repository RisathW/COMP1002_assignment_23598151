// FILE:       TestHarness2.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    Demo and tests for Module 2 (Hash table): an insert log with
//             every collision shown as its chain, the load factor after every
//             10 inserts, searches, deletes, validation, resizing and a
//             performance summary.
// REFERENCE:  None.
// REQUIRES:   HashTable.java, FarmRecord.java, DataLoader.java
// Last Mod:   28 October 2026

public class TestHarness2
{
    public static final int FAIL_EXIT = 1;
    public static final int LOAD_REPORT_EVERY = 10;
    public static final int RESIZE_TEST_SIZE = 200;
    public static final int DELETE_TEST_INDEX = 5;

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
    // PURPOSE:    Run the demo and all checks for Module 2.
    // IMPORTS:    none
    // EXPORTS:    int - number of failed checks
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    public static int run()
    {
        passed = 0;
        failed = 0;
        System.out.println( "=== Module 2 - Hash table ===" );
        FarmRecord[] farms = DataLoader.loadFarms( DataLoader.DATASET );
        HashTable table = insertAll( farms );
        testCollision( table );
        testSearch( table, farms );
        testDelete( table, farms );
        testValidation();
        testResize();
        summary( table );
        System.out.println( "--- Module 2 - Hash table: " + passed
                + " passed, " + failed + " failed ---" );
        return failed;
    }

    // NAME:       insertAll
    // PURPOSE:    Insert every farm.
    // IMPORTS:    farms (FarmRecord[])
    // EXPORTS:    HashTable - the filled table
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    private static HashTable insertAll( FarmRecord[] farms )
    {
        System.out.println( "\n--- Inserting " + farms.length
                + " farms ---" );
        HashTable table = new HashTable();
        boolean allAdded = true;
        for ( int i = 0; i < farms.length; i++ )
        {
            int collisionsBefore = table.getCollisions();
            int resizesBefore = table.getResizes();
            boolean added = table.insert( farms[i] );
            allAdded = allAdded && added;
            System.out.println( insertLine( table, farms[i],
                    collisionsBefore, resizesBefore ) );
            if ( ( i + 1 ) % LOAD_REPORT_EVERY == 0 )
            {
                System.out.printf( "  == after %d inserts: load factor "
                        + "%.3f (capacity %d)%n", i + 1,
                        table.loadFactor(), table.capacity() );
            }
        }
        System.out.println( "  final: " + table.statistics() );
        check( "every farm inserted without a duplicate", allAdded );
        check( "all " + farms.length + " farms stored (at least 40 "
                + "required)", table.size() == farms.length );
        check( "load factor stays at or below 0.7",
                table.loadFactor() <= HashTable.MAX_LOAD );
        check( "capacity " + table.capacity() + " is prime",
                HashTable.isPrime( table.capacity() ) );
        return table;
    }

    // NAME:       insertLine
    // PURPOSE:    One log line for an insert, with the chain after a
    //             collision and a note after a resize.
    // IMPORTS:    table (HashTable), farm (FarmRecord), collisionsBefore
    //             (int), resizesBefore (int)
    // EXPORTS:    String
    // ASSERTIONS: Pre: the farm has just been inserted
    //             Post: nothing changes
    private static String insertLine( HashTable table, FarmRecord farm,
            int collisionsBefore, int resizesBefore )
    {
        int bucket = table.hash( farm.getFarmId() );
        String line = "  insert " + farm.getFarmId() + " -> bucket "
                + bucket;
        if ( table.getResizes() > resizesBefore )
        {
            line += "  [table resized, capacity now "
                    + table.capacity() + "]";
        }
        if ( table.getCollisions() > collisionsBefore )
        {
            line += "\n      COLLISION - chain is now "
                    + table.chainToString( bucket );
        }
        return line;
    }

    // NAME:       testCollision
    // PURPOSE:    Show a bucket that holds two or more farms.
    // IMPORTS:    table (HashTable)
    // EXPORTS:    none
    // ASSERTIONS: Pre: the table is filled
    //             Post: results are printed
    private static void testCollision( HashTable table )
    {
        System.out.println( "\n--- Collision example ---" );
        int bucket = 0;
        while ( bucket < table.capacity()
                && table.chainLength( bucket ) < 2 )
        {
            bucket++;
        }
        check( "at least one collision exists",
                bucket < table.capacity() );
        System.out.println( "  " + table.chainToString( bucket ) );
        System.out.println( "  (all of these FarmIDs hash to bucket "
                + bucket + "; they are kept in a chain)" );
        check( "collision counter is above 0 ("
                + table.getCollisions() + ")", table.getCollisions() > 0 );
    }

    // NAME:       testSearch
    // PURPOSE:    Successful and unsuccessful searches.
    // IMPORTS:    table (HashTable), farms (FarmRecord[])
    // EXPORTS:    none
    // ASSERTIONS: Pre: the table holds the farms
    //             Post: results are printed
    private static void testSearch( HashTable table, FarmRecord[] farms )
    {
        System.out.println( "\n--- Search ---" );
        FarmRecord found = table.search( farms[0].getFarmId() );
        System.out.println( "  search " + farms[0].getFarmId()
                + " -> FOUND\n" + ( found == null ? ""
                : found.toDetailedString() ) );
        check( "successful search returns the record", found == farms[0] );
        System.out.println( "  search nope1 -> NOT FOUND (no such "
                + "FarmID)" );
        check( "unsuccessful search returns null",
                table.search( "nope1" ) == null );
        check( "search(null) is safe", table.search( null ) == null );
        boolean all = true;
        for ( int i = 0; i < farms.length; i++ )
        {
            all = all && table.search( farms[i].getFarmId() ) == farms[i];
        }
        check( "every stored farm can be found again", all );
    }

    // NAME:       testDelete
    // PURPOSE:    Successful and failed deletes, and their effect on later
    //             searches.
    // IMPORTS:    table (HashTable), farms (FarmRecord[])
    // EXPORTS:    none
    // ASSERTIONS: Pre: the table holds the farms
    //             Post: the table holds the farms again; results are printed
    private static void testDelete( HashTable table, FarmRecord[] farms )
    {
        System.out.println( "\n--- Delete ---" );
        FarmRecord victim = farms[DELETE_TEST_INDEX];
        int before = table.size();
        System.out.println( "  delete " + victim.getFarmId() );
        check( "delete an existing farm", table.delete(
                victim.getFarmId() ) );
        check( "size drops by one", table.size() == before - 1 );
        System.out.println( "  search " + victim.getFarmId()
                + " after the delete -> NOT FOUND" );
        check( "deleted farm can no longer be found",
                table.search( victim.getFarmId() ) == null );
        System.out.println( "  delete " + victim.getFarmId()
                + " again -> not deleted (it is not in the table)" );
        check( "deleting it again fails", !table.delete(
                victim.getFarmId() ) );
        check( "deleting a missing FarmID fails safely",
                !table.delete( "nope1" ) );
        check( "delete(null) is safe", !table.delete( null ) );
        check( "the other farms are still found after a delete",
                othersFound( table, farms ) );
        check( "a deleted farm can be inserted again",
                table.insert( victim ) );
        check( "duplicate FarmID rejected", !table.insert( victim ) );
    }

    // NAME:       othersFound
    // PURPOSE:    Can every farm except the deleted one still be found?
    // IMPORTS:    table (HashTable), farms (FarmRecord[])
    // EXPORTS:    boolean
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    private static boolean othersFound( HashTable table,
            FarmRecord[] farms )
    {
        boolean found = true;
        for ( int i = 0; i < farms.length; i++ )
        {
            if ( i != DELETE_TEST_INDEX )
            {
                found = found && table.search(
                        farms[i].getFarmId() ) == farms[i];
            }
        }
        return found;
    }

    // NAME:       testValidation
    // PURPOSE:    Invalid farms are rejected without stopping the program.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    private static void testValidation()
    {
        System.out.println( "\n--- Validation ---" );
        check( "empty FarmID rejected", rejects( "", "Farm", "1", "1" ) );
        check( "FarmID with a space rejected",
                rejects( "a b", "Farm", "1", "1" ) );
        check( "empty farm name rejected",
                rejects( "ok1", "   ", "1", "1" ) );
        check( "non-numeric latitude rejected",
                rejects( "ok1", "Farm", "abc", "1" ) );
        check( "missing longitude rejected",
                rejects( "ok1", "Farm", "1", "" ) );
        check( "latitude above 90 rejected",
                rejects( "ok1", "Farm", "95", "1" ) );
        check( "longitude above 180 rejected",
                rejects( "ok1", "Farm", "1", "200" ) );
        check( "insert(null) is safe", !new HashTable().insert( null ) );
        FarmRecord good = new FarmRecord( "zz1", "Test Farm", "Pigs",
                "-32.0", "115.9" );
        check( "a valid record is accepted",
                good.getFarmId().equals( "zz1" ) );
    }

    // NAME:       rejects
    // PURPOSE:    Does the FarmRecord constructor reject these values?
    // IMPORTS:    id, name, lat, lng (String)
    // EXPORTS:    boolean
    // ASSERTIONS: Pre: none
    //             Post: the reason is printed
    private static boolean rejects( String id, String name, String lat,
            String lng )
    {
        boolean rejected = false;
        try
        {
            new FarmRecord( id, name, "Pigs", lat, lng );
        }
        catch ( IllegalArgumentException e )
        {
            rejected = true;
            System.out.println( "  rejected: " + e.getMessage() );
        }
        return rejected;
    }

    // NAME:       testResize
    // PURPOSE:    The table grows and keeps every record.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: results are printed
    private static void testResize()
    {
        System.out.println( "\n--- Resize ---" );
        HashTable table = new HashTable();
        int start = table.capacity();
        for ( int i = 0; i < RESIZE_TEST_SIZE; i++ )
        {
            table.insert( new FarmRecord( "id" + i, "Farm " + i, "Pigs",
                    "-32.0", "115.0" ) );
        }
        System.out.println( "  capacity " + start + " -> "
                + table.capacity() + " after " + RESIZE_TEST_SIZE
                + " inserts (" + table.getResizes() + " resizes)" );
        check( "table grew", table.capacity() > start
                && table.getResizes() > 0 );
        check( "no record lost while resizing",
                table.size() == RESIZE_TEST_SIZE );
        check( "records found after resizing",
                table.search( "id" + ( RESIZE_TEST_SIZE - 1 ) ) != null
                && table.search( "id0" ) != null );
    }

    // NAME:       summary
    // PURPOSE:    Print the load-factor behaviour and the performance
    //             analysis for the filled table.
    // IMPORTS:    table (HashTable)
    // EXPORTS:    none
    // ASSERTIONS: Pre: the table is filled
    //             Post: results are printed
    private static void summary( HashTable table )
    {
        System.out.println( "\n--- Load factor and performance summary "
                + "---" );
        System.out.println( "  " + table.statistics() );
        System.out.println( "  load factor is kept at or below "
                + HashTable.MAX_LOAD + "; the table starts at "
                + HashTable.START_SIZE + " buckets and doubles to the "
                + "next prime." );
        System.out.println( "  average case: insert, search and delete "
                + "are O(1): a successful search looks at about "
                + String.format( "%.2f", 1.0 + table.loadFactor() / 2.0 )
                + " nodes (1 + load factor / 2)." );
        System.out.println( "  worst case: O(n) if every key hashed to "
                + "one bucket; here the longest chain is only "
                + table.longestChain() + "." );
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
