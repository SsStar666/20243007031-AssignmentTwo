package com.example.whackamole;

import android.graphics.drawable.Drawable;

/**
 * One entry of the leaderboard: the name the player typed, the avatar colour they picked and the
 * score they reached in that round.
 */
public class Player {

    /** Name entered on the PlayerActivity screen. */
    private String playerName;

    /** Mole image in the colour the player selected. */
    private Drawable playerAvatar;

    /** Score reached in the round that produced this entry. */
    private int playerScore;

    /**
     * @param playerName   name entered by the player
     * @param playerAvatar avatar drawable matching the selected colour
     * @param playerScore  score reached in that round
     */
    public Player(String playerName, Drawable playerAvatar, int playerScore) {
        this.playerName = playerName;
        this.playerAvatar = playerAvatar;
        this.playerScore = playerScore;
    }

    /**
     * @return the name entered by the player
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * @return the avatar drawable of the player
     */
    public Drawable getPlayerAvatar() {
        return playerAvatar;
    }

    /**
     * @return the score reached in that round
     */
    public int getPlayerScore() {
        return playerScore;
    }
}
