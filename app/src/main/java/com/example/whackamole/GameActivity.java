package com.example.whackamole;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * The game screen: connects the nine hole views to a {@link GameLogic} and starts the round.
 */
public class GameActivity extends AppCompatActivity {

    /** The rules and timing of the current round. */
    private GameLogic gameLogic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // Collect the nine holes in grid order: 0 is the top-left hole, 8 the bottom-right one.
        ArrayList<ImageView> moleViews = new ArrayList<>();
        moleViews.add(findViewById(R.id.iv_without_mole_01));
        moleViews.add(findViewById(R.id.iv_without_mole_02));
        moleViews.add(findViewById(R.id.iv_without_mole_03));
        moleViews.add(findViewById(R.id.iv_without_mole_04));
        moleViews.add(findViewById(R.id.iv_without_mole_05));
        moleViews.add(findViewById(R.id.iv_without_mole_06));
        moleViews.add(findViewById(R.id.iv_without_mole_07));
        moleViews.add(findViewById(R.id.iv_without_mole_08));
        moleViews.add(findViewById(R.id.iv_without_mole_09));

        TextView scoreText = findViewById(R.id.tv_score_text);
        TextView timerText = findViewById(R.id.tv_timer_text);

        gameLogic = new GameLogic(this, moleViews, scoreText, timerText);
        gameLogic.startGame();
    }

    @Override
    protected void onDestroy() {
        // Cancel the mole loop and the countdown so no callback survives this screen.
        if (gameLogic != null) {
            gameLogic.stopGame();
        }
        super.onDestroy();
    }
}
