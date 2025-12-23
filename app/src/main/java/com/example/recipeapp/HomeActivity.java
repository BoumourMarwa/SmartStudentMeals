package com.example.recipeapp;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.icu.util.Calendar;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;


import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class HomeActivity extends AppCompatActivity implements RepasAdapter.OnRepasClickListener {
    // Suppression de la référence unique à foodItemCard qui cause le problème
    private ImageButton menuButton, favoriteButton;

    // 1. D'abord, définir un code de requête pour l'activité de notification
    private static final int NOTIFICATION_ACTIVITY_REQUEST_CODE = 100;
    private CardView category1, category2, category3, category4, category5;
    private EditText searchEditText;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageButton closeDrawerButton;
    private LinearLayout profileItem, calendarItem, addRecipeItem, notificationsItem;
    private RecyclerView repasRecyclerView;
    private RepasAdapter repasAdapter;
    private TextView titleTextView;
    private LinearLayout backToTopLayout;

    // API pour gérer les recettes
    private RepasAPI repasAPI;

    // ID utilisateur factice pour la démonstration
    private final String CURRENT_USER_ID = "user123";

    // Pour suivre la catégorie sélectionnée
    private CardView selectedCategoryCard;
    private String currentFilter = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.navigation);

        // Initialiser RepasAPI
        repasAPI = new RepasAPI(this);
        Log.d(TAG, "RepasAPI initialized");

        // Initialiser les vues
        setupViews();

        // Configurer le tiroir de navigation
        setupNavigationDrawer();

        // Insérer des données de démonstration
        insertDemoData();
        Log.d(TAG, "Demo data inserted");

        // Configurer les écouteurs d'événements
        setupEventListeners();

        // Afficher toutes les recettes au démarrage (correction potentielle)
        currentFilter = "all";  // Assurez-vous que le filtre par défaut est "all"
        updateRecipeDisplay();
    }

    private void setupViews() {
        Log.d(TAG, "setupViews: Initializing views");

        // Toolbar and buttons
        menuButton = findViewById(R.id.menuButton);
        if (menuButton == null) {
            Log.e(TAG, "menuButton not found in layout");
        }

        // Search bar
        searchEditText = findViewById(R.id.searchEditText);
        if (searchEditText == null) {
            Log.e(TAG, "searchEditText not found in layout");
        }

        // Title
        titleTextView = findViewById(R.id.titleTextView);
        if (titleTextView == null) {
            Log.e(TAG, "titleTextView not found in layout");
        }

        // Initialize category cards
        category1 = findViewById(R.id.category1); // Breakfast
        category2 = findViewById(R.id.category2); // Vegetarian
        category3 = findViewById(R.id.category3); // Dinner
        category4 = findViewById(R.id.category4); // Ramadan
        category5 = findViewById(R.id.category5); // All

        // Check if category cards were found
        if (category1 == null || category2 == null || category3 == null ||
                category4 == null || category5 == null) {
            Log.e(TAG, "One or more category cards not found in layout");
        }

        // Back to top button
        backToTopLayout = findViewById(R.id.backToTopLayout);
        if (backToTopLayout == null) {
            Log.e(TAG, "backToTopLayout not found in layout");
        } else {
            Log.d(TAG, "backToTopLayout found and initialized");
            // Ajouter un écouteur de clic directement ici pour tester
            backToTopLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "Back to top button clicked");
                    if (repasRecyclerView != null) {
                        Log.d(TAG, "Scrolling to top");
                        repasRecyclerView.smoothScrollToPosition(0);
                    } else {
                        Log.e(TAG, "repasRecyclerView is null");
                    }
                }
            });
        }

        // Set "All" category as selected by default
        selectedCategoryCard = category5;
        if (selectedCategoryCard != null) {
            selectedCategoryCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.category_selected));
        }

        // Initialize RecyclerView
        repasRecyclerView = findViewById(R.id.repasRecyclerView);
        if (repasRecyclerView == null) {
            Log.e(TAG, "repasRecyclerView not found in layout");
            // Critical error - can't continue without RecyclerView
            Toast.makeText(this, "Error: RecyclerView not found", Toast.LENGTH_LONG).show();
            return;
        }

        repasRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Create adapter with empty list (will be populated later)
        repasAdapter = new RepasAdapter(new ArrayList<>(), this);
        repasRecyclerView.setAdapter(repasAdapter);

        Log.d(TAG, "RecyclerView and adapter initialized");

        // Add spacing between items
        repasRecyclerView.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull android.graphics.Rect outRect, @NonNull View view,
                                       @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                outRect.bottom = 16; // 16px spacing between items
                outRect.left = 8;
                outRect.right = 8;
            }
        });
    }

    private void updateRecipeDisplay() {
        Log.d(TAG, "updateRecipeDisplay: Filtering by " + currentFilter);

        // Get recipes based on current filter
        List<Repas> filteredRepas;

        if ("all".equals(currentFilter)) {
            filteredRepas = repasAPI.getAllRepas();
        } else {
            filteredRepas = repasAPI.getRepasByType(currentFilter);
        }

        // Trier les recettes par note moyenne
        DBHelper dbHelper = new DBHelper(this);
        filteredRepas.sort((r1, r2) -> {
            float rating1 = dbHelper.getMoyenneRatingParRepas(r1.getId());
            float rating2 = dbHelper.getMoyenneRatingParRepas(r2.getId());
            return Float.compare(rating2, rating1); // Tri décroissant
        });

        Log.d(TAG, "Found " + filteredRepas.size() + " recipes for filter: " + currentFilter);
        // Ajoutez ce log pour voir les recettes récupérées
        for (Repas repas : filteredRepas) {
            Log.d(TAG, "Recipe: " + repas.getId() + " - " + repas.getNom());
            Log.d(TAG, "Recipe: " + repas.getId() + " - " + repas.getImage());
        }

        // If no recipes found, show a message
        if (filteredRepas.isEmpty()) {
            Toast.makeText(this, "No recipes found for category: " + currentFilter, Toast.LENGTH_SHORT).show();
            Log.e(TAG, "No recipes found for category: " + currentFilter);
        }

        // Update RecyclerView with filtered recipes
        repasAdapter.updateData(filteredRepas);
    }


    @Override
    public void onRepasClick(Repas repas) {
        Log.d(TAG, "Recipe clicked: " + repas.getNom());
        openRecipeDetail(repas);
    }
    // Méthode modifiée pour fonctionner avec un CardView passé en paramètre
    private void updateFoodItem(CardView foodItem, Repas repas) {
        // Vérifier si le CardView n'est pas null
        if (foodItem == null) {
            Log.e("HomeActivity", "updateFoodItem: foodItem CardView is null");
            return;
        }

        // Mettre à jour les données du CardView avec les données du Repas
        TextView foodNameTextView = foodItem.findViewById(R.id.foodName);
        TextView caloriesTextView = foodItem.findViewById(R.id.caloriesText);
        RatingBar ratingBar = foodItem.findViewById(R.id.ratingBar);

        // Mettre à jour les données
        if (foodNameTextView != null) {
            foodNameTextView.setText(repas.getNom());
        } else {
            Log.e("HomeActivity", "updateFoodItem: foodNameTextView is null");
        }

        if (caloriesTextView != null) {
            caloriesTextView.setText(repas.getCalories() + " Cal");
        } else {
            Log.e("HomeActivity", "updateFoodItem: caloriesTextView is null");
        }
        DBHelper dbHelper = new DBHelper(this); // context peut être this, ou getApplicationContext()
        float moyenne = (float) dbHelper.getMoyenneRatingParRepas(repas.getId());
        Log.d(TAG,"aaaaaaaaaaaaaaaaaaaaaaaaa moyen recommandation : "+moyenne);
        if (ratingBar != null) {
            ratingBar.setRating(moyenne);
        } else {
            Log.e("HomeActivity", "updateFoodItem: ratingBar is null");
        }

    }

    // This would replace the existing openRecipeDetail method in your HomeActivity class
    private void openRecipeDetail(Repas repas) {
        Intent intent = new Intent(HomeActivity.this, RecipeActivity.class);

        // Add all necessary recipe data as extras
        intent.putExtra("RECIPE_ID", repas.getId());
        intent.putExtra("USER_ID", CURRENT_USER_ID); // Add this line
        intent.putExtra("RECIPE_NAME", repas.getNom());
        intent.putExtra("RECIPE_CALORIES", repas.getCalories() + " Cal");
        intent.putExtra("RECIPE_DESCRIPTION", repas.getDescription());
        intent.putExtra("RECIPE_INGREDIENTS", repas.getIngredients());
        intent.putExtra("RECIPE_TYPE", repas.getTypeRepas());
        intent.putExtra("RECIPE_VIDEO", repas.getVideo());
        // You could also pass the image resource name if needed
        intent.putExtra("RECIPE_IMAGE", (repas.getImage()));
        Log.d(TAG, "Opening recipe vidioooooooooooooooooooooooo: " + repas.getVideo());

        // Add debugging
        Log.d(TAG, "Opening recipe detail: " + repas.getNom() + " (ID: " + repas.getId() + ")");

        // Start the activity
        startActivity(intent);
    }



    private void setupNavigationDrawer() {
        // Initialiser DrawerLayout et NavigationView
        drawerLayout = findViewById(R.id.drawer_layout);

        // Si le drawer layout n'existe pas dans le XML actuel, créer une solution temporaire
        if (drawerLayout == null) {
            Toast.makeText(this, "Navigation drawer not implemented in this layout", Toast.LENGTH_SHORT).show();
            return;
        }

        navigationView = findViewById(R.id.nav_view);
        closeDrawerButton = navigationView.findViewById(R.id.closeDrawerButton);

        // Initialiser les éléments du menu de navigation
        profileItem = navigationView.findViewById(R.id.profileItem);
        calendarItem = navigationView.findViewById(R.id.calendarItem);
        addRecipeItem = navigationView.findViewById(R.id.addRecipeItem);
        notificationsItem = navigationView.findViewById(R.id.notificationsItem);

        // Référence à l'élément de notification
        LinearLayout notificationsItem = findViewById(R.id.notificationsItem);
        TextView notificationBadge = findViewById(R.id.notificationBadge);

        // Récupérer l'ID de l'utilisateur (ajustez selon votre méthode de stockage)
        String utilisateurId = CURRENT_USER_ID; // Remplacez par votre méthode d'obtention de l'ID

        // Obtenir le jour actuel de la semaine
        String today = getCurrentDayOfWeek(); // Par exemple: "lundi", "mardi", etc.

        updateNotificationBadge();

        // Configurer le bouton du menu pour ouvrir le tiroir de navigation
        menuButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.openDrawer(GravityCompat.START);
                }
            }
        });

        // Configurer le bouton de fermeture pour fermer le tiroir de navigation
        if (closeDrawerButton != null) {
            closeDrawerButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                        drawerLayout.closeDrawer(GravityCompat.START);
                    }
                }
            });
        }

        // Configurer les écouteurs de clic pour les éléments du menu
        setupNavigationItemClickListeners();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == NOTIFICATION_ACTIVITY_REQUEST_CODE) {
            // Que le résultat soit OK ou annulé, mettre à jour le badge
            updateNotificationBadge();
            Log.d(TAG, "Retour de NotificationActivity - mise à jour du badge");
        }
    }

    private void setupNavigationItemClickListeners() {
        // Gérer les clics sur chaque élément du menu
        if (profileItem != null) {
            profileItem.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(HomeActivity.this, "Profil", Toast.LENGTH_SHORT).show();
                    drawerLayout.closeDrawer(GravityCompat.START);
                }
            });
        }

        if (calendarItem != null) {
            calendarItem.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Lancer la page calendrier
                    Intent intent = new Intent(HomeActivity.this, CalendrierActivity.class);
                    startActivity(intent);
                    drawerLayout.closeDrawer(GravityCompat.START);
                }
            });
        }


        if (addRecipeItem != null) {
            addRecipeItem.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, com.example.recipeapp.AddRecipeActivity.class);
                    startActivity(intent);
                    drawerLayout.closeDrawer(GravityCompat.START);
                    Toast.makeText(HomeActivity.this, "Ajouter une recette", Toast.LENGTH_SHORT).show();
                    drawerLayout.closeDrawer(GravityCompat.START);
                }
            });
        }

        if (notificationsItem != null) {
            notificationsItem.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(HomeActivity.this, NotificationActivity.class);
                    startActivityForResult(intent, NOTIFICATION_ACTIVITY_REQUEST_CODE);
                    drawerLayout.closeDrawer(GravityCompat.START);
                }
            });
        }

    }

    private void updateNotificationBadge() {
        // Référence au badge de notification
        TextView notificationBadge = findViewById(R.id.notificationBadge);

        if (notificationBadge != null) {
            try {
                // Obtenir le nombre de notifications non lues
                DBHelper dbHelper = new DBHelper(this);

                // Passer this comme Context
                int nbNotificationsNonLues = dbHelper.getUnreadNotificationsCount(this, CURRENT_USER_ID);

                if (nbNotificationsNonLues > 0) {
                    notificationBadge.setText(String.valueOf(nbNotificationsNonLues));
                    notificationBadge.setVisibility(View.VISIBLE);
                } else {
                    notificationBadge.setVisibility(View.INVISIBLE);
                }

                Log.d(TAG, "Badge de notification mis à jour: " + nbNotificationsNonLues + " notifications non lues");
            } catch (Exception e) {
                // En cas d'erreur, afficher un nombre fixe pour déboguer le visuel
                notificationBadge.setText("3");
                notificationBadge.setVisibility(View.VISIBLE);
                Log.e(TAG, "Erreur lors de la mise à jour du badge de notification", e);
            }
        } else {
            Log.e(TAG, "notificationBadge est null");
        }
    }

    // Modification nécessaire pour insertDemoData pour sauter la vérification des types de repas
    private void insertDemoData() {
        // Utiliser une seule instance de DBHelper
        DBHelper dbHelper = new DBHelper(this);
        SQLiteDatabase db = null;

        try {
            // Ouvrir la base de données en écriture
            db = dbHelper.getWritableDatabase();

            // Vérifier si des données existent déjà
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM Repas", null);
            cursor.moveToFirst();
            int count = cursor.getInt(0);
            cursor.close();

            // IMPORTANT: Insérer d'abord l'utilisateur (pour la clé étrangère)
            boolean userExists = checkIfUserExists(db, CURRENT_USER_ID);
            Log.d(TAG, "L'utilisateur existe-t-il déjà? " + userExists);

            if (!userExists) {
                // Créer l'utilisateur pour résoudre la contrainte de clé étrangère
                insertUser(db, CURRENT_USER_ID, "Utilisateur Test");
                Log.d(TAG, "Utilisateur inséré avec ID: " + CURRENT_USER_ID);
            }

            // Créer les recettes marocaines rapides
            List<Repas> demoRepas = new ArrayList<>();

            // Petit-déjeuner
            Repas petitDejeuner1 = new Repas(
                    "Msemen Express",
                    "Msemen marocain rapide et facile à préparer",
                    "breakfast",
                    "2 tasses de farine,1/2 tasse d'eau tiède,1/4 tasse d'huile d'olive,Sel",
                    320,
                    "msemen",
                    "https://youtube.com/shorts/ezQ8-Zf6AGc?si=yU_JCWFTAA6sjew4",
                    CURRENT_USER_ID,
                    "local",
                    1
            );
            petitDejeuner1.setDateAjout(new Date());
            demoRepas.add(petitDejeuner1);

            Repas petitDejeuner2 = new Repas(
                    "Baghrir Express",
                    "Crêpes marocaines aux mille trous",
                    "breakfast",
                    "1 tasse de semoule fine,1 tasse de farine,1 sachet de levure,2 tasses d'eau tiède,Sel",
                    280,
                    "baghrir",
                    "https://youtube.com/shorts/1v7_IeWnbmk?si=0_Zm90XIlVZ5puam",
                    CURRENT_USER_ID,
                    "local",
                    2
            );
            petitDejeuner2.setDateAjout(new Date());
            demoRepas.add(petitDejeuner2);

            // Déjeuner
            Repas dejeuner1 = new Repas(
                    "Tajine Express aux Légumes",
                    "Tajine végétarien rapide et savoureux",
                    "lunch",
                    "2 carottes,2 courgettes,2 tomates,1 oignon,2 gousses d'ail,Huile d'olive,Épices marocaines",
                    280,
                    "tajine_legumes",
                    "https://youtu.be/t44l3te6PzU?si=2MhBF7E7DAHai8IX",
                    CURRENT_USER_ID,
                    "local",
                    3
            );
            dejeuner1.setDateAjout(new Date());
            demoRepas.add(dejeuner1);

            Repas dejeuner2 = new Repas(
                    "Couscous Express",
                    "Couscous rapide aux légumes",
                    "lunch",
                    "1 tasse de couscous,2 carottes,2 courgettes,1 oignon,Épices marocaines,Huile d'olive",
                    350,
                    "couscous",
                    "https://youtube.com/shorts/rEneVNxD3d4?si=phw9kig3OYd3U-W3",
                    CURRENT_USER_ID,
                    "local",
                    4
            );
            dejeuner2.setDateAjout(new Date());
            demoRepas.add(dejeuner2);

            Repas dejeuner3 = new Repas(
                    "Rfissa Express",
                    "Rfissa rapide au poulet",
                    "lunch",
                    "500g de msemen,1 poulet,1 oignon,2 gousses d'ail,Épices marocaines,Safran",
                    420,
                    "recipes/rfissa",
                    "https://youtu.be/JTDFKNOZnCw",
                    CURRENT_USER_ID,
                    "local",
                    5
            );
            dejeuner3.setDateAjout(new Date());
            demoRepas.add(dejeuner3);

            // Dîner
            Repas diner1 = new Repas(
                    "Harira Express",
                    "Soupe marocaine traditionnelle rapide",
                    "dinner",
                    "1 tasse de lentilles,2 tomates,1 oignon,2 gousses d'ail,Persil,Coriandre,Épices marocaines",
                    250,
                    "harira",
                    "https://youtu.be/iQtQ4p5W_g8",
                    CURRENT_USER_ID,
                    "local",
                    6
            );
            diner1.setDateAjout(new Date());
            demoRepas.add(diner1);

            Repas diner2 = new Repas(
                    "Briouates Express",
                    "Briouates aux légumes rapides",
                    "dinner",
                    "Feuilles de brick,2 carottes râpées,1 oignon,Persil,Épices marocaines,Huile d'olive",
                    300,
                    "briouates",
                    "https://youtu.be/UzpTLZg0ODo",
                    CURRENT_USER_ID,
                    "local",
                    7
            );
            diner2.setDateAjout(new Date());
            demoRepas.add(diner2);

            Repas diner3 = new Repas(
                    "Zaalouk Express",
                    "Salade d'aubergines marocaine rapide",
                    "dinner",
                    "2 aubergines,2 tomates,2 gousses d'ail,Persil,Coriandre,Huile d'olive,Épices marocaines",
                    180,
                    "zaalouk",
                    "https://youtu.be/JTDFKNOZnCw",
                    CURRENT_USER_ID,
                    "local",
                    8
            );
            diner3.setDateAjout(new Date());
            demoRepas.add(diner3);

            // Ajouter chaque recette à la base de données
            int successCount = 0;
            for (Repas repas : demoRepas) {
                long id = dbHelper.insertRepasWithDb(repas, db);
                if (id != -1) {
                    successCount++;
                    Log.d(TAG, "Recette ajoutée avec succès: " + repas.getNom());
                } else {
                    Log.e(TAG, "Erreur lors de l'ajout de la recette: " + repas.getNom());
                }
            }

            Log.d(TAG, "Nombre de recettes ajoutées avec succès: " + successCount + " sur " + demoRepas.size());

        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de l'insertion des données de démo", e);
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }




// Méthodes auxiliaires à ajouter dans HomeActivity

    private boolean checkIfUserExists(SQLiteDatabase db, String userId) {
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM Utilisateur WHERE id = ?", new String[]{userId});
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();
        return count > 0;
    }

    // Modifiez la méthode insertUser dans HomeActivity.java
    private void insertUser(SQLiteDatabase db, String userId, String userName) {
        // Vérifier si l'utilisateur existe déjà par son email
        String email = userName + "@example.com";
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM Utilisateur WHERE email = ?", new String[]{email});
        cursor.moveToFirst();
        int count = cursor.getInt(0);
        cursor.close();

        // Si l'email existe déjà, générer un email unique
        if (count > 0) {
            email = userName + System.currentTimeMillis() + "@example.com";
        }

        android.content.ContentValues values = new android.content.ContentValues();
        values.put("id", userId);
        values.put("nom", userName);
        values.put("email", email);
        values.put("motDePasse", "password123");

        try {
            db.insert("Utilisateur", null, values);
            Log.d(TAG, "User inserted: " + userId + " with email: " + email);
        } catch (Exception e) {
            Log.e(TAG, "Error inserting user: " + e.getMessage(), e);
        }
    }



    private void ensureMealTypesExist(SQLiteDatabase db) {
        // Insérer les types de repas si nécessaire
        String[] mealTypes = {"breakfast", "lunch", "dinner", "ramadan"};

        for (String type : mealTypes) {
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM TypeRepas WHERE nom = ?", new String[]{type});
            cursor.moveToFirst();
            int count = cursor.getInt(0);
            cursor.close();

            if (count == 0) {
                android.content.ContentValues values = new android.content.ContentValues();
                values.put("nom", type);
                db.insert("TypeRepas", null, values);
                Log.d(TAG, "Meal type inserted: " + type);
            }
        }
    }

    private void setupEventListeners() {
        // Configurer les écouteurs pour les catégories
        setupCategoryListeners();

        // Écouteur pour la recherche
        if (searchEditText != null) {
            searchEditText.setOnEditorActionListener((v, actionId, event) -> {
                String searchTerm = searchEditText.getText().toString().trim();
                performSearch(searchTerm);
                return true;
            });
        }

        // Écouteur pour le bouton back to top
        if (backToTopLayout != null) {
            Log.d(TAG, "Setting up back to top button listener");
            backToTopLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d(TAG, "Back to top button clicked");
                    if (repasRecyclerView != null) {
                        Log.d(TAG, "Scrolling to top");
                        repasRecyclerView.smoothScrollToPosition(0);
                    } else {
                        Log.e(TAG, "repasRecyclerView is null");
                    }
                }
            });
        } else {
            Log.e(TAG, "backToTopLayout is null in setupEventListeners");
        }
    }

    private void setupCategoryListeners() {
        if (category1 != null) {
            category1.setOnClickListener(v -> {
                updateSelectedCategory(category1);
                filterByCategory("breakfast");
            });
        }

        if (category2 != null) {
            category2.setOnClickListener(v -> {
                updateSelectedCategory(category2);
                filterByCategory("lunch");
            });
        }

        if (category3 != null) {
            category3.setOnClickListener(v -> {
                updateSelectedCategory(category3);
                filterByCategory("dinner");
            });
        }

        if (category4 != null) {
            category4.setOnClickListener(v -> {
                updateSelectedCategory(category4);
                filterByCategory("ramadan");
            });
        }

        if (category5 != null) {
            category5.setOnClickListener(v -> {
                updateSelectedCategory(category5);
                filterByCategory("all");
            });
        }
    }

    private void updateSelectedCategory(CardView selectedCard) {
        // Réinitialiser la couleur de la carte précédemment sélectionnée
        selectedCategoryCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white));

        // Mettre à jour la couleur de la nouvelle carte sélectionnée
        selectedCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.category_selected));

        // Mettre à jour la référence à la carte sélectionnée
        selectedCategoryCard = selectedCard;
    }

    private void filterByCategory(String category) {
        currentFilter = category;
        // Mettre à jour l'affichage des recettes
        updateRecipeDisplay();
    }

    private void performSearch(String searchTerm) {
        if (searchTerm.isEmpty()) {
            // Si la recherche est vide, revenir à la vue filtrée actuelle
            filterByCategory(currentFilter);
        } else {
            // Rechercher avec le terme spécifié
            List<Repas> searchResults;
            if ("all".equals(currentFilter)) {
                // Recherche simple dans tous les repas
                searchResults = repasAPI.searchRepas(searchTerm);
            } else {
                // Recherche avancée avec filtre de catégorie
                searchResults = repasAPI.advancedSearch(searchTerm, currentFilter, null, null);
            }

            // Mettre à jour le RecyclerView avec les résultats de recherche
            repasAdapter.updateData(searchResults);

            if (searchResults.isEmpty()) {
                // Aucun résultat trouvé
                Toast.makeText(this, "Aucune recette trouvée", Toast.LENGTH_SHORT).show();
            }
        }
    }



    @Override
    public void onFavoriteClick(Repas repas, boolean isFavorite) {
        // Update favorite status
        repasAPI.updateFavoriteStatus(repas.getId(), isFavorite);

        // Show confirmation message
        String message = isFavorite ?
                repas.getNom() + " added to favorites" :
                repas.getNom() + " removed from favorites";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private String getCurrentDayOfWeek() {
        Calendar calendar = Calendar.getInstance();
        int day = calendar.get(Calendar.DAY_OF_WEEK);

        String[] joursSemaine = {"dimanche", "lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi"};
        return joursSemaine[day - 1]; // Calendar.DAY_OF_WEEK commence à 1 (dimanche)
    }

    /**
     * Méthode pour mettre à jour la note moyenne d'une recette spécifique
     * Cette méthode doit être appelée après qu'un utilisateur a ajouté/modifié une évaluation
     * @param recipeId ID de la recette dont la note a été modifiée
     */
    public void updateRecipeRating(int recipeId) {
        Log.d(TAG, "Updating rating for recipe ID: " + recipeId);
        if (repasAdapter != null) {
            boolean updated = repasAdapter.updateRatingForRecipe(recipeId);
            if (updated) {
                Log.d(TAG, "Rating updated successfully for recipe: " + recipeId);
            } else {
                Log.w(TAG, "Recipe not found in current list: " + recipeId);
            }
        } else {
            Log.e(TAG, "RepasAdapter is null, can't update rating");
        }
    }


    /**
     * Méthode pour être appelée lorsque l'activité reprend (onResume)
     * Cela permettra de rafraîchir les données si l'utilisateur revient d'une autre activité
     * où il aurait pu modifier une évaluation
     */
    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Refreshing recipe list");

        // Mettre à jour le badge de notification
        updateNotificationBadge();

        // Si nous venons d'une activité où l'utilisateur a évalué une recette,
        // nous pouvons récupérer l'ID de cette recette via les extras de l'Intent
        if (getIntent().hasExtra("UPDATED_RECIPE_ID")) {
            int updatedRecipeId = Integer.parseInt(getIntent().getStringExtra("UPDATED_RECIPE_ID"));
            updateRecipeRating(updatedRecipeId);
            // Supprimer l'extra pour éviter des mises à jour multiples
            getIntent().removeExtra("UPDATED_RECIPE_ID");
        }
    }
    @Override
    public void onBackPressed() {
        // Fermer le tiroir de navigation si ouvert, sinon comportement normal du bouton retour
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }


}
