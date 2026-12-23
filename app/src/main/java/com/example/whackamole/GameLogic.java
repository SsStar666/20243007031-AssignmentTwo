package com.example.whackamole;

import android.content.Context;
import android.content.Intent;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Random;

/**
 * Owns the rules of the game: it moves the mole between the nine holes, counts the score, runs the
 * 30 second countdown and ends the round.
 *
 * <p>Timing is done with a {@link Handler} for the mole loop and a {@link CountDownTimer} for the
 * clock, so nothing blocks the UI thread.</p>
 */
public class GameLogic {

    /** How long a mole stays in one hole before it moves on, in milliseconds. */
    private static final long MOLE_DISPLAY_TIME = 1000L;

    /** Total length of one round, in milliseconds. */
    private static final long GAME_DURATION = 30000L;

    /** Points scored in the current round. */
    private int currentScore;

    /** Whole seconds left in the current round. */
    private int timeRemaining;

    /** Index of the hole that currently contains the mole, or -1 when no mole is showing. */
    private int currentMoleIndex;

    /** Posts the mole loop on the UI thread. */
    private Handler moleHandler;

    /** The repeating task that moves the mole. */
    private Runnable moleRunnable;

    /** The 30 second countdown. */
    private CountDownTimer gameTimer;

    /** Used to pick the next hole at random. */
    private Random random;

    /** The nine moles, one per hole, in grid order. */
    private ArrayList<Mole> moles;

    /** Displays the score. */
    private TextView scoreText;

    /** Displays the remaining time. */
    private TextView timerText;

    /** True while a round is in progress. */
    private boolean isRunning;

    /** Activity context, used to update the views and to open the next screen. */
    private Context context;

    /**
     * Wires the game to the views of {@link GameActivity}.
     *
     * @param context    the activity that owns the views
     * @param moleViews  the nine hole views, in grid order (0 to 8)
     * @param scoreText  the text view that shows the score
     * @param timerText  the text view that shows the remaining time
     */
    public GameLogic(Context context, ArrayList<ImageView> moleViews, TextView scoreText,
                     TextView timerText) {
        this.context = context;
        this.scoreText = scoreText;
        this.timerText = timerText;
        this.moleHandler = new Handler(Looper.getMainLooper());
        this.random = new Random();
        this.currentMoleIndex = -1;
        this.isRunning = false;

        // Build one Mole per hole and let each hole report taps back to the game.
        this.moles = new ArrayList<>();
        for (int i = 0; i < moleViews.size(); i++) {
            final Mole mole = new Mole(i, moleViews.get(i));
            mole.getImageView().setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    handleMoleTap(mole);
                }
            });
            this.moles.add(mole);
        }
    }

    /**
     * Resets the score and the clock and starts a new round.
     */
    public void startGame() {
        if (isRunning) {
            return;
        }
        isRunning = true;
        currentScore = 0;
        currentMoleIndex = -1;
        timeRemaining = (int) (GAME_DURATION / 1000L);

        updateScoreText();
        timerText.setText(context.getString(R.string.timer_format, timeRemaining));

        startTimer();
        startMoleLoop();
    }

    /**
     * Starts (or restarts) the 30 second countdown.
     */
    public void startTimer() {
        if (gameTimer != null) {
            gameTimer.cancel();
        }

        gameTimer = new CountDownTimer(GAME_DURATION, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeRemaining = (int) Math.ceil(millisUntilFinished / 1000.0);
                timerText.setText(context.getString(R.string.timer_format, timeRemaining));
            }

            @Override
            public void onFinish() {
                isRunning = false;
                timeRemaining = 0;
                timerText.setText(context.getString(R.string.timer_format, 0));

                // Stop moving the mole and show the empty grid.
                stopMoleLoop();
                hideMole();

                // The round is over: hand the score to the PlayerActivity screen.
                Intent intent = new Intent(context, PlayerActivity.class);
                intent.putExtra(PlayerActivity.EXTRA_FINAL_SCORE, currentScore);
                context.startActivity(intent);
            }
        };
        gameTimer.start();
    }

    /**
     * Starts the loop that moves the mole to a new random hole every
     * {@link #MOLE_DISPLAY_TIME} milliseconds.
     */
    public void startMoleLoop() {
        moleRunnable = new Runnable() {
            @Override
            public void run() {
                if (!isRunning) {
                    return;
                }
                showMole(random.nextInt(moles.size()));
                // Ask the handler to run this task again after the display time.
                moleHandler.postDelayed(this, MOLE_DISPLAY_TIME);
            }
        };
        moleHandler.post(moleRunnable);
    }

    /**
     * Stops the mole loop and removes any pending moves.
     */
    public void stopMoleLoop() {
        if (moleRunnable != null) {
            moleHandler.removeCallbacks(moleRunnable);
            moleRunnable = null;
        }
    }

    /**
     * Hides the current mole (if any) and shows a mole in the given hole.
     *
     * @param index index of the hole that should contain the mole, 0 to 8
     */
    public void showMole(int index) {
        if (index < 0 || index >= moles.size()) {
            return;
        }
        hideMole();
        currentMoleIndex = index;
        moles.get(index).setVisible(true);
    }

    /**
     * Hides the mole that is currently showing, if any.
     */
    public void hideMole() {
        if (currentMoleIndex >= 0 && currentMoleIndex < moles.size()) {
            moles.get(currentMoleIndex).setVisible(false);
        }
        currentMoleIndex = -1;
    }

    /**
     * Stops the round completely. Called from {@code onCreate} cleanup when the activity goes away
     * so that no callback outlives the screen.
     */
    public void stopGame() {
        isRunning = false;
        stopMoleLoop();
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
    }

    /**
     * Scores a tap, but only when the mole was actually visible - tapping an empty hole does
     * nothing.
     *
     * @param mole the mole that was tapped
     */
    private void handleMoleTap(Mole mole) {
        if (!isRunning || !mole.isVisible()) {
            return;
        }
        currentScore++;
        updateScoreText();

        // The mole is hit: hide it so the same mole cannot be scored twice.
        mole.setVisible(false);
        if (currentMoleIndex == mole.getIndex()) {
            currentMoleIndex = -1;
        }
    }

    /**
     * Refreshes the score label.
     */
    private void updateScoreText() {
        scoreText.setText(context.getString(R.string.score_format, currentScore));
    }
}
