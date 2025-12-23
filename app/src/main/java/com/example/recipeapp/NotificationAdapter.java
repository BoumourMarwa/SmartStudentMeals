package com.example.recipeapp;

import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {
    private static final String TAG = "NotificationAdapter";
    private List<NotificationItem> notifications;
    private OnNotificationClickListener listener;

    public interface OnNotificationClickListener {
        void onNotificationClick(NotificationItem notification);
    }

    public NotificationAdapter(List<NotificationItem> notifications, OnNotificationClickListener listener) {
        this.notifications = notifications;
        this.listener = listener;
        Log.d(TAG, "NotificationAdapter créé avec " + notifications.size() + " notifications");
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.notification_item, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        NotificationItem notification = notifications.get(position);
        Log.d(TAG, "onBindViewHolder position: " + position + ", notification: " + notification.getTitle());
        holder.bind(notification);
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    public void updateNotifications(List<NotificationItem> newNotifications) {
        this.notifications = newNotifications;
        notifyDataSetChanged();
        Log.d(TAG, "Notifications mises à jour. Nombre total: " + newNotifications.size());
    }

    class NotificationViewHolder extends RecyclerView.ViewHolder {
        private ImageView imageView;
        private TextView titleText;
        private TextView messageText;
        private TextView timeText;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.notificationImage);
            titleText = itemView.findViewById(R.id.notificationTitle);
            messageText = itemView.findViewById(R.id.notificationMessage);
            timeText = itemView.findViewById(R.id.notificationTime);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onNotificationClick(notifications.get(position));
                }
            });
        }

        public void bind(NotificationItem notification) {
            Log.d(TAG, "Binding notification: " + notification.getTitle() + " - " + notification.getMessage());
            
            // Si c'est un en-tête (ID = -1)
            if (notification.getId() == -1) {
                Log.d(TAG, "Affichage de l'en-tête: " + notification.getTitle());
                titleText.setText(notification.getTitle());
                messageText.setText("");
                timeText.setText("");
                imageView.setVisibility(View.GONE);
            } else {
                // Si c'est une recette
                Repas repas = notification.getRepas();
                if (repas != null) {
                    Log.d(TAG, "Affichage de la recette: " + repas.getNom());
                    titleText.setText(repas.getNom());
                    messageText.setText("Repas Ajouté de type: **"+repas.getTypeRepas()+"** le ");
                    imageView.setVisibility(View.VISIBLE);
                    
                    // Charger l'image avec Picasso
                    String imagePath = repas.getImage();
                    Log.d(TAG, "Chemin de l'image: " + imagePath);
                    
                    if (imagePath != null && !imagePath.isEmpty()) {
                        Log.d(TAG, "Loading image for : " + imagePath);
                        try {
                            // Vérifier si l'image est une ressource ou une URL
                            if (imagePath.startsWith("http") || imagePath.startsWith("https")) {
                                // C'est une URL
                                Glide.with(imageView.getContext())
                                        .load(imagePath)
                                        .placeholder(getDefaultImageForMealType(repas.getTypeRepas()))
                                        .error(getDefaultImageForMealType(repas.getTypeRepas()))
                                        .into(imageView);
                            } else {
                                // C'est un chemin local ou une ressource
                                try {
                                    // Essayer d'abord de charger comme une ressource
                                    int resourceId = imageView.getContext().getResources().getIdentifier(
                                            imagePath, "drawable", imageView.getContext().getPackageName());
                                    
                                    if (resourceId != 0) {
                                        // C'est une ressource
                                        Glide.with(imageView.getContext())
                                                .load(resourceId)
                                                .placeholder(getDefaultImageForMealType(repas.getTypeRepas()))
                                                .error(getDefaultImageForMealType(repas.getTypeRepas()))
                                                .into(imageView);
                                    } else {
                                        // Essayer de charger comme un fichier
                                        File imageFile = new File(imagePath);
                                        if (imageFile.exists()) {
                                            Glide.with(imageView.getContext())
                                                    .load(imageFile)
                                                    .placeholder(getDefaultImageForMealType(repas.getTypeRepas()))
                                                    .error(getDefaultImageForMealType(repas.getTypeRepas()))
                                                    .into(imageView);
                                        } else {
                                            // Si ni ressource ni fichier, utiliser l'image par défaut
                                            imageView.setImageResource(getDefaultImageForMealType(repas.getTypeRepas()));
                                        }
                                    }
                                } catch (Exception e) {
                                    Log.e(TAG, "Error loading image: " + e.getMessage());
                                    imageView.setImageResource(getDefaultImageForMealType(repas.getTypeRepas()));
                                }
                            }
                            Log.d(TAG, "Glide image load request sent for " + repas.getTypeRepas());
                        } catch (Exception e) {
                            Log.e(TAG, "Error loading image for " + repas.getTypeRepas() + ": " + e.getMessage(), e);
                            imageView.setImageResource(getDefaultImageForMealType(repas.getTypeRepas()));
                        }
                    } else {
                        Log.d(TAG, "Pas d'image pour la recette: " + repas.getNom());
                        imageView.setImageResource(getDefaultImageForMealType(repas.getTypeRepas()));
                    }
                    
                    // Gérer le cas où la date est nulle
                    if (notification.getDate() != null) {
                        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
                        timeText.setText(sdf.format(notification.getDate()));
                    } else {
                        timeText.setText("");
                    }
                }
            }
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
} 