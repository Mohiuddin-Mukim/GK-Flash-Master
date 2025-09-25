package com.example.gkflashmaster.utils; // Or wherever you put it, e.g., com.example.gkflashmaster

import android.content.Context;
import android.util.Log;

import com.example.gkflashmaster.roomdatabase.FlashCard; // Make sure this path is correct
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class JsonLoader {

    // Make sure your JSON file is in the 'assets' folder (e.g., app/src/main/assets/flashcards.json)
    // Replace with your actual JSON file name, e.g., "gk_questions.json"
    private static final String JSON_FILE_NAME = "flashcards.json";

    public static List<FlashCard> loadJSONFromAsset(Context context) {
        List<FlashCard> flashCards = new ArrayList<>();
        String json;
        try {
            // Read the JSON file from assets
            InputStream is = context.getAssets().open(JSON_FILE_NAME);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);

            // Log the raw JSON content (for debugging)
            // It's good practice to log a substring if the JSON is very long
            Log.d("JsonLoader", "Loaded JSON from asset. First 500 chars: " + json.substring(0, Math.min(json.length(), 500)) + "...");

            // Parse the JSON string
            JSONArray jsonArray = new JSONArray(json);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);

                // Extract data using the exact field names from your JSON
                String questionText = obj.getString("questionText");
                String optionA = obj.getString("optionA");
                String optionB = obj.getString("optionB");
                String optionC = obj.getString("optionC");
                String optionD = obj.getString("optionD");
                String correctOption = obj.getString("correctOption");
                String answerExplanation = obj.getString("answerExplanation");

                // Create a new FlashCard object with the extracted data
                FlashCard flashCard = new FlashCard(questionText, optionA, optionB, optionC, optionD, correctOption, answerExplanation);
                flashCards.add(flashCard);
            }
            Log.d("JsonLoader", "Successfully parsed " + flashCards.size() + " flashcards from JSON.");

        } catch (IOException e) {
            Log.e("JsonLoader", "Error reading JSON from asset: " + e.getMessage());
            e.printStackTrace();
        } catch (JSONException e) {
            Log.e("JsonLoader", "Error parsing JSON data: " + e.getMessage());
            e.printStackTrace();
        }
        return flashCards;
    }
}