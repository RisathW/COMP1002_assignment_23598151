// FILE:       CollectionRequest.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    One collection request.
// REFERENCE:  None.
// Last Mod:   17 October 2026

public class CollectionRequest
{
    private String requestId;
    private String farmId;
    private String farmName;
    private double feedstock;       // F in tonnes
    private double minutes;         // T in minutes
    private double priority;
    private int sequence;           // arrival order, breaks ties

    // NAME:       CollectionRequest (constructor)
    // PURPOSE:    Create a request.
    // IMPORTS:    requestId, farmId, farmName (String), feedstock, minutes,
    //             priority (double), sequence (int)
    // EXPORTS:    none
    // ASSERTIONS: Pre: values have been validated by the caller
    //             Post: the request holds the values
    public CollectionRequest( String requestId, String farmId,
            String farmName, double feedstock, double minutes,
            double priority, int sequence )
    {
        this.requestId = requestId;
        this.farmId = farmId;
        this.farmName = farmName;
        this.feedstock = feedstock;
        this.minutes = minutes;
        this.priority = priority;
        this.sequence = sequence;
    }

    // NAME:       getRequestId
    // PURPOSE:    The request's unique id.
    // IMPORTS:    none
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String getRequestId()
    {
        return requestId;
    }

    // NAME:       getFarmId
    // PURPOSE:    The farm to collect from.
    // IMPORTS:    none
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String getFarmId()
    {
        return farmId;
    }

    // NAME:       getFarmName
    // PURPOSE:    Name of the farm.
    // IMPORTS:    none
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String getFarmName()
    {
        return farmName;
    }

    // NAME:       getFeedstock
    // PURPOSE:    Estimated feedstock F in tonnes.
    // IMPORTS:    none
    // EXPORTS:    double
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public double getFeedstock()
    {
        return feedstock;
    }

    // NAME:       getMinutes
    // PURPOSE:    Transport time T in minutes (the sorting key).
    // IMPORTS:    none
    // EXPORTS:    double
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public double getMinutes()
    {
        return minutes;
    }

    // NAME:       getPriority
    // PURPOSE:    The calculated collection priority P.
    // IMPORTS:    none
    // EXPORTS:    double
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public double getPriority()
    {
        return priority;
    }

    // NAME:       getSequence
    // PURPOSE:    Arrival number of the request (1 = first).
    // IMPORTS:    none
    // EXPORTS:    int
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public int getSequence()
    {
        return sequence;
    }

    // NAME:       comesBefore
    // PURPOSE:    Must this request be collected before another one?
    // IMPORTS:    other (CollectionRequest)
    // EXPORTS:    boolean
    // ASSERTIONS: Pre: other is not null
    //             Post: nothing changes
    public boolean comesBefore( CollectionRequest other )
    {
        boolean before;
        if ( priority != other.priority )
        {
            before = priority > other.priority;
        }
        else if ( feedstock != other.feedstock )
        {
            before = feedstock > other.feedstock;
        }
        else
        {
            before = sequence < other.sequence;
        }
        return before;
    }

    // NAME:       shortLabel
    // PURPOSE:    Short text for heap printouts, e.g.
    // IMPORTS:    none
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String shortLabel()
    {
        return requestId + "(P=" + String.format( "%.1f", priority ) + ")";
    }

    // NAME:       toString
    // PURPOSE:    Full one-line description of the request.
    // IMPORTS:    none
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String toString()
    {
        return String.format( "%s farm=%s (%s) F=%.1f t T=%.1f min "
                + "P=%.2f", requestId, farmId, farmName, feedstock,
                minutes, priority );
    }
}
