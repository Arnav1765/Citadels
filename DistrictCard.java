package citadels;

/**
 * Represents a buildable district card in the game.
 * Each district has a name, colour, cost, and optional special ability.
 */
public class DistrictCard{

    /**
     * The name of the district, such as "Watchtower" or "Temple".
     */
    private String name;

    /**
     * The colour of the district (e.g., "Red", "Blue", "Purple").
     */
    private String colour;

    /**
     * The cost to build this district, in gold coins.
     */
    private int cost;

    /**
     * The special ability text or effect description.
     * Can be null for standard districts.
     */
    private String special;

    public DistrictCard(String name, String colour, int cost, String special){
        this.name = name;
        this.colour = colour;
        this.cost = cost;
        this.special = special;
    }

    public String getName(){
        return name;
    }

    public String getColour(){
        return colour;
    }

    public int getCost(){
        return cost;
    }

    public String getSpecial(){
        return special;
    }

    /**
     * Returns a formatted string for display in UI.
     * 
     * @return formatted name, colour, and cost
     */
    public String toDisplayString(){
        String display = name + " [" + colour + cost + "]";
        if(special != null && !special.isEmpty()){
            display+= " (special: "+ special+ ")";
        }
        return display;
    }


}