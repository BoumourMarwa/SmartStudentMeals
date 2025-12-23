package com.example.recipeapp;

import static android.content.ContentValues.TAG;
import static android.util.Config.DEBUG;

import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CalendrierActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private TextView tvDay1, tvDay2, tvDay3, tvDay4, tvDay5, tvDay6, tvDay7;
    private LinearLayout dayContainer1, dayContainer2, dayContainer3, dayContainer4, dayContainer5, dayContainer6, dayContainer7;
    private TextView month;
    private CardView cardBreakfast, cardLunch, cardDinner, cardRamadan;
    private TextView nameBreakfast, lunch, dinner, nameRamadan;
    private ImageView imgBreakfast, imgLunch, imgDinner, imgRamadan;
    private TextView caloriesBreakfast, caloriesLunch, caloriesDinner, caloriesRamadan;

    private Map<String, Repas> latestMeals = new HashMap<>();
    private String currentUserId = "user123"; // Default value, should be replaced with actual user ID
    private int selectedDayPosition = 0; // 0 = Monday by default
    private Calendar currentWeekStart = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.calendar);

        // Get current user ID from shared preferences or intent
        Intent intent = getIntent();
        currentUserId = intent.getStringExtra("USER_ID");

        // Si l'ID n'est pas dans l'intent, essayer de le récupérer des préférences partagées
        if (currentUserId == null || currentUserId.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
            currentUserId = prefs.getString("USER_ID", "");

            // Si toujours vide, initialiser avec "user123"
            if (currentUserId == null || currentUserId.isEmpty()) {
                currentUserId = "user123";
            }
        }

        Log.d(TAG, "User ID loaded: " + currentUserId);

        initViews();

        setupCurrentWeek();
        setupDayClickListeners();
        setupMealCardClickListeners();

        // Set Monday as default selected day
        selectDay(0);
        loadMealsForSelectedDay();
    }

    private void initViews() {
        dbHelper = new DBHelper(this);

        // Date views
        month = findViewById(R.id.month);
        tvDay1 = findViewById(R.id.tvDay1);
        tvDay2 = findViewById(R.id.tvDay2);
        tvDay3 = findViewById(R.id.tvDay3);
        tvDay4 = findViewById(R.id.tvDay4);
        tvDay5 = findViewById(R.id.tvDay5);
        tvDay6 = findViewById(R.id.tvDay6);
        tvDay7 = findViewById(R.id.tvDay7);

        // Day containers for click events
        dayContainer1 = findViewById(R.id.dayContainer1);
        dayContainer2 = findViewById(R.id.dayContainer2);
        dayContainer3 = findViewById(R.id.dayContainer3);
        dayContainer4 = findViewById(R.id.dayContainer4);
        dayContainer5 = findViewById(R.id.dayContainer5);
        dayContainer6 = findViewById(R.id.dayContainer6);
        dayContainer7 = findViewById(R.id.dayContainer7);

        // Meal card views
        cardBreakfast = findViewById(R.id.cardBreakfast);
        cardLunch = findViewById(R.id.cardlunch);
        cardDinner = findViewById(R.id.cardCornSoup);
        cardRamadan = findViewById(R.id.cardramadan);

  //***************************************************************************
        // Meal name TextViews
        nameBreakfast = findViewById(R.id.foodName);
        lunch = findViewById(R.id.lunch);
        dinner = findViewById(R.id.dinner);
        nameRamadan = findViewById(R.id.nameRamadan);

        // Image views for meal cards
        imgBreakfast = findViewById(R.id.foodImage);
        imgLunch = findViewById(R.id.imgLunch);
        imgDinner = findViewById(R.id.imgDinner);
        imgRamadan = findViewById(R.id.imgRamadan);

        // Calories TextViews
        caloriesBreakfast = findViewById(R.id.caloriesText);
        caloriesLunch = findViewById(R.id.caloriesLunch);
        caloriesDinner = findViewById(R.id.caloriesDinner);
        caloriesRamadan = findViewById(R.id.caloriesRamadan);

  //***************************************************************************

        // Close button
        findViewById(R.id.btnClose).setOnClickListener(v -> finish());

        // Navigation buttons
        findViewById(R.id.navHome).setOnClickListener(v -> {
            // Navigate to Home/Main activity
            Intent intent = new Intent(CalendrierActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.navProfile).setOnClickListener(v -> {
            // Navigate to Profile activity
            Intent intent = new Intent(CalendrierActivity.this, ProfileActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
            finish();
        });
    }

    private void setupCurrentWeek() {
        // Get the current week start (Monday)
        currentWeekStart = Calendar.getInstance();
        int dayOfWeek = currentWeekStart.get(Calendar.DAY_OF_WEEK);

        // Adjust to get Monday as first day (Calendar.MONDAY = 2, Calendar.SUNDAY = 1)
        int difference = dayOfWeek - Calendar.MONDAY;
        if (difference < 0) difference += 7;
        currentWeekStart.add(Calendar.DAY_OF_MONTH, -difference);

        // Set month name
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM", Locale.getDefault());
        month.setText(monthFormat.format(currentWeekStart.getTime()));

        // Set weekdays
        Calendar day = (Calendar) currentWeekStart.clone();

        // Monday
        tvDay1.setText(String.valueOf(day.get(Calendar.DAY_OF_MONTH)));

        // Tuesday
        day.add(Calendar.DAY_OF_MONTH, 1);
        tvDay2.setText(String.valueOf(day.get(Calendar.DAY_OF_MONTH)));

        // Wednesday
        day.add(Calendar.DAY_OF_MONTH, 1);
        tvDay3.setText(String.valueOf(day.get(Calendar.DAY_OF_MONTH)));

        // Thursday
        day.add(Calendar.DAY_OF_MONTH, 1);
        tvDay4.setText(String.valueOf(day.get(Calendar.DAY_OF_MONTH)));

        // Friday
        day.add(Calendar.DAY_OF_MONTH, 1);
        tvDay5.setText(String.valueOf(day.get(Calendar.DAY_OF_MONTH)));

        // Saturday
        day.add(Calendar.DAY_OF_MONTH, 1);
        tvDay6.setText(String.valueOf(day.get(Calendar.DAY_OF_MONTH)));

        // Sunday
        day.add(Calendar.DAY_OF_MONTH, 1);
        tvDay7.setText(String.valueOf(day.get(Calendar.DAY_OF_MONTH)));
    }

    private void setupDayClickListeners() {
        dayContainer1.setOnClickListener(v -> {
            selectDay(0); // Monday
            loadMealsForSelectedDay();
        });

        dayContainer2.setOnClickListener(v -> {
            selectDay(1); // Tuesday
            loadMealsForSelectedDay();
        });

        dayContainer3.setOnClickListener(v -> {
            selectDay(2); // Wednesday
            loadMealsForSelectedDay();
        });

        dayContainer4.setOnClickListener(v -> {
            selectDay(3); // Thursday
            loadMealsForSelectedDay();
        });

        dayContainer5.setOnClickListener(v -> {
            selectDay(4); // Friday
            loadMealsForSelectedDay();
        });

        dayContainer6.setOnClickListener(v -> {
            selectDay(5); // Saturday
            loadMealsForSelectedDay();
        });

        dayContainer7.setOnClickListener(v -> {
            selectDay(6); // Sunday
            loadMealsForSelectedDay();
        });
    }

    private void setupMealCardClickListeners() {
        // Ces écouteurs seront mis à jour dans updateMealCard
        // mais nous les initialisons ici pour les cartes par défaut

        cardBreakfast.setOnClickListener(v -> {
            navigateToAddMeal("breakfast");
        });

        cardLunch.setOnClickListener(v -> {
            navigateToAddMeal("lunch");
        });

        cardDinner.setOnClickListener(v -> {
            navigateToAddMeal("dinner");
        });

        cardRamadan.setOnClickListener(v -> {
            navigateToAddMeal("ramadan");
        });
    }

    private void navigateToAddMeal(String mealType) {
        // Obtenir le jour sélectionné en français
        String[] daysOfWeek = {"lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche"};
        String selectedDay = daysOfWeek[selectedDayPosition];

        Intent intent = new Intent(CalendrierActivity.this, HomeActivity.class);
        intent.putExtra("USER_ID", currentUserId);
        intent.putExtra("SELECTED_DAY", selectedDay);
        Log.d(TAG, "Selected day: " + selectedDay);
        intent.putExtra("MEAL_TYPE", (mealType));
        startActivity(intent);
    }

    private String convertToFrench(String mealType) {
        switch (mealType) {
            case "breakfast": return "petit-déjeuner";
            case "lunch": return "déjeuner";
            case "dinner": return "dîner";
            case "ramadan": return "ramadan";
            default: return mealType;
        }
    }

    private void selectDay(int position) {
        // Reset all backgrounds
        resetDaySelection(dayContainer1);
        resetDaySelection(dayContainer2);
        resetDaySelection(dayContainer3);
        resetDaySelection(dayContainer4);
        resetDaySelection(dayContainer5);
        resetDaySelection(dayContainer6);
        resetDaySelection(dayContainer7);

        // Set selected day
        LinearLayout selectedContainer;
        switch (position) {
            case 0:
                selectedContainer = dayContainer1;
                break;
            case 1:
                selectedContainer = dayContainer2;
                break;
            case 2:
                selectedContainer = dayContainer3;
                break;
            case 3:
                selectedContainer = dayContainer4;
                break;
            case 4:
                selectedContainer = dayContainer5;
                break;
            case 5:
                selectedContainer = dayContainer6;
                break;
            case 6:
                selectedContainer = dayContainer7;
                break;
            default:
                selectedContainer = dayContainer1;
        }

        // Apply selected style
        selectedContainer.setBackgroundResource(R.drawable.bg_day_selected);
        for (int i = 0; i < selectedContainer.getChildCount(); i++) {
            View child = selectedContainer.getChildAt(i);
            if (child instanceof TextView) {
                ((TextView) child).setTextColor(getResources().getColor(android.R.color.white));
            }
        }

        selectedDayPosition = position;
    }

    private void resetDaySelection(LinearLayout container) {
        container.setBackgroundResource(R.drawable.bg_day_normal);

        // Première TextView (jour de la semaine)
        if (container.getChildCount() > 0 && container.getChildAt(0) instanceof TextView) {
            ((TextView) container.getChildAt(0)).setTextColor(getResources().getColor(R.color.category_selected));
        }

        // Deuxième TextView (numéro du jour)
        if (container.getChildCount() > 1 && container.getChildAt(1) instanceof TextView) {
            ((TextView) container.getChildAt(1)).setTextColor(getResources().getColor(android.R.color.black));
        }
    }

    private void loadMealsForSelectedDay() {
        // Vérifier si l'utilisateur est connecté
        if (currentUserId == null || currentUserId.isEmpty()) {
            Toast.makeText(this, "Veuillez vous connecter pour voir vos repas", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get selected day of week string
        String[] daysOfWeek = {"lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi", "dimanche"};
        String selectedDay = daysOfWeek[selectedDayPosition];

        // Traçage conditionnel avec notre constante DEBUG
        if (DEBUG) {
            Log.d(TAG, "Loading meals for day: " + selectedDay + " and user: " + currentUserId);
        }

        // Show loading state
        showLoadingState();

        // Load meals for the selected day from the database
        // a verifier dans la classe DBHelper
        /// je doit verifier les logs de cette fonction !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!
        latestMeals = dbHelper.getLatestMealsForDay(currentUserId, selectedDay);





        // Traçage conditionnel
        if (DEBUG) {
            Log.d(TAG, "Latest meals for " + selectedDay + ": " + latestMeals.size() + " items");

            // Logs pour déboguer
            for (Map.Entry<String, Repas> entry : latestMeals.entrySet()) {
                Log.d(TAG, "Meal type: " + entry.getKey() + ", Repas: " + entry.getValue().toString());
            }
        }

        // Update UI with loaded meals
        updateMealCards( latestMeals );
    }
    private void showLoadingState() {
        // Optional: Show loading indicators or animations while fetching data
        nameBreakfast.setText("Chargement...");
        lunch.setText("Chargement...");
        dinner.setText("Chargement...");
        nameRamadan.setText("Chargement...");

        caloriesBreakfast.setText("");
        caloriesLunch.setText("");
        caloriesDinner.setText("");
        caloriesRamadan.setText("");
    }

    private void updateMealCards(Map<String, Repas> latestMeals) {
        // Update breakfast card
        if (latestMeals.containsKey("breakfast")) {
            Repas breakfast = latestMeals.get("breakfast");
            String name = breakfast.getNom();
            String img = breakfast.getImage();
            int calories = breakfast.getCalories();
            CardView card = cardBreakfast;
            updateMealCard("breakfast", name, img, calories, card);
        }

        // Update lunch card
        if (latestMeals.containsKey("lunch")) {
            Repas lunch = latestMeals.get("lunch");
            String name = lunch.getNom();
            String img = lunch.getImage();
            int calories = lunch.getCalories();
            CardView card = cardLunch;
            updateMealCard("lunch", name, img, calories, card);
        }

        // Update dinner card
        if (latestMeals.containsKey("dinner")) {
            Repas dinner = latestMeals.get("dinner");
            String name = dinner.getNom();
            String img = dinner.getImage();
            int calories = dinner.getCalories();
            CardView card = cardDinner;
            updateMealCard("dinner", name, img, calories, card);
        }

        // Update ramadan card
        if (latestMeals.containsKey("ramadan")) {
            Repas ramadan = latestMeals.get("ramadan");
            String name = ramadan.getNom();
            String img = ramadan.getImage();
            int calories = ramadan.getCalories();
            CardView card = cardRamadan;
            updateMealCard("ramadan", name, img, calories, card);
        }
    }

    private void updateMealCard(String mealType, String name, String image, int calories, CardView cardView) {
        // First, directly access the specific views for each meal type rather than finding by ID
        TextView nameView;
        ImageView imageView;
        TextView caloriesView;

        // Directly reference the views instead of finding them by ID within the card
        switch (mealType) {
            case "breakfast":
                nameView = nameBreakfast;
                imageView = imgBreakfast;
                caloriesView = caloriesBreakfast;
                break;
            case "lunch":
                nameView = lunch;
                imageView = imgLunch;
                caloriesView = caloriesLunch;
                break;
            case "dinner":
                nameView = dinner;
                imageView = imgDinner;
                caloriesView = caloriesDinner;
                break;
            case "ramadan":
                nameView = nameRamadan;
                imageView = imgRamadan;
                caloriesView = caloriesRamadan;
                break;
            default:
                Log.e(TAG, "Unknown meal type: " + mealType);
                return;
        }

        // Debug log for tracing
        Log.d(TAG, "Updating " + mealType + " card with name: " + name + ", image: " + image);

        Repas meal = latestMeals.get(mealType);

        if (meal != null) {
            nameView.setText(name);
            caloriesView.setText(calories + " cal");

            // Add more detailed logging for image loading
            // Modification du chargement d'image
            if (image != null && !image.isEmpty()) {
                Log.d(TAG, "Loading image for " + mealType + ": " + image);
                try {
                    // Vérifier si l'image est une ressource ou une URL
                    if (image.startsWith("http") || image.startsWith("https")) {
                        // C'est une URL
                        Glide.with(this)
                                .load(image)
                                .placeholder(getDefaultImageForMealType(mealType))
                                .error(getDefaultImageForMealType(mealType))
                                .into(imageView);
                    } else {
                        // C'est probablement un nom de ressource
                        int resourceId = getResources().getIdentifier(
                                image, "drawable", getPackageName());

                        if (resourceId != 0) {
                            // Ressource trouvée
                            Glide.with(this)
                                    .load(resourceId)
                                    .placeholder(getDefaultImageForMealType(mealType))
                                    .error(getDefaultImageForMealType(mealType))
                                    .into(imageView);
                        } else {
                            // Ressource non trouvée, utiliser l'image par défaut
                            imageView.setImageResource(getDefaultImageForMealType(mealType));
                        }
                    }
                    Log.d(TAG, "Glide image load request sent for " + mealType);
                } catch (Exception e) {
                    Log.e(TAG, "Error loading image for " + mealType + ": " + e.getMessage(), e);
                    imageView.setImageResource(getDefaultImageForMealType(mealType));
                }
            } else {
                Log.d(TAG, "No image URL for " + mealType + ", using default");
                imageView.setImageResource(getDefaultImageForMealType(mealType));
            }

            // Set click listener for showing meal details
            cardView.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(CalendrierActivity.this, RecipeActivity.class);
                    // Utiliser les clés attendues par RecipeActivity
                    intent.putExtra("RECIPE_ID", (int)meal.getId());
                    intent.putExtra("RECIPE_NAME", meal.getNom());
                    intent.putExtra("RECIPE_DESCRIPTION", meal.getDescription());
                    intent.putExtra("RECIPE_INGREDIENTS", meal.getIngredients());
                    intent.putExtra("RECIPE_CALORIES", String.valueOf(meal.getCalories()));
                    intent.putExtra("RECIPE_TYPE", mealType);
                    intent.putExtra("RECIPE_IMAGE", meal.getImage());
                    intent.putExtra("RECIPE_VIDEO", meal.getVideo()); // Si disponible
                    intent.putExtra("USER_ID", currentUserId);

                    Log.d(TAG, "Starting RecipeActivity with recipe details: " + meal.getNom());

                    startActivity(intent);
                } catch (Exception e) {
                    Log.e(TAG, "Error launching RecipeActivity: " + e.getMessage(), e);
                    Toast.makeText(CalendrierActivity.this,
                            "Impossible d'afficher les détails de la recette", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Default state when no meal exists
            nameView.setText(getDefaultNameForMealType(mealType));
            imageView.setImageResource(getDefaultImageForMealType(mealType));
            caloriesView.setText("0 cal");

            cardView.setOnClickListener(v -> navigateToAddMeal(mealType));
        }
    }

    private int getDefaultImageForMealType(String mealType) {
        switch (mealType) {
            case "breakfast":
                return R.drawable.plat1;
            case "lunch":
                return R.drawable.plat1;
            case "dinner":
                return R.drawable.plat1;
            case "ramadan":
                return R.drawable.plat1;
            default:
                return R.drawable.plat1;
        }
    }

    private String getDefaultNameForMealType(String mealType) {
        switch (mealType) {
            case "breakfast":
                return "Petit-déjeuner";
            case "lunch":
                return "Déjeuner";
            case "dinner":
                return "Dîner";
            case "ramadan":
                return "Repas Ramadan";
            default:
                return "Repas";
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        // Recharger les repas au cas où l'utilisateur aurait ajouté un nouveau repas
        loadMealsForSelectedDay();
    }
}