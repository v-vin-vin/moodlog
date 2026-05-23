package com.example.moodlog.calendar;

import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.moodlog.R;

import java.util.List;

public class CalendarAdapter extends RecyclerView.Adapter<CalendarAdapter.DayVH> {

    private final List<CalendarDay> days;

    public CalendarAdapter(List<CalendarDay> days) {
        this.days = days;
    }

    @NonNull
    @Override
    public DayVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_calendar_day, parent, false);
        return new DayVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DayVH holder, int position) {
        CalendarDay day = days.get(position);

        if (day.isHeader()) {
            holder.tvDay.setText(day.label);
            holder.tvDay.setTypeface(null, Typeface.BOLD);
            holder.tvDay.setTextColor(0xFF6B3FA0);
            holder.tvEmoji.setText("");
            holder.itemView.setBackgroundColor(0x00000000);
        } else if (day.label.isEmpty()) {
            holder.tvDay.setText("");
            holder.tvEmoji.setText("");
            holder.itemView.setBackgroundColor(0x00000000);
        } else {
            holder.tvDay.setText(day.label);
            holder.tvEmoji.setText(day.getEmoji());

            if (day.isToday) {
                holder.tvDay.setTypeface(null, Typeface.BOLD);
                holder.tvDay.setTextColor(0xFF6B3FA0);
                holder.itemView.setBackgroundResource(R.drawable.bg_today);
            } else if (day.moodLevel >= 0) {
                holder.tvDay.setTypeface(null, Typeface.NORMAL);
                holder.tvDay.setTextColor(0xFF333333);
                holder.itemView.setBackgroundResource(R.drawable.bg_logged);
            } else {
                holder.tvDay.setTypeface(null, Typeface.NORMAL);
                holder.tvDay.setTextColor(0xFF333333);
                holder.itemView.setBackgroundColor(0x00000000);
            }
        }
    }

    @Override
    public int getItemCount() { return days.size(); }

    static class DayVH extends RecyclerView.ViewHolder {
        TextView tvDay, tvEmoji;
        DayVH(@NonNull View v) {
            super(v);
            tvDay   = v.findViewById(R.id.tvDay);
            tvEmoji = v.findViewById(R.id.tvEmoji);
        }
    }
}
