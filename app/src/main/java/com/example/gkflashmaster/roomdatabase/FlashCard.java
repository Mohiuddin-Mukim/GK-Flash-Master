package com.example.gkflashmaster.roomdatabase;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "flashcards")
public class FlashCard {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private int id;

    @ColumnInfo(name = "question_text")
    private String questionText;

    // Options for MCQ
    @ColumnInfo(name = "option_a")
    private String optionA;

    @ColumnInfo(name = "option_b")
    private String optionB;

    @ColumnInfo(name = "option_c")
    private String optionC;

    @ColumnInfo(name = "option_d")
    private String optionD;

    // The correct answer could be stored as the text itself, or
    // more commonly, as an index (e.g., 0 for A, 1 for B, etc.) or a character ('A', 'B', 'C', 'D').
    @ColumnInfo(name = "correct_option")
    private String correctOption; // Stores "A", "B", "C", or "D"

    @ColumnInfo(name = "answer_explanation") // Optional: For detailed answer explanation
    private String answerExplanation;

    // --- Ensure these fields are correctly inside the class and not ignored ---
    @ColumnInfo(name = "selected_answer") // This will create a column named 'selected_answer'
    private String selectedAnswer;

    @ColumnInfo(name = "is_answered") // This will create a column named 'is_answered'
    private boolean isAnswered = false; // Default value set here
    // --- End of correctly placed fields ---

    //@Ignore // This field will not be saved to the database
    @ColumnInfo(name="showExplanation")
    private boolean showExplanation = false;



    // Constructor: Now includes all the options and the correct answer
    public FlashCard(String questionText, String optionA, String optionB, String optionC, String optionD, String correctOption, String answerExplanation) {
        this.questionText = questionText;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctOption = correctOption;
        this.answerExplanation = answerExplanation;
    }

    // --- Getters and Setters (All necessary for Room) ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getOptionA() {
        return optionA;
    }

    public void setOptionA(String optionA) {
        this.optionA = optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public void setOptionB(String optionB) {
        this.optionB = optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public void setOptionC(String optionC) {
        this.optionC = optionC;
    }

    public String getOptionD() {
        return optionD;
    }

    public void setOptionD(String optionD) {
        this.optionD = optionD;
    }

    public String getCorrectOption() {
        return correctOption;
    }

    public void setCorrectOption(String correctOption) {
        this.correctOption = correctOption;
    }

    public String getAnswerExplanation() {
        return answerExplanation;
    }

    public void setAnswerExplanation(String answerExplanation) {
        this.answerExplanation = answerExplanation;
    }


    // --- NEW: Getter and Setter for the transient showExplanation flag ---
    public boolean isShowExplanation() {
        return showExplanation;
    }
    public void setShowExplanation(boolean showExplanation) {
        this.showExplanation = showExplanation;
    }










    // নতুন যোগ করা ফিল্ডগুলোর জন্য গেটারস এবং সেটারস
    public String getSelectedAnswer() {
        return selectedAnswer;
    }

    public void setSelectedAnswer(String selectedAnswer) {
        this.selectedAnswer = selectedAnswer;
    }

    public boolean isAnswered() {
        return isAnswered;
    }

    public void setIsAnswered(boolean answered) {
        isAnswered = answered;
    }

    public FlashCard() {
    }

//    // FlashCard.java
//    //@Ignore // যদি Room DB-তে না রাখতে চাও
//    private String selectedAnswer;
//
//    //@Ignore
//    private boolean isAnswered = false;










}