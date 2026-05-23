package com.example.moodlog.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import java.util.List;

@Dao
public interface MoodDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(MoodEntry entry);

    @Update
    void update(MoodEntry entry);

    @Delete
    void delete(MoodEntry entry);

    @Query("SELECT * FROM mood_entries WHERE date = :date LIMIT 1")
    MoodEntry getEntryByDate(String date);

    @Query("SELECT * FROM mood_entries ORDER BY date DESC")
    List<MoodEntry> getAllEntries();

    @Query("SELECT * FROM mood_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    List<MoodEntry> getEntriesBetween(String startDate, String endDate);

    @Query("SELECT COUNT(*) FROM mood_entries")
    int getTotalCount();

    @Query("SELECT * FROM mood_entries ORDER BY date DESC LIMIT 7")
    List<MoodEntry> getLastSevenEntries();
}
