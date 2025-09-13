package citadels;

import java.util.*;

/**
 * Handles command-line interaction for the human player.
 * Parses commands and routes them to the appropriate game logic.
 */
public class Commands {

    /**
     * The list of players currently participating in the game.
     */
    private List<Player> players;

    /**
     * The shared deck of district cards available to draw from.
     */
    private List<DistrictCard> districtDeck;

    /**
     * Scanner used to read input from the player.
     */
    private Scanner scanner;

    /**
     * Indicates if the player has already taken gold or drawn cards this turn.
     */
    private boolean hasTakenResource;

    /**
     * Indicates if the player has already built a district this turn.
     */
    private boolean hasBuilt;

    /**
     * The number of districts built this turn. 
     * mainly for the architect ability.
     */
    private int buildCount;

    /**
     * Flag to enable or disable debug mode.
     */
    private boolean debugMode = false;

    /**
     * Reference to the main App instance controlling the game.
     */
    private App app;

    /**
     * To chec Whether the current player's turn is completed.
     */
    private boolean turnDone = false;

    private static final Map<String, String> CHARACTER_INFOS = new HashMap<>();
    static {
        CHARACTER_INFOS.put("Assassin",  "Assassin: choose a character number to kill, that character loses their turn in that round.");
        CHARACTER_INFOS.put("Thief",     "Thief: choose a character number to steal all their gold when they reveal. You can steal from everyone except the Assassin");
        CHARACTER_INFOS.put("Magician",  "Magician: swap your hand with another player or discard N cards and draw equal N cards.");
        CHARACTER_INFOS.put("King",      "King: +1 gold for every yellow district, you take the crown next round.");
        CHARACTER_INFOS.put("Bishop",    "Bishop: +1 gold for every blue district, immune to Warlord destruction.");
        CHARACTER_INFOS.put("Merchant",  "Merchant: +1 gold for every green district and +1 extra gold.");
        CHARACTER_INFOS.put("Architect", "Architect: draw 2 extra cards and may build up to 3 districts.");
        CHARACTER_INFOS.put("Warlord",   "Warlord: +1 gold for every red district and may destroy one district at (cost-1) gold.");
    }
    
    private static final Map<String, String> PURPLE_INFOS = new HashMap<>();
    static {
        PURPLE_INFOS.put("Library",    "Library: When you build this, draw 2 extra cards.");
        PURPLE_INFOS.put("University", "University: Even if you are assassinated, you may take an action during your turn (but you may not build a district card or use your character's power).");
        PURPLE_INFOS.put("Laboratory", "Laboratory: Once during your turn, you may discard a district card from your hand and receive one gold from the bank.");
    }
    

    public Commands(List<Player> players, List<DistrictCard> deck, Scanner scanner, App app) {
        this.players = players;
        this.districtDeck = deck;
        this.scanner = scanner;
        this.app = app;
    }
    /**
     * Handles a single player's turn by accepting typed commands.
     * @param currentPlayer the player whose turn it is
     */
    public void handle(Player currentPlayer) {

        hasTakenResource = false;
        hasBuilt = false;
        buildCount = 0;

        while (!turnDone) {
            System.out.print("> ");
            String input = scanner.nextLine().trim().toLowerCase();
            String[] parts = input.trim().split(" ");
            String command = parts[0];

    switch (command) {
        case "hand":
            displayHand(currentPlayer);
            break;

        case "gold":
            System.out.println("You have " + currentPlayer.getGold() + " gold.");
            break;

        case "collect":
            if (!hasTakenResource) {
                currentPlayer.addGold(2);
                System.out.println("You received 2 gold.");
                hasTakenResource = true;

                // prompt for Magician/Warlord ability immediately after (gold/card)
                if (currentPlayer.getCharacter() != null) {
                    CharacterType type = currentPlayer.getCharacter().getType();
                    if (type == CharacterType.MAGICIAN || type == CharacterType.WARLORD){                                                              
                        System.out.println("Do you want to use your character’s ability? [yes/no]");
                        String yn = scanner.nextLine().trim().toLowerCase();
                        if (yn.equals("yes")) {
                            currentPlayer.getCharacter()
                                        .useAbility(currentPlayer, players, districtDeck, scanner, this);
                        } else {
                            System.out.println("You chose not to use your character’s ability.");
                        }
                    }
                }

            } 
            else {
                System.out.println("You already took a resource.");
            }
            break;

        case "info":
            if (parts.length == 2) {
                String argument = parts[1].trim();

                // Check if it's a character name
                if (CHARACTER_INFOS.containsKey(argument)) {
                    System.out.println(CHARACTER_INFOS.get(argument.toLowerCase()));
                }
                else {
                    List<DistrictCard> hand = currentPlayer.getHand();
                    boolean found = false;
                    for (DistrictCard card : hand) {
                        if (card.getName().equalsIgnoreCase(argument) && card.getColour().equalsIgnoreCase("purple")) {
                            String info = PURPLE_INFOS.getOrDefault(card.getName().toLowerCase(), "No special ability information available.");
                            System.out.println(card.getName() + ": " + info);
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        System.out.println("No matching purple building found in your hand with that name.");
                    }
                }
            } else {
                System.out.println("Usage: info <character-name> or info <purple-building-name>");
            }
            break;

        
        case "help":
                System.out.println("Available commands:");
                System.out.println("  hand            – show cards in hand");
                System.out.println("  gold            – show your gold");
                System.out.println("  build <n>       – build the nth card in your hand");
                System.out.println("  citadel [p]     – show player p’s city (default you)");
                System.out.println("  all             – show summary of all players");
                System.out.println("  action          – show how to use your character’s ability");
                System.out.println("  info <h>        – describe the purple building in hand at index h");
                System.out.println("  info <name>     – describe the character named <name>");
                System.out.println("  t               – pass to next turn");
                System.out.println("  save <file>     – save game to file");
                System.out.println("  load <file>     – load game from file");
                System.out.println("  debug           – toggle debug mode (show AI hands)");
                System.out.println("  end             – end your turn");
                System.out.println("  exit            - exit the game");
                break;
        case "save":
            if (parts.length == 2) {
                app.saveGame(parts[1], players, districtDeck);
            } else {
                System.out.println("Usage: save <filename>");
            }
            break;

        case "load":
            if (parts.length == 2) {
                app.loadGame(parts[1]);
            } else {
                System.out.println("Usage: load <filename>");
            }
            break;

        case "debug":
            debugMode = !debugMode;
            if (debugMode) {
                 System.out.println("Debug mode activated.");
            } else {
                System.out.println("Debug mode deactivated.");
            }
                break;
        
        case "cards":
            if (!hasTakenResource) {
                DistrictCard cardOne = districtDeck.remove(0);
                DistrictCard cardTwo = districtDeck.remove(0);

                System.out.println("1: " + cardOne.toDisplayString());
                System.out.println("2: " + cardTwo.toDisplayString());
                System.out.println("Choose a card to keep [1/2]:");

                try {
                    int pick = Integer.parseInt(scanner.nextLine().trim());
                    if (pick == 1) {
                        currentPlayer.drawDistrictCard(cardOne);
                        districtDeck.add(cardTwo);
                    } else {
                        currentPlayer.drawDistrictCard(cardTwo);
                        districtDeck.add(cardOne);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. No card drawn.");
                    districtDeck.add(cardOne);
                    districtDeck.add(cardTwo);
                }

                hasTakenResource = true;

                // prompt for Magician/Warlord ability immediately after (gold/card)
                if (currentPlayer.getCharacter() != null) {
                    String cn = currentPlayer.getCharacter().getName().toLowerCase();
                    if (cn.equals("magician") || cn.equals("warlord")) {
                        System.out.println("Do you want to use your character’s ability? [yes/no]");
                        String yn = scanner.nextLine().trim().toLowerCase();
                        if (yn.equals("yes")) {
                            currentPlayer.getCharacter()
                                        .useAbility(currentPlayer, players, districtDeck, scanner, this);
                        } else {
                            System.out.println("You chose not to use your character’s ability.");
                        }
                    }
                }

            }
            else {
                System.out.println("You already took a resource.");
            }
            break;

        case "citadel":
            List<DistrictCard> city = currentPlayer.getCity();
            System.out.print("Your city: ");
            if (city.isEmpty()) {
                System.out.println("(empty)");
            } else {
                for (DistrictCard card : city) {
                    System.out.print(card.toDisplayString() + " ");
                }
                System.out.println();
            }
            break;

        case "all":
            displayAll();
            break;

        case "end":
            System.out.println("You ended your turn.");
            turnDone = true;
            break;
        
        case "action":
             String charName = currentPlayer.getCharacter().getName();
                System.out.println("Your character: " + charName);
                switch (charName.toLowerCase()) {
                    case "assassin":
                        System.out.println("  action kill <rank>  – kill that character this round.");
                        break;
                   case "thief":
                        System.out.println("  action steal <rank> – steal all gold from that character.");
                        break;
                    case "magician":
                        System.out.println("  action swap <player#>    – swap your hand with theirs.");
                        System.out.println("  action redraw <i,i,i…> – discard those indices and draw same count.");
                        break;
                    case "architect":
                        System.out.println("  action buildup to 3 districts this turn.");
                        break;
                    case "warlord":
                        System.out.println("  action destroy <player#> <districtIndex> - destroy one of theirs at cost–1.");
                        break;
                    default:
                        System.out.println("  (no extra action)");
                }
                    break;

        default:
            if (input.startsWith("build")) {
                if (!hasTakenResource) {
                    System.out.println("You must collect gold or cards first.");
                    break;
                }
                if (hasBuilt) {
                    System.out.println("You can only build one district per turn.");
                    break;
                }

                if (parts.length == 2) {
                    try {
                        int index = Integer.parseInt(parts[1]) - 1;
                        List<DistrictCard> hand = currentPlayer.getHand();

                        if (index >= 0 && index < hand.size()) {
                            DistrictCard cardToBuild = hand.get(index);
                            String characterName = currentPlayer.getCharacter().getName();
                            boolean isArchitect = characterName.equalsIgnoreCase("Architect");

                            if (!isArchitect && hasBuilt) {
                                System.out.println("You can only build one district this turn.");
                                break;
                            }

                            if (isArchitect && buildCount >= 3) {
                                System.out.println("Architect can only build up to 3 districts per turn.");
                                break;
                            }

                            if (currentPlayer.buildDistrictCard(cardToBuild)) {
                                System.out.println("Built " + cardToBuild.getName() + " [" + cardToBuild.getColour() + cardToBuild.getCost() + "]");

                                if (isArchitect) {
                                    buildCount++;
                                } else {
                                    hasBuilt = true;
                                }
                            } else {
                                System.out.println("You can't afford that.");
                            }

                        } else {
                            System.out.println("Please choose a card number between 1 and " + hand.size());
                        }

                    } catch (NumberFormatException e) {
                        System.out.println("Invalid build command.");
                    }
                }
            } else if (input.startsWith("save")) {
                // handle save
            } else if (input.startsWith("load")) {
                // handle load
            } else {
                System.out.println("'" + command + "' is not a valid command.");
                System.out.println("Type 'help' to see a list of valid commands and their usage.");
                System.out.println("Available commands: gold, build, hand, citadel, all, save, load, info, end, help");
            }
            break;
    }
}
}

    private void displayHand(Player p) {
        System.out.println("You have " + p.getGold() + " gold. Cards in hand:");
        List<DistrictCard> hand = p.getHand();
        for (int i = 0; i < hand.size(); i++) {
            System.out.println((i + 1) + ": " + hand.get(i).toDisplayString());
        }
    }
    
    public boolean hasTurnEnded() {
        return turnDone;
    }

    /**
     * Displays summary information for all players in the game.
     * Player 1 is assumed to be the human player and is marked with "(you)".
     * For each player, prints their number, hand size, gold, and city districts with details.
     */
    public void displayAll() {
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            System.out.print("Player " + (i + 1));
            if (i == 0) {
                System.out.print(" (you)");
            }
            System.out.print(": cards=" + player.getHand().size() +
                            " gold=" + player.getGold() + " city=");

            if (player.getCity().isEmpty()) {
                System.out.println();
            } else {
                for (DistrictCard district : player.getCity()) {
                    System.out.print(district.getName() + " [" + district.getColour() + district.getCost() + "] ");
                }
                System.out.println();
            }
        }
    }

}