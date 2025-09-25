package com.example.gkflashmaster.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button; // Make sure Button is imported!

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gkflashmaster.R;
import com.example.gkflashmaster.adapter.FlashCardAdapter;
import com.example.gkflashmaster.roomdatabase.FlashCard;
import com.example.gkflashmaster.viewmodel.FlashCardViewModel;
import com.example.gkflashmaster.databinding.FragmentLearnBinding;

import java.util.List;
import java.util.Map;

public class LearnFragment extends Fragment implements FlashCardAdapter.OnOptionSelectedListener {

    private FragmentLearnBinding binding;
    private FlashCardViewModel viewModel;
    private FlashCardAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLearnBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(FlashCardViewModel.class);
        binding.setViewModel(viewModel);
        binding.setLifecycleOwner(getViewLifecycleOwner());

        adapter = new FlashCardAdapter();
        adapter.setOnOptionSelectedListener(this);
        binding.flashCardRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.flashCardRecyclerView.setAdapter(adapter);

        viewModel.getQuizFlashcards().observe(getViewLifecycleOwner(), flashCards -> {
            if (flashCards != null) {
                adapter.setFlashCards(flashCards);
            }
        });

        binding.btnSubmit.setVisibility(View.GONE);
        binding.flashCardRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager != null) {
                    int lastVisibleItemPosition = layoutManager.findLastCompletelyVisibleItemPosition();
                    int totalItemCount = layoutManager.getItemCount();
                    if (totalItemCount > 0 && lastVisibleItemPosition == totalItemCount - 1) {
                        binding.btnSubmit.setVisibility(View.VISIBLE);
                    } else {
                        binding.btnSubmit.setVisibility(View.GONE);
                    }
                }
            }
        });

        binding.btnSubmit.setOnClickListener(v -> {
            int correctCount = 0;
            List<FlashCard> quizFlashCards = viewModel.getQuizFlashcards().getValue();
            if (quizFlashCards != null) {
                for (FlashCard card : quizFlashCards) {
                    String userSelectedLetter = card.getSelectedAnswer();
                    if (userSelectedLetter != null && card.getCorrectOption().equalsIgnoreCase(userSelectedLetter)) {
                        correctCount++;
                    }
                }
                viewModel.submitQuizForExplanation();

                showResultDialog(correctCount, quizFlashCards.size());
            }

            binding.btnSubmit.setVisibility(View.GONE);

        });

        return binding.getRoot();
    }

    @Override
    public void onOptionSelected(int flashCardId, String selectedOptionText, String selectedOptionLetter) {
        viewModel.saveAnswer(flashCardId, selectedOptionLetter);
    }

    private void showResultDialog(int correctCount, int totalQuestions) {
        if (getContext() == null) {
            return;
        }

        double scorePercentage = (totalQuestions > 0) ? ((double) correctCount / totalQuestions) * 100 : 0;

        String motivationalMessage;
        int iconResId;
        if (scorePercentage == 100) {
            motivationalMessage = "Excellent! You got all of them correct!";
            iconResId = R.drawable.trophy2;
        } else if (scorePercentage >= 75) {
            motivationalMessage = "Great job! Keep up the good work!";
            iconResId = R.drawable.trophy1;
        } else if (scorePercentage >= 50) {
            motivationalMessage = "Good effort! There's always room for improvement.";
            iconResId = R.drawable.progress;
        } else {
            motivationalMessage = "Don't worry, practice makes perfect! Keep learning.";
            iconResId = R.drawable.sad;
        }

        String scoreMessage = String.format("You got %d out of %d correct (%.0f%%).",
                correctCount, totalQuestions, scorePercentage);


        // --- Custom Dialog Implementation ---
        // You do NOT need R.style.AlertDialogCustomTheme here if you're
        // adding buttons directly in the XML and setting their styles there.
        // AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), R.style.AlertDialogCustomTheme);
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext()); // Use default AlertDialog theme

        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_quiz_results, null);

        // Get references to TextViews and ImageView in your custom layout
        TextView dialogTitle = dialogView.findViewById(R.id.dialog_title);
        ImageView resultIcon = dialogView.findViewById(R.id.result_icon);
        TextView dialogScoreMessage = dialogView.findViewById(R.id.dialog_message);
        TextView dialogMotivationalMessage = dialogView.findViewById(R.id.dialog_motivational_message);

        // Set content for the custom views
        dialogTitle.setText("Quiz Results");
        resultIcon.setImageResource(iconResId);
        dialogScoreMessage.setText(scoreMessage);
        dialogMotivationalMessage.setText(motivationalMessage);

        builder.setView(dialogView);

        // --- IMPORTANT: Get a reference to the AlertDialog object ---
        final AlertDialog dialog = builder.create(); // Create the dialog instance

        // --- Get references to your custom buttons from the inflated dialogView ---
        Button btnReviewAnswers = dialogView.findViewById(R.id.btn_review_answers);
        Button btnStartNewQuiz = dialogView.findViewById(R.id.btn_start_new_quiz);
        Button btnClose = dialogView.findViewById(R.id.btn_close);

        // --- Set OnClickListeners for your custom buttons and dismiss the dialog ---
        btnReviewAnswers.setOnClickListener(v -> {
            viewModel.submitQuizForExplanation(); // Already called before dialog, but good to have
            dialog.dismiss(); // Dismiss the dialog
        });

        btnStartNewQuiz.setOnClickListener(v -> {
            //viewModel.startNewQuiz(); // This will load a new set of flashcards
            dialog.dismiss(); // Dismiss the dialog
        });

        btnClose.setOnClickListener(v -> {
            dialog.dismiss(); // Dismiss the dialog
        });

        // The commented out builder.set...Button() calls were the cause of the duplicate buttons.
        // They should remain commented out or removed entirely.

        dialog.setCancelable(false); // Prevents dialog from being dismissed by tapping outside or back button
        dialog.show(); // Show the created dialog
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}