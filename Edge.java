// FILE:       Edge.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    One connection in a location's adjacency list.
// REFERENCE:  Lecture 4 (Linked Lists), Lecture 6 (Graphs).
// Last Mod:   20 October 2026

public class Edge
{
    private int to;
    private double minutes;
    private Edge next;

    // NAME:       Edge (constructor)
    // PURPOSE:    Create a connection to another location.
    // IMPORTS:    to (int) position of the other location, minutes (double)
    //             travel time, next (Edge) rest of list
    // EXPORTS:    none
    // ASSERTIONS: Pre: minutes > 0
    //             Post: the edge holds the three values
    public Edge( int to, double minutes, Edge next )
    {
        this.to = to;
        this.minutes = minutes;
        this.next = next;
    }

    // NAME:       getTo
    // PURPOSE:    Position of the location this edge leads to.
    // IMPORTS:    none
    // EXPORTS:    int
    // ASSERTIONS: Pre: none
    //             Post: the value is returned, nothing changes
    public int getTo()
    {
        return to;
    }

    // NAME:       getMinutes
    // PURPOSE:    Travel time of this edge.
    // IMPORTS:    none
    // EXPORTS:    double (minutes)
    // ASSERTIONS: Pre: none
    //             Post: the value is returned, nothing changes
    public double getMinutes()
    {
        return minutes;
    }

    // NAME:       getNext
    // PURPOSE:    Next edge in the same adjacency list (or null).
    // IMPORTS:    none
    // EXPORTS:    Edge
    // ASSERTIONS: Pre: none
    //             Post: the value is returned, nothing changes
    public Edge getNext()
    {
        return next;
    }
}
