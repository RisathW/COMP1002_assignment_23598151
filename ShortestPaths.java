// FILE:       ShortestPaths.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    The result of one Dijkstra run: the shortest time from one
//             source location to every location, and the previous location on
//             each route (Module 1).
// REFERENCE:  Cormen et al., Introduction to Algorithms, 4th ed.
// Last Mod:   27 October 2026

public class ShortestPaths
{
    public static final int NO_PREVIOUS = -1;

    private int source;
    private double[] minutes;
    private int[] previous;

    // NAME:       ShortestPaths (constructor)
    // PURPOSE:    Start with every location unreachable.
    // IMPORTS:    source (int) start location, size (int) location count
    // EXPORTS:    none
    // ASSERTIONS: Pre: 0 <= source < size
    //             Post: distances are infinity except the source (0)
    public ShortestPaths( int source, int size )
    {
        this.source = source;
        this.minutes = new double[size];
        this.previous = new int[size];
        for ( int i = 0; i < size; i++ )
        {
            minutes[i] = Double.POSITIVE_INFINITY;
            previous[i] = NO_PREVIOUS;
        }
        minutes[source] = 0.0;
    }

    // NAME:       getSource
    // PURPOSE:    Position of the source location.
    // IMPORTS:    none
    // EXPORTS:    int
    // ASSERTIONS: Pre: none
    //             Post: the value is returned, nothing changes
    public int getSource()
    {
        return source;
    }

    // NAME:       size
    // PURPOSE:    Number of locations covered.
    // IMPORTS:    none
    // EXPORTS:    int
    // ASSERTIONS: Pre: none
    //             Post: the value is returned, nothing changes
    public int size()
    {
        return minutes.length;
    }

    // NAME:       getMinutes
    // PURPOSE:    Shortest time from the source to a location.
    // IMPORTS:    location (int)
    // EXPORTS:    double (infinity when not reachable)
    // ASSERTIONS: Pre: 0 <= location < size()
    //             Post: the value is returned, nothing changes
    public double getMinutes( int location )
    {
        return minutes[location];
    }

    // NAME:       setMinutes
    // PURPOSE:    Record a better time for a location.
    // IMPORTS:    location (int), value (double)
    // EXPORTS:    none
    // ASSERTIONS: Pre: 0 <= location < size()
    //             Post: the time is stored
    public void setMinutes( int location, double value )
    {
        minutes[location] = value;
    }

    // NAME:       getPrevious
    // PURPOSE:    The location before this one on the shortest route.
    // IMPORTS:    location (int)
    // EXPORTS:    int (NO_PREVIOUS for the source or unreachable)
    // ASSERTIONS: Pre: 0 <= location < size()
    //             Post: the value is returned, nothing changes
    public int getPrevious( int location )
    {
        return previous[location];
    }

    // NAME:       setPrevious
    // PURPOSE:    Record the location before this one on the route.
    // IMPORTS:    location (int), before (int)
    // EXPORTS:    none
    // ASSERTIONS: Pre: 0 <= location < size()
    //             Post: the value is stored
    public void setPrevious( int location, int before )
    {
        previous[location] = before;
    }

    // NAME:       reaches
    // PURPOSE:    Can the source reach this location?
    // IMPORTS:    location (int)
    // EXPORTS:    boolean
    // ASSERTIONS: Pre: 0 <= location < size()
    //             Post: true when the time is not infinity
    public boolean reaches( int location )
    {
        return minutes[location] != Double.POSITIVE_INFINITY;
    }
}
