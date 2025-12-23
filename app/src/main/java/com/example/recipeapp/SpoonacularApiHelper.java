package com.example.recipeapp;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Helper class for interacting with the Spoonacular API
 * Used for calculating calories and nutritional information based on ingredients
 */
public class SpoonacularApiHelper {
    private static final String TAG = "SpoonacularApiHelper";
    private static final String API_KEY = "640ad089c4c44a3bbbe324fa808970bc";
    private static final String BASE_URL = "https://api.spoonacular.com";
    private static final String ANALYZE_INGREDIENTS_ENDPOINT = "/recipes/parseIngredients";

    private final Context context;
    private final ExecutorService executorService;

    /**
     * Interface to handle results from API calls
     */
    public interface CalorieCalculationListener {
        void onCaloriesCalculated(int totalCalories, List<NutritionInfo> nutritionInfoList);
        void onError(String errorMessage);
    }

    /**
     * Class to store nutrition information for ingredients
     */
    public static class NutritionInfo {
        private final String ingredient;
        private final int calories;
        private final double protein;
        private final double fat;
        private final double carbs;

        public NutritionInfo(String ingredient, int calories, double protein, double fat, double carbs) {
            this.ingredient = ingredient;
            this.calories = calories;
            this.protein = protein;
            this.fat = fat;
            this.carbs = carbs;
        }

        public String getIngredient() {
            return ingredient;
        }

        public int getCalories() {
            return calories;
        }

        public double getProtein() {
            return protein;
        }

        public double getFat() {
            return fat;
        }

        public double getCarbs() {
            return carbs;
        }

        @Override
        public String toString() {
            return ingredient + ": " + calories + " calories";
        }
    }

    public SpoonacularApiHelper(Context context) {
        this.context = context;
        this.executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Calculate calories and nutrition information from a list of ingredients
     *
     * @param ingredients The ingredients string (comma-separated)
     * @param listener Callback to handle results
     */
    public void calculateCaloriesFromIngredients(String ingredients, CalorieCalculationListener listener) {
        if (ingredients == null || ingredients.isEmpty()) {
            if (listener != null) {
                listener.onError("Ingredients list is empty");
            }
            return;
        }

        // Parse the ingredients string into a list (assuming comma-separated)
        String[] ingredientArray = ingredients.split(",");
        List<String> ingredientList = new ArrayList<>();
        for (String ingredient : ingredientArray) {
            String trimmed = ingredient.trim();
            if (!trimmed.isEmpty()) {
                ingredientList.add(trimmed);
            }
        }

        if (ingredientList.isEmpty()) {
            if (listener != null) {
                listener.onError("No valid ingredients found");
            }
            return;
        }

        // Execute API call in a background thread
        executorService.execute(() -> {
            try {
                // Build the request body
                StringBuilder postData = new StringBuilder();
                postData.append("apiKey=").append(URLEncoder.encode(API_KEY, StandardCharsets.UTF_8.toString()));
                postData.append("&language=").append(URLEncoder.encode("en", StandardCharsets.UTF_8.toString()));

                // Add ingredients
                for (String ingredient : ingredientList) {
                    postData.append("&ingredientList=").append(URLEncoder.encode(ingredient, StandardCharsets.UTF_8.toString()));
                }

                // Create connection
                URL url = new URL(BASE_URL + ANALYZE_INGREDIENTS_ENDPOINT);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                connection.setRequestProperty("Accept", "application/json");
                connection.setDoOutput(true);

                // Send request
                connection.getOutputStream().write(postData.toString().getBytes(StandardCharsets.UTF_8));

                // Get response
                int responseCode = connection.getResponseCode();

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    // Parse response
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    // Process the response
                    processIngredientAnalysisResponse(response.toString(), listener);
                } else {
                    // Handle error
                    if (listener != null) {
                        listener.onError("API Error: " + responseCode);
                    }
                    Log.e(TAG, "API Error: " + responseCode);
                }

                connection.disconnect();

            } catch (IOException e) {
                Log.e(TAG, "Network error", e);
                if (listener != null) {
                    listener.onError("Network error: " + e.getMessage());
                }
            }
        });
    }

    /**
     * Process the API response and extract nutrition information
     */
    private void processIngredientAnalysisResponse(String jsonResponse, CalorieCalculationListener listener) {
        try {
            JSONArray jsonArray = new JSONArray(jsonResponse);
            List<NutritionInfo> nutritionInfoList = new ArrayList<>();
            int totalCalories = 0;

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject ingredientObj = jsonArray.getJSONObject(i);
                String ingredientName = ingredientObj.getString("name");

                // Get nutrition info
                if (ingredientObj.has("nutrition")) {
                    JSONObject nutrition = ingredientObj.getJSONObject("nutrition");

                    if (nutrition.has("nutrients")) {
                        JSONArray nutrients = nutrition.getJSONArray("nutrients");

                        // Initialize with default values
                        int calories = 0;
                        double protein = 0;
                        double fat = 0;
                        double carbs = 0;

                        // Find specific nutrients
                        for (int j = 0; j < nutrients.length(); j++) {
                            JSONObject nutrient = nutrients.getJSONObject(j);
                            String title = nutrient.getString("name");
                            double amount = nutrient.getDouble("amount");

                            switch (title) {
                                case "Calories":
                                    calories = (int) amount;
                                    break;
                                case "Protein":
                                    protein = amount;
                                    break;
                                case "Fat":
                                    fat = amount;
                                    break;
                                case "Carbohydrates":
                                    carbs = amount;
                                    break;
                            }
                        }

                        // Add to total calories
                        totalCalories += calories;

                        // Add to nutrition info list
                        nutritionInfoList.add(new NutritionInfo(
                                ingredientName,
                                calories,
                                protein,
                                fat,
                                carbs
                        ));
                    }
                }
            }

            // Call the callback with results
            final int finalTotalCalories = totalCalories;
            if (listener != null) {
                android.os.Handler mainHandler = new android.os.Handler(context.getMainLooper());
                mainHandler.post(() -> listener.onCaloriesCalculated(finalTotalCalories, nutritionInfoList));
            }

        } catch (JSONException e) {
            Log.e(TAG, "JSON parsing error", e);
            if (listener != null) {
                android.os.Handler mainHandler = new android.os.Handler(context.getMainLooper());
                mainHandler.post(() -> listener.onError("Error parsing response: " + e.getMessage()));
            }
        }
    }

    /**
     * Clean up resources
     */
    public void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}