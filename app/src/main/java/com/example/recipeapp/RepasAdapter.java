package com.example.recipeapp;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RepasAdapter extends RecyclerView.Adapter<RepasAdapter.RepasViewHolder> {
    private static final String TAG = "RepasAdapter";
    private List<Repas> repasList;
    private OnRepasClickListener listener;
    private Context context;
    private DBHelper dbHelper;

    // Cache pour stocker les moyennes des évaluations
    private Map<String, Float> ratingCache = new HashMap<>();

    public interface OnRepasClickListener {
        void onRepasClick(Repas repas);
        void onFavoriteClick(Repas repas, boolean isFavorite);
    }

    public RepasAdapter(List<Repas> repasList, OnRepasClickListener listener) {
        this.repasList = repasList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RepasViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        dbHelper = new DBHelper(context);
        View view = LayoutInflater.from(context).inflate(R.layout.item_repas, parent, false);
        return new RepasViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RepasViewHolder holder, int position) {
        Repas repas = repasList.get(position);
        // Call the bind method that does all the work
        holder.bind(repas, listener, context, dbHelper, this);
    }

    @Override
    public int getItemCount() {
        return repasList.size();
    }

    public void updateData(List<Repas> newRepasList) {
        this.repasList = newRepasList;
        // Vider le cache lors d'une mise à jour complète
        ratingCache.clear();
        notifyDataSetChanged();
        Log.d(TAG, "Data updated with " + newRepasList.size() + " items");
    }

    /**
     * Met à jour la note moyenne pour une recette spécifique
     * @param recipeId ID de la recette
     * @return true si la mise à jour a été effectuée
     */
    public boolean updateRatingForRecipe(int recipeId) {
        // Rechercher la position de la recette dans la liste
        for (int i = 0; i < repasList.size(); i++) {
            if (repasList.get(i).getId()==recipeId) {
                // Récupérer la nouvelle moyenne
                float newRating = (float) dbHelper.getMoyenneRatingParRepas(recipeId);

                // Mettre à jour le cache
                ratingCache.put(String.valueOf(recipeId), newRating);

                // Rafraîchir uniquement cet élément
                notifyItemChanged(i);
                Log.d(TAG, "Updated rating for recipe " + recipeId + " to " + newRating);
                return true;
            }
        }
        return false;
    }

    /**
     * Obtient la note moyenne pour une recette, utilisant le cache si disponible
     */
    public float getRatingForRecipe(int recipeId) {
        // Vérifier si nous avons déjà la note dans le cache
        if (ratingCache.containsKey(recipeId)) {
            return ratingCache.get(recipeId);
        }

        // Sinon, récupérer de la base de données et mettre en cache
        float moyenne = (float) dbHelper.getMoyenneRatingParRepas(recipeId);
        ratingCache.put(String.valueOf(recipeId), moyenne);
        return moyenne;
    }

    static class RepasViewHolder extends RecyclerView.ViewHolder {
        private final TextView foodNameTextView;
        private final TextView caloriesTextView;
        private final ImageButton favoriteButton;
        private final RatingBar ratingBar;
        private final ImageView foodImageView;
        private final CardView foodItemCard;
        private final TextView ratingTextView;

        // Track favorite state (should come from database in production)
        private boolean isFavorite = false;

        public RepasViewHolder(@NonNull View itemView) {
            super(itemView);
            foodItemCard = itemView.findViewById(R.id.foodItemCard);
            foodNameTextView = itemView.findViewById(R.id.foodName);
            caloriesTextView = itemView.findViewById(R.id.caloriesText);
            foodImageView = itemView.findViewById(R.id.foodImage);
            ratingBar = itemView.findViewById(R.id.ratingBar);
            ratingTextView = itemView.findViewById(R.id.ratingText);
            favoriteButton = itemView.findViewById(R.id.favoriteButton);
        }

        public void bind(final Repas repas, final OnRepasClickListener listener, Context context,
                         DBHelper dbHelper, RepasAdapter adapter) {
            // Add debug logging
            Log.d(TAG, "Binding repas: " + repas.getNom() + " with ID: " + repas.getId());

            foodNameTextView.setText(repas.getNom());
            caloriesTextView.setText(repas.getCalories() + " Cal");

            // Get average rating using adapter's cache mechanism
            float moyenne = adapter.getRatingForRecipe(repas.getId());
            Log.d(TAG, "Moyenne rating for recipe " + repas.getId() + ": " + moyenne);

            // Set rating from database
            if (ratingBar != null) {
                ratingBar.setRating(moyenne);
                if (ratingTextView != null) {
                    ratingTextView.setText(String.format("%.1f", moyenne));
                }
            } else {
                Log.e(TAG, "RatingBar is null for " + repas.getNom());
            }

            Log.d(TAG, "Image: " + repas.getImage());
            // Image loading strategy
            if (repas.getImage() != null && !repas.getImage().isEmpty()) {
                try {
                    // Option 1: Try with Glide first (if image is a URL)
                    if (repas.getImage().startsWith("http")) {
                        Glide.with(itemView.getContext())
                                .load(repas.getImage())
                                .placeholder(R.drawable.plat1)
                                .error(R.drawable.plat1)
                                .into(foodImageView);
                    }
                    // Option 2: Try to load from file path
                    else if (repas.getImage().contains("/")) {
                        File imageFile = new File(repas.getImage());
                        if (imageFile.exists()) {
                            Glide.with(itemView.getContext())
                                    .load(imageFile)
                                    .placeholder(R.drawable.plat1)
                                    .error(R.drawable.plat1)
                                    .into(foodImageView);
                            Log.d(TAG, "Loading image from file: " + repas.getImage());
                        } else {
                            Log.e(TAG, "Image file does not exist: " + repas.getImage());
                            foodImageView.setImageResource(R.drawable.plat1);
                        }
                    }
                    // Option 3: Try to load from resources
                    else {
                        int resId = context.getResources().getIdentifier(repas.getImage(), "drawable", context.getPackageName());
                        Log.d(TAG, "Resource ID for " + repas.getImage() + ": " + resId);
                        if (resId != 0) {
                            foodImageView.setImageResource(resId);
                            Log.d(TAG, "Image loaded from resources: " + repas.getImage());
                        } else {
                            // If image not found, use default
                            foodImageView.setImageResource(R.drawable.plat1);
                            Log.w(TAG, "Image resource not found: " + repas.getImage());
                        }
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error loading image: " + e.getMessage());
                    foodImageView.setImageResource(R.drawable.plat1);
                }
            } else {
                // If no image name specified, use default
                foodImageView.setImageResource(R.drawable.plat1);
            }

            // Configure click listeners
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRepasClick(repas);
                }
            });

            // Favorite button
            if (favoriteButton != null) {
                favoriteButton.setOnClickListener(v -> {
                    if (listener != null) {
                        isFavorite = !isFavorite;
                        listener.onFavoriteClick(repas, isFavorite);
                    }
                });
            }
        }

        public static int getImageResourceId(String imageName, Context context) {
            if (imageName == null || imageName.isEmpty()) {
                Log.e(TAG, "Error loading image: null or empty");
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

            Log.d(TAG, "Extracted filename: " + fileName);
            // Obtenir l'ID de ressource
            return context.getResources().getIdentifier(
                    fileName,
                    "drawable",
                    context.getPackageName());
        }
    }
}