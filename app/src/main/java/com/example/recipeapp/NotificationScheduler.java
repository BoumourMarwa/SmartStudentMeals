package com.example.recipeapp;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.icu.util.Calendar;
import android.os.Build;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

public class NotificationScheduler {
    private static final String TAG = "NotificationScheduler";

    // Heures de notification pour chaque type de repas (format 24h)
    private static final int BREAKFAST_HOUR = 8;
    private static final int LUNCH_HOUR = 12;
    private static final int DINNER_HOUR = 20;
    private static final int RAMADAN_HOUR = 18; // Adapter selon le besoin

    /**
     * Planifie des notifications pour tous les repas d'un jour donné
     * @param context Le contexte de l'application
     * @param utilisateurId L'ID de l'utilisateur
     * @param jourSemaine Le jour de la semaine
     */
    public static void scheduleNotificationsForDay(Context context, String utilisateurId, String jourSemaine) {
        DBHelper dbHelper = new DBHelper(context);
        Map<String, Repas> repasJour = dbHelper.getRepasPlanifiesParJour(utilisateurId, jourSemaine);

        // Calculer la prochaine date correspondant à ce jour de la semaine
        Date nextDate = getNextDateForDayOfWeek(jourSemaine);

        // Planifier les notifications pour chaque type de repas trouvé
        for (Map.Entry<String, Repas> entry : repasJour.entrySet()) {
            String typeRepas = entry.getKey();
            Repas repas = entry.getValue();

            scheduleNotificationForMeal(context, repas, typeRepas, nextDate);
        }
    }

    /**
     * Planifie une notification pour un repas spécifique
     */
    private static void scheduleNotificationForMeal(Context context, Repas repas, String typeRepas, Date jourDate) {
        // Définir l'heure de notification selon le type de repas
        int heureNotification;
        switch (typeRepas) {
            case "breakfast":
                heureNotification = BREAKFAST_HOUR;
                break;
            case "lunch":
                heureNotification = LUNCH_HOUR;
                break;
            case "ramadan":
                heureNotification = RAMADAN_HOUR;
                break;
            case "dinner":
            default:
                heureNotification = DINNER_HOUR;
                break;
        }

        // Créer la date et l'heure de notification
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(jourDate);
        calendar.set(Calendar.HOUR_OF_DAY, heureNotification);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        // Si l'heure est déjà passée aujourd'hui, programmer pour le jour suivant
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 7); // Programmer pour la semaine prochaine
        }

        // Créer l'intent pour la notification
        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra("repas_id", repas.getId());
        intent.putExtra("repas_nom", repas.getNom());
        intent.putExtra("repas_type", typeRepas);

        // Créer un PendingIntent unique pour chaque notification
        int requestCode = repas.getId() + typeRepas.hashCode();
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Obtenir l'AlarmManager et programmer la notification
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent
                );
            } else {
                alarmManager.setExact(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent
                );
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Log.d(TAG, "Notification programmée pour " + repas.getNom() +
                    " (" + typeRepas + ") à " + sdf.format(calendar.getTime()));

            // Sauvegarder la notification dans la base de données
            saveNotificationToDB(context, repas, typeRepas, calendar.getTime(), repas.getUtilisateurId());
        }
    }

    /**
     * Sauvegarde la notification planifiée dans la base de données
     */
    private static void saveNotificationToDB(Context context, Repas repas, String typeRepas, Date dateNotif, String utilisateurId) {
        DBHelper dbHelper = new DBHelper(context);

        String titre = "Repas " + typeRepas + " prévu";
        String message = "N'oubliez pas de préparer votre " + typeRepas + " : " + repas.getNom();

        Notification notification = new Notification( titre,message, dateNotif,  utilisateurId);
        dbHelper.insertNotification(notification);
    }

    /**
     * Calcule la prochaine date correspondant à un jour de la semaine donné
     */
    private static Date getNextDateForDayOfWeek(String jourSemaine) {
        String[] joursFrancais = {"dimanche", "lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi"};
        int targetDayIndex = -1;

        // Trouver l'index du jour cible
        for (int i = 0; i < joursFrancais.length; i++) {
            if (joursFrancais[i].equalsIgnoreCase(jourSemaine)) {
                targetDayIndex = i + 1; // +1 car Calendar.DAY_OF_WEEK commence à 1 (dimanche)
                break;
            }
        }

        if (targetDayIndex == -1) {
            Log.e(TAG, "Jour de semaine invalide: " + jourSemaine);
            return new Date(); // Retourner aujourd'hui si le jour est invalide
        }

        // Calculer la prochaine occurrence de ce jour
        Calendar calendar = Calendar.getInstance();
        int currentDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);

        if (currentDayOfWeek == targetDayIndex) {
            // Si c'est le même jour, retourner aujourd'hui
            return calendar.getTime();
        } else {
            // Calculer le nombre de jours à ajouter
            int daysToAdd = (targetDayIndex - currentDayOfWeek + 7) % 7;
            calendar.add(Calendar.DAY_OF_YEAR, daysToAdd);
            return calendar.getTime();
        }
    }
}