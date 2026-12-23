package com.example.whackamole;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

/**
 * The result screen: shows the score of the finished round, asks for a name and an avatar colour,
 * and adds the result to the leaderboard.
 */
public class PlayerActivity extends AppCompatActivity {

    /** Intent extra that carries the score of the finished round. */
    public static final String EXTRA_FINAL_SCORE = "com.example.whackamole.extra.FINAL_SCORE";

    /** Shows the score of the round that has just finished. */
    private TextView tv_playerscore;

    /** Name entered by the player. */
    private EditText et_playername;

    /** Avatar colour chosen by the player. */
    private RadioGroup rg_avatar;

    /** Score of the round that has just finished. */
    private int finalScore;

    /** Shared leaderboard, filled when the player submits. */
    private Leaderboard leaderboardInstance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        tv_playerscore = findViewById(R.id.tv_playerscore);
        et_playername = findViewById(R.id.et_playername);
        rg_avatar = findViewById(R.id.rg_avatar);

        finalScore = getIntent().getIntExtra(EXTRA_FINAL_SCORE, 0);
        tv_playerscore.setText(getString(R.string.score_format, finalScore));

        leaderboardInstance = Leaderboard.getInstance();
    }

    /**
     * Saves the result and opens the leaderboard.
     *
     * @param view the submit button (declared with android:onClick)
     */
    public void onClickSubmit(View view) {
        String playerName = et_playername.getText().toString().trim();
        if (TextUtils.isEmpty(playerName)) {
            Toast.makeText(this, R.string.enter_name_warning, Toast.LENGTH_SHORT).show();
            return;
        }

        Player player = new Player(playerName, getSelectedAvatar(), finalScore);
        leaderboardInstance.updateLeaderboard(player);

        startActivity(new Intent(this, LeaderboardActivity.class));
    }

    /**
     * Maps the selected radio button to the matching mole image.
     *
     * @return the avatar drawable for the selected colour (grey when nothing is selected)
     */
    private Drawable getSelectedAvatar() {
        int checkedId = rg_avatar.getCheckedRadioButtonId();
        int drawableId = R.drawable.img_grey_mole;

        if (checkedId == R.id.rb_blue) {
            drawableId = R.drawable.img_blue_mole;
        } else if (checkedId == R.id.rb_orange) {
            drawableId = R.drawable.img_orange_mole;
        } else if (checkedId == R.id.rb_green) {
            drawableId = R.drawable.img_green_mole;
        } else if (checkedId == R.id.rb_purple) {
            drawableId = R.drawable.img_purple_mole;
        } else if (checkedId == R.id.rb_pink) {
            drawableId = R.drawable.img_pink_mole;
        }

        return ContextCompat.getDrawable(this, drawableId);
    }
}
