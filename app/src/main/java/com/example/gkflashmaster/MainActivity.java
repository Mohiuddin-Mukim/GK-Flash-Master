package com.example.gkflashmaster;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.gkflashmaster.roomdatabase.FlashCard;
import com.example.gkflashmaster.ui.StatisticsFragment; // Make sure this is imported
import com.example.gkflashmaster.ui.LearnFragment;     // Make sure this is imported
import com.example.gkflashmaster.utils.JsonLoader;
import com.example.gkflashmaster.viewmodel.FlashCardViewModel;
import com.example.gkflashmaster.viewmodel.SplashViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private SplashViewModel splashViewModel; // Renamed to avoid confusion with general ViewModel
    private FlashCardViewModel flashCardViewModel; // To be accessed later if needed
    private BottomNavigationView bottomNav; // Declare it as a member variable
    private int currentSelectedItemId = R.id.nav_home; // To keep track of the currently selected menu item

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);

        splashViewModel = new ViewModelProvider(this).get(SplashViewModel.class);

        splashScreen.setKeepOnScreenCondition(() ->
                Boolean.FALSE.equals(splashViewModel.getIsDataReady().getValue())
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize FlashCardViewModel here so it's ready once data is loaded
        flashCardViewModel = new ViewModelProvider(this).get(FlashCardViewModel.class);

        bottomNav = findViewById(R.id.bottomNav); // Get reference to BottomNavigationView

        // Load data for splash screen
        splashViewModel.loadData();

        splashViewModel.getIsDataReady().observe(this, isReady -> {
            if (isReady != null && isReady) {
                // Only insert data if the database is empty or needs pre-populating
                // You might want a check here to avoid re-inserting on every app start
                // For example: if (flashCardViewModel.getAllFlashCards().getValue().isEmpty()) { ... }
                List<FlashCard> flashCards = JsonLoader.loadJSONFromAsset(MainActivity.this);
                flashCardViewModel.insertAll(flashCards);

                // --- Initial Fragment Load ---
                // Load the default fragment (LearnFragment) after data is ready
                // This ensures that the UI is set up *after* data is available
                // and the splash screen is gone.
                loadFragment(new LearnFragment());
            }
        });

        // --- Bottom Navigation Listener ---
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            // Check if the item is already selected. If so, do nothing.
            // This prevents reloading the same fragment unnecessarily.
            if (itemId == currentSelectedItemId) {
                return false; // Already selected, don't re-select
            }

            if (itemId == R.id.nav_home) {
                selectedFragment = new LearnFragment();
            } else if (itemId == R.id.nav_analytics) {
                selectedFragment = new StatisticsFragment();
            }
            // else if (itemId == R.id.nav_saved) {
            //     selectedFragment = new SavedFragment();
            // }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                currentSelectedItemId = itemId; // Update the currently selected item ID
                return true; // Indicate that the item selection has been handled
            }

            return false; // Indicate that the item selection was not handled
        });

        // Set default selected item on bottom navigation (optional, but good practice)
        // This will trigger the listener and load the LearnFragment initially,
        // but only after data is ready (handled by the observer above).
        // If data is pre-loaded, you might call this directly in onCreate after setting listener.
        // For your setup, the loadFragment in the observer is sufficient for initial display.
    }

    // Helper method to load fragments
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainerView, fragment)
                .commit();
    }
}