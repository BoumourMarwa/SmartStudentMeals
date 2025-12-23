package com.example.recipeapp;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class NotificationActivity extends AppCompatActivity {
    private static final String TAG = "NotificationActivity";
    private RecyclerView notificationRecyclerView;
    private NotificationAdapter notificationAdapter;
    private DBHelper dbHelper;
    private String currentUserId = "user123"; // À remplacer par l'ID utilisateur réel
    private ImageView backButton;
    private TextView noNotificationsText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.notifications);

        // Initialiser les vues
        initializeViews();
        
        // Initialiser la base de données
        dbHelper = new DBHelper(this);
        
        // Configurer le RecyclerView
        setupRecyclerView();
        
        // Charger les notifications
        loadNotifications();

        // Setup navigation buttons
        findViewById(R.id.navHome).setOnClickListener(v -> {
            Intent intent = new Intent(NotificationActivity.this, HomeActivity.class);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.navProfile).setOnClickListener(v -> {
            Intent intent = new Intent(NotificationActivity.this, ProfileActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
            finish();
        });
    }

    private void initializeViews() {
        backButton = findViewById(R.id.btnClose);
        noNotificationsText = findViewById(R.id.noNotificationsText);
        notificationRecyclerView = findViewById(R.id.notificationRecyclerView);

        backButton.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        notificationAdapter = new NotificationAdapter(new ArrayList<>(), this::showRecipeDetails);
        notificationRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        notificationRecyclerView.setAdapter(notificationAdapter);
    }

    private void loadNotifications() {
        String currentUserId = "user123";
        if (currentUserId == null) {
            Log.e(TAG, "ID utilisateur non trouvé");
            return;
        }

        List<NotificationItem> notifications = new ArrayList<>();
        DBHelper dbHelper = new DBHelper(this);

        try {
            // Obtenir la date d'aujourd'hui et d'hier
            Calendar calendar = Calendar.getInstance();
            Date aujourdhui = calendar.getTime();
            
            calendar.add(Calendar.DAY_OF_YEAR, -1);
            Date hier = calendar.getTime();

            // Récupérer les repas d'aujourd'hui et d'hier
            List<Repas> repasAujourdhui = dbHelper.getRepasParDate(currentUserId, aujourdhui);
            List<Repas> repasHier = dbHelper.getRepasParDate(currentUserId, hier);

            Log.d(TAG, "Nombre de repas trouvés pour aujourd'hui: " + repasAujourdhui.size());
            Log.d(TAG, "Nombre de repas trouvés pour hier: " + repasHier.size());

            // Créer les en-têtes avec des dates à minuit pour une meilleure cohérence
            Calendar calHier = Calendar.getInstance();
            calHier.setTime(hier);
            calHier.set(Calendar.HOUR_OF_DAY, 0);
            calHier.set(Calendar.MINUTE, 0);
            calHier.set(Calendar.SECOND, 0);
            calHier.set(Calendar.MILLISECOND, 0);
            Date dateHier = calHier.getTime();

            Calendar calAujourdhui = Calendar.getInstance();
            calAujourdhui.setTime(aujourdhui);
            calAujourdhui.set(Calendar.HOUR_OF_DAY, 0);
            calAujourdhui.set(Calendar.MINUTE, 0);
            calAujourdhui.set(Calendar.SECOND, 0);
            calAujourdhui.set(Calendar.MILLISECOND, 0);
            Date dateAujourdhui = calAujourdhui.getTime();

            // Ajouter l'en-tête "Hier" seulement s'il y a des repas
            if (!repasHier.isEmpty()) {
                notifications.add(new NotificationItem(-1, "Hier", "repas ajoutée hier", dateHier, true, null));
                for (Repas repas : repasHier) {
                    Date dateRepas = repas.getDateAjout() != null ? repas.getDateAjout() : dateHier;
                    notifications.add(new NotificationItem(
                        repas.getId(),
                        repas.getNom(),
                        "nouveau repas ajoutée de - "+repas.getTypeRepas(),
                        dateRepas,
                        false,
                        repas
                    ));
                }
            }

            // Ajouter l'en-tête "Aujourd'hui" et les repas
            notifications.add(new NotificationItem(-1, "Aujourd'hui", "repas ajoutée aujourd'hui", dateAujourdhui, true, null));
            for (Repas repas : repasAujourdhui) {
                Date dateRepas = repas.getDateAjout() != null ? repas.getDateAjout() : dateAujourdhui;
                notifications.add(new NotificationItem(
                    repas.getId(),
                    repas.getNom(),
                    "nouveau repas ajoutée de - "+repas.getTypeRepas(),
                    dateRepas,
                    false,
                    repas
                ));

                // Ajouter les rappels pour les repas d'aujourd'hui
                int[] notificationTime = getNotificationTimeForMealType(repas.getTypeRepas());
                if (notificationTime[0] != -1) {
                    Calendar now = Calendar.getInstance();
                    Calendar mealTime = Calendar.getInstance();
                    mealTime.set(Calendar.HOUR_OF_DAY, notificationTime[0]);
                    mealTime.set(Calendar.MINUTE, notificationTime[1]);

                    Log.d(TAG, "Vérification du temps pour " + repas.getNom() + ":");
                    Log.d(TAG, "Heure actuelle: " + now.get(Calendar.HOUR_OF_DAY) + ":" + now.get(Calendar.MINUTE));
                    Log.d(TAG, "Heure du repas: " + mealTime.get(Calendar.HOUR_OF_DAY) + ":" + mealTime.get(Calendar.MINUTE));

                    if (now.before(mealTime)) {
                        Log.d(TAG, "Ajout d'un rappel pour " + repas.getNom());
                        notifications.add(new NotificationItem(
                            repas.getId(),
                            "Rappel de repas",
                            "C'est bientôt l'heure de votre " + repas.getTypeRepas() + " : " + repas.getNom(),
                            mealTime.getTime(),
                            false,
                            repas
                        ));
                    } else {
                        Log.d(TAG, "Pas de rappel pour " + repas.getNom() + " car l'heure est déjà passée");
                    }
                }
            }

            // Mettre à jour l'adaptateur
            notificationAdapter.updateNotifications(notifications);
            Log.d(TAG, "Nombre total de notifications: " + notifications.size());

            // Afficher ou masquer le message "Aucune notification"
            if (notifications.isEmpty()) {
                noNotificationsText.setVisibility(View.VISIBLE);
                notificationRecyclerView.setVisibility(View.GONE);
            } else {
                noNotificationsText.setVisibility(View.GONE);
                notificationRecyclerView.setVisibility(View.VISIBLE);
            }

        } catch (Exception e) {
            Log.e(TAG, "Erreur lors du chargement des notifications", e);
        } finally {
            dbHelper.close();
        }
    }

    private int[] getNotificationTimeForMealType(String mealType) {
        switch (mealType.toLowerCase()) {
            case "breakfast":
                return new int[]{8, 0}; // 8:00 AM
            case "lunch":
                return new int[]{12, 0}; // 12:00 PM
            case "dinner":
                return new int[]{20, 40}; // 19:00 PM
            case "ramadan":
                return new int[]{16, 0}; // 16:00 PM
            default:
                return new int[]{-1, -1};
        }
    }

    private void showRecipeDetails(NotificationItem notification) {
        if (notification.getRepas() != null) {
            Repas repas = notification.getRepas();
            Intent intent = new Intent(this, RecipeActivity.class);
            intent.putExtra("RECIPE_ID", repas.getId());
            intent.putExtra("RECIPE_NAME", repas.getNom());
            intent.putExtra("RECIPE_DESCRIPTION", repas.getDescription());
            intent.putExtra("RECIPE_INGREDIENTS", repas.getIngredients());
            intent.putExtra("RECIPE_CALORIES", String.valueOf(repas.getCalories()));
            intent.putExtra("RECIPE_TYPE", repas.getTypeRepas());
            intent.putExtra("RECIPE_IMAGE", repas.getImage());
            intent.putExtra("RECIPE_VIDEO", repas.getVideo());
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotifications(); // Recharger les notifications quand l'activité reprend
    }
}