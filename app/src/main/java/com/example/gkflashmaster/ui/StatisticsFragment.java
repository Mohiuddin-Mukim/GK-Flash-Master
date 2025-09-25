package com.example.gkflashmaster.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.gkflashmaster.R;
import com.example.gkflashmaster.databinding.FragmentAnalyticsBinding;
import com.example.gkflashmaster.viewmodel.FlashCardViewModel;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate; // Ensure this is imported

import java.util.ArrayList;

public class StatisticsFragment extends Fragment {

    private FragmentAnalyticsBinding binding;
    private FlashCardViewModel viewModel;
    private PieChart pieChart;

    private int correctCount = 0;
    private int wrongCount = 0;
    private int noAnswerCount = 0;
    public long cnt = 1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAnalyticsBinding.inflate(inflater, container, false);
        viewModel = new ViewModelProvider(requireActivity()).get(FlashCardViewModel.class);
        binding.setViewModel(viewModel);
        binding.setLifecycleOwner(getViewLifecycleOwner());


        pieChart = binding.pieChart;
        setupPieChart();

        // --- Important: Moved observer calls to a separate method called after view creation ---
        observeCounts(); // Call this method to set up observers
        // --- End of change ---

        return binding.getRoot();
    }

    // --- New method to set up observers for counts ---
    private void observeCounts() {
        viewModel.getCorrectAnswersCount().observe(getViewLifecycleOwner(), count -> {
            correctCount = count != null ? count : 0;
            binding.tvCorrectCount.setText("Correct: " + correctCount);
            updatePieChart();
        });

        viewModel.getWrongAnswersCount().observe(getViewLifecycleOwner(), count -> {
            wrongCount = count != null ? count : 0;
            binding.tvWrongCount.setText("Wrong: " + wrongCount);
            updatePieChart();
        });

//        viewModel.getNoAnswersCount().observe(getViewLifecycleOwner(), count -> {
//            noAnswerCount = (int)(cnt*20-(correctCount))-wrongCount;
//            binding.tvNoAnswerCount.setText("No Answer: " + noAnswerCount);
//
//            updatePieChart();
//        });
//
//        binding.tvExamsAttemptedCount.setText("Total Exam: \n"+"       "+ cnt++);

    }

    // --- End of new method ---


    private void setupPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setExtraOffsets(5, 10, 5, 5);

        pieChart.setDragDecelerationFrictionCoef(0.95f);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setTransparentCircleColor(Color.WHITE);
        pieChart.setTransparentCircleAlpha(110);
        pieChart.setHoleRadius(58f);
        pieChart.setTransparentCircleRadius(61f);
        pieChart.setDrawCenterText(true);
        pieChart.setRotationAngle(0);
        pieChart.setRotationEnabled(true);
        pieChart.setHighlightPerTapEnabled(true);

        Legend l = pieChart.getLegend();
        l.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        l.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        l.setOrientation(Legend.LegendOrientation.VERTICAL);
        l.setDrawInside(false);
        l.setXEntrySpace(7f);
        l.setYEntrySpace(0f);
        l.setYOffset(0f);
        l.setTextSize(12f);
        l.setTextColor(Color.BLACK);

        pieChart.setEntryLabelColor(Color.BLACK);
        pieChart.setEntryLabelTextSize(10f);
    }

    private void updatePieChart() {
        ArrayList<PieEntry> entries = new ArrayList<>();

        // Add entries only if their count is greater than 0
        if (correctCount > 0) {
            entries.add(new PieEntry(correctCount, "Correct"));
        }
        if (wrongCount > 0) {
            entries.add(new PieEntry(wrongCount, "Wrong"));
        }
        if (noAnswerCount > 0) {
            entries.add(new PieEntry(noAnswerCount, "No Answer"));
        }

        // If no data (all counts are 0), add a default entry to prevent empty chart
        if (entries.isEmpty()) {
            entries.add(new PieEntry(1, "No Data")); // A small dummy slice to show something
        }


        PieDataSet dataSet = new PieDataSet(entries, "Quiz Results");
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);

        ArrayList<Integer> colors = new ArrayList<>();
        colors.add(getResources().getColor(R.color.leafGreen));
        colors.add(getResources().getColor(R.color.red));
        colors.add(getResources().getColor(R.color.yellow));

        dataSet.setColors(colors);

        dataSet.setValueLinePart1OffsetPercentage(80.f);
        dataSet.setValueLinePart1Length(0.2f);
        dataSet.setValueLinePart2Length(0.4f);
        dataSet.setYValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);

        PieData data = new PieData(dataSet);
        data.setValueTextSize(11f);
        data.setValueTextColor(Color.BLACK);
        data.setValueFormatter(new com.github.mikephil.charting.formatter.PercentFormatter(pieChart));

        pieChart.setData(data);
        pieChart.invalidate();
        pieChart.animateY(1400);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}