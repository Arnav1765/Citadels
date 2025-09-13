package citadels;

import java.util.List;

/**
 * Serializable snapshot of the game's state used for saving/loading.
 */
public class GameState{

    /**
     * The list of players stored at the time of saving the game.
     */
    public List<Player> players;

    /**
     * The list of district cards in the shared deck during save state.
     */
    public List<DistrictCard> districtDeck;

    /**
     * The index of the crowned player when the game was saved.
     */
    public int crownedPlayerIndex;

    /**
     * The rank of the character who was assassinated at the time of save.
     */
    public int killedRank;

    /**
     * The rank of the character targeted by the Thief at the time of save.
     */
    public int stolenRank;

    /**
     * The player who used the Thief's ability during the saved round.
     */
    public Player thiefPlayer;

    /**
     * The rank of the character currently taking their turn when saved.
     */
    public int currentRank;

    /**
     * The current state of the district deck when the game was saved.
     */
    public List<DistrictCard> deck;

    /**
     * Constructs a new GameState from the current game setup.
     */
    public GameState(List<Player> players, List<DistrictCard> districtDeck, int crownedPlayerIndex, int killedRank, int stolenRank, Player thiefPlayer, int currentRank){
        this.players = players;
        this.districtDeck = districtDeck;
        this.crownedPlayerIndex = crownedPlayerIndex;
        this.killedRank = killedRank;
        this.stolenRank = stolenRank;
        this.thiefPlayer = thiefPlayer;
        this.currentRank = currentRank;
    }
    public List<Player> getPlayers() {
        return players;
    }
    public int calculateFinalScore(Player player) {
        int score = 0;
        
        for (DistrictCard card : player.getCity()) {
            score += card.getCost();
            if (player.hasGreatWall()) {
                score += 1;
            }
        }
        if (player.hasImperialTreasury()) {
            score += player.getGold();
        }
        score += player.getBonusPoints();

        return score;
    }


    public List<DistrictCard> getDeck() {
        return deck;
    }

    public int getCrownedPlayerIndex() {
        return crownedPlayerIndex;
    }
    public void setCrownedPlayerIndex(int index) {
        this.crownedPlayerIndex = index;
    }

    public int getKilledRank() {
        return killedRank;
    }

    public void setKilledRank(int rank) {
        this.killedRank = rank;
    }
    
    public int getStolenRank() {
        return stolenRank;
    }

    public Player getThiefPlayer() {
        return thiefPlayer;
    }

    public void setStolenRank(int rank) {
        this.stolenRank = rank;
    }

    public int getCurrentRank() {
        return currentRank;
    }
    
}