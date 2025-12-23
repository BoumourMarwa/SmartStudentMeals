package com.example.recipeapp;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.io.File;

public class RecipeActivity extends AppCompatActivity {
    private CardView cardView;
    private String user;
    private TextView typeCaloriesText;
    private String ingredientsStr;
    private static final String TAG = "RecipeActivity";
    private RatingBar ratingBar;

    private int recipeId;
    private Spinner daySpinner;
    private String recipeName, recipeDescription, recipeIngredients, recipeType;
    private String recipeCalories;
    private ImageView mainDishImage;
    private TextView dishNameOverlay, descriptionText, caloriesText,  typeText;
    private LinearLayout ingredientsText;
    private ImageButton backButton, favoriteButton;
    private ImageButton videoThumbnail; // Changement ici
    private ImageView playButton;       // Ajout d'une référence à l'icône de lecture
    private boolean isFavorite = false;
    private String recipeImage, recipeVideo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.recipe);

        // Retrieve data from intent
        if (getIntent() != null) {
            recipeId = getIntent().getIntExtra("RECIPE_ID", -1);
            recipeName = getIntent().getStringExtra("RECIPE_NAME");
            recipeDescription = getIntent().getStringExtra("RECIPE_DESCRIPTION");
            recipeIngredients = getIntent().getStringExtra("RECIPE_INGREDIENTS");
            recipeCalories = getIntent().getStringExtra("RECIPE_CALORIES");
            recipeType = getIntent().getStringExtra("RECIPE_TYPE");
            recipeImage = getIntent().getStringExtra("RECIPE_IMAGE");
            recipeVideo = getIntent().getStringExtra("RECIPE_VIDEO");
            user = getIntent().getStringExtra("USER_ID");

            Log.d(TAG, "Image path: " + recipeImage);
            Log.d(TAG, "Video path: " + recipeVideo);
            Log.d(TAG, "Received recipe: " + recipeName + " (ID: " + recipeId + ")");
        }

        // Check if we received valid data
        if (recipeId == -1 || recipeName == null) {
            Toast.makeText(this, "Error: No recipe data received", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize UI elements
        initViews();

        // Display recipe details
        displayRecipeDetails();

        // Set up event listeners
        setupEventListeners();
    }

    private void initViews() {
        // Initialize all UI components
        ratingBar = findViewById(R.id.ratingBar2);
        mainDishImage = findViewById(R.id.mainDishImage);
        dishNameOverlay = findViewById(R.id.dishNameOverlay);
        descriptionText = findViewById(R.id.descriptionTextView);
        caloriesText = findViewById(R.id.caloriesText);
        ingredientsText = findViewById(R.id.ingredient_container); // Make sure this exists in your layout
        //typeText = findViewById(R.id.typeTextView); // Make sure this exists in your layout
        backButton = findViewById(R.id.backButton);
        favoriteButton = findViewById(R.id.favoriteButton);
        daySpinner = findViewById(R.id.daySpinner);
        typeCaloriesText = findViewById(R.id.textViewTypeCalories);

        // Pour la vidéo
        videoThumbnail = findViewById(R.id.videoThumbnail); // Mise à jour de l'ID
        playButton = findViewById(R.id.playButton);
        cardView = findViewById(R.id.cardViewRecommander);
        cardView.setOnClickListener(view -> {
            String selectedDay = daySpinner.getSelectedItem().toString().toLowerCase(); // Normalisation en minuscules
            int repasId = recipeId;
            String utilisateurId = getIntent().getStringExtra("USER_ID");

            if (utilisateurId == null) {
                Toast.makeText(this, "Utilisateur non identifié", Toast.LENGTH_SHORT).show();
                return;
            }

            DBHelper dbHelper = new DBHelper(this);

            // Étape 1 : vérifier si un menu existe déjà pour ce jour et cet utilisateur
            // Récupérer tous les menus pour ce jour et cet utilisateur
            List<Integer> menuIds = dbHelper.getAllMenuIdsForUserAndDay(utilisateurId, selectedDay);

            if (menuIds.size() > 0) {
                // Au moins un menu existe
                int menuId = menuIds.get(0); // Utiliser le premier menu trouvé

                // Si plusieurs menus existent, nettoyer les duplications (option à considérer)
                if (menuIds.size() > 1) {
                    Log.d(TAG, "Plusieurs menus trouvés pour le même jour. Utilisation du premier: " + menuId);
                    // Option: Nettoyer les autres menus ou les fusionner
                    // dbHelper.cleanupDuplicateMenus(utilisateurId, selectedDay, menuId);
                }

                // Étape 2 : vérifier si ce repas est déjà associé à ce menu
                boolean repasExiste = dbHelper.repasExisteDansMenu(menuId, repasId);
                Log.d(TAG, "Repas existe dans le menu: " + repasExiste);

                if (repasExiste) {
                    Toast.makeText(this, "Ce repas est déjà ajouté pour ce jour.", Toast.LENGTH_SHORT).show();
                    return;
                } else {
                    // Menu exists but meal not in it yet - add it
                    RepasMenu repasMenu = new RepasMenu();
                    repasMenu.setRepasId(repasId);
                    repasMenu.setMenuId(menuId);
                    boolean inserted = dbHelper.insertRepasMenu(repasMenu);
                    String day = dbHelper.getDay(menuId);
                    if (inserted) {
                        Log.d(TAG, "Repas ajouté au menu existant - Menu ID: " + menuId + ", Repas ID: " + repasId + " jour: " + day);
                        Toast.makeText(this, "Repas ajouté au menu avec succès", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.e(TAG, "Erreur lors de l'ajout du repas au menu existant");
                        Toast.makeText(this, "Erreur lors de l'ajout du repas au menu", Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                // Menu doesn't exist - create it
                Menu menu = new Menu();
                menu.setUtilisateurId(utilisateurId);
                menu.setJourSemaine(selectedDay); // Utiliser la valeur normalisée
                boolean menuInserted = dbHelper.insertMenu(menu);
                Log.d(TAG, "Menu inserted: " + menuInserted);
                Log.d(TAG, "Menu ID: " + menu.getId());
                Log.d(TAG, "Menu jour: " + menu.getJourSemaine());

                if (menuInserted) {
                    // Get the ID of the newly created menu
                    int menuId = dbHelper.getMenuIdForUserAndDay(utilisateurId, selectedDay);
                    Log.d(TAG, "New menu created with ID: " + menuId);

                    if (menuId != -1) {
                        // Now insert the RepasMenu with the correct menuId
                        RepasMenu repasMenu = new RepasMenu();
                        repasMenu.setRepasId(repasId);
                        repasMenu.setMenuId(menuId);
                        boolean repasMenuInserted = dbHelper.insertRepasMenu(repasMenu);

                        if (repasMenuInserted) {
                            Log.d(TAG, "Menu et association ajoutés avec succès - Menu ID: " + menuId + ", Repas ID: " + repasId);
                            Toast.makeText(this, "Repas ajouté au menu avec succès", Toast.LENGTH_SHORT).show();
                        } else {
                            Log.e(TAG, "Erreur lors de l'association du repas au menu");
                            Toast.makeText(this, "Erreur lors de l'ajout du repas au menu", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e(TAG, "Impossible de récupérer l'ID du menu créé");
                        Toast.makeText(this, "Erreur lors de la création du menu", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.e(TAG, "Erreur lors de la création du menu");
                    Toast.makeText(this, "Erreur lors de la création du menu", Toast.LENGTH_SHORT).show();
                }
            }

            Log.d(TAG, "Final Menu ID: " + (menuIds.size() > 0 ? menuIds.get(0) : "nouveau menu créé"));
            Log.d(TAG, "Final Repas ID: " + repasId);
            Log.d(TAG, "Utilisateur ID: " + utilisateurId);
        });

        ratingBar.setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> {
            if (!fromUser) return; // évite les déclenchements non utilisateur

            String selectedDay = daySpinner.getSelectedItem().toString();
            int repasId = recipeId;

            String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

            String utilisateurId = getIntent().getStringExtra("USER_ID");

            if (utilisateurId == null) {
                Toast.makeText(this, "Utilisateur non identifié", Toast.LENGTH_SHORT).show();
                return;
            }

            // Création de l'objet Recommandation
            Recommandation recommandation = new Recommandation();
            recommandation.setRepasId(repasId);
            recommandation.setUtilisateurId(utilisateurId);
            recommandation.setRating((int) rating);
            recommandation.setCommentaire("Suggestion pour " + selectedDay);

            // Insertion en base de données
            DBHelper dbHelper = new DBHelper(this);
            boolean inserted = dbHelper.updateRecommandation1(recommandation);

            if (inserted) {
                float moy= dbHelper.getMoyenneRatingParRepas(repasId);
                Log.d(TAG,"éééééééééééééééééééééééé moyen recommandation : "+moy);
                Toast.makeText(this, "Recommandation enregistrée", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "Recommandation enregistrée avec succès");
            } else {
                Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Erreur lors de l'enregistrement de la recommandation");
            }
            onRatingSubmitted(String.valueOf(recipeId));
        });


        String ingredientsStr = recipeIngredients; // Par exemple : "Pâtes, Bacon, Œufs, Parmesan, Poivre"

        if (ingredientsStr != null && ingredientsText != null) {
            ingredientsText.removeAllViews(); // Supprime les vues précédentes
            String[] ingredients = ingredientsStr.split(",");

            for (String ingredient : ingredients) {
                TextView chip = new TextView(this);
                chip.setText(ingredient.trim());
                chip.setBackgroundResource(R.drawable.ingredient_chip_background);
                chip.setTextColor(Color.parseColor("#333333"));
                chip.setTextSize(14);
                chip.setPadding(32, 16, 32, 16);

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                params.setMargins(16, 0, 0, 0);

                chip.setLayoutParams(params);
                ingredientsText.addView(chip);
            }
        }
        // Log if any important view is missing
        if (mainDishImage == null) Log.e(TAG, "mainDishImage not found in layout");
        if (dishNameOverlay == null) Log.e(TAG, "dishNameOverlay not found in layout");
        if (descriptionText == null) Log.e(TAG, "descriptionText not found in layout");
        if (caloriesText == null) Log.e(TAG, "caloriesText not found in layout");
        if (videoThumbnail == null) Log.e(TAG, "videoThumbnail not found in layout");
    }

    private void displayRecipeDetails() {
        // Afficher le nom de la recette
        if (dishNameOverlay != null) {
            dishNameOverlay.setText(recipeName);
        }

        // Afficher les calories
        if (caloriesText != null) {
            caloriesText.setText(recipeCalories);
        }

        // Afficher la description
        if (descriptionText != null && recipeDescription != null) {
            descriptionText.setText(recipeDescription);
        }
        if (typeCaloriesText != null && recipeType != null && recipeCalories != null) {
            String text = recipeType + " de " + recipeCalories;
            typeCaloriesText.setText(text);
        }

        // Dans ton onCreate() ou méthode d'initialisation

// Récupère les ingrédients (ex. : depuis un Intent ou un objet Repas)
        String ingredientsStr = recipeIngredients; // Par exemple : "Pâtes, Bacon, Œufs, Parmesan, Poivre"

        if (ingredientsStr != null && ingredientsText != null) {
            ingredientsText.removeAllViews(); // Supprime les vues précédentes
            String[] ingredients = ingredientsStr.split(",");

            for (String ingredient : ingredients) {
                TextView chip = new TextView(this);
                chip.setText(ingredient.trim());
                chip.setBackgroundResource(R.drawable.ingredient_chip_background);
                chip.setTextColor(Color.parseColor("#333333"));
                chip.setTextSize(14);
                chip.setPadding(32, 16, 32, 16);

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                params.setMargins(16, 0, 0, 0);

                chip.setLayoutParams(params);
                ingredientsText.addView(chip);
            }
        }

        // Afficher le type de recette
        if (typeText != null && recipeType != null) {
            typeText.setText(recipeType);
        }

        // Charger l'image
        loadRecipeImage();

        // Configurer la vignette vidéo
        setupVideoThumbnail();
        String[] days = {"Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi", "Dimanche"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, days);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        daySpinner.setAdapter(adapter);
    }

    private void loadRecipeImage() {
        if (mainDishImage == null) {
            Log.e(TAG, "mainDishImage not found, cannot load image");
            return;
        }

        if (recipeImage != null && !recipeImage.isEmpty()) {
            try {
                // Option 1: Si c'est une URL, utiliser Glide
                if (recipeImage.startsWith("http")) {
                    Glide.with(this)
                            .load(recipeImage)
                            .placeholder(R.drawable.plat1)
                            .error(R.drawable.plat1)
                            .into(mainDishImage);
                    Log.d(TAG, "Loading image from URL: " + recipeImage);
                }
                // Option 2: Si c'est un chemin de fichier local
                else if (recipeImage.contains("/")) {
                    File imageFile = new File(recipeImage);
                    if (imageFile.exists()) {
                        Glide.with(this)
                                .load(imageFile)
                                .placeholder(R.drawable.plat1)
                                .error(R.drawable.plat1)
                                .into(mainDishImage);
                        Log.d(TAG, "Loading image from file: " + recipeImage);
                    } else {
                        Log.e(TAG, "Image file does not exist: " + recipeImage);
                        mainDishImage.setImageResource(R.drawable.plat1);
                    }
                }
                // Option 3: Si c'est une ressource locale
                else {
                    int resId = getImageResourceId(recipeImage, this);
                    if (resId != 0) {
                        mainDishImage.setImageResource(resId);
                        Log.d(TAG, "Loading image from resources: " + recipeImage + " (resId: " + resId + ")");
                    } else {
                        // Si la ressource n'est pas trouvée, utiliser l'image par défaut
                        mainDishImage.setImageResource(R.drawable.plat1);
                        Log.w(TAG, "Image resource not found: " + recipeImage + ", using default");
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error loading image: " + e.getMessage(), e);
                mainDishImage.setImageResource(R.drawable.plat1);
            }
        } else {
            // Si aucun nom d'image n'est spécifié, utiliser l'image par défaut
            mainDishImage.setImageResource(R.drawable.plat1);
            Log.d(TAG, "No image specified, using default");
        }
    }

    // Nouvelle méthode pour configurer la vignette vidéo
    private void setupVideoThumbnail() {
        if (videoThumbnail == null) {
            Log.e(TAG, "videoThumbnail not found, cannot set up video preview");
            return;
        }

        // Si nous avons une URL vidéo, activer le bouton de lecture, sinon le désactiver
        if (recipeVideo != null && !recipeVideo.isEmpty()) {
            // Rendre le bouton de lecture visible
            if (playButton != null) {
                playButton.setVisibility(View.VISIBLE);
            }

            // Utiliser une image de la vidéo comme vignette si possible
            // Sinon utiliser une image par défaut
            int defaultThumbnail = R.drawable.beef_fried_rice; // Ou une autre image appropriée

            // Si c'est une URL YouTube, on peut essayer d'extraire une vignette
            if (recipeVideo.contains("youtube.com") || recipeVideo.contains("youtu.be")) {
                // Essayer d'extraire l'ID de la vidéo YouTube pour charger sa vignette
                String videoId = extractYouTubeVideoId(recipeVideo);
                if (videoId != null) {
                    String thumbnailUrl = "https://img.youtube.com/vi/" + videoId + "/0.jpg";
                    Glide.with(this)
                            .load(thumbnailUrl)
                            .placeholder(defaultThumbnail)
                            .error(defaultThumbnail)
                            .into(videoThumbnail);
                    Log.d(TAG, "Loaded YouTube thumbnail: " + thumbnailUrl);
                } else {
                    videoThumbnail.setImageResource(defaultThumbnail);
                }
            } else {
                // Pour les autres types de vidéos, utiliser simplement une image par défaut
                videoThumbnail.setImageResource(defaultThumbnail);
            }

            // Configurer le clic sur la vignette pour ouvrir la vidéo
            videoThumbnail.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openVideoLink(recipeVideo);
                }
            });

            // Même chose pour le bouton de lecture
            if (playButton != null) {
                playButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openVideoLink(recipeVideo);
                    }
                });
            }
        } else {
            // Pas d'URL vidéo disponible
            if (playButton != null) {
                playButton.setVisibility(View.GONE);
            }

            // Désactiver le clic
            videoThumbnail.setClickable(false);

            // Afficher un message indiquant qu'aucune vidéo n'est disponible
            Toast.makeText(this, "Aucune vidéo disponible pour cette recette", Toast.LENGTH_SHORT).show();
        }
    }

    // Méthode pour extraire l'ID d'une vidéo YouTube à partir d'une URL
    private String extractYouTubeVideoId(String videoUrl) {
        if (videoUrl == null || videoUrl.trim().isEmpty()) {
            return null;
        }

        String videoId = null;

        // Format: https://www.youtube.com/watch?v=XXXXXXXXXXX
        if (videoUrl.contains("youtube.com/watch")) {
            String[] splitUrl = videoUrl.split("v=");
            if (splitUrl.length > 1) {
                videoId = splitUrl[1];
                int ampersandPosition = videoId.indexOf('&');
                if (ampersandPosition != -1) {
                    videoId = videoId.substring(0, ampersandPosition);
                }
            }
        }
        // Format: https://youtu.be/XXXXXXXXXXX
        else if (videoUrl.contains("youtu.be/")) {
            String[] splitUrl = videoUrl.split("youtu.be/");
            if (splitUrl.length > 1) {
                videoId = splitUrl[1];
                int questionMarkPosition = videoId.indexOf('?');
                if (questionMarkPosition != -1) {
                    videoId = videoId.substring(0, questionMarkPosition);
                }
            }
        }

        return videoId;
    }

    // Méthode pour ouvrir le lien vidéo
// Dans votre RecipeActivity, quand vous voulez ouvrir la vidéo:
    private void openVideoLink(String videoUrl) {
        if (videoUrl != null && !videoUrl.isEmpty()) {
            Log.d(TAG, "Trying to open video URL: " + videoUrl);

            try {
                // Extraire l'ID de la vidéo et construire une URL YouTube standard
                String videoId = extractYouTubeVideoId(videoUrl);

                // Si on a un ID de vidéo, utiliser l'URL standard de YouTube
                if (videoId != null && !videoId.isEmpty()) {
                    // Deux formats possibles, essayons les deux
                    try {
                        // Format 1: youtube.com
                        String youtubeUrl = "https://www.youtube.com/watch?v=" + videoId;
                        Log.d(TAG, "Opening YouTube URL: " + youtubeUrl);

                        Uri uri = Uri.parse(youtubeUrl);
                        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                        startActivity(intent);
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to open with youtube.com format: " + e.getMessage());

                        // Format 2: youtu.be
                        String youtubeShortUrl = "https://youtu.be/" + videoId;
                        Log.d(TAG, "Trying short YouTube URL: " + youtubeShortUrl);

                        Uri uri = Uri.parse(youtubeShortUrl);
                        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                        startActivity(intent);
                    }
                } else {
                    // Essayer d'ouvrir l'URL directement
                    Uri uri = Uri.parse(videoUrl);
                    Intent intent = new Intent(Intent.ACTION_VIEW, uri);

                    // Spécifier explicitement que nous voulons ouvrir avec une application de navigateur ou YouTube
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    intent.setPackage("com.google.android.youtube");

                    try {
                        startActivity(intent);
                    } catch (Exception e) {
                        // Si l'application YouTube n'est pas disponible, essayer avec un navigateur
                        Log.d(TAG, "YouTube app not available, trying browser");
                        intent.setPackage(null);

                        if (intent.resolveActivity(getPackageManager()) != null) {
                            startActivity(intent);
                        } else {
                            Toast.makeText(this, "Aucune application trouvée pour ouvrir cette vidéo", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Error opening video: " + e.getMessage(), e);
                Toast.makeText(this, "Erreur lors de l'ouverture de la vidéo", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Lien vidéo non disponible", Toast.LENGTH_SHORT).show();
        }
    }

    private int getImageResourceId(String imageName, android.content.Context context) {
        if (imageName == null || imageName.isEmpty()) {
            return 0;
        }

        // Si c'est un chemin complet, extraire juste le nom du fichier
        String fileName = imageName;

        if (imageName.contains("\\")) {
            // Chemin Windows
            String[] parts = imageName.split("\\\\");
            fileName = parts[parts.length - 1];
        } else if (imageName.contains("/")) {
            // Chemin Unix/Android
            String[] parts = imageName.split("/");
            fileName = parts[parts.length - 1];
        }

        // Enlever l'extension si présente
        if (fileName.contains(".")) {
            fileName = fileName.substring(0, fileName.lastIndexOf("."));
        }

        Log.d(TAG, "Getting resource ID for image: " + imageName + " (extracted name: " + fileName + ")");

        // Obtenir l'ID de ressource
        return context.getResources().getIdentifier(
                fileName,
                "drawable",
                context.getPackageName());
    }

    private void setupEventListeners() {
        // Back button to return to previous screen
        if (backButton != null) {
            backButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        }

        // Favorite button to toggle favorite status
        if (favoriteButton != null) {
            favoriteButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleFavorite();
                }
            });
        }
    }

    /**
     * À appeler après qu'un utilisateur a soumis une évaluation
     * @param recipeId ID de la recette évaluée
     */
    private void onRatingSubmitted(String recipeId) {
        // Marquer cette recette comme ayant été mise à jour
        Intent resultIntent = new Intent();
        resultIntent.putExtra("UPDATED_RECIPE_ID", recipeId);
        setResult(RESULT_OK, resultIntent);

        // Si on ne ferme pas l'activité après l'évaluation, on peut juste mettre à jour l'intent
        getIntent().putExtra("UPDATED_RECIPE_ID", recipeId);

        Log.d("RecipeActivity", "Rating submitted for recipe: " + recipeId);
    }


    private void toggleFavorite() {
        isFavorite = !isFavorite;

        // Update UI to reflect favorite status

        // You can also update the database here
        RepasAPI repasAPI = new RepasAPI(this);
        repasAPI.updateFavoriteStatus(recipeId, isFavorite);

        // Show confirmation message
        String message = isFavorite ?
                recipeName + " added to favorites" :
                recipeName + " removed from favorites";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}