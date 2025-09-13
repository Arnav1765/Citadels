package citadels;

import java.util.*;
import citadels.Deck;

/**
 * Abstract class for all character cards (e.g., King, Assassin).
 * Each character has a name, rank, and a special ability.
 */
public abstract class CharacterCard{

    /**
     * The name of the character, such as "Assassin", "Thief", etc.
     */
    private final CharacterType type;

    /**
     * The rank of the character, which determines turn order (1–8).
     */
    private final int rank;

    public CharacterCard(CharacterType type, int rank){
        this.type = type;
        this.rank = rank;
    }

    public String getName(){
        return type.name().charAt(0) + type.name().substring(1).toLowerCase();
    }

    public int getRank(){
        return rank;
    }

    public String toString(){
        return '#' + rank + ": " + getName();
    }
    public CharacterType getType() {
        return type;
    }
    
    /**
     * Swaps the hands between two players.
     *
     * @param p1 the first player
     * @param p2 the second player
     */
    public void swapHands(Player p1, Player p2) {
        //helper for swapping hands(magician ability)
        List<DistrictCard> temp = new ArrayList<>(p1.getHand());
        p1.getHand().clear();
        p1.getHand().addAll(p2.getHand());
        p2.getHand().clear();
        p2.getHand().addAll(temp);
    }

    /**
     * Discards specific cards from the player's hand and draws the same number of new cards.
     * The player selects which cards to discard by index input.
     *
     * @param player the player performing the action
     * @param districtDeck the district card draw pile
     * @param scanner the scanner to read player input
     */
    public void discardAndDrawSpecific(Player player, List<DistrictCard> districtDeck, Scanner scanner) {
        List<DistrictCard> hand = player.getHand();
        if (hand.isEmpty()) {
            System.out.println("No cards to discard.");
            return;
        }
        System.out.println("You have " + hand.size() + " cards:");
        //showing all cards in hand and choosing N from them
        for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
            System.out.println((cardIndex + 1) + ": " + hand.get(cardIndex).toDisplayString());
        }

        System.out.println("Enter card numbers to discard (space-separated):");
        String[] input = scanner.nextLine().split(" ");
        List<DistrictCard> toDiscard = new ArrayList<>();

        for (String stringIndex : input) {
            int index = Integer.parseInt(stringIndex) - 1;
            if (index >= 0 && index < hand.size()) {
                toDiscard.add(hand.get(index));
            }
        }

        hand.removeAll(toDiscard);
        districtDeck.addAll(toDiscard);

        for (int i = 0; i < toDiscard.size(); i++) {
            if (!districtDeck.isEmpty()) {
                player.drawDistrictCard(districtDeck.remove(0));
            }
        }

        System.out.println("You discarded and drew " + toDiscard.size() + " card(s).");
    }

    /**
     * Discards all cards from the player's hand and draws the same number of new cards.
     *
     * @param player the player performing the action
     * @param districtDeck the district card draw pile
     */
    public void discardAllAndDrawSame(Player player, List<DistrictCard> districtDeck) {
        List<DistrictCard> hand = player.getHand();
        int numberOfCards = hand.size();

        districtDeck.addAll(hand);
        hand.clear();

        for (int i = 0; i < numberOfCards; i++) {
            if (!districtDeck.isEmpty()) {
                player.drawDistrictCard(districtDeck.remove(0));
            }
        }
        System.out.println(player.getName() + " discarded and drew " + numberOfCards + " card(s).");
        }

    /**
     * Allows the acting player to destroy a district in a target player's city.
     * Only possible if the acting player has enough gold (cost - 1).
     *
     * @param actingPlayer the player attempting to destroy
     * @param targetPlayer the player whose district is targeted
     * @param scanner the scanner for human input
     * @param isHuman true if acting player is human, false if AI
     */    
    public void destroyDistrict(Player actingPlayer, Player targetPlayer, Scanner scanner, boolean isHuman) {
        List<DistrictCard> city = targetPlayer.getCity();

        if (city.isEmpty()) {
            System.out.println(targetPlayer.getName() + " has no districts to destroy.");
            return;
        }

        DistrictCard chosenCard;

        if (isHuman) {
            System.out.println("Choose a district to destroy:");
            for (int i = 0; i < city.size(); i++) {
                System.out.println((i + 1) + ": " + city.get(i).toDisplayString());
            }
        
            try {
                int districtIndex = Integer.parseInt(scanner.nextLine().trim()) - 1;
        
                if (districtIndex < 0 || districtIndex >= city.size()) {
                    System.out.println("Invalid choice.");
                    return;
                }
        
                chosenCard = city.get(districtIndex);
            //handling invalid input without crashing the program
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                return;
            }
        }
         else {
            chosenCard = city.get(new Random().nextInt(city.size()));
        }

        //warlord's ability to destroy for 1 gold less than the cost
        int destroyCost = chosenCard.getCost() - 1;
        if (actingPlayer.getGold() >= destroyCost) {
            targetPlayer.getCity().remove(chosenCard);
            actingPlayer.spendGold(destroyCost);
            System.out.println(actingPlayer.getName() + " destroyed " + chosenCard.getName() + " for " + destroyCost + " gold.");
        } else {
            System.out.println("Cannot afford to destroy " + chosenCard.getName() + ".");
        }
    }

    /**
     * Awards 1 gold to the player for each district they have of a given color.
     *
     * @param player the player receiving gold
     * @param districtColour the color of districts that award gold
     */
    public void bonusDistrictGold(Player player, String districtColour) {
        //helper method to apply bonus according to the district colour
        for (DistrictCard card : player.getCity()) {
            if (card.getColour().equalsIgnoreCase(districtColour)) {
                player.addGold(1);
            }
        }
    }

    /**
     * Draws two cards from the top of the deck, shows them to the human player,
     * lets them pick one to keep, and returns the other to the bottom.
     */
    public void drawTwoKeepOne(Player player, List<DistrictCard> districtDeck, Scanner scanner) {
        //if enough cards in the deck are not there
        if (districtDeck.size() < 2) {
            player.addGold(2);
            System.out.println("Not enough cards to draw two. You take 2 gold instead.");
            return;
        }

        DistrictCard first = districtDeck.remove(0);
        DistrictCard second = districtDeck.remove(0);

        System.out.println("You drew two cards:");
        System.out.println("1: " + first.toDisplayString());
        System.out.println("2: " + second.toDisplayString());

        int choice;
        while (true) {
            System.out.print("Enter the number of the card you want to keep (1 or 2): ");
            String line = scanner.nextLine().trim();
            try {
                choice = Integer.parseInt(line);
                if (choice == 1 || choice == 2) break;
            } catch (NumberFormatException ignored) {}

            //choosing between the two drawn cards
            System.out.println("Please enter 1 or 2.");
        }

        if (choice == 1) {
            player.drawDistrictCard(first);
            districtDeck.add(second);
            System.out.println("You kept " + first.getName() + " and returned " + second.getName() + ".");
        } else {
            player.drawDistrictCard(second);
            districtDeck.add(first);
            System.out.println("You kept " + second.getName() + " and returned " + first.getName() + ".");
        }
    }

    /**
     * Uses the special ability of the character.
     * Default abilities are implemented here; overridden by some subclasses.
     */
    public void useAbility(Player currentPlayer, List<Player> players, List<DistrictCard> districtDeck, Scanner scanner, Commands commands) {
        String characterName = getName();
        int selfIndex = players.indexOf(currentPlayer);

        if (type == CharacterType.MAGICIAN) {
            if (selfIndex == 0) {
                System.out.println("Choose [exchange/discard and draw]:");
                String choice = new Scanner(System.in).nextLine().trim().toLowerCase();

                //magician cannot trade with themselves
                if (choice.equals("exchange")) {
                    System.out.println("Enter player number to trade with (not yourself):");
                    int target = Integer.parseInt(scanner.nextLine());

                    //if target is appropriate
                    if (target >= 1 && target <= players.size() && target != selfIndex + 1) {
                        Player other = players.get(target - 1);
                        swapHands(currentPlayer, other);
                        System.out.println("You swapped hands with Player " + target);
                    } else {
                        System.out.println("Invalid target.");
                    }

                } 
                else if (choice.equals("discard and draw")) {
                    discardAndDrawSpecific(currentPlayer, districtDeck, scanner);
                } 
                else {
                    System.out.println("Invalid choice.");
                }
            } 
            else {
                //ai selects random
                if (new Random().nextBoolean()) {
                    int target;
                    do {
                        target = new Random().nextInt(players.size());
                    } while (target == selfIndex);

                    Player other = players.get(target);
                    swapHands(currentPlayer, other);
                    System.out.println(currentPlayer.getName() + " swapped hands with " + other.getName());
                } else {
                    discardAllAndDrawSame(currentPlayer, districtDeck);
                }
            }
        }

        if (type == CharacterType.WARLORD) {
            bonusDistrictGold(currentPlayer, "red");
        
            if (selfIndex == 0) {
                while (true) {
                    System.out.println("Choose a player (only the number) to destroy a district from:");
                    commands.displayAll();
                    String line = scanner.nextLine().trim();
                    int playerIndex;
        
                    try {
                        playerIndex = Integer.parseInt(line) - 1;
                    } catch (NumberFormatException e) {
                        System.out.println("please type only the player number");
                        continue;
                    }
        
                    //disallow out‐of‐range
                    if (playerIndex <= 0 || playerIndex >= players.size()) {
                        System.out.println("please type only the player number");
                        continue;
                    }
        
                    Player target = players.get(playerIndex);
                    if (target.getCity().size() >= 8) {
                        System.out.println("This player's city is complete and cannot be destroyed.");
                        continue;
                    }
        
                    //valid choice
                    destroyDistrict(currentPlayer, target, scanner, true);
                    break;
                }
            } else {
                //AI turn picking a random opponent
                Player target;
                do {
                    target = players.get(new Random().nextInt(players.size()));
                } while (target == currentPlayer);
                destroyDistrict(currentPlayer, target, scanner, false);
            }
        }
        
        //bonus is applied according to the district colour
        if (type == CharacterType.KING) {
            bonusDistrictGold(currentPlayer, "yellow");
        } else if (type == CharacterType.BISHOP) {
            bonusDistrictGold(currentPlayer, "blue");
        } else if (type == CharacterType.MERCHANT) {
            bonusDistrictGold(currentPlayer, "green");
            currentPlayer.addGold(1);
        }
    }

}