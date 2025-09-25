package com.example.gkflashmaster.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations; // <-- এটি ইমপোর্ট করুন

import com.example.gkflashmaster.repository.FlashCardRepository;
import com.example.gkflashmaster.roomdatabase.FlashCard;

import java.util.ArrayList;
import java.util.List;

public class FlashCardViewModel extends AndroidViewModel {

    private final FlashCardRepository repository;
    private final LiveData<List<FlashCard>> allFlashCards;
    // এইটিই আমরা কুইজের জন্য একবার লোড করবো
    private MutableLiveData<List<FlashCard>> _currentQuizFlashCards = new MutableLiveData<>();
    public LiveData<List<FlashCard>> currentQuizFlashCards = _currentQuizFlashCards; // UI এটি অবজার্ভ করবে




    // --- নতুন যোগ করা LiveData অবজেক্ট ---
    private LiveData<Integer> correctAnswersCount;
    private LiveData<Integer> wrongAnswersCount;
    private LiveData<Integer> noAnswersCount;
    // --- নতুন যোগ করা LiveData অবজেক্ট শেষ ---









    public FlashCardViewModel(Application application) {
        super(application);
        this.repository = new FlashCardRepository(application);
        allFlashCards = repository.getAllFlashCards();

        // ViewModel যখন প্রথমবার তৈরি হবে, তখন একবারই র্যান্ডম প্রশ্ন লোড করুন।
        // এই getRandom20Flashcards() টি শুধুমাত্র প্রাথমিক ডেটা লোডের জন্য ব্যবহৃত হবে।
        // _currentQuizFlashCards এ লোড হওয়ার পর আর এই LiveData টি সরাসরি ব্যবহার হবে না।
        repository.getRandom20Flashcards().observeForever(flashCards -> {
            if (_currentQuizFlashCards.getValue() == null && flashCards != null && !flashCards.isEmpty()) {
                _currentQuizFlashCards.setValue(flashCards);
            }
        });
        // Note: random100Flashcards এরও একই ধরণের সমস্যা হতে পারে যদি এটিও র্যান্ডম কোয়েরি হয়।
        // কুইজ বা নির্দিষ্ট সেশনের জন্য ডেটা একবার লোড করে MutableLiveData তে রাখুন।
        // এখানে random100Flashcards কে সরাসরি currentQuizFlashCards এ সেট করিনি, কারণ LearnFragment এ random20Flashcards ব্যবহৃত হচ্ছে।
        // প্রয়োজনে random100Flashcards এর জন্যও একই লজিক প্রয়োগ করুন।




        // --- নতুন যোগ করা ইনিশিয়ালাইজেশন ---
        correctAnswersCount = repository.getCorrectAnswersCount();
        wrongAnswersCount = repository.getWrongAnswersCount();
        noAnswersCount = repository.getNoAnswersCount();
        // --- নতুন যোগ করা ইনিশিয়ালাইজেশন শেষ ---





    }

    // আগের মতো অন্যান্য গেটার ও সেটার...
    public LiveData<List<FlashCard>> getAllFlashCards() {
        return allFlashCards;
    }

    // এই গেটারটি এখন থেকে currentQuizFlashCards কে রিটার্ন করবে
    public LiveData<List<FlashCard>> getQuizFlashcards() {
        return currentQuizFlashCards;
    }

    // বাকি insert, deleteAll মেথডগুলো অপরিবর্তিত থাকবে।
    public void insertAll(List<FlashCard> flashCards) {
        repository.insertAll(flashCards);
    }

    public void insert(FlashCard flashCard) {
        repository.insert(flashCard);
    }

    public void deleteAll() {
        repository.deleteAll();
    }

    public void updateFlashCard(FlashCard flashCard) {
        repository.updateFlashCard(flashCard);
    }

    // পরিবর্তিত saveAnswer মেথড
    public void saveAnswer(int flashCardId, String selectedOption) {
        List<FlashCard> currentFlashCardsList = _currentQuizFlashCards.getValue(); // ViewModel এর নিজের MutableLiveData থেকে ডেটা নিন

        if (currentFlashCardsList != null) {
            // ফ্ল্যাশকার্ডের একটি কপি তৈরি করুন যাতে আমরা এটিকে আপডেট করতে পারি
            // এবং MutableLiveData তে সেট করতে পারি।
            // সরাসরি currentFlashCardsList এর আইটেম পরিবর্তন করলে LiveData সবসময়
            // পরিবর্তনটি ডিটেক্ট নাও করতে পারে।
            List<FlashCard> updatedList = new ArrayList<>(currentFlashCardsList);
            FlashCard cardToUpdate = null;
            int positionToUpdate = -1;

            for (int i = 0; i < updatedList.size(); i++) {
                FlashCard card = updatedList.get(i);
                if (card.getId() == flashCardId) {
                    cardToUpdate = card;
                    positionToUpdate = i;
                    break;
                }
            }

            if (cardToUpdate != null) {
                // Update the *copied* card
                cardToUpdate.setSelectedAnswer(selectedOption);
                cardToUpdate.setIsAnswered(true);

                // Update the list with the modified card
                updatedList.set(positionToUpdate, cardToUpdate);

                // Now, update the LiveData which will notify UI
                _currentQuizFlashCards.setValue(updatedList);

                // ডেটাবেসেও এই পরিবর্তন পারসিস্ট করুন
                updateFlashCard(cardToUpdate);
            }
        }
    }
    // --- নতুন যোগ করা মেথড: কুইজ সাবমিট করার জন্য ---
    public void submitQuizForExplanation() {
        List<FlashCard> currentFlashCardsList = _currentQuizFlashCards.getValue();

        if (currentFlashCardsList != null) {
            // লিস্টের প্রতিটি ফ্ল্যাশকার্ডের showExplanation স্টেট true করুন
            for (FlashCard card : currentFlashCardsList) {
                card.setShowExplanation(true); // showExplanation = true সেট করুন
                // ডেটাবেসে এই পরিবর্তন পারসিস্ট করুন
                // এই updateFlashCard কলটি প্রতিটি ফ্ল্যাশকার্ডের জন্য ব্যাকগ্রাউন্ডে চলবে
                updateFlashCard(card);
            }
            // ViewModel এর LiveData কে আপডেট করুন যাতে UI রিলোড হয় এবং এক্সপ্লানেশন দেখায়
            // যদিও প্রতিটি কার্ড পৃথকভাবে আপডেট হচ্ছে, LiveData এর মান পুনরায় সেট করা
            // Adapter কে notify করে দেবে।
            _currentQuizFlashCards.setValue(new ArrayList<>(currentFlashCardsList));
        }
    }
    // --- নতুন যোগ করা মেথড শেষ ---


    // xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx





    // xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
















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