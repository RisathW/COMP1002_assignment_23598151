// FILE:       FarmRecord.java
// AUTHOR:     Risath Athsara Wijethunga
// USERNAME:   23598151
// UNIT:       COMP1002 Data Structures and Algorithms
// PURPOSE:    One farm from the Farm Transparency Project data set.
// REFERENCE:  Farm Transparency Project map (data source).
// Last Mod:   27 October 2026

public class FarmRecord
{
    public static final int MAX_ID_LENGTH = 32;
    public static final double MIN_LAT = -90.0;
    public static final double MAX_LAT = 90.0;
    public static final double MIN_LNG = -180.0;
    public static final double MAX_LNG = 180.0;
    public static final String DEFAULT_COUNTRY = "Australia";
    public static final String FLOAT_SUFFIX = ".0";

    private String farmId;
    private String name;
    private String species;
    private double lat;
    private double lng;
    private String streetNum;
    private String street;
    private String suburb;
    private String state;
    private String postcode;
    private String country;
    private String status;

    // NAME:       FarmRecord (constructor, full)
    // PURPOSE:    Build a record from text fields (as read from the CSV).
    // IMPORTS:    the twelve text fields of a farm
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: a valid record exists
    public FarmRecord( String farmId, String name, String species,
            String lat, String lng, String streetNum, String street,
            String suburb, String state, String postcode, String country,
            String status )
    {
        this.farmId = checkId( farmId );
        this.name = checkName( name );
        this.lat = checkNumber( lat, "Latitude", MIN_LAT, MAX_LAT );
        this.lng = checkNumber( lng, "Longitude", MIN_LNG, MAX_LNG );
        this.species = clean( species );
        this.streetNum = clean( streetNum );
        this.street = clean( street );
        this.suburb = clean( suburb );
        this.state = clean( state );
        this.postcode = cleanPostcode( postcode );
        this.country = clean( country );
        this.status = clean( status );
    }

    // NAME:       FarmRecord (constructor, short)
    // PURPOSE:    Build a record from only the required fields.
    // IMPORTS:    farmId, name, species, lat, lng (all String)
    // EXPORTS:    none
    // ASSERTIONS: Pre: none
    //             Post: a valid record exists
    public FarmRecord( String farmId, String name, String species,
            String lat, String lng )
    {
        this( farmId, name, species, lat, lng, "", "", "", "", "",
                DEFAULT_COUNTRY, "" );
    }

    // NAME:       checkId
    // PURPOSE:    Validate a FarmID: 1 to 32 letters, digits, '-' or '_'.
    // IMPORTS:    id (String)
    // EXPORTS:    String - the trimmed id
    // ASSERTIONS: Pre: none
    //             Post: the id is valid, or an exception was thrown
    public static String checkId( String id )
    {
        String text = clean( id );
        if ( text.isEmpty() )
        {
            throw new IllegalArgumentException( "FarmID is missing" );
        }
        if ( text.length() > MAX_ID_LENGTH )
        {
            throw new IllegalArgumentException( "FarmID '" + text
                    + "' is too long" );
        }
        for ( int i = 0; i < text.length(); i++ )
        {
            if ( !isIdCharacter( text.charAt( i ) ) )
            {
                throw new IllegalArgumentException( "FarmID '" + text
                        + "' has an invalid character '"
                        + text.charAt( i ) + "'" );
            }
        }
        return text;
    }

    // NAME:       getFarmId
    // PURPOSE:    The unique id from the website (never modified).
    // IMPORTS:    none
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String getFarmId()
    {
        return farmId;
    }

    // NAME:       getName
    // PURPOSE:    The farm name.
    // IMPORTS:    none
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String getName()
    {
        return name;
    }

    // NAME:       getSpecies
    // PURPOSE:    The animal species kept.
    // IMPORTS:    none
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String getSpecies()
    {
        return species;
    }

    // NAME:       getLat
    // PURPOSE:    Latitude of the farm.
    // IMPORTS:    none
    // EXPORTS:    double
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public double getLat()
    {
        return lat;
    }

    // NAME:       getLng
    // PURPOSE:    Longitude of the farm.
    // IMPORTS:    none
    // EXPORTS:    double
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public double getLng()
    {
        return lng;
    }

    // NAME:       toString
    // PURPOSE:    One-line summary of the farm.
    // IMPORTS:    none
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String toString()
    {
        return farmId + " | " + name + " | " + species + " | "
                + String.format( "(%.6f, %.6f)", lat, lng ) + " | "
                + suburb;
    }

    // NAME:       toDetailedString
    // PURPOSE:    Every field, one per line (used when a search succeeds).
    // IMPORTS:    none
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    public String toDetailedString()
    {
        return "  FarmID  : " + farmId + "\n"
             + "  Name    : " + name + "\n"
             + "  Species : " + species + "\n"
             + "  Lat,Lng : " + lat + ", " + lng + "\n"
             + "  Address : " + streetNum + " " + street + ", " + suburb
             + " " + state + " " + postcode + ", " + country + "\n"
             + "  Status  : " + status;
    }

    // ----------------------------------------------------------
    // Private methods
    // ----------------------------------------------------------

    // NAME:       isIdCharacter
    // PURPOSE:    Is this character allowed in a FarmID?
    // IMPORTS:    c (char)
    // EXPORTS:    boolean
    // ASSERTIONS: Pre: none
    //             Post: nothing changes
    private static boolean isIdCharacter( char c )
    {
        return ( c >= 'a' && c <= 'z' ) || ( c >= 'A' && c <= 'Z' )
                || ( c >= '0' && c <= '9' ) || c == '-' || c == '_';
    }

    // NAME:       checkName
    // PURPOSE:    A farm name must not be empty.
    // IMPORTS:    name (String)
    // EXPORTS:    String - the trimmed name
    // ASSERTIONS: Pre: none
    //             Post: the name is not empty, or an exception was thrown
    private static String checkName( String name )
    {
        String text = clean( name );
        if ( text.isEmpty() )
        {
            throw new IllegalArgumentException( "Farm name is empty" );
        }
        return text;
    }

    // NAME:       checkNumber
    // PURPOSE:    Parse a number and check it is inside [min, max].
    // IMPORTS:    text (String), label (String) for messages, min (double),
    //             max (double)
    // EXPORTS:    double
    // ASSERTIONS: Pre: none
    //             Post: the value is in range, or an exception was thrown
    private static double checkNumber( String text, String label,
            double min, double max )
    {
        double value;
        try
        {
            value = Double.parseDouble( clean( text ) );
        }
        catch ( NumberFormatException e )
        {
            throw new IllegalArgumentException( label + " '" + text
                    + "' is not a number" );
        }
        if ( Double.isNaN( value ) || value < min || value > max )
        {
            throw new IllegalArgumentException( label + " " + text
                    + " is out of range" );
        }
        return value;
    }

    // NAME:       clean
    // PURPOSE:    Trim a text value; null becomes "".
    // IMPORTS:    text (String)
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: never null
    private static String clean( String text )
    {
        String result = "";
        if ( text != null )
        {
            result = text.trim();
        }
        return result;
    }

    // NAME:       cleanPostcode
    // PURPOSE:    The website exports "6084.0"; remove the ".0".
    // IMPORTS:    text (String)
    // EXPORTS:    String
    // ASSERTIONS: Pre: none
    //             Post: never null
    private static String cleanPostcode( String text )
    {
        String result = clean( text );
        if ( result.endsWith( FLOAT_SUFFIX ) )
        {
            result = result.substring( 0,
                    result.length() - FLOAT_SUFFIX.length() );
        }
        return result;
    }
}
