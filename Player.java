package citadels;

import java.util.*;

/**
 * Represents a player in the Citadels game.
 * Tracks name, gold, hand, city, and character.
 */

public class Player{

    /**
     * The name of the player, such as "Player 1".
     */
    private String name;

    /**
     * The district cards currently held in the player’s hand.
     */
    private List <DistrictCard> hand;

    /**
     * The district cards the player has built in their city.
     */
    private List <DistrictCard> city;

    /**
     * The amount of gold the player has available.
     */
    private int gold;

    /**
     * The character card assigned to the player for the current round.
     */
    private CharacterCard character;

    /**
     * Whether the player has built the Haunted City district.
     */
    private boolean hasHauntedCity = false;

    /**
     * Whether the player has built the Great Wall district.
     */
    private boolean hasGreatWall = false;

    /**
     * Whether the player has built the Imperial Treasury district.
     */
    private boolean hasImperialTreasury = false;

    /**
     * Bonus points earned from special purple districts.
     */
    private int bonusPoints = 0;

    /**
     * A special set of built districts tracked separately (e.g. Citadel).
     */
    private List<DistrictCard> citadel = new ArrayList<>();



    public Player(String name){
        this.name = name;
        this.hand = new ArrayList<>();
        this.city = new ArrayList<>();
        this.gold = 2;
    }

    public String getName(){
        return name;
    }

    public List<DistrictCard> getHand(){
        return hand;
    }

    public List<DistrictCard> getCity(){
        return city;
    }

    public int getGold(){
        return gold;
    }
    /**
     * Adds the specified amount of gold to the player.
     * @param amount gold to add
     */
    public void addGold(int amount){
        gold+=amount;
    }
    /**
     * Spends the specified amount of gold.
     * @param amount gold to deduct
     */

    public void spendGold(int amount){
        gold-=amount;
    }

    public CharacterCard getCharacter(){
        return character;
    }
    /**
     * Sets this player's character for the round.
     * @param character the CharacterCard
     */
    public void setCharacter(CharacterCard character){
        this.character = character;
    }
    /**
     * draws this player's character for the round.
     * @param card the DistrictCard
     */
    public void drawDistrictCard(DistrictCard card){
        hand.add(card);
    }
    /**
     * Attempts to build a district from the player's hand.
     * Prevents duplicates and checks affordability.
     * @param card the DistrictCard to build
     * @return true if built, false otherwise
     */
    public boolean buildDistrictCard(DistrictCard card) {
        for (DistrictCard c : hand) {
            if (c.getName().equalsIgnoreCase(card.getName())) {
                for (DistrictCard built : city) {
                    if (built.getName().equalsIgnoreCase(card.getName())) {
                        return false;
                    }
                }
                if (gold >= c.getCost()) {
                    hand.remove(c);
                    city.add(c);
                    gold -= c.getCost();
                    return true;
                }
                return false;
            }
        }
        return false;
    }

    public boolean hasHauntedCity() {
        return hasHauntedCity;
    }
    public void setGold(int gold) {
        this.gold = gold;
    }

    public void setHasHauntedCity(boolean value) {
        this.hasHauntedCity = value;
    }

    public boolean hasGreatWall() {
        return hasGreatWall;
    }

    public void setHasGreatWall(boolean value) {
        this.hasGreatWall = value;
    }

    public boolean hasImperialTreasury() {
        return hasImperialTreasury;
    }

    public void setHasImperialTreasury(boolean value) {
        this.hasImperialTreasury = value;
    }

    public void addBonusPoints(int points) {
        this.bonusPoints += points;
    }

    public int getBonusPoints() {
        return bonusPoints;
    }

    public void setHand(List<DistrictCard> newHand) {
        this.hand = newHand;
    }

    public List<DistrictCard> getCitadel() {
        return citadel;
    }
    @Override
    public String toString() {
        return name + " (Gold: " + gold + ", City size: " + city.size() + ", Hand size: " + hand.size() + ")";
    }

    

}