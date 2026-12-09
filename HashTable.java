// FILE:       HashTable.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    Module 2 - hash table of FarmRecords keyed by FarmID.
// REFERENCE:  Lecture 7 (Hashtables), Prac 07.
// REQUIRES:   HashNode.java, FarmRecord.java
// Last Mod:   23 October 2026

public class HashTable
{
    public static final int START_SIZE = 31;           // prime
    public static final double MAX_LOAD = 0.7;
    public static final int MULTIPLIER = 37;       // prime, != START_SIZE
    public static final int GROWTH_FACTOR = 2;
    public static final int FIRST_PRIME = 2;

    private HashNode[] buckets;
    private int count;
    private int collisions;
    private int resizes;

    // NAME:       HashTable (constructor)
    // PURPOSE:    Create an empty table with START_SIZE buckets.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the table is empty
    public HashTable()
    {
        buckets = new HashNode[START_SIZE];
        count = 0;
        collisions = 0;
        resizes = 0;
    }

    // NAME:       hash
    // PURPOSE:    Bucket number of a key in the current table.
    // IMPORTS:    key (String)
    // EXPORTS:    int, 0 <= result < capacity()
    // ASSERTIONS: Pre: key is not null
    //             Post: nothing changes
    public int hash( String key )
    {
        return hashFor( key, buckets.length );
    }

    // NAME:       insert
    // PURPOSE:    Add a farm record.
    // IMPORTS:    record (FarmRecord)
    // EXPORTS:    boolean - false for null or a duplicate FarmID
    // ASSERTIONS: Pre: none
    //             Post: the record is stored once when true is returned
    public boolean insert( FarmRecord record )
    {
        boolean added = false;
        if ( record != null && search( record.getFarmId() ) == null )
        {
            if ( ( double ) ( count + 1 ) / buckets.length > MAX_LOAD )
            {
                resize();
            }
            int bucket = hash( record.getFarmId() );
            if ( buckets[bucket] != null )
            {
                collisions++;
            }
            buckets[bucket] = new HashNode( record, buckets[bucket] );
            count++;
            added = true;
        }
        return added;
    }

    // NAME:       search
    // PURPOSE:    Find a record by FarmID.
    // IMPORTS:    farmId (String)
    // EXPORTS:    FarmRecord (null when there is no such FarmID)
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public FarmRecord search( String farmId )
    {
        FarmRecord found = null;
        if ( farmId != null )
        {
            HashNode current = buckets[hash( farmId )];
            while ( current != null && found == null )
            {
                if ( current.getRecord().getFarmId().equals( farmId ) )
                {
                    found = current.getRecord();
                }
                current = current.getNext();
            }
        }
        return found;
    }

    // NAME:       delete
    // PURPOSE:    Remove a record by FarmID.
    // IMPORTS:    farmId (String)
    // EXPORTS:    boolean - false when the FarmID is not in the table
    // ASSERTIONS: Pre: none
    //             Post: the record is gone when true is returned
    public boolean delete( String farmId )
    {
        boolean removed = false;
        if ( farmId != null )
        {
            int bucket = hash( farmId );
            HashNode previous = null;
            HashNode current = buckets[bucket];
            while ( current != null && !removed )
            {
                if ( current.getRecord().getFarmId().equals( farmId ) )
                {
                    unlink( bucket, previous, current );
                    removed = true;
                }
                previous = current;
                current = current.getNext();
            }
        }
        return removed;
    }

    // NAME:       chainToString
    // PURPOSE:    The chain in one bucket (used by the collision demo).
    // IMPORTS:    bucket (int)
    // EXPORTS:    String, e.g. "bucket[12]: a1b2c -> d3e4f"
    // ASSERTIONS: Pre: 0 <= bucket < capacity()
    //             Post: nothing changes
    public String chainToString( int bucket )
    {
        String text = "bucket[" + bucket + "]: ";
        HashNode current = buckets[bucket];
        if ( current == null )
        {
            text += "(empty)";
        }
        while ( current != null )
        {
            text += current.getRecord().getFarmId();
            if ( current.getNext() != null )
            {
                text += " -> ";
            }
            current = current.getNext();
        }
        return text;
    }

    // NAME:       chainLength
    // PURPOSE:    Number of records in one bucket.
    // IMPORTS:    bucket (int)
    // EXPORTS:    int
    // ASSERTIONS: Pre: 0 <= bucket < capacity()
    //             Post: nothing changes
    public int chainLength( int bucket )
    {
        int length = 0;
        for ( HashNode n = buckets[bucket]; n != null; n = n.getNext() )
        {
            length++;
        }
        return length;
    }

    // NAME:       longestChain
    // PURPOSE:    Length of the longest chain (the worst-case search).
    // IMPORTS:    none
    // EXPORTS:    int
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public int longestChain()
    {
        int longest = 0;
        for ( int i = 0; i < buckets.length; i++ )
        {
            longest = Math.max( longest, chainLength( i ) );
        }
        return longest;
    }

    // NAME:       emptyBuckets
    // PURPOSE:    Number of buckets with no record.
    // IMPORTS:    none
    // EXPORTS:    int
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public int emptyBuckets()
    {
        int empty = 0;
        for ( int i = 0; i < buckets.length; i++ )
        {
            if ( buckets[i] == null )
            {
                empty++;
            }
        }
        return empty;
    }

    // NAME:       allRecords
    // PURPOSE:    Every stored record, in bucket order.
    // IMPORTS:    none
    // EXPORTS:    FarmRecord[]
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public FarmRecord[] allRecords()
    {
        FarmRecord[] all = new FarmRecord[count];
        int position = 0;
        for ( int i = 0; i < buckets.length; i++ )
        {
            for ( HashNode n = buckets[i]; n != null; n = n.getNext() )
            {
                all[position] = n.getRecord();
                position++;
            }
        }
        return all;
    }

    // NAME:       size
    // PURPOSE:    Number of stored records.
    // IMPORTS:    none
    // EXPORTS:    int
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public int size()
    {
        return count;
    }

    // NAME:       capacity
    // PURPOSE:    Number of buckets.
    // IMPORTS:    none
    // EXPORTS:    int (always prime)
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public int capacity()
    {
        return buckets.length;
    }

    // NAME:       loadFactor
    // PURPOSE:    Records per bucket.
    // IMPORTS:    none
    // EXPORTS:    double
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public double loadFactor()
    {
        return ( double ) count / buckets.length;
    }

    // NAME:       getCollisions
    // PURPOSE:    How many inserts landed in a bucket that was not empty.
    // IMPORTS:    none
    // EXPORTS:    int
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public int getCollisions()
    {
        return collisions;
    }

    // NAME:       getResizes
    // PURPOSE:    How many times the table has grown.
    // IMPORTS:    none
    // EXPORTS:    int
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public int getResizes()
    {
        return resizes;
    }

    // NAME:       statistics
    // PURPOSE:    One-line summary of the table.
    // IMPORTS:    none
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String statistics()
    {
        return String.format( "records=%d capacity=%d load factor=%.3f "
                + "collisions=%d resizes=%d longest chain=%d "
                + "empty buckets=%d", count, buckets.length, loadFactor(),
                collisions, resizes, longestChain(), emptyBuckets() );
    }

    // NAME:       isPrime
    // PURPOSE:    Is n a prime number?
    // IMPORTS:    n (int)
    // EXPORTS:    boolean
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public static boolean isPrime( int n )
    {
        boolean prime = n >= FIRST_PRIME;
        for ( int d = FIRST_PRIME; prime && d * d <= n; d++ )
        {
            prime = n % d != 0;
        }
        return prime;
    }

    // NAME:       nextPrime
    // PURPOSE:    The smallest prime that is at least n.
    // IMPORTS:    n (int)
    // EXPORTS:    int
    // ASSERTIONS: Pre: none
    //             Post: result >= n and isPrime( result )
    public static int nextPrime( int n )
    {
        int candidate = Math.max( n, FIRST_PRIME );
        while ( !isPrime( candidate ) )
        {
            candidate++;
        }
        return candidate;
    }

    // ----------------------------------------------------------
    // Private methods
    // ----------------------------------------------------------

    // NAME:       hashFor
    // PURPOSE:    Modulo hash: h = (h * 37 + character) % size for every
    //             character.
    // IMPORTS:    key (String), size (int) number of buckets
    // EXPORTS:    int, 0 <= result < size
    // ASSERTIONS: Pre: key is not null, size > 0
    //             Post: nothing changes
    private static int hashFor( String key, int size )
    {
        long h = 0;
        for ( int i = 0; i < key.length(); i++ )
        {
            h = ( h * MULTIPLIER + key.charAt( i ) ) % size;
        }
        return ( int ) h;
    }

    // NAME:       unlink
    // PURPOSE:    Remove one node from a chain.
    // IMPORTS:    bucket (int), previous (HashNode) node before the one to
    //             remove (null if it is the first), node (HashNode)
    // EXPORTS:    none
    // ASSERTIONS: Pre: node is in the chain of this bucket
    //             Post: node is no longer in the chain; count is one less
    private void unlink( int bucket, HashNode previous, HashNode node )
    {
        if ( previous == null )
        {
            buckets[bucket] = node.getNext();
        }
        else
        {
            previous.setNext( node.getNext() );
        }
        count--;
    }

    // NAME:       resize
    // PURPOSE:    Make the table about twice as big (next prime) and move
    //             every node to its new bucket.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: capacity is larger and prime; no record is lost
    private void resize()
    {
        HashNode[] old = buckets;
        buckets = new HashNode[nextPrime( old.length * GROWTH_FACTOR )];
        for ( int i = 0; i < old.length; i++ )
        {
            HashNode current = old[i];
            while ( current != null )
            {
                HashNode next = current.getNext();
                int bucket = hash( current.getRecord().getFarmId() );
                current.setNext( buckets[bucket] );
                buckets[bucket] = current;
                current = next;
            }
        }
        resizes++;
    }
}
