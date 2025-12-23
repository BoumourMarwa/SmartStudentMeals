package com.example.recipeapp;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RepasAPI {
    private final DBHelper dbHelper;
    private final Context context;

    // Map pour stocker temporairement les favoris (à implémenter dans la base de données plus tard)
    private final Map<Integer, Boolean> favorisMap = new HashMap<>();

    public RepasAPI(Context context) {
        this.context = context;
        this.dbHelper = new DBHelper(context);
    }

    /**
     * Ajoute un repas à la base de données et retourne l'ID attribué
     */
    public int addRepas(Repas repas) {
        // Insérer le repas dans la base de données
        dbHelper.insertRepas(repas);

        // Pour simuler les favoris en attendant d'implémenter la table dans la base de données
        favorisMap.put(repas.getId(), false);

        return repas.getId();
    }

    /**
     * Récupère un repas par son ID
     */
    public Repas getRepasById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                "Repas",
                null,
                "id = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );

        Repas repas = null;
        if (cursor.moveToFirst()) {
            repas = cursorToRepas(cursor);
        }

        cursor.close();
        db.close();
        return repas;
    }

    /**
     * Récupère tous les repas
     */
    public List<Repas> getAllRepas() {
        List<Repas> repas = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                "Repas",
                null,
                null,
                null,
                null,
                null,
                "dateAjout DESC"  // Tri par date d'ajout décroissante
        );

        if (cursor.moveToFirst()) {
            do {
                repas.add(cursorToRepas(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return repas;
    }

    /**
     * Récupère les repas par type (breakfast, dinner, etc.)
     */
    public List<Repas> getRepasByType(String type) {
        List<Repas> repas = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
                "Repas",
                null,
                "typeRepas = ?",
                new String[]{type},
                null,
                null,
                "dateAjout DESC"
        );

        if (cursor.moveToFirst()) {
            do {
                repas.add(cursorToRepas(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return repas;
    }

    /**
     * Recherche de repas par terme de recherche
     * (dans le nom ou la description)
     */
    public List<Repas> searchRepas(String searchTerm) {
        List<Repas> repas = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String query = "SELECT * FROM Repas WHERE nom LIKE ? OR description LIKE ?";
        String[] selectionArgs = new String[]{"%" + searchTerm + "%", "%" + searchTerm + "%"};

        Cursor cursor = db.rawQuery(query, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                repas.add(cursorToRepas(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return repas;
    }

    /**
     * Recherche avancée avec plusieurs critères
     */
    public List<Repas> advancedSearch(String searchTerm, String type, Integer minCalories, Integer maxCalories) {
        List<Repas> repas = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Construction de la requête SQL
        StringBuilder query = new StringBuilder("SELECT * FROM Repas WHERE 1=1");
        List<String> args = new ArrayList<>();

        // Ajouter les conditions si elles sont présentes
        if (searchTerm != null && !searchTerm.isEmpty()) {
            query.append(" AND (nom LIKE ? OR description LIKE ?)");
            args.add("%" + searchTerm + "%");
            args.add("%" + searchTerm + "%");
        }

        if (type != null && !type.isEmpty() && !type.equals("all")) {
            query.append(" AND typeRepas = ?");
            args.add(type);
        }

        if (minCalories != null) {
            query.append(" AND calories >= ?");
            args.add(String.valueOf(minCalories));
        }

        if (maxCalories != null) {
            query.append(" AND calories <= ?");
            args.add(String.valueOf(maxCalories));
        }

        // Exécuter la requête
        Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));

        if (cursor.moveToFirst()) {
            do {
                repas.add(cursorToRepas(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return repas;
    }

    /**
     * Met à jour le statut favori d'un repas (temporaire jusqu'à l'implémentation dans la base de données)
     */
    public void updateFavoriteStatus(int repasId, boolean isFavorite) {
        favorisMap.put(repasId, isFavorite);
        // À compléter plus tard : ajouter une table de favoris dans la base de données
    }

    /**
     * Vérifie si un repas est un favori
     */
    public boolean isFavorite(int repasId) {
        return favorisMap.getOrDefault(repasId, false);
    }

    /**
     * Récupère tous les repas favoris
     */
    public List<Repas> getFavoriteRepas() {
        List<Repas> allRepas = getAllRepas();
        return allRepas.stream()
                .filter(repas -> favorisMap.getOrDefault(repas.getId(), false))
                .collect(Collectors.toList());
    }

    /**
     * Convertit un Cursor en objet Repas
     */
    private Repas cursorToRepas(Cursor cursor) {
        Repas repas = new Repas();

        repas.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
        repas.setNom(cursor.getString(cursor.getColumnIndexOrThrow("nom")));
        repas.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
        repas.setTypeRepas(cursor.getString(cursor.getColumnIndexOrThrow("typeRepas")));
        repas.setIngredients(cursor.getString(cursor.getColumnIndexOrThrow("ingredients")));
        repas.setCalories(cursor.getInt(cursor.getColumnIndexOrThrow("calories")));
        repas.setImage(cursor.getString(cursor.getColumnIndexOrThrow("image")));
        repas.setVideo(cursor.getString(cursor.getColumnIndexOrThrow("video")));
        repas.setUtilisateurId(cursor.getString(cursor.getColumnIndexOrThrow("utilisateurId")));
        repas.setSource(cursor.getString(cursor.getColumnIndexOrThrow("source")));

        // Pour l'externalId, vérifier s'il est null avant de le récupérer
        int externalIdIndex = cursor.getColumnIndexOrThrow("externalId");
        if (!cursor.isNull(externalIdIndex)) {
            repas.setExternalId(cursor.getInt(externalIdIndex));
        }

        return repas;
    }
}