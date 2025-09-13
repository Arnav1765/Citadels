package citadels;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;



/**
 * Main game engine class for Citadels.
 * Handles player creation, character selection, turn logic, scoring, and save and load operations.
 */
public class App {
    
    /**
     * The index of the player who holds the crown.
     * This player chooses characters first and begins the next round.
     */
    public int crownedPlayerIndex;

    /**
     * The rank of the character that was killed during the current round.
     * A killed character's turn is skipped.
     * Default is -1, meaning no character has been killed yet.
     */
    public int killedRank = -1;

    /**
     * The rank of the character that was stolen from during the current round.
     * The thief will steal gold from the player who owns this character.
     * Default is -1, meaning no theft has occurred.
     */
    public int stolenRank = -1;

    /**
     * The player who used the Thief's ability to steal.
     * Needed to transfer gold from the target to this player at the start of the target's turn.
     * Null if no theft has occurred this round.
     */
    public Player thiefPlayer = null;

    /**
     * The rank of the character whose turn is currently being processed.
     * Ranges from 1 to 8, following the character rank order.
     */
    public int currentRank = 1;

    /**
     * Flag indicating whether the current character's turn has ended.
     * Used to control the 't' keypress progression in turn-based logic.
     */
    private boolean turnEnded = false;
    private final Scanner inputScanner;

    /**
     * Custom input scanner, used for injecting test input or controlling user input source.
     * If null, defaults to System.in for standard gameplay.
     */


    /**
     * Flag indicating whether the game has ended.
     * Used to stop the main game loop and trigger scoring or exit.
     */
    private boolean gameEnded = false;

    /**
     * Constructor used for testing or automated input.
     * Allows injecting a custom scanner to simulate user input programmatically.
     *
     * @param injectedScanner The scanner to be used for user input.
     */

    public App(Scanner injectedScanner) {
        this.inputScanner = injectedScanner;
    }

    /**
     * The main game engine for Citadels. Controls setup, turn phases, character selection,
     * game state saving/loading, and final scoring.
     */
    public App() {
        this.inputScanner = new Scanner(System.in);
    }

    private static final CharacterType[] CHARACTER_TYPES_BY_RANK = {
        CharacterType.ASSASSIN,  // 1
        CharacterType.THIEF,     // 2
        CharacterType.MAGICIAN,  // 3
        CharacterType.KING,      // 4
        CharacterType.BISHOP,    // 5
        CharacterType.MERCHANT,  // 6
        CharacterType.ARCHITECT, // 7
        CharacterType.WARLORD    // 8
    };

    public boolean isGameEnded() {
        return gameEnded;
    }

    /**
     * Loads the full deck of district cards from the TSV file in resources.
     * 
     * @return a List of DistrictCard objects parsed from cards.tsv
     */
    public List<DistrictCard> loadDistrictCardDeck() {
        List<DistrictCard> deck = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                this.getClass().getResourceAsStream("/citadels/cards.tsv"), StandardCharsets.UTF_8))) {

            String line;
            //skipping the header line
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\t");
                String name = parts[0];
                int quantity = Integer.parseInt(parts[1]);
                String colour = parts[2];
                int cost = Integer.parseInt(parts[3]);
            
                String special = null;
                if (parts.length > 4) {
                    special = parts[4];
                }
            
                for (int i = 0; i < quantity; i++) {
                    //adding to the deck
                    deck.add(new DistrictCard(name, colour, cost, special));
                }
            }            
        } catch (Exception e) {
            //if error
            System.out.println("Error reading district card file: " + e.getMessage());
        }
        return deck;
    }

    /**
     * Prompts the user to start or exit the game.
     * If "start", initiates the game with deck and player setup.
     */
    public void setup() {
        Scanner scan;
        if (inputScanner != null) {
            scan = inputScanner; //injected scanner for testing
        } 
        else {
            //for game
            scan = new Scanner(System.in);
        }
        String input;

        System.out.println("Welcome to Citadels!");
        System.out.println("Type 'start' to begin and 'exit' to exit the game.");

        while (true) {
            System.out.print("> ");
            input = scan.nextLine().toLowerCase();

            switch (input) {
                case "start":
                    List<DistrictCard> deck = loadDistrictCardDeck(); //load deck from file
                    System.out.println("Starting the game with a deck of " + deck.size() + " cards.");
                    runGame();
                    break;

                case "exit":
                    System.out.println("See you next time.");
                    return;

                default:
                    System.out.println("Unknown command. Type 'start' or 'exit'.");
            }
        }
    }

    /**
     * Runs the full game loop:
     * - Asks number of players (4–7)
     * - Shuffles decks
     * - Assigns first crowned player
     * - Handles round-by-round gameplay via runRounds()
     */
    public void runGame() {
    Scanner scanner = this.inputScanner;
    int numPlayers = 0;


    while (numPlayers < 4 || numPlayers > 7) {
        //prompting for the number of players
        System.out.print("Enter how many players [4–7]: ");
        try {
            numPlayers = Integer.parseInt(scanner.nextLine());
            if (numPlayers < 4 || numPlayers > 7) {
                System.out.println("Please enter a number between 4 and 7.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
        }
    }

    System.out.println("Shuffling deck...");
    //shuffle and load deck
    List<DistrictCard> districtDeck = loadDistrictCardDeck();
    Collections.shuffle(districtDeck);

    System.out.println("Adding characters...");
    List<CharacterCard> characterDeck = createCharacterDeck();

    System.out.println("Dealing cards...");
    List<Player> players = createPlayers(numPlayers);
    //initializing for command handling
    Commands commands = new Commands(players, districtDeck, scanner, this);

    //for king
    crownedPlayerIndex = new Random().nextInt(players.size());
    System.out.println("Player "+ (crownedPlayerIndex+1)+" is the crowned player and goes first.");

    for (Player player : players) {
        for (int i = 0; i < 4; i++) {
            player.drawDistrictCard(districtDeck.remove(0));
        }
    }

    System.out.println("Press 't' to process turns");
    Scanner scan = new Scanner(System.in);

    System.out.println("=================================");
    System.out.println("SELECTION PHASE");
    System.out.println("=================================");

    String inp = "";
    while (!inp.equalsIgnoreCase("t")){
        System.out.print("> ");
        inp = scan.nextLine();
    }

    

    System.out.println("Starting Citadels with " + numPlayers + " players...");
    System.out.println("You are player 1");

    characterSelectionPhase(players, characterDeck);
    runRounds(players, districtDeck);
    }

    /**
     * Creates a list of Player objects for the game.
     * 
     * @param n number of players to create (must be between 4–7)
     * @return a List of Player objects
     */
    public List<Player> createPlayers(int n) {
        //creating players based on the input (between 4-7)
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            players.add(new Player("Player " + (i + 1)));
        }
        return players;
    }

    /**
     * Constructs and returns the full CharacterCard deck used each round.
     * 
     * @return a List of CharacterCard objects (Assassin–Warlord)
     */
    public List<CharacterCard> createCharacterDeck() {
        List<CharacterCard> characters = new ArrayList<>();
        //used anonymous classes
        characters.add(new CharacterCard(CharacterType.ASSASSIN, 1) {
            @Override
            public void useAbility(Player currentPlayer, List<Player> players, List<DistrictCard> districtDeck, Scanner scanner, Commands commands) {
            }
        });

        characters.add(new CharacterCard(CharacterType.THIEF, 2) {
            @Override
            public void useAbility(Player currentPlayer, List<Player> players, List<DistrictCard> districtDeck, Scanner scanner, Commands commands) {
            }
        });

        characters.add(new CharacterCard(CharacterType.MAGICIAN, 3) {
            @Override
            public void useAbility(Player currentPlayer, List<Player> players, List<DistrictCard> districtDeck, Scanner scanner, Commands commands) {
                super.useAbility(currentPlayer, players, districtDeck, scanner, commands);
            }
        });

        characters.add(new CharacterCard(CharacterType.KING, 4) {
            @Override
            public void useAbility(Player currentPlayer, List<Player> players, List<DistrictCard> districtDeck, Scanner scanner, Commands commands) {
                super.useAbility(currentPlayer, players, districtDeck, scanner, commands);
            }
        });

        characters.add(new CharacterCard(CharacterType.BISHOP, 5) {
            @Override
            public void useAbility(Player currentPlayer, List<Player> players, List<DistrictCard> districtDeck, Scanner scanner, Commands commands) {
                super.useAbility(currentPlayer, players, districtDeck, scanner, commands);
            }
        });

        characters.add(new CharacterCard(CharacterType.MERCHANT, 6) {
            @Override
            public void useAbility(Player currentPlayer, List<Player> players, List<DistrictCard> districtDeck, Scanner scanner, Commands commands) {
                super.useAbility(currentPlayer, players, districtDeck, scanner, commands);
            }
        });

        characters.add(new CharacterCard(CharacterType.ARCHITECT, 7) {
            @Override
            public void useAbility(Player currentPlayer, List<Player> players, List<DistrictCard> districtDeck, Scanner scanner, Commands commands) {
            }
        });

        characters.add(new CharacterCard(CharacterType.WARLORD, 8) {
            @Override
            public void useAbility(Player currentPlayer, List<Player> players, List<DistrictCard> districtDeck, Scanner scanner, Commands commands) {
                super.useAbility(currentPlayer, players, districtDeck, scanner, commands);
            }
        });

        return characters;
    }

    /**
     * Runs the character selection phase each round..
     * 
     * @param players the current list of players
     * @param characterDeck the shuffled character deck
     */
    public void characterSelectionPhase(List<Player> players, List<CharacterCard> characterDeck) {
    Collections.shuffle(characterDeck);
    int numPlayers = players.size();

    List<CharacterCard> faceUpRemoved = new ArrayList<>();
    List<CharacterCard> faceDownRemoved = new ArrayList<>();

    if (numPlayers == 4) {
        faceDownRemoved.add(characterDeck.remove(0));

        while (faceUpRemoved.size() < 1) {
            CharacterCard removed = characterDeck.remove(0);
            if (removed.getName().equalsIgnoreCase("King")) {
                characterDeck.add(removed);
                Collections.shuffle(characterDeck);

                int nonKingCount = 0;
                for (CharacterCard card : characterDeck) {
                    if (!card.getName().equalsIgnoreCase("King")) {
                        nonKingCount++;
                    }
                }

                if (nonKingCount == 0) {
                    System.out.println("No valid cards left to remove face up.");
                    break;
                }

                continue;
            }

            faceUpRemoved.add(removed); 
        }
    }
    else if (numPlayers == 5){
        faceDownRemoved.add(characterDeck.remove(0));
        CharacterCard removed = characterDeck.remove(0);
        //to not remove king face up
        while (faceDownRemoved.size()<1){
            if (removed.getName().equalsIgnoreCase("King")){
                System.out.println("The King cannot be visibly removed, trying again..");
                characterDeck.add(removed);
                Collections.shuffle(characterDeck);
            }
            else{
                faceUpRemoved.add(removed);
            }
        }
    }
    else if (numPlayers == 6){
        faceDownRemoved.add(characterDeck.remove(0));
    }

    System.out.println("Character Selection Phase:");
    if (!faceDownRemoved.isEmpty()){
        System.out.println(faceDownRemoved.size()+ " character(s) removed face down.");
    }
    //tell which character was removed face up
    for (CharacterCard c : faceUpRemoved){
        System.out.println("Face up removed: "+ c.getName());
    }

    Scanner scanner = this.inputScanner;
    List<Player> selectionOrder = new ArrayList<>();
    for (int i = crownedPlayerIndex; i<players.size(); i++){
        selectionOrder.add(players.get(i));
    }
    for (int i = 0; i<crownedPlayerIndex; i++){
        selectionOrder.add(players.get(i));
    }
    for (Player player : selectionOrder) {

        CharacterCard chosen = null;

        //options for choosing
        if (players.indexOf(player)==0) {
            for (CharacterCard c : characterDeck) {
            System.out.println("- " + c.getName() + " (Rank " + c.getRank() + ")");
        }
            while (true) {
                System.out.print("Type the name of the character you want to choose: ");
                String input = scanner.nextLine().trim();

                for (CharacterCard c : characterDeck) {
                    if (c.getName().equalsIgnoreCase(input)) {
                        chosen = c;
                        break;
                    }
                }

                if (chosen != null) {
                    break;
                } else {
                    System.out.println("Invalid name. Try again.");
                }

            }
        } else {
            chosen = characterDeck.get(new Random().nextInt(characterDeck.size()));
        }

        characterDeck.remove(chosen);
        player.setCharacter(chosen);
        System.out.println(player.getName() + " chose a character.\n");


        if (players.size() == 7 && characterDeck.size() == 1){
            characterDeck.remove(0);
            System.out.println("One character was secretly discarded by the last player.");
        }
    }

    for (int i = 0; i < players.size(); i++) {
        CharacterCard c = players.get(i).getCharacter();
        if (c != null && c.getType() == CharacterType.KING) {
            crownedPlayerIndex = i;
            System.out.println(players.get(i).getName() + " picked the King and will go first next round.");
            break;
        }
    }

}

    /**
     * Main loop for executing game rounds. 
     * Continues until a player builds 8 districts.
     * 
     * @param players list of current players
     * @param districtDeck shared draw deck
     */
    public void runRounds(List<Player> players, List<DistrictCard> districtDeck) {
        Scanner scanner = this.inputScanner;
    
        while (true) {
            if (gameEnded && currentRank > 8) {
                showFinalScores(players);
                return;
            }
    
            if (currentRank > 8) {
                System.out.println("\nRound complete! Starting new round...\n");
                for (Player p : players) {
                    p.setCharacter(null);
                }
                characterSelectionPhase(players, createCharacterDeck());
                currentRank = 1;
            }
    
            System.out.println("Press 't' to process the next turn.");
            String input;
            do {
                System.out.print("> ");
                input = scanner.nextLine().trim().toLowerCase();
            } while (!input.equals("t") && !input.equals("exit"));
    
            if (input.equals("exit")) {
                System.out.println("Exiting game. Press exit again to confirm.");
                return;
            }
    
            Commands commands = new Commands(players, districtDeck, scanner, this);
            turnPhaseStep(players, districtDeck, currentRank, scanner, commands);
            currentRank++;
    
            for (Player p : players) {
                if (p.getCity().size() >= 8) {
                    gameEnded = true;
                }
            }
        }
    }
    
    /**
     * Executes a full character turn phase.
     *
     * @param players       the list of all players
     * @param districtDeck  the shared district card draw pile
     * @param rank          the current character rank being played
     * @param scanner       the input scanner
     * @param commands      the command handler for the current turn
     * @return true if a character took a turn, false if skipped
     */
    public boolean turnPhaseStep(List<Player> players, List<DistrictCard> districtDeck, int rank,Scanner scanner,Commands commands) {
        Player currentPlayer = null;
        for (Player p : players) {
            CharacterCard cc = p.getCharacter();
            if (cc != null && cc.getRank() == rank) {
                currentPlayer = p;
                break;
            }
        }

        CharacterType characterType = CHARACTER_TYPES_BY_RANK[rank - 1];
        String characterName = characterType.name().charAt(0) + characterType.name().substring(1).toLowerCase();

        System.out.println("\n=============================");
        System.out.println(rank + ": " + characterName);
        System.out.println("=============================");

        if (currentPlayer == null) {
            System.out.println("No one is the " + characterName);
            return false;
        }
        CharacterCard character = currentPlayer.getCharacter();
        System.out.println(currentPlayer.getName() + " is the " + characterName);

        //if killed by assassin
        if (character.getRank() == killedRank) {
            System.out.println(character.getName() + " was killed and skips their turn.");
            return true;
        }

        if (character.getRank() == stolenRank
            && thiefPlayer != null
            && thiefPlayer != currentPlayer) {

            int stolen = currentPlayer.getGold();
            //if more than 1 gold
            if (stolen > 0) {
                currentPlayer.spendGold(stolen);
                thiefPlayer.addGold(stolen);
                System.out.println("Thief steals " + stolen + " gold from " + currentPlayer.getName() + "!");
            } else {
                //if opponent has 0 gold
                System.out.println(currentPlayer.getName() + " had no gold to steal.");
            }
        }

        //handling for assassin
        if (characterType == CharacterType.ASSASSIN) {
            int target = -1;
            if (players.indexOf(currentPlayer) == 0) {
                while (true) {
                    System.out.println("Who do you want to kill? Choose 2–8:");
                    String in = scanner.nextLine().trim();
                    try {
                        target = Integer.parseInt(in);
                        if (target >= 2 && target <= 8) break;
                    } catch (NumberFormatException e) { /*ignore*/ }
                    System.out.println("Enter a valid number 2–8.");
                }
            } else {
                target = 2 + new Random().nextInt(7);
            }
            killedRank = target;
            System.out.println("You chose to kill character #" + target);
        }

        //handling for thief
        else if (characterType == CharacterType.THIEF) {
            int target = -1;
            if (players.indexOf(currentPlayer) == 0) {
                while (true) {
                    System.out.println("Who do you want to steal from? Choose 3–8:");
                    String in = scanner.nextLine().trim();
                    try {
                        target = Integer.parseInt(in);
                        if (target >= 3 && target <= 8 && target != killedRank) break;
                    } catch (NumberFormatException e) { /*ignore*/ }
                    System.out.println("Enter a valid number (3–8) not Assassin.");
                }
            } else {
                do {
                        target = 3 + new Random().nextInt(6);
                    } while (target == killedRank);

            }
            stolenRank = target;
            thiefPlayer = currentPlayer;
            System.out.println(currentPlayer.getName()
                            + " chose to steal from character #" + target);
        }

        //handling for architect
        else if (characterType == CharacterType.ARCHITECT) {
            for (int i = 0; i < 2 && !districtDeck.isEmpty(); i++) {
                currentPlayer.drawDistrictCard(districtDeck.remove(0));
            }
            System.out.println("Architect draws 2 extra cards.");
        }

        if (players.indexOf(currentPlayer) == 0) {
            performPlayerTurn(currentPlayer, districtDeck, scanner, players, commands);

            String name = character.getName().toLowerCase();
            if (!commands.hasTurnEnded()
                && (name.equals("magician") || name.equals("warlord"))) {
                //asking if they want to use ability
                System.out.println("Do you want to use your character’s ability? [yes/no]");
                String choice = scanner.nextLine().trim().toLowerCase();
                if (choice.equals("yes")) {
                    character.useAbility(currentPlayer, players,
                                        districtDeck, scanner, commands);
                } else {
                    System.out.println("You chose not to use your character’s ability.");
                }
            }
        }

        //if not human, AI performs turn using AI logic
        else {
            performAITurn(currentPlayer, districtDeck);
            character.useAbility(currentPlayer, players, districtDeck, scanner, commands);
            if (characterType == CharacterType.MAGICIAN && players.indexOf(currentPlayer) != 0) {
                Player target = null;
                int largestHand = -1;
                for (Player p : players) {
                    if (p != currentPlayer && p.getHand().size() > largestHand) {
                        target = p;
                        largestHand = p.getHand().size();
                    }
                }
                if (target != null) {
                    List<DistrictCard> temp = new ArrayList<>(currentPlayer.getHand());
                    currentPlayer.setHand(target.getHand());
                    target.setHand(temp);
                    System.out.println(currentPlayer.getName() + " swaps hands with " + target.getName());
                }
            }

        }

        return true;
    }

    /**
    * Processes the turn of the human player by prompting resource collection 
    * and building actions, and delegating command handling.
    *
    * @param currentPlayer the player whose turn it is
    * @param districtDeck  the deck of district cards
    * @param scanner       the scanner for reading user input
    * @param players       the list of all players
    * @param commands      the command handler for parsing actions
    */
    private void performPlayerTurn(Player currentPlayer, List<DistrictCard> districtDeck, Scanner scanner, List<Player> players, Commands commands) {
        System.out.println("Your turn.");
        System.out.println("Collect 2 gold or draw two cards and pick one [collect/cards]:");
        commands.handle(currentPlayer); 
    
    }

    /**
     * Simulates a full AI turn: gold/card choice, build logic, and ability usage.
     * 
     * @param player the AI player taking the turn
     * @param districtDeck shared draw pile
     */
    public void performAITurn(Player player, List<DistrictCard> districtDeck) {
        System.out.println("\n----" + player.getName() + "'s Turn (AI):----");

        Random random = new Random();

        //if architect, draw 2 extra cards(ability)
        boolean isArchitect = player.getCharacter() != null &&
                            player.getCharacter().getType() == CharacterType.ARCHITECT;

        if (isArchitect) {
            System.out.println(player.getName() + " (Architect) draws 2 extra cards.");
            for (int i = 0; i < 2 && !districtDeck.isEmpty(); i++) {
                player.drawDistrictCard(districtDeck.remove(0));
            }
        }

        //if ai has less gold, it always takes gold
        if (player.getGold() < 2) {
            player.addGold(2);
            System.out.println(player.getName() + " takes 2 gold (low on gold).");

        } else if (player.getHand().size() < 2 && districtDeck.size() >= 2) {
            DistrictCard card1 = districtDeck.remove(0);
            DistrictCard card2 = districtDeck.remove(0);

            System.out.println(player.getName() + " draws two cards: " + card1.getName() + " and " + card2.getName());

            if (card1.getCost() >= card2.getCost()) {
                player.drawDistrictCard(card1);
                districtDeck.add(card2);
                System.out.println(player.getName() + " keeps " + card1.getName());
            } else {
                player.drawDistrictCard(card2);
                districtDeck.add(card1);
                System.out.println(player.getName() + " keeps " + card2.getName());
            }

        //draw 2 and pick the better one
        } else if (districtDeck.size() >= 2) {
            DistrictCard card1 = districtDeck.remove(0);
            DistrictCard card2 = districtDeck.remove(0);

            System.out.println(player.getName() + " draws two cards: " + card1.getName() + " and " + card2.getName());

            if (random.nextBoolean()) {
                player.drawDistrictCard(card1);
                districtDeck.add(card2);
                System.out.println(player.getName() + " keeps " + card1.getName() + " and returns " + card2.getName() + " to the deck.");
            } else {
                player.drawDistrictCard(card2);
                districtDeck.add(card1);
                System.out.println(player.getName() + " keeps " + card2.getName() + " and returns " + card1.getName() + " to the deck.");
            }

        } else {
            player.addGold(2);
            System.out.println(player.getName() + " takes 2 gold (default).");
        }
        //architect ability
        int maxBuilds = 1;
        if (isArchitect){
            maxBuilds = 3;
        }


        List<DistrictCard> hand = player.getHand();
        List<DistrictCard> builtThisTurn = new ArrayList<>();

        List<DistrictCard> buildable = new ArrayList<>();
        for (DistrictCard card : hand) {
            if (player.getGold() >= card.getCost() && !player.getCity().contains(card)) {
                buildable.add(card);
            }
        }
        //sorting the districts by cost
        buildable.sort((a, b) -> {
            int costCompare = b.getCost() - a.getCost();
            if (costCompare != 0) {
                return costCompare;
            }
            if (b.getColour().equalsIgnoreCase("purple")) {
                return 1;
            } else {
                return -1;
            }
        });

            for (DistrictCard card : buildable) {
            if (builtThisTurn.size() >= maxBuilds) {
                break;
            }

            boolean duplicate = false;
            for (DistrictCard built : player.getCity()) {
                if (built.getName().equalsIgnoreCase(card.getName())) {
                    duplicate = true;
                    break;
                }
            }

            if (duplicate) {
                continue; 
            }

            player.buildDistrictCard(card);

            builtThisTurn.add(card);
            hand.remove(card);

            System.out.println(player.getName() + " builds " + card.getName() + " for " + card.getCost() + " gold.");
        }




        if (builtThisTurn.isEmpty()) {
            System.out.println(player.getName() + " could not afford to build anything.");
        }

    }

    /**
     * Displays the final scoreboard and calculates bonuses like
     * full color sets, first-to-finish, Great Wall, Imperial Treasury, etc.
     * Declares a winner.
     * 
     * @param players the list of players to score
     */
    public void showFinalScores(List<Player> players){
        System.out.println("\n====FINAL SCORES====");
        Map<Player, Integer> scores = new HashMap<>();

        int highestScore = 0;
        Player winner = null;

        Player firstToFinish = null;
        for (Player p : players) {
            DistrictAbilityHandler.processDistrictAbilities(p, players);
        }

        for (Player p: players){
            if (p.getCity().size()>=8){
                if (firstToFinish == null){
                    firstToFinish = p;
                    break;
                }
            }
        }
        for (Player p: players){
            int score = 0;
            List<DistrictCard> city = p.getCity();
            for  (DistrictCard d: city){
                score+= d.getCost();
                //district card abilities
                if (p.hasGreatWall()) {
                    score += 1;
                }
                if (p.hasImperialTreasury()) {
                    score += p.getGold();
                    System.out.println(p.getName() + " has Imperial Treasury (+"
                                    + p.getGold() + ")");
                }

                score += p.getBonusPoints(); 

                if (p.hasHauntedCity()) { 
                    System.out.println(p.getName() + " has Haunted City — counts as any color.");
                }
                }
            List<String> colours = new ArrayList<>();
            for (DistrictCard d: city){
                String colour = d.getColour().toLowerCase();
                if (!colours.contains(colour)){
                    colours.add(colour);
                }
            }
            if (colours.size()>=5){
                score+=3;
                System.out.println(p.getName() + " has one of each district type (+3)");
            }
            if (p == firstToFinish){
                System.out.println(p.getName()+ " finished first (+4)");
            }
            else if (p.getCity().size()>=8){
                score+=2;
                System.out.println(p.getName()+ " completed city (+2)");
            }
            scores.put(p, score);
            System.out.println(p.getName() + " final score: " + score);

            if (score > highestScore || (score == highestScore && p.getCharacter().getRank() > winner.getCharacter().getRank())) {
                highestScore = score;
                winner = p;
            }
        }

        //message for winner
        System.out.println("\nCongratulations, " + winner.getName() + "! You win with " + highestScore + " points!");
        System.out.println("The game has ended. Thanks for playing!");
        //game ends
        this.gameEnded = true;

    }
    /**
     * Serializes the current game state to a JSON file using Gson.
     * 
     * @param filename file path to write
     * @param players current players
     * @param deck current district draw deck
     */
    public void saveGame(String filename, List<Player> players, List<DistrictCard> deck) {
        GameState gameState = new GameState(players, deck, crownedPlayerIndex, killedRank, stolenRank, thiefPlayer, currentRank);

        try (FileWriter writer = new FileWriter(filename)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(gameState, writer);
            System.out.println("Game saved to " + filename);
        } catch (IOException e) {
            System.out.println("Failed to save game: " + e.getMessage());
        }
    }

    /**
     * Loads a previously saved game state from a JSON file using Gson,
     * and resumes gameplay from that point.
     * 
     * @param filename file path of saved state
     */
    public void loadGame(String filename) {
        try (FileReader reader = new FileReader(filename)) {
            Gson gson = new Gson();
            GameState loadedState = gson.fromJson(reader, GameState.class);

            List<Player> loadedPlayers = loadedState.getPlayers();
            List<DistrictCard> loadedDeck = loadedState.getDeck();
            crownedPlayerIndex = loadedState.getCrownedPlayerIndex();
            killedRank = loadedState.getKilledRank();
            stolenRank = loadedState.getStolenRank();
            thiefPlayer = loadedState.getThiefPlayer();
            currentRank = loadedState.getCurrentRank();

            System.out.println("Game loaded from " + filename);
            runRounds(loadedPlayers, loadedDeck);
        } catch (IOException e) {
            System.out.println("Failed to load game: " + e.getMessage());
        }
    }


    /**
     * Sets the rank of the character to be assassinated this round.
     * 
     * @param rank integer character rank (1–8)
     */
    public void setKilledRank(int rank){
        this.killedRank = rank;
    }

    //starting point of the game
    public static void main(String[] args) {
        App app = new App();
        app.setup();
    }

    
}
// java -jar build/libs/citadels.jar
