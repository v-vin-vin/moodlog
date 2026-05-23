package com.example.moodlog;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.moodlog.calendar.CalendarAdapter;
import com.example.moodlog.calendar.CalendarDay;
import com.example.moodlog.data.MoodDatabase;
import com.example.moodlog.data.MoodEntry;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CalendarActivity extends AppCompatActivity {

    private MoodDatabase db;
    private RecyclerView rvCalendar;
    private TextView tvMonthYear;
    private TextView tvSummaryGreat, tvSummaryGood, tvSummaryOkay, tvSummaryBad, tvSummaryAwful;
    private ProgressBar pbGreat, pbGood, pbOkay, pbBad, pbAwful;
    private ImageButton btnPrevMonth, btnNextMonth;

    private final Calendar displayedMonth = Calendar.getInstance();
    private final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        db           = MoodDatabase.getInstance(this);
        rvCalendar   = findViewById(R.id.rvCalendar);
        tvMonthYear  = findViewById(R.id.tvMonthYear);
        btnPrevMonth = findViewById(R.id.btnPrevMonth);
        btnNextMonth = findViewById(R.id.btnNextMonth);

        tvSummaryGreat = findViewById(R.id.tvSummaryGreat);
        tvSummaryGood  = findViewById(R.id.tvSummaryGood);
        tvSummaryOkay  = findViewById(R.id.tvSummaryOkay);
        tvSummaryBad   = findViewById(R.id.tvSummaryBad);
        tvSummaryAwful = findViewById(R.id.tvSummaryAwful);

        pbGreat = findViewById(R.id.pbGreat);
        pbGood  = findViewById(R.id.pbGood);
        pbOkay  = findViewById(R.id.pbOkay);
        pbBad   = findViewById(R.id.pbBad);
        pbAwful = findViewById(R.id.pbAwful);

        rvCalendar.setLayoutManager(new GridLayoutManager(this, 7));

        btnPrevMonth.setOnClickListener(v -> {
            displayedMonth.add(Calendar.MONTH, -1);
            renderCalendar();
        });
        btnNextMonth.setOnClickListener(v -> {
            displayedMonth.add(Calendar.MONTH, 1);
            renderCalendar();
        });

        renderCalendar();
    }

    private void renderCalendar() {
        SimpleDateFormat monthFmt = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        tvMonthYear.setText(monthFmt.format(displayedMonth.getTime()));

        Calendar start = (Calendar) displayedMonth.clone();
        start.set(Calendar.DAY_OF_MONTH, 1);
        Calendar end = (Calendar) displayedMonth.clone();
        end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));

        List<MoodEntry> entries = db.moodDao().getEntriesBetween(
                sdf.format(start.getTime()), sdf.format(end.getTime()));

        Map<String, MoodEntry> entryMap = new HashMap<>();
        int great = 0, good = 0, okay = 0, bad = 0, awful = 0;
        for (MoodEntry e : entries) {
            entryMap.put(e.date, e);
            switch (e.moodLevel) {
                case 4: great++; break;
                case 3: good++;  break;
                case 2: okay++;  break;
                case 1: bad++;   break;
                case 0: awful++; break;
            }
        }

        // Update summary counts
        tvSummaryGreat.setText(String.valueOf(great));
        tvSummaryGood.setText(String.valueOf(good));
        tvSummaryOkay.setText(String.valueOf(okay));
        tvSummaryBad.setText(String.valueOf(bad));
        tvSummaryAwful.setText(String.valueOf(awful));

        // Update progress bars (max = days in month)
        int daysInMonth = displayedMonth.getActualMaximum(Calendar.DAY_OF_MONTH);
        pbGreat.setMax(daysInMonth);
        pbGood.setMax(daysInMonth);
        pbOkay.setMax(daysInMonth);
        pbBad.setMax(daysInMonth);
        pbAwful.setMax(daysInMonth);

        // Animate progress bars
        animateProgress(pbGreat, great);
        animateProgress(pbGood, good);
        animateProgress(pbOkay, okay);
        animateProgress(pbBad, bad);
        animateProgress(pbAwful, awful);

        // Build day list
        List<CalendarDay> days = new ArrayList<>();
        String[] headers = {"S", "M", "T", "W", "T", "F", "S"};
        for (String h : headers) days.add(new CalendarDay(h, -1, false));

        Calendar firstDay = (Calendar) displayedMonth.clone();
        firstDay.set(Calendar.DAY_OF_MONTH, 1);
        int startDow = firstDay.get(Calendar.DAY_OF_WEEK) - 1;
        for (int i = 0; i < startDow; i++) days.add(new CalendarDay("", -1, false));

        Calendar today = Calendar.getInstance();
        for (int d = 1; d <= daysInMonth; d++) {
            Calendar cur = (Calendar) displayedMonth.clone();
            cur.set(Calendar.DAY_OF_MONTH, d);
            String dateStr   = sdf.format(cur.getTime());
            MoodEntry entry  = entryMap.get(dateStr);
            boolean isToday  = (today.get(Calendar.YEAR)  == cur.get(Calendar.YEAR) &&
                                today.get(Calendar.MONTH) == cur.get(Calendar.MONTH) &&
                                today.get(Calendar.DAY_OF_MONTH) == d);
            days.add(new CalendarDay(String.valueOf(d), entry != null ? entry.moodLevel : -1, isToday));
        }

        rvCalendar.setAdapter(new CalendarAdapter(days));
    }

    private void animateProgress(ProgressBar pb, int target) {
        android.animation.ObjectAnimator anim =
                android.animation.ObjectAnimator.ofInt(pb, "progress", 0, target);
        anim.setDuration(600);
        anim.setInterpolator(new android.view.animation.DecelerateInterpolator());
        anim.start();
    }
}
