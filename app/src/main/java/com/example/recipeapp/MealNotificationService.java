package com.example.recipeapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.core.app.NotificationCompat;

import java.util.Calendar;
import java.util.List;

public class MealNotificationService extends Service {
    private static final String TAG = "MealNotificationService";
    private static final String CHANNEL_ID = "meal_reminder_channel";
    private static final int NOTIFICATION_ID = 1;
    private static final long CHECK_INTERVAL = 30000; // Vérifier toutes les 30 secondes pour les tests

    private DBHelper dbHelper;
    private String currentUserId;
    private Handler handler;
    private Runnable checkMealsRunnable;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Service onCreate");
        dbHelper = new DBHelper(this);
        currentUserId = "user123"; // À remplacer par l'ID utilisateur réel
        createNotificationChannel();
        
        // Envoyer la notification de rappel des horaires
        sendDailyScheduleNotification();
        
        handler = new Handler(Looper.getMainLooper());
        checkMealsRunnable = new Runnable() {
            @Override
            public void run() {
                checkAndNotifyMeals();
                handler.postDelayed(this, CHECK_INTERVAL);
            }
        };
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "Service onStartCommand");
        handler.post(checkMealsRunnable);
        return START_STICKY;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Meal Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications for planned meals");
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 500, 200, 500});
            channel.setShowBadge(true);
            
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
                Log.d(TAG, "Notification channel created");
            } else {
                Log.e(TAG, "NotificationManager is null");
            }
        }
    }

    private void checkAndNotifyMeals() {
        Calendar now = Calendar.getInstance();
        int currentHour = now.get(Calendar.HOUR_OF_DAY);
        int currentMinute = now.get(Calendar.MINUTE);
        
        Log.d(TAG, "Checking meals at " + currentHour + ":" + currentMinute);
        
        List<Repas> todayMeals = dbHelper.getMealsForToday(currentUserId);
        Log.d(TAG, "Found " + todayMeals.size() + " meals for today");
        
        for (Repas meal : todayMeals) {
            String mealType = meal.getTypeRepas();
            int[] notificationTime = getNotificationTimeForMealType(mealType);
            
            Log.d(TAG, "Checking meal: " + meal.getNom() + 
                      " (Type: " + mealType + 
                      ", Current time: " + currentHour + ":" + currentMinute + 
                      ", Notification time: " + notificationTime[0] + ":" + notificationTime[1] + ")");
            
            // Pour les tests, envoyer une notification immédiatement
            sendMealNotification(meal);
            
            // Code original pour l'envoi à l'heure spécifiée
            /*
            if (currentHour == notificationTime[0] && currentMinute == notificationTime[1]) {
                Log.d(TAG, "Time matches! Sending notification for: " + meal.getNom());
                sendMealNotification(meal);
            }
            */
        }
    }

    private int[] getNotificationTimeForMealType(String mealType) {
        switch (mealType.toLowerCase()) {
            case "breakfast":
                return new int[]{8, 0}; // 8:00 AM
            case "lunch":
                return new int[]{15, 32}; // 15:32 PM
            case "dinner":
                return new int[]{20, 0}; // 20:00 PM
            default:
                return new int[]{-1, -1};
        }
    }

    private void sendDailyScheduleNotification() {
        try {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                    this,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            // Récupérer les horaires des repas
            int[] breakfastTime = getNotificationTimeForMealType("breakfast");
            int[] lunchTime = getNotificationTimeForMealType("lunch");
            int[] dinnerTime = getNotificationTimeForMealType("dinner");

            String scheduleText = String.format("Petit-déjeuner: %02d:%02d\nDéjeuner: %02d:%02d\nDîner: %02d:%02d",
                    breakfastTime[0], breakfastTime[1],
                    lunchTime[0], lunchTime[1],
                    dinnerTime[0], dinnerTime[1]);

            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setContentTitle("Rappel d'aujourd'hui")
                    .setContentText("Horaires des repas")
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .bigText(scheduleText))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .setVibrate(new long[]{0, 500, 200, 500})
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC);

            NotificationManager notificationManager =
                    (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            
            if (notificationManager != null) {
                notificationManager.notify(0, builder.build());
                Log.d(TAG, "Daily schedule notification sent successfully");
            } else {
                Log.e(TAG, "NotificationManager is null when trying to send daily schedule notification");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error sending daily schedule notification: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void sendMealNotification(Repas meal) {
        try {
            Intent intent = new Intent(this, RecipeActivity.class);
            intent.putExtra("RECIPE_ID", meal.getId());
            intent.putExtra("RECIPE_NAME", meal.getNom());
            intent.putExtra("RECIPE_DESCRIPTION", meal.getDescription());
            intent.putExtra("RECIPE_INGREDIENTS", meal.getIngredients());
            intent.putExtra("RECIPE_CALORIES", String.valueOf(meal.getCalories()));
            intent.putExtra("RECIPE_TYPE", meal.getTypeRepas());
            intent.putExtra("RECIPE_IMAGE", meal.getImage());
            intent.putExtra("RECIPE_VIDEO", meal.getVideo());
            intent.putExtra("USER_ID", currentUserId);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                    this,
                    meal.getId(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setContentTitle("C'est l'heure de votre " + meal.getTypeRepas())
                    .setContentText("Préparez votre " + meal.getNom())
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true)
                    .setVibrate(new long[]{0, 500, 200, 500})
                    .setVisibility(NotificationCompat.VISIBILITY_PUBLIC);

            NotificationManager notificationManager =
                    (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            
            if (notificationManager != null) {
                notificationManager.notify(meal.getId(), builder.build());
                Log.d(TAG, "Notification sent successfully for meal: " + meal.getNom());
            } else {
                Log.e(TAG, "NotificationManager is null when trying to send notification");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error sending notification: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (handler != null && checkMealsRunnable != null) {
            handler.removeCallbacks(checkMealsRunnable);
        }
        Log.d(TAG, "Service onDestroy");
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}