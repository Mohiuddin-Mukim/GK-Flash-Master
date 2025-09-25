package com.example.gkflashmaster.adapter;

import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gkflashmaster.R;
import com.example.gkflashmaster.roomdatabase.FlashCard;
import com.example.gkflashmaster.databinding.ItemFlashcardBinding;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FlashCardAdapter extends RecyclerView.Adapter<FlashCardAdapter.FlashCardViewHolder> {

    private List<FlashCard> flashCards = new ArrayList<>();
    private Map<Integer, String> userSelectedOptions = new HashMap<>(); // Stores selected option LETTER (A, B, C, D)
    private boolean showExplanations; // This flag is already correctly defined

    public interface OnOptionSelectedListener {
        // এটি একটি কাস্টম ইন্টারফেস। যখন ব্যবহারকারী একটি অপশন সিলেক্ট করবে,
        // তখন অ্যাডাপ্টার এই ইন্টারফেসের মাধ্যমে বাইরের কোনো ক্লাসকে (যেমন একটি Fragment বা Activity) অবহিত করতে পারবে।
        void onOptionSelected(int flashCardId, String selectedOptionText, String selectedOptionLetter);
    }

    private OnOptionSelectedListener listener;

    public void setOnOptionSelectedListener(OnOptionSelectedListener listener) {
        // এটি একটি পাবলিক মেথড, যার মাধ্যমে বাইরের ক্লাস এই অ্যাডাপ্টারে তাদের listener সেট করতে পারে।
        this.listener = listener;
    }

    public void setFlashCards(List<FlashCard> cards) {
        this.flashCards = cards;
        notifyDataSetChanged();
    }

//    public Map<Integer, String> getUserSelectedOptions() {
//        return userSelectedOptions;
//    }

    private String getAnswerTextFromOptionLetter(FlashCard flashCard, String optionLetter) {
        if (optionLetter == null) return ""; // Handle null case
        switch (optionLetter.trim().toUpperCase()) { // Trim and convert to uppercase for robust matching
            case "A": return flashCard.getOptionA();
            case "B": return flashCard.getOptionB();
            case "C": return flashCard.getOptionC();
            case "D": return flashCard.getOptionD();
            default: return "";
        }
    }

    // --- NEW: Method to trigger showing explanations ---
//    public void setShowExplanations(boolean show) {
//        this.showExplanations = show;
//        notifyDataSetChanged(); // Redraw all items to apply visibility change
//    }

    @NonNull
    @Override
    public FlashCardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemFlashcardBinding binding = ItemFlashcardBinding.inflate(inflater, parent, false);
        return new FlashCardViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull FlashCardViewHolder holder, int position) {
        FlashCard flashCard = flashCards.get(position);
        holder.binding.questionSerial.setText(position + 1 + ". ");
        holder.binding.setFlashcard(flashCard);

        // সব অপশনের ব্যাকগ্রাউন্ড এবং অবস্থা রিসেট করুন
        holder.binding.txtOptionA.setBackgroundResource(R.color.defaultOptionBackgroundColor);
        holder.binding.txtOptionB.setBackgroundResource(R.color.defaultOptionBackgroundColor);
        holder.binding.txtOptionC.setBackgroundResource(R.color.defaultOptionBackgroundColor);
        holder.binding.txtOptionD.setBackgroundResource(R.color.defaultOptionBackgroundColor);

        holder.binding.txtOptionA.setEnabled(true);
        holder.binding.txtOptionB.setEnabled(true);
        holder.binding.txtOptionC.setEnabled(true);
        holder.binding.txtOptionD.setEnabled(true);

        String currentSelectedOptionLetter = flashCard.getSelectedAnswer();
        holder.binding.setSelectedOption(currentSelectedOptionLetter);

        // -------------------------------------------------------------------------------------
        // Handle explanation visibility and interaction state based on flashCard.isShowExplanation()
        // -------------------------------------------------------------------------------------

        if (flashCard.isShowExplanation()) { // <-- এখন এইখানে flashCard.isShowExplanation() ব্যবহার করুন
            holder.binding.txtExplanation.setVisibility(View.VISIBLE);

            // সব অপশন অক্ষম করুন
            holder.binding.txtOptionA.setEnabled(false);
            holder.binding.txtOptionB.setEnabled(false);
            holder.binding.txtOptionC.setEnabled(false);
            holder.binding.txtOptionD.setEnabled(false);

            String correctOptionLetter = flashCard.getCorrectOption().trim();
            String userSelectedLetter = flashCard.getSelectedAnswer();

            // সঠিক উত্তর সবুজ করুন
            switch (correctOptionLetter.toUpperCase()) {
                case "A": holder.binding.txtOptionA.setBackgroundColor(holder.itemView.getContext().getColor(R.color.leafGreen)); break;
                case "B": holder.binding.txtOptionB.setBackgroundColor(holder.itemView.getContext().getColor(R.color.leafGreen)); break;
                case "C": holder.binding.txtOptionC.setBackgroundColor(holder.itemView.getContext().getColor(R.color.leafGreen)); break;
                case "D": holder.binding.txtOptionD.setBackgroundColor(holder.itemView.getContext().getColor(R.color.leafGreen)); break;
            }

            // যদি ব্যবহারকারী ভুল উত্তর দিয়ে থাকে, সেটি লাল করুন
            if (userSelectedLetter != null && !userSelectedLetter.trim().equalsIgnoreCase(correctOptionLetter)) {
                switch (userSelectedLetter.trim().toUpperCase()) {
                    case "A": holder.binding.txtOptionA.setBackgroundColor(holder.itemView.getContext().getColor(R.color.red)); break;
                    case "B": holder.binding.txtOptionB.setBackgroundColor(holder.itemView.getContext().getColor(R.color.red)); break;
                    case "C": holder.binding.txtOptionC.setBackgroundColor(holder.itemView.getContext().getColor(R.color.red)); break;
                    case "D": holder.binding.txtOptionD.setBackgroundColor(holder.itemView.getContext().getColor(R.color.red)); break;
                }
            }
        } else {
            // এক্সপ্লানেশন দেখানো হচ্ছে না, স্বাভাবিক কুইজ স্টেট হ্যান্ডেল করুন
            holder.binding.txtExplanation.setVisibility(View.GONE);

            // অপশনগুলো সক্ষম করুন
            holder.binding.txtOptionA.setEnabled(true);
            holder.binding.txtOptionB.setEnabled(true);
            holder.binding.txtOptionC.setEnabled(true);
            holder.binding.txtOptionD.setEnabled(true);

            // যদি কোনো অপশন আগে নির্বাচিত হয়ে থাকে, তার ব্যাকগ্রাউন্ড পরিবর্তন করুন
            if (currentSelectedOptionLetter != null) {
                int selectedColor = holder.itemView.getContext().getColor(R.color.selectedOptionBackgroundColor);
                switch (currentSelectedOptionLetter.trim().toUpperCase()) {
                    case "A": holder.binding.txtOptionA.setBackgroundColor(selectedColor); break;
                    case "B": holder.binding.txtOptionB.setBackgroundColor(selectedColor); break;
                    case "C": holder.binding.txtOptionC.setBackgroundColor(selectedColor); break;
                    case "D": holder.binding.txtOptionD.setBackgroundColor(selectedColor); break;
                }
            }
        }

        View.OnClickListener optionClickListener = v -> {
            if (!flashCard.isShowExplanation()) { // <-- এখানেও flashCard.isShowExplanation() ব্যবহার করুন
                String selectedOptionLetter = "";
                int viewId = v.getId();
                if (viewId == R.id.txtOptionA) {
                    selectedOptionLetter = "A";
                } else if (viewId == R.id.txtOptionB) {
                    selectedOptionLetter = "B";
                } else if (viewId == R.id.txtOptionC) {
                    selectedOptionLetter = "C";
                } else if (viewId == R.id.txtOptionD) {
                    selectedOptionLetter = "D";
                }

                String selectedOptionText = getAnswerTextFromOptionLetter(flashCard, selectedOptionLetter);

                flashCard.setSelectedAnswer(selectedOptionLetter);
                flashCard.setIsAnswered(true);

                if (listener != null) {
                    listener.onOptionSelected(flashCard.getId(), selectedOptionText, selectedOptionLetter);
                }

                // তাৎক্ষণিক ভিজ্যুয়াল ফিডব্যাকের জন্য আইটেমটি রি-বাইন্ড করুন
                notifyItemChanged(position);
            }
        };

        holder.binding.txtOptionA.setOnClickListener(optionClickListener);
        holder.binding.txtOptionB.setOnClickListener(optionClickListener);
        holder.binding.txtOptionC.setOnClickListener(optionClickListener);
        holder.binding.txtOptionD.setOnClickListener(optionClickListener);

        holder.binding.executePendingBindings();
    }


    @Override
    public int getItemCount() {
        return flashCards.size();
    }

    static class FlashCardViewHolder extends RecyclerView.ViewHolder {
        ItemFlashcardBinding binding;

        FlashCardViewHolder(ItemFlashcardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}