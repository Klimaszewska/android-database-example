package com.example.database2;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Note.class}, version = 1)
public abstract class RoomContactDatabase extends RoomDatabase {
    public abstract NoteDao roomDao();
    private static volatile RoomContactDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);
    static RoomContactDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (RoomContactDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    RoomContactDatabase.class, "notes")
                            .allowMainThreadQueries().build();
                }
            }
        }
        return INSTANCE;
    }
}
