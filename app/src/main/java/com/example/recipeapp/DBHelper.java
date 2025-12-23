package com.example.recipeapp;

import static android.content.ContentValues.TAG;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DBHelper extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "RepasApp.db";
    public static final int DATABASE_VERSION = 1;

    // Noms des tables
    public static final String TABLE_REPAS = "Repas";
    public static final String TABLE_UTILISATEUR = "Utilisateur";
    public static final String TABLE_MENU = "Menu";
    public static final String TABLE_REPAS_MENU = "Repas_Menu";
    public static final String TABLE_RECOMMANDATION = "Recommandation";
    public static final String TABLE_NOTIFICATION = "Notification";

    // Colonnes de la table Repas
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NOM = "nom";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_TYPE_REPAS = "typeRepas";
    public static final String COLUMN_INGREDIENTS = "ingredients";
    public static final String COLUMN_CALORIES = "calories";
    public static final String COLUMN_IMAGE = "image";
    public static final String COLUMN_VIDEO = "video";
    public static final String COLUMN_DATE_AJOUT = "dateAjout";
    public static final String COLUMN_USER_ID = "utilisateurId";
    public static final String COLUMN_SOURCE = "source";
    public static final String COLUMN_EXTERNAL_ID = "externalId";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Création de la table Utilisateur
        String createUtilisateurTable = "CREATE TABLE Utilisateur (" +
                "id TEXT PRIMARY KEY, " +
                "nom TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, " +
                "motDePasse TEXT , " +
                "photoUrl TEXT, " +
                "dateInscription DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "tokenFCM TEXT);";
        db.execSQL(createUtilisateurTable);
        // Création de la table Repas
        String createRepasTable = "CREATE TABLE Repas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nom TEXT NOT NULL, " +
                "description TEXT, " +
                "typeRepas TEXT NOT NULL, " +
                "ingredients TEXT, " +
                "calories INTEGER, " +
                "image TEXT, " +
                "video TEXT, " +
                "dateAjout DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "utilisateurId TEXT, " +
                "source TEXT DEFAULT 'local', " +
                "externalId INTEGER, " +
                "FOREIGN KEY(utilisateurId) REFERENCES Utilisateur(id) ON DELETE SET NULL);";


        db.execSQL(createRepasTable);
        // Création de la table Menu
        String createMenuTable = "CREATE TABLE Menu (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "jourSemaine TEXT NOT NULL, " +
                "utilisateurId TEXT, " +
                "FOREIGN KEY(utilisateurId) REFERENCES Utilisateur(id) ON DELETE CASCADE);";

        db.execSQL(createMenuTable);
        // Création de la table Repas_Menu (association entre Repas et Menu)
        String createRepasMenuTable = "CREATE TABLE Repas_Menu (" +
                "menuId INTEGER, " +
                "repasId INTEGER, " +
                "PRIMARY KEY(menuId, repasId), " +
                "FOREIGN KEY(menuId) REFERENCES Menu(id), " +
                "FOREIGN KEY(repasId) REFERENCES Repas(id));";

        db.execSQL(createRepasMenuTable);
        // Création de la table Recommandation
        String createRecommandationTable = "CREATE TABLE Recommandation (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "repasId INTEGER, " +
                "utilisateurId TEXT, " +
                "rating INTEGER, " +
                "commentaire TEXT, " +
                "dateRecommendation DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(repasId) REFERENCES Repas(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(utilisateurId) REFERENCES Utilisateur(id) ON DELETE SET NULL);";



        db.execSQL(createRecommandationTable);
        // Création de la table Notification
        String createNotificationTable = "CREATE TABLE Notification (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "titre TEXT NOT NULL, " +
                "message TEXT NOT NULL, " +
                "dateEnvoi DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "utilisateurId TEXT, " +
                "FOREIGN KEY(utilisateurId) REFERENCES Utilisateur(id) ON DELETE CASCADE);";



        db.execSQL(createNotificationTable);
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Supprimer les anciennes tables si elles existent
        db.execSQL("DROP TABLE IF EXISTS Utilisateur");
        db.execSQL("DROP TABLE IF EXISTS Repas");
        db.execSQL("DROP TABLE IF EXISTS Menu");
        db.execSQL("DROP TABLE IF EXISTS Repas_Menu");
        db.execSQL("DROP TABLE IF EXISTS Recommandation");
        db.execSQL("DROP TABLE IF EXISTS Notification");

        // Recréer les tables avec le nouveau schéma
        onCreate(db);
    }
    //***********************INSERT************************
    // Méthode pour insérer un Utilisateur
    public boolean insertUtilisateur(Utilisateur utilisateur) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("id", utilisateur.getId());
        contentValues.put("nom", utilisateur.getNom());
        contentValues.put("email", utilisateur.getEmail());
        contentValues.put("motDePasse", utilisateur.getMotDePasse());
        contentValues.put("photoUrl", utilisateur.getPhotoUrl());
        contentValues.put("tokenFCM", utilisateur.getTokenFCM());

        long result = db.insert("Utilisateur", null, contentValues);
        db.close();
        return result != -1;
    }
    // Méthode pour insérer un Repas
    public long insertRepasWithDb(Repas repas, SQLiteDatabase db) {
        ContentValues values = new ContentValues();
        values.put("nom", repas.getNom());
        values.put("description", repas.getDescription());
        values.put("typeRepas", repas.getTypeRepas());
        values.put("ingredients", repas.getIngredients());
        values.put("calories", repas.getCalories());
        values.put("image", repas.getImage());
        values.put("video", repas.getVideo());
        values.put("utilisateurId", repas.getUtilisateurId());
        values.put("source", repas.getSource());
        values.put("externalId", repas.getExternalId());

        // Insérer et retourner l'ID généré
        return db.insert("Repas", null, values);
    }
    public boolean insertRepas(Repas repas) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("nom", repas.getNom());
        contentValues.put("description", repas.getDescription());
        contentValues.put("typeRepas", repas.getTypeRepas());
        contentValues.put("ingredients", repas.getIngredients());
        contentValues.put("calories", repas.getCalories());
        contentValues.put("image", repas.getImage());
        contentValues.put("video", repas.getVideo());
        contentValues.put("utilisateurId", repas.getUtilisateurId());
        contentValues.put("source", repas.getSource());
        contentValues.put("externalId", repas.getExternalId());

        long result = db.insert("Repas", null, contentValues);
        db.close();
        return result != -1;
    }
    // Méthode pour insérer un Menu
    public boolean insertMenu(Menu menu) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("jourSemaine", menu.getJourSemaine());
        contentValues.put("utilisateurId", menu.getUtilisateurId());

        long result = db.insert("Menu", null, contentValues);
        db.close();
        return result != -1;
    }
    // Méthode pour insérer un Repas_Menu (association entre Repas et Menu)
    public boolean insertRepasMenu(RepasMenu repasMenu) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("menuId", repasMenu.getMenuId());
        contentValues.put("repasId", repasMenu.getRepasId());

        long result = db.insert("Repas_Menu", null, contentValues);
        db.close();
        return result != -1;
    }
    // Méthode pour insérer une Recommandation
    public boolean insertRecommandation(Recommandation recommandation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("repasId", recommandation.getRepasId());
        contentValues.put("utilisateurId", recommandation.getUtilisateurId());
        contentValues.put("rating", recommandation.getRating());
        contentValues.put("commentaire", recommandation.getCommentaire());

        long result = db.insert("Recommandation", null, contentValues);
        db.close();
        return result != -1;
    }
    // Méthode pour insérer une Notification
    public boolean insertNotification(Notification notification) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("titre", notification.getTitre());
        contentValues.put("message", notification.getMessage());
        contentValues.put("utilisateurId", notification.getUtilisateurId());

        long result = db.insert("Notification", null, contentValues);
        db.close();
        return result != -1;
    }
    //***********************UPDATE************************
    // Méthode pour modifier un Utilisateur
    public boolean updateUtilisateur(Utilisateur utilisateur) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("nom", utilisateur.getNom());
        contentValues.put("email", utilisateur.getEmail());
        contentValues.put("motDePasse", utilisateur.getMotDePasse());
        contentValues.put("photoUrl", utilisateur.getPhotoUrl());
        contentValues.put("tokenFCM", utilisateur.getTokenFCM());

        int result = db.update("Utilisateur", contentValues, "id = ?", new String[]{utilisateur.getId()});
        db.close();
        return result > 0;
    }
    // Méthode pour modifier un Repas
    public boolean updateRepas(Repas repas) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("nom", repas.getNom());
        contentValues.put("description", repas.getDescription());
        contentValues.put("typeRepas", repas.getTypeRepas());
        contentValues.put("ingredients", repas.getIngredients());
        contentValues.put("calories", repas.getCalories());
        contentValues.put("image", repas.getImage());
        contentValues.put("video", repas.getVideo());
        contentValues.put("utilisateurId", repas.getUtilisateurId());
        contentValues.put("source", repas.getSource());
        contentValues.put("externalId", repas.getExternalId());

        int result = db.update("Repas", contentValues, "id = ?", new String[]{String.valueOf(repas.getId())});
        db.close();
        return result > 0;
    }
    // Méthode pour modifier un Menu
    public boolean updateMenu(Menu menu) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("jourSemaine", menu.getJourSemaine());
        contentValues.put("utilisateurId", menu.getUtilisateurId());

        int result = db.update("Menu", contentValues, "id = ?", new String[]{String.valueOf(menu.getId())});
        db.close();
        return result > 0;
    }
    // Méthode pour modifier un RepasMenu
    public boolean updateRepasMenu(RepasMenu repasMenu, int oldMenuId, int oldRepasId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("menuId", repasMenu.getMenuId());
        contentValues.put("repasId", repasMenu.getRepasId());

        int result = db.update("Repas_Menu", contentValues,
                "menuId = ? AND repasId = ?",
                new String[]{String.valueOf(oldMenuId), String.valueOf(oldRepasId)}
        );
        db.close();
        return result > 0;
    }
    // Méthode pour modifier une recommandation
    public boolean updateRecommandation(Recommandation recommandation) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("rating", recommandation.getRating());
        contentValues.put("commentaire", recommandation.getCommentaire());

        int result = db.update("Recommandation", contentValues, "id = ?", new String[]{String.valueOf(recommandation.getId())});
        db.close();
        return result > 0;
    }
    public boolean updateRecommandation1(Recommandation recommandation) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Vérifie si la recommandation existe déjà
        Cursor cursor = db.rawQuery(
                "SELECT id FROM Recommandation WHERE repasId = ? AND utilisateurId = ?",
                new String[]{String.valueOf(recommandation.getRepasId()), recommandation.getUtilisateurId()}
        );

        ContentValues values = new ContentValues();
        values.put("repasId", recommandation.getRepasId());
        values.put("utilisateurId", recommandation.getUtilisateurId());
        values.put("rating", recommandation.getRating());
        values.put("commentaire", recommandation.getCommentaire());
        values.put("dateRecommendation", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));

        long result;

        if (cursor.moveToFirst()) {
            // Mise à jour
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            result = db.update("Recommandation", values, "id = ?", new String[]{String.valueOf(id)});
        } else {
            // Insertion
            result = db.insert("Recommandation", null, values);
        }

        cursor.close();
        return result != -1;
    }

    // Méthode pour modifier une notification
    public boolean updateNotification(Notification notification) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put("titre", notification.getTitre());
        contentValues.put("message", notification.getMessage());
        contentValues.put("utilisateurId", notification.getUtilisateurId());

        int result = db.update("Notification", contentValues, "id = ?", new String[]{String.valueOf(notification.getId())});
        db.close();
        return result > 0;
    }
    //********************DELETE**********************
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    // Méthode pour supprimer un utilisateur
    public boolean deleteUtilisateur(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete("Utilisateur", "id = ?", new String[]{id});
        db.close();
        return result > 0;
    }
    // Méthode pour supprimer un repas
    public boolean deleteRepas(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete("Repas", "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }
    // Méthode pour supprimer un menu
    public boolean deleteMenu(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete("Menu", "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }
    // Méthode pour supprimer un Repas_Menu
    public boolean deleteRepasMenu(int menuId, int repasId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete("Repas_Menu", "menuId = ? AND repasId = ?",
                new String[]{String.valueOf(menuId), String.valueOf(repasId)});
        db.close();
        return result > 0;
    }

    // Méthode pour supprimer une recommandation
    public boolean deleteRecommandation(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete("Recommandation", "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }
    // Méthode pour supprimer une notification
    public boolean deleteNotification(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete("Notification", "id = ?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }
    //********************GET_DATA**********************
    public Cursor getDataUtilisateurs() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM Utilisateur", null);
    }
    public Cursor getDataRepasByUtilisateurId(String utilisateurId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM Repas WHERE utilisateurId = ?", new String[]{utilisateurId});
    }
    public Cursor getDataRecommandationsAvecRepas() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT R.id, R.rating, R.commentaire, R.dateRecommendation, Re.nom AS nomRepas " +
                "FROM Recommandation R " +
                "LEFT JOIN Repas Re ON R.repasId = Re.id";
        return db.rawQuery(query, null);
    }

    // Add this debugging method to your DBHelper class
    public void debugMenuData(String userId, String dayOfWeek) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Check if the menu exists
        Cursor menuCursor = db.rawQuery(
                "SELECT * FROM Menu WHERE utilisateurId = ? AND jourSemaine = ?",
                new String[]{userId, dayOfWeek}
        );

        Log.d("DBHelper", "Checking for menus: userId=" + userId + ", day=" + dayOfWeek);
        Log.d("DBHelper", "Found " + menuCursor.getCount() + " matching menus");

        if (menuCursor.moveToFirst()) {
            do {
                int menuId = menuCursor.getInt(menuCursor.getColumnIndexOrThrow("id"));
                Log.d("DBHelper", "Menu found: ID=" + menuId);

                // Check for Repas_Menu entries
                Cursor repasMenuCursor = db.rawQuery(
                        "SELECT * FROM Repas_Menu WHERE menuId = ?",
                        new String[]{String.valueOf(menuId)}
                );

                Log.d("DBHelper", "Found " + repasMenuCursor.getCount() + " repas linked to this menu");

                if (repasMenuCursor.moveToFirst()) {
                    do {
                        int repasId = repasMenuCursor.getInt(repasMenuCursor.getColumnIndexOrThrow("repasId"));
                        Log.d("DBHelper", "RepasMenu link found: repasId=" + repasId);

                        // Check if the Repas exists
                        Cursor repasCursor = db.rawQuery(
                                "SELECT * FROM Repas WHERE id = ?",
                                new String[]{String.valueOf(repasId)}
                        );

                        if (repasCursor.moveToFirst()) {
                            String nom = repasCursor.getString(repasCursor.getColumnIndexOrThrow("nom"));
                            String type = repasCursor.getString(repasCursor.getColumnIndexOrThrow("typeRepas"));
                            Log.d("DBHelper", "Repas found: ID=" + repasId + ", nom=" + nom + ", type=" + type);
                        } else {
                            Log.d("DBHelper", "Repas with ID=" + repasId + " not found! (data integrity issue)");
                        }
                        repasCursor.close();

                    } while (repasMenuCursor.moveToNext());
                }
                repasMenuCursor.close();

            } while (menuCursor.moveToNext());
        }
        menuCursor.close();
    }

    // Vérifier si le repas est déjà dans le menu
    public boolean repasExisteDansMenu(int menuId, int repasId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Repas_Menu WHERE menuId = ? AND repasId = ?",
                new String[]{String.valueOf(menuId), String.valueOf(repasId)});
        boolean existe = cursor.moveToFirst();
        cursor.close();
        return existe;
    }


    // Implémentation suggérée pour DBHelper
    public void cleanMenuTables() {
        SQLiteDatabase db = null;
        try {
            // Obtenir la base de données en mode écriture
            db = getWritableDatabase(); // ou your_dbHelper.getWritableDatabase();

            // Commencer une transaction pour garantir la cohérence
            db.beginTransaction();

            // Supprimer toutes les données des tables
            db.execSQL("DELETE FROM repas_menu");
            db.execSQL("DELETE FROM menu");

            // Si vous souhaitez réinitialiser les compteurs auto-incréments
            db.execSQL("DELETE FROM sqlite_sequence WHERE name='repas_menu'");
            db.execSQL("DELETE FROM sqlite_sequence WHERE name='menu'");

            // Marquer la transaction comme réussie
            db.setTransactionSuccessful();

            Log.d("Database", "Tables menu et repas_menu nettoyées avec succès");
        } catch (Exception e) {
            Log.e("Database", "Erreur lors du nettoyage des tables: " + e.getMessage());
        } finally {
            // Terminer la transaction dans tous les cas
            if (db != null && db.inTransaction()) {
                db.endTransaction();
            }
        }
    }
    public Map<String, Repas> getLatestMealsForDay(String utilisateurId, String jourSemaine) {

        Map<String, Repas> meals = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Types de repas à rechercher
        String[] mealTypes = {"breakfast", "lunch", "dinner", "ramadan"};

        try {
            // D'abord, trouver le menu pour ce jour et cet utilisateur
            String menuQuery = "SELECT id FROM Menu WHERE jourSemaine = ? AND utilisateurId = ?";
            Cursor menuCursor = db.rawQuery(menuQuery, new String[]{jourSemaine, utilisateurId});

            if (menuCursor != null && menuCursor.moveToFirst()) {
                int menuId = menuCursor.getInt(menuCursor.getColumnIndexOrThrow("id"));
                menuCursor.close();

                Log.d(TAG, "===================Menu found: " + menuId + " for day: " + jourSemaine);

                // Requête optimisée: Récupérer tous les repas pour ce menu en une seule requête
                String repasQuery = "SELECT r.* FROM Repas r " +
                        "JOIN Repas_Menu rm ON r.id = rm.repasId " +
                        "WHERE rm.menuId = ?";

                Cursor repasCursor = db.rawQuery(repasQuery, new String[]{String.valueOf(menuId)});
                Log.d(TAG, "************************** Repas cursor: " + repasCursor+ "count: " + repasCursor.getCount());

                if (repasCursor != null && repasCursor.getCount() > 0) {
                    while (repasCursor.moveToNext()) {
                        // Récupérer les informations du repas
                        int id = repasCursor.getInt(repasCursor.getColumnIndexOrThrow("id"));
                        String nom = repasCursor.getString(repasCursor.getColumnIndexOrThrow("nom"));
                        String description = repasCursor.getString(repasCursor.getColumnIndexOrThrow("description"));
                        String typeRepas = repasCursor.getString(repasCursor.getColumnIndexOrThrow("typeRepas"));
                        String ingredients = repasCursor.getString(repasCursor.getColumnIndexOrThrow("ingredients"));
                        String calories = repasCursor.getString(repasCursor.getColumnIndexOrThrow("calories"));
                        String image = repasCursor.getString(repasCursor.getColumnIndexOrThrow("image"));
                        String video = repasCursor.getString(repasCursor.getColumnIndexOrThrow("video"));

                        // Créer l'objet Repas avec les informations récupérées
                        Repas repas = new Repas(id, nom, description, typeRepas, ingredients, calories, image, video, utilisateurId);

                        Log.d(TAG, "!!!!!!!!!!!!!!!!!!!!!!!Repas trouvé: " + nom + " | ID: " + id + " | Type: " + typeRepas + " | Calories: " + calories);
                        // Ajouter ce repas à la map si c'est un type que nous recherchons
                        if (Arrays.asList(mealTypes).contains(typeRepas)) {

                            meals.put(typeRepas, repas);
                            Log.d(TAG, "RRRRRRRRRRRRRRRRRRRRRRRRepas trouvé: " + nom + " | ID: " + id + " | Type: " + typeRepas);
                        }
                    }
                    repasCursor.close();
                } else {
                    Log.d(TAG, "No meals found for menu: " + menuId);
                }

                // Si certains types de repas n'ont pas été trouvés dans le menu, rechercher les plus récents

            } else {
                // Si aucun menu n'existe pour ce jour, chercher les repas récents par type
                Log.d(TAG, "No menu found for day: " + jourSemaine + " and user: " + utilisateurId);

            }

            if (menuCursor != null && !menuCursor.isClosed()) {
                menuCursor.close();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading meals: " + e.getMessage(), e);
        }

        Log.d(TAG,"mmmmmmmmmmmeals"+meals.size());
        return meals;
    }

    /**
     * Trouve le repas le plus récent pour un type spécifique et l'ajoute à la map
     */
    private void findLatestMealByType(String utilisateurId, String mealType, Map<String, Repas> meals) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM Repas WHERE utilisateurId = ? AND typeRepas = ? ORDER BY id DESC LIMIT 1";
        Cursor cursor = db.rawQuery(query, new String[]{utilisateurId, mealType});

        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String nom = cursor.getString(cursor.getColumnIndexOrThrow("nom"));
            String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
            String ingredients = cursor.getString(cursor.getColumnIndexOrThrow("ingredients"));
            String calories = cursor.getString(cursor.getColumnIndexOrThrow("calories"));
            String image = cursor.getString(cursor.getColumnIndexOrThrow("image"));
            String video = cursor.getString(cursor.getColumnIndexOrThrow("video"));

            Repas repas = new Repas(id, nom, description, mealType, ingredients, calories, image, video, utilisateurId);
            meals.put(mealType, repas);

            Log.d(TAG, "Latest meal found for type " + mealType + ": " + nom);
        } else {
            Log.d(TAG, "No latest meal found for type: " + mealType);
        }

        if (cursor != null) {
            cursor.close();
        }
    }
    // Méthode pour convertir le type de repas en clé standard
    private String convertTypeToMealKey(String typeRepas) {
        if (typeRepas == null) return "dinner";

        String type = typeRepas.toLowerCase();
        if (type.contains("petit") || type.contains("petit-déjeuner") || type.contains("breakfast")) {
            Log.d(TAG, "Type is breakfast: " + type);
            return "breakfast";
        }else if (type.contains("déjeuner") || type.contains("dejeuner") || type.contains("lunch")) {
            Log.d(TAG, "Type is lunch: " + type);
            return "lunch";
        } else if (type.contains("dîner") || type.contains("diner") || type.contains("dinner")) {
            Log.d(TAG, "Type is dinner: " + type);
            return "dinner";
        } else if (type.contains("ramadan")|| type.contains("iftar")) {
            Log.d(TAG, "Type is ramadan: " + type);
            return "ramadan";
        }

        Log.d(TAG, "Unknown type: " + typeRepas);
        // Si le type n'est pas reconnu, essayer de déterminer d'après d'autres critères
        // comme la plage horaire ou le contenu du repas
        return "dinner"; // Par défaut
    }

    public String getDay(int menuId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String jourSemaine = null;

        Cursor cursor = db.rawQuery("SELECT jourSemaine FROM Menu WHERE id = ?",
                new String[]{String.valueOf(menuId)});

        if (cursor.moveToFirst()) {
            jourSemaine = cursor.getString(cursor.getColumnIndexOrThrow("jourSemaine"));
        }

        cursor.close();
        return jourSemaine;
    }

    // Ajouter cette méthode pour récupérer tous les ID de menus pour un utilisateur et un jour
    public List<Integer> getAllMenuIdsForUserAndDay(String utilisateurId, String jourSemaine) {
        List<Integer> menuIds = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Normaliser la casse du jour de la semaine pour la comparaison
        String jourLower = jourSemaine.toLowerCase();

        Log.d(TAG, "Checking for menus: userId=" + utilisateurId + ", day=" + jourLower);

        String query = "SELECT id FROM Menu WHERE utilisateurId = ? AND LOWER(jourSemaine) = ?";
        Cursor cursor = db.rawQuery(query, new String[]{utilisateurId, jourLower});

        int count = cursor.getCount();
        Log.d(TAG, "Found " + count + " matching menus");

        if (cursor.moveToFirst()) {
            do {
                int menuId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                menuIds.add(menuId);
                Log.d(TAG, "Menu found: ID=" + menuId);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return menuIds;
    }

    // Modifier la méthode existante pour utiliser la normalisation de la casse
    public int getMenuIdForUserAndDay(String utilisateurId, String jourSemaine) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Normaliser la casse du jour de la semaine pour la comparaison
        String jourLower = jourSemaine.toLowerCase();

        String query = "SELECT id FROM Menu WHERE utilisateurId = ? AND LOWER(jourSemaine) = ? LIMIT 1";
        Cursor cursor = db.rawQuery(query, new String[]{utilisateurId, jourLower});

        int menuId = -1;
        if (cursor.moveToFirst()) {
            menuId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
        }

        cursor.close();
        return menuId;
    }



    public float getMoyenneRatingParRepas(int repasId) {
        SQLiteDatabase db = getReadableDatabase();
        float moyenne = 0;

        Cursor cursor = db.rawQuery(
                "SELECT AVG(rating) FROM Recommandation WHERE repasId = ?",
                new String[]{String.valueOf(repasId)}
        );

        if (cursor != null && cursor.moveToFirst()) {
            moyenne = cursor.isNull(0) ? 0 : (float) cursor.getDouble(0);  // Gérer les cas sans résultats
            cursor.close();
        }

        db.close();
        return moyenne;
    }


    // Si vous ne pouvez pas modifier la structure de la base de données,
// voici une solution alternative qui fonctionne avec votre format de date existant

    public List<Repas> getRecettesRecentesParDate(String utilisateurId) {
        List<Repas> recettes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            // Obtenir les dates formatées pour les recherches
            SimpleDateFormat dbFormat = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.US);
            SimpleDateFormat displayFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

            // Obtenir la date d'aujourd'hui
            Date today = new Date();
            Calendar cal = Calendar.getInstance();
            cal.setTime(today);
            cal.add(Calendar.DAY_OF_YEAR, -1);
            Date yesterday = cal.getTime();

            // Format pour le log
            String todayStr = displayFormat.format(today);
            String yesterdayStr = displayFormat.format(yesterday);
            Log.d(TAG, "Recherche des recettes pour: aujourd'hui(" + todayStr + ") et hier(" + yesterdayStr + ")");

            // Récupérer toutes les recettes de l'utilisateur
            String query = "SELECT * FROM Repas WHERE utilisateurId = ? ORDER BY id DESC";
            Cursor cursor = db.rawQuery(query, new String[]{utilisateurId});

            Log.d(TAG, "Total recettes trouvées pour l'utilisateur: " + cursor.getCount());

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                    String nom = cursor.getString(cursor.getColumnIndexOrThrow("nom"));
                    String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                    String typeRepas = cursor.getString(cursor.getColumnIndexOrThrow("typeRepas"));
                    String ingredients = cursor.getString(cursor.getColumnIndexOrThrow("ingredients"));
                    String calories = cursor.getString(cursor.getColumnIndexOrThrow("calories"));
                    String image = cursor.getString(cursor.getColumnIndexOrThrow("image"));
                    String video = cursor.getString(cursor.getColumnIndexOrThrow("video"));
                    String dateAjoutStr = cursor.getString(cursor.getColumnIndexOrThrow("dateAjout"));
                    String source = cursor.getString(cursor.getColumnIndexOrThrow("source"));
                    int externalId = cursor.getInt(cursor.getColumnIndexOrThrow("externalId"));

                    // Afficher la date brute pour débogage
                    Log.d(TAG, "Date brute de la BD pour " + nom + ": " + dateAjoutStr);

                    // Tenter de parser la date avec différents formats si nécessaire
                    try {
                        Date dateAjout = null;
                        if (dateAjoutStr != null && !dateAjoutStr.isEmpty()) {
                            try {
                                // Essayer le format standard de la base de données
                                dateAjout = dbFormat.parse(dateAjoutStr);
                            } catch (ParseException e) {
                                // Si le premier format échoue, essayer d'autres formats possibles
                                Log.w(TAG, "Premier format de parsing échoué, essai d'alternatives");
                                SimpleDateFormat altFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                                try {
                                    dateAjout = altFormat.parse(dateAjoutStr);
                                } catch (ParseException e2) {
                                    Log.e(TAG, "Tous les formats de parsing ont échoué pour: " + dateAjoutStr, e2);
                                    // En cas d'échec, utiliser la date actuelle comme fallback
                                    dateAjout = new Date();
                                }
                            }

                            // Normaliser les dates pour comparer seulement les jours sans l'heure
                            Calendar calendarDate = Calendar.getInstance();
                            calendarDate.setTime(dateAjout);
                            calendarDate.set(Calendar.HOUR_OF_DAY, 0);
                            calendarDate.set(Calendar.MINUTE, 0);
                            calendarDate.set(Calendar.SECOND, 0);
                            calendarDate.set(Calendar.MILLISECOND, 0);
                            Date normalizedDate = calendarDate.getTime();

                            Calendar calendarToday = Calendar.getInstance();
                            calendarToday.setTime(today);
                            calendarToday.set(Calendar.HOUR_OF_DAY, 0);
                            calendarToday.set(Calendar.MINUTE, 0);
                            calendarToday.set(Calendar.SECOND, 0);
                            calendarToday.set(Calendar.MILLISECOND, 0);
                            Date normalizedToday = calendarToday.getTime();

                            Calendar calendarYesterday = Calendar.getInstance();
                            calendarYesterday.setTime(yesterday);
                            calendarYesterday.set(Calendar.HOUR_OF_DAY, 0);
                            calendarYesterday.set(Calendar.MINUTE, 0);
                            calendarYesterday.set(Calendar.SECOND, 0);
                            calendarYesterday.set(Calendar.MILLISECOND, 0);
                            Date normalizedYesterday = calendarYesterday.getTime();

                            // Comparer les dates normalisées
                            if (normalizedDate.equals(normalizedToday) || normalizedDate.equals(normalizedYesterday)) {
                                // Créer l'objet Repas avec toutes les informations
                                Repas repas = new Repas(id, nom, description, typeRepas, ingredients, calories,
                                        image, video, utilisateurId);

                                // Définir les champs supplémentaires
                                repas.setDateAjout(dateAjout);
                                repas.setSource(source);
                                repas.setExternalId(externalId);

                                recettes.add(repas);
                                Log.d(TAG, "Recette récente trouvée: " + nom + " | ID: " + id + " | Date: " + dateAjoutStr);
                            } else {
                                // Pour le débogage, montrer pourquoi cette recette n'a pas été incluse
                                Log.d(TAG, "Recette non incluse car pas d'aujourd'hui/hier: " + nom +
                                        " | Date normalisée: " + displayFormat.format(normalizedDate) +
                                        " | Aujourd'hui: " + displayFormat.format(normalizedToday) +
                                        " | Hier: " + displayFormat.format(normalizedYesterday));
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Erreur générale lors du traitement de la date: " + dateAjoutStr, e);
                    }
                } while (cursor.moveToNext());
                cursor.close();
            }
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de la récupération des recettes récentes", e);
        } finally {
            db.close();
        }

        Log.d(TAG, "Nombre total de recettes récentes trouvées: " + recettes.size());
        return recettes;
    }



    /**
     * Récupère les repas planifiés pour un jour spécifique de la semaine pour un utilisateur
     * @param utilisateurId L'ID de l'utilisateur
     * @param jourSemaine Le jour de la semaine (ex: "lundi", "mardi", etc.)
     * @return Map avec le type de repas comme clé et l'objet Repas comme valeur
     */
    public Map<String, Repas> getRepasPlanifiesParJour(String utilisateurId, String jourSemaine) {
        Map<String, Repas> repasParType = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Requête pour obtenir le menu du jour
        String menuQuery = "SELECT id FROM Menu WHERE utilisateurId = ? AND LOWER(jourSemaine) = ? LIMIT 1";
        Cursor menuCursor = db.rawQuery(menuQuery, new String[]{utilisateurId, jourSemaine.toLowerCase()});

        if (menuCursor.moveToFirst()) {
            int menuId = menuCursor.getInt(menuCursor.getColumnIndexOrThrow("id"));
            menuCursor.close();

            // Requête pour obtenir les repas associés à ce menu
            String repasQuery = "SELECT r.* FROM Repas r " +
                    "JOIN Repas_Menu rm ON r.id = rm.repasId " +
                    "WHERE rm.menuId = ?";

            Cursor repasCursor = db.rawQuery(repasQuery, new String[]{String.valueOf(menuId)});

            if (repasCursor.moveToFirst()) {
                do {
                    int id = repasCursor.getInt(repasCursor.getColumnIndexOrThrow("id"));
                    String nom = repasCursor.getString(repasCursor.getColumnIndexOrThrow("nom"));
                    String description = repasCursor.getString(repasCursor.getColumnIndexOrThrow("description"));
                    String typeRepas = repasCursor.getString(repasCursor.getColumnIndexOrThrow("typeRepas"));
                    String ingredients = repasCursor.getString(repasCursor.getColumnIndexOrThrow("ingredients"));
                    String calories = repasCursor.getString(repasCursor.getColumnIndexOrThrow("calories"));
                    String image = repasCursor.getString(repasCursor.getColumnIndexOrThrow("image"));
                    String video = repasCursor.getString(repasCursor.getColumnIndexOrThrow("video"));

                    Repas repas = new Repas(id, nom, description, typeRepas, ingredients, calories,
                            image, video, utilisateurId);

                    // Normaliser le type de repas pour la map
                    String typeStandard = normaliserTypeRepas(typeRepas);
                    repasParType.put(typeStandard, repas);

                    Log.d(TAG, "Repas trouvé pour " + jourSemaine + ": " + nom + " | Type: " + typeStandard);

                } while (repasCursor.moveToNext());
            }
            repasCursor.close();
        } else {
            Log.d(TAG, "Aucun menu trouvé pour le jour: " + jourSemaine);
        }

        db.close();
        // Ajoutez également un log pour vérifier toutes les recettes dans la table
        // Ceci est temporaire, juste pour le débogage
        try {
            SQLiteDatabase dbDebug = this.getReadableDatabase();
            Cursor debugCursor = dbDebug.rawQuery("SELECT * FROM Repas", null);
            Log.d(TAG, "Total de recettes dans la base de données: " + debugCursor.getCount());

            if (debugCursor != null && debugCursor.moveToFirst()) {
                do {
                    int id = debugCursor.getInt(debugCursor.getColumnIndexOrThrow("id"));
                    String nom = debugCursor.getString(debugCursor.getColumnIndexOrThrow("nom"));
                    String userId = debugCursor.getString(debugCursor.getColumnIndexOrThrow("utilisateurId"));
                    String dateAjoutStr = debugCursor.getString(debugCursor.getColumnIndexOrThrow("dateAjout"));

                    Log.d(TAG, "Recette en DB: " + id + " | " + nom + " | utilisateurId: [" + userId + "] | Date: " + dateAjoutStr);
                } while (debugCursor.moveToNext());
                debugCursor.close();
            }
            dbDebug.close();
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors du débogage", e);
        }
        return repasParType;

    }
    // Ajoutez cette méthode à votre DBHelper pour vérifier la structure de la base de données
    public void verifyDatabaseStructure() {
        SQLiteDatabase db = this.getReadableDatabase();
        try {
            // Vérifier les tables existantes
            Cursor cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null);

            Log.d(TAG, "Tables dans la base de données:");
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String tableName = cursor.getString(0);
                    Log.d(TAG, "Table: " + tableName);

                    // Pour chaque table, afficher sa structure
                    if (!tableName.equals("android_metadata") && !tableName.equals("sqlite_sequence")) {
                        Cursor columnsInfo = db.rawQuery("PRAGMA table_info(" + tableName + ")", null);
                        Log.d(TAG, "  Colonnes pour " + tableName + ":");

                        if (columnsInfo != null && columnsInfo.moveToFirst()) {
                            do {
                                String colName = columnsInfo.getString(columnsInfo.getColumnIndexOrThrow("name"));
                                String colType = columnsInfo.getString(columnsInfo.getColumnIndexOrThrow("type"));
                                int notNull = columnsInfo.getInt(columnsInfo.getColumnIndexOrThrow("notnull"));
                                String defaultValue = columnsInfo.getString(columnsInfo.getColumnIndexOrThrow("dflt_value"));
                                int pk = columnsInfo.getInt(columnsInfo.getColumnIndexOrThrow("pk"));

                                Log.d(TAG, "    " + colName + " (" + colType +
                                        "), NotNull=" + notNull +
                                        ", Default=" + defaultValue +
                                        ", PK=" + pk);
                            } while (columnsInfo.moveToNext());
                            columnsInfo.close();
                        }
                    }
                } while (cursor.moveToNext());
                cursor.close();
            }

            // Vérifier les données de la table Utilisateurs
            Cursor userCursor = db.rawQuery("SELECT id, nom FROM Utilisateur", null);
            Log.d(TAG, "Nombre d'utilisateurs dans la base: " + (userCursor != null ? userCursor.getCount() : 0));

            if (userCursor != null && userCursor.moveToFirst()) {
                do {
                    String id = userCursor.getString(userCursor.getColumnIndexOrThrow("id"));
                    String nom = userCursor.getString(userCursor.getColumnIndexOrThrow("nom"));
                    Log.d(TAG, "Utilisateur: ID=[" + id + "], Nom=" + nom);
                } while (userCursor.moveToNext());
                userCursor.close();
            }

            // Vérifier les données de la table Repas
            Cursor recetteCursor = db.rawQuery("SELECT COUNT(*) FROM Repas", null);
            if (recetteCursor != null && recetteCursor.moveToFirst()) {
                int count = recetteCursor.getInt(0);
                Log.d(TAG, "Nombre total de recettes: " + count);
                recetteCursor.close();
            }

        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de la vérification de la structure de la base de données", e);
        } finally {
            db.close();
        }
    }

// Appelez cette méthode dans votre Activity ou après avoir inséré des données
// dbHelper.verifyDatabaseStructure();
    /**
     * Normalise le type de repas pour une utilisation cohérente
     */
    private String normaliserTypeRepas(String typeRepas) {
        if (typeRepas == null) return "dinner";

        String type = typeRepas.toLowerCase();
        if (type.contains("petit") || type.contains("breakfast")) {
            return "breakfast";
        } else if (type.contains("déjeuner") || type.contains("dejeuner") || type.contains("lunch")) {
            return "lunch";
        } else if (type.contains("dîner") || type.contains("diner") || type.contains("dinner")) {
            return "dinner";
        } else if (type.contains("ramadan") || type.contains("iftar")) {
            return "ramadan";
        }

        return "dinner"; // Valeur par défaut
    }

    /**
     * Récupère le jour de la semaine pour une date donnée
     * @param date La date
     * @return Le jour de la semaine en français (ex: "lundi")
     */
    public static String getJourSemaine(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);

        String[] joursFrancais = {"dimanche", "lundi", "mardi", "mercredi", "jeudi", "vendredi", "samedi"};
        int jourIndex = calendar.get(Calendar.DAY_OF_WEEK) - 1; // 0 = dimanche, 1 = lundi, etc.

        return joursFrancais[jourIndex];
    }

    /**
     * Récupère les repas planifiés pour aujourd'hui
     * @param utilisateurId L'ID de l'utilisateur
     * @return Map avec le type de repas comme clé et l'objet Repas comme valeur
     */
    public Map<String, Repas> getRepasPlanifiesAujourdhui(String utilisateurId) {
        String jourAujourdhui = getJourSemaine(new Date());
        return getRepasPlanifiesParJour(utilisateurId, jourAujourdhui);
    }

    /**
     * Marque toutes les notifications comme lues pour un utilisateur spécifique
     * @param context Context for accessing SharedPreferences
     * @param utilisateurId ID de l'utilisateur
     * @return nombre de notifications mises à jour
     */
    public int markAllNotificationsAsRead(Context context, String utilisateurId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int count = 0;

        try {
            // Utiliser le context passé en paramètre pour accéder aux SharedPreferences
            SharedPreferences prefs = context.getSharedPreferences("NotificationPrefs", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();

            // Stocke la dernière date de lecture des notifications
            editor.putLong("last_notification_read_" + utilisateurId, System.currentTimeMillis());

            // Applique les changements
            editor.apply();

            // Pour démonstration, on compte combien de repas récents seraient considérés comme "lus"
            // Dans une vraie implémentation, cela dépendrait de votre structure de données
            List<Repas> recentMeals = getRecettesRecentesParDate(utilisateurId);
            count = recentMeals != null ? recentMeals.size() : 0;

            Log.d(TAG, "Marqué " + count + " notifications comme lues pour l'utilisateur: " + utilisateurId);
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors du marquage des notifications comme lues", e);
        } finally {
            db.close();
        }

        return count;
    }


    /**
     * Vérifie s'il y a de nouvelles notifications (repas ajoutés depuis la dernière consultation)
     * @param context Context for accessing SharedPreferences
     * @param utilisateurId ID de l'utilisateur
     * @return nombre de nouvelles notifications
     */
    public int getUnreadNotificationsCount(Context context, String utilisateurId) {
        int count = 0;
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            // Récupérer la dernière date de lecture des notifications
            SharedPreferences prefs = context.getSharedPreferences("NotificationPrefs", Context.MODE_PRIVATE);
            long lastReadTime = prefs.getLong("last_notification_read_" + utilisateurId, 0);

            // Si jamais lu, compter toutes les notifications
            if (lastReadTime == 0) {
                String query = "SELECT COUNT(*) FROM Notification WHERE utilisateurId = ?";
                Cursor cursor = db.rawQuery(query, new String[]{utilisateurId});
                if (cursor != null && cursor.moveToFirst()) {
                    count = cursor.getInt(0);
                    cursor.close();
                }
            } else {
                // Sinon, compter seulement les notifications après la dernière lecture
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                String lastReadDate = dateFormat.format(new Date(lastReadTime));

                String query = "SELECT COUNT(*) FROM Notification WHERE utilisateurId = ? AND dateEnvoi > ?";
                Cursor cursor = db.rawQuery(query, new String[]{utilisateurId, lastReadDate});
                if (cursor != null && cursor.moveToFirst()) {
                    count = cursor.getInt(0);
                    cursor.close();
                }
            }

            Log.d(TAG, "Nombre de notifications non lues: " + count + " pour l'utilisateur: " + utilisateurId);
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de la récupération du nombre de notifications non lues", e);
            count = 0; // En cas d'erreur, retourner 0 au lieu d'une valeur de débogage
        } finally {
            if (db != null) {
                db.close();
            }
        }

        return count;
    }


    public void deleteAllRepas(SQLiteDatabase db) {
        try {
            // Commencer une transaction pour garantir la cohérence
            db.beginTransaction();

            // Supprimer d'abord les données des tables qui dépendent de Repas
            db.execSQL("DELETE FROM Repas_Menu");
            db.execSQL("DELETE FROM Recommandation");

            // Ensuite supprimer les données de la table Repas
            db.execSQL("DELETE FROM Repas");

            // Réinitialiser les séquences auto-incrément
            db.execSQL("DELETE FROM sqlite_sequence WHERE name='Repas_Menu'");
            db.execSQL("DELETE FROM sqlite_sequence WHERE name='Recommandation'");
            db.execSQL("DELETE FROM sqlite_sequence WHERE name='Repas'");

            // Marquer la transaction comme réussie
            db.setTransactionSuccessful();

            Log.d(TAG, "Toutes les recettes et leurs dépendances ont été supprimées avec succès");
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de la suppression des recettes: " + e.getMessage());
        } finally {
            // Terminer la transaction dans tous les cas
            if (db.inTransaction()) {
                db.endTransaction();
            }
        }
    }

    public List<Repas> getMealsForToday(String userId) {
        List<Repas> meals = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Obtenir la date d'aujourd'hui
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = dateFormat.format(calendar.getTime());

        // Requête pour obtenir les repas planifiés pour aujourd'hui
        String query = "SELECT * FROM " + TABLE_REPAS +
                " WHERE " + COLUMN_USER_ID + " = ? AND " +
                "date(" + COLUMN_DATE_AJOUT + ") = ?";

        Cursor cursor = db.rawQuery(query, new String[]{userId, today});

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Repas repas = new Repas();
                repas.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                repas.setNom(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOM)));
                repas.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
                repas.setIngredients(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INGREDIENTS)));
                repas.setCalories(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CALORIES)));
                repas.setTypeRepas(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE_REPAS)));
                repas.setImage(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE)));
                repas.setVideo(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_VIDEO)));

                // Convertir la date
                String dateStr = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_AJOUT));
                try {
                    Date date = dateFormat.parse(dateStr);
                    repas.setDateAjout(date);
                } catch (ParseException e) {
                    Log.e(TAG, "Error parsing date: " + dateStr, e);
                }

                meals.add(repas);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return meals;
    }

    /**
     * Récupère les repas ajoutés à une date spécifique
     * @param utilisateurId L'ID de l'utilisateur
     * @param date La date pour laquelle récupérer les repas
     * @return Liste des repas ajoutés à cette date
     */
    public List<Repas> getRepasParDate(String utilisateurId, Date date) {
        List<Repas> repas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        try {
            // Formater la date pour la comparaison
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String dateStr = dateFormat.format(date);

            // Afficher la date recherchée
            Log.d(TAG, "Recherche des repas pour la date: " + dateStr);

            // Requête de débogage pour voir tous les repas de l'utilisateur
            String debugQuery = "SELECT id, nom, dateAjout FROM Repas WHERE utilisateurId = ?";
            Cursor debugCursor = db.rawQuery(debugQuery, new String[]{utilisateurId});
            Log.d(TAG, "=== DÉBOGAGE: Tous les repas de l'utilisateur ===");
            if (debugCursor != null && debugCursor.moveToFirst()) {
                do {
                    int id = debugCursor.getInt(debugCursor.getColumnIndexOrThrow("id"));
                    String nom = debugCursor.getString(debugCursor.getColumnIndexOrThrow("nom"));
                    String dateAjoutStr = debugCursor.getString(debugCursor.getColumnIndexOrThrow("dateAjout"));
                    Log.d(TAG, "Repas en DB - ID: " + id + ", Nom: " + nom + ", Date brute: " + dateAjoutStr);
                } while (debugCursor.moveToNext());
                debugCursor.close();
            }
            Log.d(TAG, "=== FIN DU DÉBOGAGE ===");

            // Requête pour obtenir les repas ajoutés à cette date
            String query = "SELECT * FROM Repas WHERE utilisateurId = ? AND strftime('%Y-%m-%d', dateAjout) = ?";
            Log.d(TAG, "Requête SQL: " + query + " avec date: " + dateStr);
            
            Cursor cursor = db.rawQuery(query, new String[]{utilisateurId, dateStr});

            if (cursor != null) {
                Log.d(TAG, "Nombre de repas trouvés: " + cursor.getCount());
                
                if (cursor.moveToFirst()) {
                    do {
                        try {
                            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                            String nom = cursor.getString(cursor.getColumnIndexOrThrow("nom"));
                            String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                            String typeRepas = cursor.getString(cursor.getColumnIndexOrThrow("typeRepas"));
                            String ingredients = cursor.getString(cursor.getColumnIndexOrThrow("ingredients"));
                            int calories = cursor.getInt(cursor.getColumnIndexOrThrow("calories"));
                            String image = cursor.getString(cursor.getColumnIndexOrThrow("image"));
                            String video = cursor.getString(cursor.getColumnIndexOrThrow("video"));
                            String dateAjoutStr = cursor.getString(cursor.getColumnIndexOrThrow("dateAjout"));

                            // Afficher la date brute de la base de données
                            Log.d(TAG, "Date brute dans la BD pour " + nom + ": " + dateAjoutStr);

                            // Créer l'objet Repas avec le constructeur qui accepte un int pour les calories
                            Repas repasObj = new Repas(id, nom, description, typeRepas, ingredients, 
                                String.valueOf(calories), image, video, utilisateurId);
                            
                            // Définir la date d'ajout
                            try {
                                // Essayer différents formats de date
                                Date dateAjout = null;
                                SimpleDateFormat[] formats = {
                                    new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()),
                                    new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.US),
                                    new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                };

                                for (SimpleDateFormat format : formats) {
                                    try {
                                        dateAjout = format.parse(dateAjoutStr);
                                        Log.d(TAG, "Date parsée avec succès avec le format " + format.toPattern() + 
                                              " pour " + nom + ": " + dateAjout);
                                        break;
                                    } catch (ParseException e) {
                                        Log.d(TAG, "Échec du parsing avec le format " + format.toPattern() + 
                                              " pour " + nom + ": " + dateAjoutStr);
                                    }
                                }

                                if (dateAjout != null) {
                                    repasObj.setDateAjout(dateAjout);
                                    // Vérifier si la date correspond à celle recherchée
                                    String dateAjoutFormatted = dateFormat.format(dateAjout);
                                    Log.d(TAG, "Comparaison des dates pour " + nom + ":");
                                    Log.d(TAG, "  - Date recherchée: " + dateStr);
                                    Log.d(TAG, "  - Date du repas: " + dateAjoutFormatted);
                                    Log.d(TAG, "  - Correspondance: " + dateStr.equals(dateAjoutFormatted));
                                } else {
                                    Log.e(TAG, "Impossible de parser la date pour " + nom + ": " + dateAjoutStr);
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Erreur lors du parsing de la date: " + dateAjoutStr, e);
                            }

                            repas.add(repasObj);
                            Log.d(TAG, "Repas ajouté à la liste: " + nom + " | Type: " + typeRepas);
                        } catch (Exception e) {
                            Log.e(TAG, "Erreur lors de la lecture d'un repas", e);
                        }
                    } while (cursor.moveToNext());
                }
                cursor.close();
            }

            // Afficher le résultat final
            Log.d(TAG, "Nombre total de repas trouvés pour la date " + dateStr + ": " + repas.size());
            for (Repas r : repas) {
                Log.d(TAG, "Repas final: " + r.getNom() + " | Date: " + 
                    (r.getDateAjout() != null ? dateFormat.format(r.getDateAjout()) : "null"));
            }

        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de la récupération des repas", e);
        } finally {
            db.close();
        }

        return repas;
    }

    public Utilisateur getUtilisateurByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();

        // Requête SQL pour sélectionner un utilisateur par son email
        Cursor cursor = db.rawQuery("SELECT id, nom, email, motDePasse, photoUrl, tokenFCM FROM Utilisateur WHERE email = ?", new String[]{email});

        Utilisateur utilisateur = null;

        if (cursor.moveToFirst()) {
            // Vérification que les colonnes existent
            int idIndex = cursor.getColumnIndex("id");
            int nomIndex = cursor.getColumnIndex("nom");
            int emailIndex = cursor.getColumnIndex("email");
            int motDePasseIndex = cursor.getColumnIndex("motDePasse");
            int photoUrlIndex = cursor.getColumnIndex("photoUrl");
            int tokenFCMIndex = cursor.getColumnIndex("tokenFCM");

            // Vérification que les index sont valides
            if (idIndex >= 0 && nomIndex >= 0 && emailIndex >= 0) {
                utilisateur = new Utilisateur();
                utilisateur.setId(cursor.getString(idIndex));
                utilisateur.setNom(cursor.getString(nomIndex));
                utilisateur.setEmail(cursor.getString(emailIndex));
                utilisateur.setMotDePasse(cursor.getString(motDePasseIndex));
                utilisateur.setPhotoUrl(cursor.getString(photoUrlIndex));
                utilisateur.setTokenFCM(cursor.getString(tokenFCMIndex));
            }
        }

        cursor.close();
        db.close();

        return utilisateur;  // Retourne l'utilisateur ou null si aucun utilisateur n'a été trouvé
    }

    public String getUtilisateurIdByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String utilisateurId = null;

        Cursor cursor = db.rawQuery("SELECT id FROM utilisateur WHERE email = ?", new String[]{email});
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                // Utilise getColumnIndexOrThrow pour éviter les erreurs silencieuses
                utilisateurId = cursor.getString(cursor.getColumnIndexOrThrow("id"));
            }
            cursor.close();
        }

        return utilisateurId;
    }

    public void logAllUtilisateurs() {
        Cursor cursor = getDataUtilisateurs();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndexOrThrow("id"));
                String nom = cursor.getString(cursor.getColumnIndexOrThrow("nom"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                String photoUrl = cursor.getString(cursor.getColumnIndexOrThrow("photoUrl"));

                Log.d("UTILISATEUR_LOCAL", "ID: " + id + ", Nom: " + nom + ", Email: " + email + ", Photo: " + photoUrl);
            } while (cursor.moveToNext());
            cursor.close();
        } else {
            Log.d("UTILISATEUR_LOCAL", "Aucun utilisateur trouvé.");
        }
    }
}