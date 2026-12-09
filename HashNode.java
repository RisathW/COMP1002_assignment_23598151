// FILE:       HashNode.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    One link in a hash-table chain: a farm record and the next link
//             (Module 2).
// REFERENCE:  Lecture 4 (Linked Lists), Lecture 7 (Hashtables).
// REQUIRES:   FarmRecord.java
// Last Mod:   21 October 2026

public class HashNode
{
    private FarmRecord record;
    private HashNode next;

    // NAME:       HashNode (constructor)
    // PURPOSE:    Create a chain link.
    // IMPORTS:    record (FarmRecord), next (HashNode) rest of the chain
    // EXPORTS:    none
    // ASSERTIONS: Pre: record is not null
    //             Post: the link holds both values
    public HashNode( FarmRecord record, HashNode next )
    {
        this.record = record;
        this.next = next;
    }

    // NAME:       getRecord
    // PURPOSE:    The farm record stored in this link.
    // IMPORTS:    none
    // EXPORTS:    FarmRecord
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public FarmRecord getRecord()
    {
        return record;
    }

    // NAME:       getNext
    // PURPOSE:    The next link in the chain (or null).
    // IMPORTS:    none
    // EXPORTS:    HashNode
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public HashNode getNext()
    {
        return next;
    }

    // NAME:       setNext
    // PURPOSE:    Change the next link (used by insert, delete, resize).
    // IMPORTS:    next (HashNode)
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: the link points to next
    public void setNext( HashNode next )
    {
        this.next = next;
    }
}
