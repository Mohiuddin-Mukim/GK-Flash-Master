package com.example.gkflashmaster.roomdatabase;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface FlashCardDao {

    // Insert list of flashcards (used when preloading from JSON)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<FlashCard> flashCards);

    // Optional: Insert single card
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(FlashCard flashCard);


    // Get all flashcards
    @Query("SELECT * FROM flashcards")
    LiveData<List<FlashCard>> getAllFlashCards();

    // Optional: Get one random flashcard (for testing or quiz mode)
    @Query("SELECT * FROM flashcards ORDER BY RANDOM() LIMIT 100")
    LiveData<List<FlashCard>> getRandom100Flashcard();

    // Optional: Clear all flashcards
    @Query("DELETE FROM flashcards")
    void deleteAll();

    // Random 20 questions
    @Query("SELECT * FROM flashcards ORDER BY RANDOM() LIMIT 20")
    LiveData<List<FlashCard>> getRandom20Flashcards();


    // --- নতুন যোগ করা মেথড ---
    @Update
    void updateFlashCard(FlashCard flashCard); // <-- এই মেথডটি যোগ করুন।
    // এটি FlashCard অবজেক্টের ID ব্যবহার করে
    // সেটিকে ডেটাবেসে খুঁজে বের করে সব ফিল্ড আপডেট করবে।
    // --- নতুন যোগ করা মেথড শেষ ---






    //For Pie Chart
    // --- নতুন যোগ করা কোয়েরি ---

    // সঠিক উত্তরের সংখ্যা
    @Query("SELECT COUNT(*) FROM flashcards WHERE is_answered = 1 AND selected_answer = correct_option")
    LiveData<Integer> getCorrectAnswerCount();

    // ভুল উত্তরের সংখ্যা
    @Query("SELECT COUNT(*) FROM flashcards WHERE is_answered = 1 AND selected_answer != correct_option")
    LiveData<Integer> getWrongAnswerCount();

    // উত্তর না দেওয়া ফ্ল্যাশকার্ডের সংখ্যা
    @Query("SELECT COUNT(*) FROM flashcards WHERE is_answered = 0")
    LiveData<Integer> getNoAnswerCount();

    // --- নতুন যোগ করা কোয়েরি শেষ ---


}
