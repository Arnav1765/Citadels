package citadels;

import java.util.List;
/**
 * Handles the special rules and bonuses for purple (unique) districts.
 */

public class DistrictAbilityHandler {
    /**
     * Processes all purple districts for the player and applies their effects.
     * @param player the current player
     * @param allPlayers list of all players
     */

    public static void processDistrictAbilities(Player player, List<Player> allPlayers) {
        for (DistrictCard card : player.getCity()) {
            String name = card.getName().toLowerCase();
            switch (name) {
                case "haunted city":
                    applyHauntedCity(player);
                    break;
                case "great wall":
                    applyGreatWall(player);
                    break;
                case "university":
                    applyUniversity(player);
                    break;
                case "dragon gate":
                    applyDragonGate(player);
                    break;
                case "imperial treasury":
                    applyImperialTreasury(player);
                    break;
                default:
                    break;
            }
        }
    }

    private static void applyHauntedCity(Player player) {
        player.setHasHauntedCity(true);
        System.out.println(player.getName() + " has Haunted City (counts as any color for scoring).");
    }

    private static void applyGreatWall(Player player) {
        player.setHasGreatWall(true);
        System.out.println(player.getName() + " has Great Wall (each district is worth +1 point).");
    }

    private static void applyUniversity(Player player) {
        player.addBonusPoints(2); // Worth 8 instead of 6
        System.out.println(player.getName() + " has University (+2 bonus points).");
    }

    private static void applyDragonGate(Player player) {
        player.addBonusPoints(2); // Worth 8 instead of 6
        System.out.println(player.getName() + " has Dragon Gate (+2 bonus points).");
    }

    private static void applyImperialTreasury(Player player) {
        player.setHasImperialTreasury(true);
        System.out.println(player.getName() + " has Imperial Treasury (1 point per gold at endgame).");
    }
}
