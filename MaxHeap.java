// FILE:       MaxHeap.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    Module 3 - array-based binary max-heap of CollectionRequests.
// REFERENCE:  Lecture 8 (Heaps), Heapify Step by Step, Prac 08.
// REQUIRES:   CollectionRequest.java
// Last Mod:   22 October 2026

public class MaxHeap
{
    public static final int START_CAPACITY = 16;
    public static final int GROWTH_FACTOR = 2;
    public static final int CHILDREN = 2;

    private CollectionRequest[] heap;
    private int count;

    // NAME:       MaxHeap (constructor)
    // PURPOSE:    Create an empty heap.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the heap is empty
    public MaxHeap()
    {
        heap = new CollectionRequest[START_CAPACITY];
        count = 0;
    }

    // NAME:       size
    // PURPOSE:    Number of requests in the heap.
    // IMPORTS:    none
    // EXPORTS:    int
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public int size()
    {
        return count;
    }

    // NAME:       isEmpty
    // PURPOSE:    Is the heap empty?
    // IMPORTS:    none
    // EXPORTS:    boolean
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public boolean isEmpty()
    {
        return count == 0;
    }

    // NAME:       insert
    // PURPOSE:    Add a request at the end, then percolate it up.
    // IMPORTS:    request (CollectionRequest)
    // EXPORTS:    none
    // ASSERTIONS: Pre: request is not null
    //             Post: the request is in the heap and the heap property
    //                   holds
    public void insert( CollectionRequest request )
    {
        if ( count == heap.length )
        {
            grow();
        }
        heap[count] = request;
        percolateUp( count );
        count++;
    }

    // NAME:       peek
    // PURPOSE:    Look at the highest-priority request.
    // IMPORTS:    none
    // EXPORTS:    CollectionRequest (null when the heap is empty)
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public CollectionRequest peek()
    {
        CollectionRequest top = null;
        if ( count > 0 )
        {
            top = heap[0];
        }
        return top;
    }

    // NAME:       extractPriority
    // PURPOSE:    Remove and return the highest-priority request.
    // IMPORTS:    none
    // EXPORTS:    CollectionRequest (null when the heap is empty)
    // ASSERTIONS: Pre: none
    //             Post: the top request is removed and the heap property
    //                   holds
    public CollectionRequest extractPriority()
    {
        CollectionRequest top = null;
        if ( count > 0 )
        {
            top = heap[0];
            count--;
            heap[0] = heap[count];
            heap[count] = null;
            percolateDown( 0 );
        }
        return top;
    }

    // NAME:       findById
    // PURPOSE:    Find a waiting request by RequestID.
    // IMPORTS:    requestId (String)
    // EXPORTS:    CollectionRequest (null when not waiting)
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public CollectionRequest findById( String requestId )
    {
        CollectionRequest found = null;
        for ( int i = 0; i < count && found == null; i++ )
        {
            if ( heap[i].getRequestId().equals( requestId ) )
            {
                found = heap[i];
            }
        }
        return found;
    }

    // NAME:       findByFarm
    // PURPOSE:    Find a waiting request for a farm.
    // IMPORTS:    farmId (String)
    // EXPORTS:    CollectionRequest (null when the farm has none waiting)
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public CollectionRequest findByFarm( String farmId )
    {
        CollectionRequest found = null;
        for ( int i = 0; i < count && found == null; i++ )
        {
            if ( heap[i].getFarmId().equals( farmId ) )
            {
                found = heap[i];
            }
        }
        return found;
    }

    // NAME:       isValidHeap
    // PURPOSE:    Check the max-heap property for every parent and child.
    // IMPORTS:    none
    // EXPORTS:    boolean
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public boolean isValidHeap()
    {
        boolean valid = true;
        for ( int i = 1; i < count && valid; i++ )
        {
            valid = !heap[i].comesBefore( heap[parentOf( i )] );
        }
        return valid;
    }

    // NAME:       toArrayString
    // PURPOSE:    The heap array as text, e.g.
    // IMPORTS:    none
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String toArrayString()
    {
        String text = "[ ]  (empty heap)";
        if ( count > 0 )
        {
            text = "[ ";
            for ( int i = 0; i < count; i++ )
            {
                text += i + ":" + heap[i].shortLabel()
                        + ( i < count - 1 ? " | " : " ]" );
            }
        }
        return text;
    }

    // NAME:       toTreeString
    // PURPOSE:    The heap as a tree, one level per line.
    // IMPORTS:    none
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String toTreeString()
    {
        String text = "    (empty)\n";
        if ( count > 0 )
        {
            text = "";
            int start = 0;
            int width = 1;
            for ( int level = 0; start < count; level++ )
            {
                text += "    L" + level + ": ";
                for ( int i = start; i < Math.min( count, start + width );
                        i++ )
                {
                    text += heap[i].shortLabel() + "   ";
                }
                text += "\n";
                start += width;
                width *= CHILDREN;
            }
        }
        return text;
    }

    // ----------------------------------------------------------
    // Private methods
    // ----------------------------------------------------------

    // NAME:       parentOf
    // PURPOSE:    Index of the parent of a node.
    // IMPORTS:    index (int) > 0
    // EXPORTS:    int
    // ASSERTIONS: Pre: index > 0
    //             Post: nothing changes
    private int parentOf( int index )
    {
        return ( index - 1 ) / CHILDREN;
    }

    // NAME:       grow
    // PURPOSE:    Double the size of the heap array.
    // IMPORTS:    none
    // EXPORTS:    none
    // ASSERTIONS: Pre: the array is full
    //             Post: the array is twice as long, contents unchanged
    private void grow()
    {
        CollectionRequest[] bigger =
                new CollectionRequest[heap.length * GROWTH_FACTOR];
        for ( int i = 0; i < count; i++ )
        {
            bigger[i] = heap[i];
        }
        heap = bigger;
    }

    // NAME:       percolateUp
    // PURPOSE:    Swap a node with its parent while it must come first.
    // IMPORTS:    index (int)
    // EXPORTS:    none
    // ASSERTIONS: Pre: the rest of the heap satisfies the heap property
    //             Post: the heap property holds
    private void percolateUp( int index )
    {
        int current = index;
        while ( current > 0
                && heap[current].comesBefore( heap[parentOf( current )] ) )
        {
            swap( current, parentOf( current ) );
            current = parentOf( current );
        }
    }

    // NAME:       percolateDown
    // PURPOSE:    Swap a node with its better child until neither child must
    //             come before it.
    // IMPORTS:    index (int)
    // EXPORTS:    none
    // ASSERTIONS: Pre: both subtrees of index satisfy the heap property
    //             Post: the heap property holds
    private void percolateDown( int index )
    {
        int current = index;
        boolean moving = true;
        while ( moving )
        {
            int best = current;
            int left = CHILDREN * current + 1;
            int right = left + 1;
            if ( left < count && heap[left].comesBefore( heap[best] ) )
            {
                best = left;
            }
            if ( right < count && heap[right].comesBefore( heap[best] ) )
            {
                best = right;
            }
            moving = best != current;
            if ( moving )
            {
                swap( current, best );
                current = best;
            }
        }
    }

    // NAME:       swap
    // PURPOSE:    Exchange two items of the heap array.
    // IMPORTS:    a (int), b (int)
    // EXPORTS:    none
    // ASSERTIONS: Pre: a and b are valid indexes
    //             Post: the two items have changed places
    private void swap( int a, int b )
    {
        CollectionRequest temp = heap[a];
        heap[a] = heap[b];
        heap[b] = temp;
    }
}
