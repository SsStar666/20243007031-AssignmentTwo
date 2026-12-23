package com.example.whackamole;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

/**
 * Shows the five best results of the session, highest score first.
 */
public class LeaderboardActivity extends AppCompatActivity {

    /** Number of rows defined in the layout. */
    private static final int MAX_ROWS = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        ArrayList<Player> players = Leaderboard.getInstance().getLeaderboard();

        int[] rowIds = {R.id.row_leaderboard_1, R.id.row_leaderboard_2, R.id.row_leaderboard_3,
                R.id.row_leaderboard_4, R.id.row_leaderboard_5};
        int[] avatarIds = {R.id.iv_leaderboard_avatar1, R.id.iv_leaderboard_avatar2,
                R.id.iv_leaderboard_avatar3, R.id.iv_leaderboard_avatar4,
                R.id.iv_leaderboard_avatar5};
        int[] nameIds = {R.id.tv_leaderboard_name1, R.id.tv_leaderboard_name2,
                R.id.tv_leaderboard_name3, R.id.tv_leaderboard_name4, R.id.tv_leaderboard_name5};
        int[] scoreIds = {R.id.tv_leaderboard_score1, R.id.tv_leaderboard_score2,
                R.id.tv_leaderboard_score3, R.id.tv_leaderboard_score4, R.id.tv_leaderboard_score5};

        for (int i = 0; i < MAX_ROWS; i++) {
            View row = findViewById(rowIds[i]);

            if (i < players.size()) {
                Player player = players.get(i);

                ImageView avatar = findViewById(avatarIds[i]);
                avatar.setImageDrawable(player.getPlayerAvatar());

                TextView name = findViewById(nameIds[i]);
                name.setText(getString(R.string.leaderboard_row, player.getPlayerName()));

                TextView score = findViewById(scoreIds[i]);
                score.setText(String.valueOf(player.getPlayerScore()));

                row.setVisibility(View.VISIBLE);
            } else {
                // Fewer than five rounds have been played: hide the empty row.
                row.setVisibility(View.GONE);
            }
        }
    }
}
