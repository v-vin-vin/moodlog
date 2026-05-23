package com.example.moodlog.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "mood_entries")
public class MoodEntry {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String date;       // Format: "yyyy-MM-dd"
    public int moodLevel;     // 0=Awful, 1=Bad, 2=Okay, 3=Good, 4=Great
    public String note;       // Optional short note

    public MoodEntry(String date, int moodLevel, String note) {
        this.date = date;
        this.moodLevel = moodLevel;
        this.note = note;
    }

    public String getMoodEmoji() {
        switch (moodLevel) {
            case 4: return "😄";
            case 3: return "🙂";
            case 2: return "😐";
            case 1: return "😔";
            case 0: return "😢";
            default: return "😐";
        }
    }

    public String getMoodLabel() {
        switch (moodLevel) {
            case 4: return "Great";
            case 3: return "Good";
            case 2: return "Okay";
            case 1: return "Bad";
            case 0: return "Awful";
            default: return "Okay";
        }
    }
}
