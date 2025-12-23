package com.example.recipeapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class NotificationReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "repas_channel";
    private static final String CHANNEL_NAME = "Rappels de repas";
    private static final String CHANNEL_DESC = "Notifications pour les repas programmés";

    @Override
    public void onReceive(Context context, Intent intent) {
        int repasId = intent.getIntExtra("repas_id", -1);
        String repasNom = intent.getStringExtra("repas_nom");
        String repasType = intent.getStringExtra("repas_type");

        if (repasId != -1 && repasNom != null) {
            // Créer et afficher la notification
            createNotification(context, repasId, repasNom, repasType);
        }
    }

    private void createNotification(Context context, int repasId, String repasNom, String repasType) {
        // Créer le canal de notification (requis pour Android 8.0+)
        createNotificationChannel(context);

        // Définir le titre et le message selon le type de repas
        String title;
        String message;

        switch (repasType) {
            case "breakfast":
                title = "C'est l'heure du petit-déjeuner!";
                message = "Aujourd'hui: " + repasNom;
                break;
            case "lunch":
                title = "C'est l'heure du déjeuner!";
                message = "Aujourd'hui: " + repasNom;
                break;
            case "dinner":
                title = "C'est l'heure du dîner!";
                message = "Aujourd'hui: " + repasNom;
                break;
            case "ramadan":
                title = "C'est l'heure de l'iftar!";
                message = "Aujourd'hui: " + repasNom;
                break;
            default:
                title = "C'est l'heure de manger!";
                message = "Aujourd'hui: " + repasNom;
                break;
        }

        // Créer l'intent pour ouvrir l'activité des détails du repas quand l'utilisateur clique sur la notification
        Intent detailIntent = new Intent(context, RecipeActivity.class);
        detailIntent.putExtra("repas_id", repasId);
        detailIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                repasId,
                detailIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Construire la notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.vegetarian) // Remplacez par votre icône
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        // Afficher la notification
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

        // Vérifier les permissions (nécessaire pour Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED) {
                notificationManager.notify(repasId, builder.build());
            }
        } else {
            notificationManager.notify(repasId, builder.build());
        }
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(CHANNEL_DESC);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }
}
