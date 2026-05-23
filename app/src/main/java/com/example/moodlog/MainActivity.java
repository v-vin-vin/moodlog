package com.example.moodlog;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.moodlog.data.MoodDatabase;
import com.example.moodlog.data.MoodEntry;
import com.example.moodlog.reminder.ReminderReceiver;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    public static final String CHANNEL_ID = "moodlog_reminder";

    private MoodDatabase db;
    private TextView tvTodayMood, tvTodayEmoji, tvTodayNote, tvStreak, tvNoMood;
    private TextView tvWeekMon, tvWeekTue, tvWeekWed, tvWeekThu, tvWeekFri, tvWeekSat, tvWeekSun;
    private Button btnLogMood;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = MoodDatabase.getInstance(this);
        createNotificationChannel();

        tvTodayMood  = findViewById(R.id.tvTodayMood);
        tvTodayEmoji = findViewById(R.id.tvTodayEmoji);
        tvTodayNote  = findViewById(R.id.tvTodayNote);
        tvStreak     = findViewById(R.id.tvStreak);
        tvNoMood     = findViewById(R.id.tvNoMood);
        tvWeekMon    = findViewById(R.id.tvWeekMon);
        tvWeekTue    = findViewById(R.id.tvWeekTue);
        tvWeekWed    = findViewById(R.id.tvWeekWed);
        tvWeekThu    = findViewById(R.id.tvWeekThu);
        tvWeekFri    = findViewById(R.id.tvWeekFri);
        tvWeekSat    = findViewById(R.id.tvWeekSat);
        tvWeekSun    = findViewById(R.id.tvWeekSun);
        btnLogMood   = findViewById(R.id.btnLogMood);

        btnLogMood.setOnClickListener(v ->
                startActivity(new Intent(this, LogMoodActivity.class)));

        ImageButton btnCalendar = findViewById(R.id.btnCalendar);
        btnCalendar.setOnClickListener(v ->
                startActivity(new Intent(this, CalendarActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTodayMood();
        loadWeekRow();
        updateStreak();
    }

    private void loadTodayMood() {
        String today = todayString();
        MoodEntry entry = db.moodDao().getEntryByDate(today);
        if (entry != null) {
            tvNoMood.setVisibility(View.GONE);
            tvTodayEmoji.setVisibility(View.VISIBLE);
            tvTodayMood.setVisibility(View.VISIBLE);
            tvTodayEmoji.setText(entry.getMoodEmoji());
            tvTodayMood.setText(entry.getMoodLabel());
            tvTodayNote.setText(entry.note != null && !entry.note.isEmpty()
                    ? entry.note : "No note added.");
            btnLogMood.setText("Edit Today's Mood");
        } else {
            tvNoMood.setVisibility(View.VISIBLE);
            tvTodayEmoji.setVisibility(View.GONE);
            tvTodayMood.setVisibility(View.GONE);
            tvTodayNote.setText("No note added.");
            btnLogMood.setText("Log Today's Mood");
        }
    }

    private void loadWeekRow() {
        // Get Mon–Sun of the current week
        Calendar cal = Calendar.getInstance();
        // Move to Monday
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        int delta = (dow == Calendar.SUNDAY) ? -6 : (Calendar.MONDAY - dow);
        cal.add(Calendar.DAY_OF_YEAR, delta);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        TextView[] views = {tvWeekMon, tvWeekTue, tvWeekWed, tvWeekThu, tvWeekFri, tvWeekSat, tvWeekSun};

        for (int i = 0; i < 7; i++) {
            String dateStr = sdf.format(cal.getTime());
            MoodEntry entry = db.moodDao().getEntryByDate(dateStr);
            views[i].setText(entry != null ? entry.getMoodEmoji() : "○");
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
    }

    private void updateStreak() {
        List<MoodEntry> all = db.moodDao().getAllEntries();
        if (all.isEmpty()) { tvStreak.setText("Current Streak: 0 days"); return; }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar cal = Calendar.getInstance();
        int streak = 0;

        for (MoodEntry e : all) {
            String expected = sdf.format(cal.getTime());
            if (e.date.equals(expected)) {
                streak++;
                cal.add(Calendar.DAY_OF_YEAR, -1);
            } else {
                break;
            }
        }
        tvStreak.setText("Current Streak: " + streak + (streak == 1 ? " day" : " days"));
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "MoodLog Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Daily mood log reminder");
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }

    public static String todayString() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }
}
