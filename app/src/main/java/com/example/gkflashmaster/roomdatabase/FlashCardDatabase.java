package com.example.gkflashmaster.roomdatabase;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {FlashCard.class}, version = 1)
public abstract class FlashCardDatabase extends RoomDatabase {
    public abstract FlashCardDao getFlashCardDao();

    //now creating singleton pattern
    private static FlashCardDatabase dbInstance;
    private static final int NUMBER_OF_THREADS = 4;

    // --- নতুন যোগ করা ExecutorService ---
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);
    // --- নতুন যোগ করা ExecutorService শেষ ---
    public static synchronized FlashCardDatabase getInstance(Context context){
        if(dbInstance == null){
            dbInstance = Room.databaseBuilder(context.getApplicationContext(),FlashCardDatabase.class, "flashcards_db").build();
        } return dbInstance;
    }
}
