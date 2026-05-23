package com.example.moodlog;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.moodlog.data.MoodDatabase;
import com.example.moodlog.data.MoodEntry;

public class LogMoodActivity extends AppCompatActivity {

    private int selectedMood = -1;
    private FrameLayout[] moodFrames;
    private MoodDatabase db;
    private EditText etNote;
    private TextView tvSelectedMood;

    private static final String[] LABELS   = {"Awful", "Bad", "Okay", "Good", "Great"};
    private static final String[] SELECTED_LABELS = {
            "You selected: 😢 Awful",
            "You selected: 😔 Bad",
            "You selected: 😐 Okay",
            "You selected: 🙂 Good",
            "You selected: 😄 Great"
    };
    private static final int[] COLORS = {
            0xFFEF9A9A,  // Awful
            0xFFFFCDD2,  // Bad
            0xFFFFE0B2,  // Okay
            0xFFFFF9C4,  // Good
            0xFFC8E6C9   // Great
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_mood);

        db             = MoodDatabase.getInstance(this);
        etNote         = findViewById(R.id.etNote);
        tvSelectedMood = findViewById(R.id.tvSelectedMood);

        int[] frameIds = {R.id.cardAwful, R.id.cardBad, R.id.cardOkay, R.id.cardGood, R.id.cardGreat};
        moodFrames = new FrameLayout[5];

        for (int i = 0; i < 5; i++) {
            moodFrames[i] = findViewById(frameIds[i]);
            final int mood = i;
            moodFrames[i].setOnClickListener(v -> selectMood(mood));
        }

        // Pre-fill if already logged today
        String today = MainActivity.todayString();
        MoodEntry existing = db.moodDao().getEntryByDate(today);
        if (existing != null) {
            selectMood(existing.moodLevel);
            etNote.setText(existing.note);
        }

        Button btnSave = findViewById(R.id.btnSave);
        btnSave.setOnClickListener(v -> saveMood());

        Button btnCancel = findViewById(R.id.btnCancel);
        btnCancel.setOnClickListener(v -> finish());
    }

    private void selectMood(int mood) {
        selectedMood = mood;

        for (int i = 0; i < 5; i++) {
            if (i == mood) {
                // Bounce-in animation for selected
                moodFrames[i].setBackgroundResource(R.drawable.circle_selected);
                animateBounce(moodFrames[i]);
            } else {
                // Reset unselected to color circle
                android.graphics.drawable.GradientDrawable bg =
                        new android.graphics.drawable.GradientDrawable();
                bg.setShape(android.graphics.drawable.GradientDrawable.OVAL);
                bg.setColor(COLORS[i]);
                moodFrames[i].setBackground(bg);
                // Shrink back to normal
                moodFrames[i].animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(150)
                        .start();
            }
        }

        tvSelectedMood.setText(SELECTED_LABELS[mood]);
        tvSelectedMood.setTextColor(0xFF6B3FA0);

        // Animate label appearance
        tvSelectedMood.setAlpha(0f);
        tvSelectedMood.animate()
                .alpha(1f)
                .setDuration(250)
                .start();
    }

    private void animateBounce(View view) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.3f, 1.15f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.3f, 1.15f);
        scaleX.setDuration(350);
        scaleY.setDuration(350);
        scaleX.setInterpolator(new OvershootInterpolator(2.5f));
        scaleY.setInterpolator(new OvershootInterpolator(2.5f));
        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY);
        set.start();
    }

    private void saveMood() {
        if (selectedMood == -1) {
            Toast.makeText(this, "Please select a mood first!", Toast.LENGTH_SHORT).show();
            // Wiggle animation hint
            for (FrameLayout frame : moodFrames) {
                ObjectAnimator shake = ObjectAnimator.ofFloat(frame, "translationX",
                        0f, -8f, 8f, -6f, 6f, -4f, 4f, 0f);
                shake.setDuration(400);
                shake.start();
            }
            return;
        }
        String note  = etNote.getText().toString().trim();
        String today = MainActivity.todayString();

        MoodEntry existing = db.moodDao().getEntryByDate(today);
        if (existing != null) {
            existing.moodLevel = selectedMood;
            existing.note      = note;
            db.moodDao().update(existing);
            Toast.makeText(this, "Mood updated! ✨", Toast.LENGTH_SHORT).show();
        } else {
            MoodEntry entry = new MoodEntry(today, selectedMood, note);
            db.moodDao().insert(entry);
            Toast.makeText(this, "Mood saved! 🎉", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
