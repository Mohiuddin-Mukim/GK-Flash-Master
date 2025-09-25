package com.example.gkflashmaster.repository;

import android.app.Application;
import android.os.Handler; // Import Handler
import android.os.Looper; // Import Looper
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.example.gkflashmaster.roomdatabase.FlashCard;
import com.example.gkflashmaster.roomdatabase.FlashCardDao;
import com.example.gkflashmaster.roomdatabase.FlashCardDatabase;

import java.util.List;
import java.util.concurrent.Executor; // Using Executor interface (ExecutorService implements it)
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FlashCardRepository {

    private final FlashCardDao flashCardDao;
    private final LiveData<List<FlashCard>> allFlashCards;
    private final LiveData<List<FlashCard>> random20Flashcards;
    private final LiveData<List<FlashCard>> random100Flashcards;
    private final ExecutorService executor;


    // --- নতুন যোগ করা LiveData অবজেক্ট ---
    private LiveData<Integer> correctAnswersCount;
    private LiveData<Integer> wrongAnswersCount;
    private LiveData<Integer> noAnswersCount;
    // --- নতুন যোগ করা LiveData অবজেক্ট শেষ ---

    public FlashCardRepository(Application application) {
        FlashCardDatabase flashCardDatabase = FlashCardDatabase.getInstance(application);
        this.flashCardDao = flashCardDatabase.getFlashCardDao();
        executor = Executors.newSingleThreadExecutor();

        // Initialize LiveData
        allFlashCards = flashCardDao.getAllFlashCards();
        random20Flashcards = flashCardDao.getRandom20Flashcards();
        random100Flashcards = flashCardDao.getRandom100Flashcard();


        // --- These lines MUST be present and correctly initialize from the DAO ---
        correctAnswersCount = flashCardDao.getCorrectAnswerCount();
        wrongAnswersCount = flashCardDao.getWrongAnswerCount();
        noAnswersCount = flashCardDao.getNoAnswerCount();
        // --- End of critical lines ---
    }

    public void insertAll(List<FlashCard> flashCards) {
        executor.execute(() -> flashCardDao.insertAll(flashCards));
        if (flashCards != null) {
            Log.d("FlashCardRepository", "Attempting to insert " + flashCards.size() + " flashcards.");
        } else {
            Log.d("FlashCardRepository", "Attempting to insert null list of flashcards.");
        }
    }

    public void insert(FlashCard flashCard) {
        executor.execute(() -> flashCardDao.insert(flashCard));
    }

    public void deleteAll() {
        executor.execute(() -> flashCardDao.deleteAll());
    }

    public LiveData<List<FlashCard>> getAllFlashCards() {
        return allFlashCards;
    }

    public LiveData<List<FlashCard>> getRandom100Flashcard(){
        return random100Flashcards;
    }

    public LiveData<List<FlashCard>> getRandom20Flashcards() {
        return random20Flashcards;
    }



    // --- নতুন যোগ করা মেথড ---
    public void updateFlashCard(FlashCard flashCard) {
        FlashCardDatabase.databaseWriteExecutor.execute(() -> {
            flashCardDao.updateFlashCard(flashCard);
        });
    }
    // --- নতুন যোগ করা মেথড শেষ ---




    // --- নতুন যোগ করা গেটার মেথড ---
    public LiveData<Integer> getCorrectAnswersCount() {
        return correctAnswersCount;
    }

    public LiveData<Integer> getWrongAnswersCount() {
        return wrongAnswersCount;
    }

    public LiveData<Integer> getNoAnswersCount() {
        return noAnswersCount;
    }
    // --- নতুন যোগ করা গেটার মেথড শেষ ---
}
