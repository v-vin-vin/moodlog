package com.example.moodlog.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {MoodEntry.class}, version = 1, exportSchema = false)
public abstract class MoodDatabase extends RoomDatabase {

    private static MoodDatabase instance;

    public abstract MoodDao moodDao();

    public static synchronized MoodDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    MoodDatabase.class,
                    "mood_database"
            ).allowMainThreadQueries().build();
        }
        return instance;
    }
}
