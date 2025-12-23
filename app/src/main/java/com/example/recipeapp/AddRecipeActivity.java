package com.example.recipeapp;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.recipeapp.DBHelper;

public class AddRecipeActivity extends AppCompatActivity {
    private static final String TAG = "AddRecipeActivity";
    
    private EditText etTitle, etDescription, etIngredients, etVideoLink;
    private Spinner spinnerMealType;
    private Button btnPublish;
    private TextView tvImportImage;
    private ImageView imgRecipe;

    private ActivityResultLauncher<Intent> getContent;
    private ActivityResultLauncher<Intent> youtubeChooser;
    private Uri selectedImageUri = null;
    private Button btnSelectVideo;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.addrecipe);
        
        Log.d(TAG, "onCreate: Initializing AddRecipeActivity");
        
        // Initialisation des vues
        initializeViews();
        setupImagePicker();
        setupYouTubeChooser();
        setupSpinner();
        setupPublishButton();

        // Setup navigation buttons
        findViewById(R.id.navHome).setOnClickListener(v -> {
            Intent intent = new Intent(AddRecipeActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.navProfile).setOnClickListener(v -> {
            Intent intent = new Intent(AddRecipeActivity.this, ProfileActivity.class);
            intent.putExtra("USER_ID", "user123");
            startActivity(intent);
            finish();
        });
    }

    private void initializeViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etIngredients = findViewById(R.id.etIngredients);
        etVideoLink = findViewById(R.id.etVideoLink);
        btnSelectVideo = findViewById(R.id.btnSelectVideo);
        spinnerMealType = findViewById(R.id.spinnerMealType);
        btnPublish = findViewById(R.id.btnPublish);
        tvImportImage = findViewById(R.id.tvImportImage);
        imgRecipe = findViewById(R.id.imgRecipe);
    }

    private void setupImagePicker() {
        getContent = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null) {
                            imgRecipe.setImageURI(selectedImageUri);
                        }
                    }
                });

        tvImportImage.setOnClickListener(v -> openGallery());
    }

    private void setupYouTubeChooser() {
        youtubeChooser = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String videoUrl = result.getData().getStringExtra(Intent.EXTRA_TEXT);
                        if (videoUrl != null && !videoUrl.isEmpty()) {
                            String extractedUrl = extractYouTubeUrl(videoUrl);
                            etVideoLink.setText(extractedUrl);
                            Toast.makeText(AddRecipeActivity.this, "Vidéo YouTube sélectionnée", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(AddRecipeActivity.this, "Aucun lien YouTube détecté", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

        btnSelectVideo.setOnClickListener(v -> openYouTubeChooser());
    }

    private void setupSpinner() {
        dbHelper = new DBHelper(this);
        String[] mealTypes = {"breakfast", "lunch", "dinner", "ramadan"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, mealTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMealType.setAdapter(adapter);
    }

    private void setupPublishButton() {
        btnPublish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nom = etTitle.getText().toString().trim();
                String description = etDescription.getText().toString().trim();
                String ingredients = etIngredients.getText().toString().trim();
                String videoLink = etVideoLink.getText().toString().trim();
                String typeRepas = spinnerMealType.getSelectedItem().toString().trim();

                if (nom.isEmpty() || description.isEmpty() || ingredients.isEmpty()) {
                    showAlert("Champs obligatoires", "Veuillez remplir tous les champs obligatoires.", false);
                    return;
                }

                String image = selectedImageUri != null ? getRealPathFromURI(selectedImageUri) : null;
                String email = getIntent().getStringExtra("user_email");
                Log.d("AddRecipe", "Email reçu: " + email);
                
                String utilisateurId = "user123";
                Log.d("AddRecipe", "ID utilisateur récupéré: " + utilisateurId);

                Repas repas = new Repas();
                repas.setNom(nom);
                repas.setDescription(description);
                repas.setTypeRepas(typeRepas);
                repas.setIngredients(ingredients);
                repas.setVideo(videoLink);
                repas.setImage(image);
                repas.setSource("local");
                repas.setUtilisateurId(utilisateurId);

                Log.d("AddRecipe", "Tentative d'insertion dans la base de données...");
                boolean result = dbHelper.insertRepas(repas);
                Log.d("AddRecipe", "Résultat de l'insertion: " + (result ? "Succès" : "Échec"));

                if (result) {
                    Log.d("AddRecipe", "=== DÉTAILS DE LA RECETTE AJOUTÉE ===");
                    Log.d("AddRecipe", "Nom: " + nom);
                    Log.d("AddRecipe", "Description: " + description);
                    Log.d("AddRecipe", "Type de repas: " + typeRepas);
                    Log.d("AddRecipe", "Ingrédients: " + ingredients);
                    Log.d("AddRecipe", "Lien vidéo: " + videoLink);
                    Log.d("AddRecipe", "Chemin de l'image: " + image);
                    Log.d("AddRecipe", "Email utilisateur: " + email);
                    Log.d("AddRecipe", "ID utilisateur: " + utilisateurId);

                    Cursor cursor = dbHelper.getDataRepasByUtilisateurId(utilisateurId);
                    if (cursor != null && cursor.moveToFirst()) {
                        Log.d("AddRecipe", "=== LISTE DES RECETTES DE L'UTILISATEUR ===");
                        do {
                            int nomIndex = cursor.getColumnIndex("nom");
                            int descriptionIndex = cursor.getColumnIndex("description");
                            int imageIndex = cursor.getColumnIndex("image");
                            int videoIndex = cursor.getColumnIndex("video");
                            int typeRepasIndex = cursor.getColumnIndex("typeRepas");
                            int ingredientsIndex = cursor.getColumnIndex("ingredients");

                            if (nomIndex >= 0 && descriptionIndex >= 0) {
                                String repasName = cursor.getString(nomIndex);
                                String repasDescription = cursor.getString(descriptionIndex);
                                String repasImage = cursor.getString(imageIndex);
                                String repasVideo = cursor.getString(videoIndex);
                                String repasType = cursor.getString(typeRepasIndex);
                                String repasIngredients = cursor.getString(ingredientsIndex);

                                Log.d("AddRecipe", "----------------------------------------");
                                Log.d("AddRecipe", "Recette: " + repasName);
                                Log.d("AddRecipe", "Type: " + repasType);
                                Log.d("AddRecipe", "Description: " + repasDescription);
                                Log.d("AddRecipe", "Ingrédients: " + repasIngredients);
                                Log.d("AddRecipe", "Image: " + repasImage);
                                Log.d("AddRecipe", "Vidéo: " + repasVideo);
                            } else {
                                Log.e("AddRecipe", "Erreur: Colonnes non trouvées dans la base de données");
                            }
                        } while (cursor.moveToNext());
                        cursor.close();
                    } else {
                        Log.d("AddRecipe", "Aucune recette trouvée pour cet utilisateur.");
                    }

                    String message = "Recette publiée avec succès !";
                    showAlert("Succès", message, true);
                } else {
                    showAlert("Erreur", "Erreur lors de la publication de la recette.", false);
                }
            }
        });
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        getContent.launch(intent);
    }

    private void openYouTubeChooser() {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com"));

            if (intent.resolveActivity(getPackageManager()) != null) {
                intent.setPackage("com.google.android.youtube");
            }

            startActivity(intent);

            Toast.makeText(this, "Après avoir choisi une vidéo, copiez son URL et revenez à l'application", Toast.LENGTH_LONG).show();

            findViewById(android.R.id.content).setOnClickListener(v -> {
                checkClipboardForYouTubeUrl();
            });

        } catch (Exception e) {
            Log.e("YouTube", "Erreur lors de l'ouverture de YouTube: " + e.getMessage());
            Toast.makeText(this, "Impossible d'ouvrir YouTube. Veuillez saisir l'URL manuellement.", Toast.LENGTH_LONG).show();
        }
    }

    private void checkClipboardForYouTubeUrl() {
        try {
            android.content.ClipboardManager clipboard = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (clipboard != null && clipboard.hasPrimaryClip()) {
                android.content.ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
                String clipText = item.getText().toString();

                if (clipText != null && (clipText.contains("youtube.com") || clipText.contains("youtu.be"))) {
                    etVideoLink.setText(clipText);
                    Toast.makeText(this, "Lien YouTube détecté et ajouté!", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Log.e("Clipboard", "Erreur lors de la lecture du presse-papier: " + e.getMessage());
        }
    }

    private String extractYouTubeUrl(String sharedText) {
        if (sharedText.contains("youtube.com/watch?v=") || sharedText.contains("youtu.be/")) {
            return sharedText;
        }

        String[] parts = sharedText.split("\\s+");
        for (String part : parts) {
            if (part.contains("youtube.com/") || part.contains("youtu.be/")) {
                return part;
            }
        }

        return sharedText;
    }

    public void showAlert(String title, String message, boolean shouldFinishAfter) {
        if (!isFinishing() && !isDestroyed()) {
            new android.app.AlertDialog.Builder(AddRecipeActivity.this)
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton("OK", (dialog, which) -> {
                        if (shouldFinishAfter) {
                            finish();
                        }
                    })
                    .show();
        }
    }

    private String getRealPathFromURI(Uri contentUri) {
        String[] proj = {MediaStore.Images.Media.DATA};
        Cursor cursor = getContentResolver().query(contentUri, proj, null, null, null);
        if (cursor != null) {
            int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            String path = cursor.getString(column_index);
            cursor.close();
            return path;
        }
        return null;
    }
}