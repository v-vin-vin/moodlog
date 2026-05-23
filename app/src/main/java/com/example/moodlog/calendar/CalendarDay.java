package com.example.moodlog.calendar;

public class CalendarDay {
    public final String label;
    public final int moodLevel; // -1 = no entry / header
    public final boolean isToday;

    public CalendarDay(String label, int moodLevel, boolean isToday) {
        this.label     = label;
        this.moodLevel = moodLevel;
        this.isToday   = isToday;
    }

    public boolean isHeader() {
        return moodLevel == -1 && label.length() <= 3 && !label.isEmpty() && !isNumeric(label);
    }

    private boolean isNumeric(String s) {
        try { Integer.parseInt(s); return true; } catch (NumberFormatException e) { return false; }
    }

    public String getEmoji() {
        switch (moodLevel) {
            case 4: return "😄";
            case 3: return "🙂";
            case 2: return "😐";
            case 1: return "😔";
            case 0: return "😢";
            default: return "";
        }
    }
}
