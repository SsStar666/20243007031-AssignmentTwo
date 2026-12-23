package com.example.whackamole;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/**
 * Stores the five best scores of the session.
 *
 * <p>This is a singleton: {@link PlayerActivity} adds a result to it and
 * {@link LeaderboardActivity} reads it back, so both screens share exactly the same list.</p>
 */
public class Leaderboard {

    /** Maximum number of entries kept on the leaderboard. */
    private static final int MAX_LEADERBOARD_SIZE = 5;

    /** The single shared instance. */
    private static Leaderboard leaderboardInstance;

    /** Entries sorted from the highest score to the lowest. */
    private ArrayList<Player> leaderboard;

    /**
     * Private constructor - use {@link #getInstance()}.
     */
    private Leaderboard() {
        leaderboard = new ArrayList<>();
    }

    /**
     * Returns the shared leaderboard, creating it the first time it is requested.
     *
     * @return the single leaderboard instance
     */
    public static Leaderboard getInstance() {
        if (leaderboardInstance == null) {
            leaderboardInstance = new Leaderboard();
        }
        return leaderboardInstance;
    }

    /**
     * Adds a finished round to the leaderboard, keeps the list sorted by score (highest first) and
     * trims it back to {@link #MAX_LEADERBOARD_SIZE} entries.
     *
     * @param newPlayer the result of the round that has just finished
     */
    public void updateLeaderboard(Player newPlayer) {
        leaderboard.add(newPlayer);

        // Highest score first; equal scores keep the order in which they were played.
        Collections.sort(leaderboard, new Comparator<Player>() {
            @Override
            public int compare(Player first, Player second) {
                return Integer.compare(second.getPlayerScore(), first.getPlayerScore());
            }
        });

        while (leaderboard.size() > MAX_LEADERBOARD_SIZE) {
            leaderboard.remove(leaderboard.size() - 1);
        }
    }

    /**
     * @return the current entries, already sorted from highest to lowest score
     */
    public ArrayList<Player> getLeaderboard() {
        return leaderboard;
    }
}
