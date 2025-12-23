package com.example.recipeapp;

import static android.content.ContentValues.TAG;

import android.util.Log;

import java.io.Serializable;
import java.util.Date;

public class Repas implements Serializable {
    private int id;
    private String nom;
    private String description;
    private String typeRepas;
    private String ingredients;
    private int calories;
    private String image;
    private String video;
    private Date dateAjout;
    private String utilisateurId;
    private String source;
    private Integer externalId;

    public Repas(String nom, String description, String typeRepas, String ingredients, int calories,  String image,String video,  String utilisateurId, String source, Integer externalId) {
        this.nom = nom;
        this.description = description;
        this.typeRepas = typeRepas;
        this.ingredients = ingredients;
        this.calories = calories;
        this.image = image;
        this.video = video;
        this.utilisateurId = utilisateurId;
        this.source = source;
        this.externalId = externalId;
    }


    public Repas() {
        super();
    }

    public Repas(int id, String nom, String description, Integer externalId, String typeRepas, String ingredients, int calories, String image, String video, Date dateAjout, String source, String utilisateurId) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.externalId = externalId;
        this.typeRepas = typeRepas;
        this.ingredients = ingredients;
        this.calories = calories;
        this.image = image;
        this.video = video;
        this.dateAjout = dateAjout;
        this.source = source;
        this.utilisateurId = utilisateurId;
    }

    public Repas(int id, String nom, String description, String mealType, String ingredients, String calories, String image, String video, String utilisateurId) {
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.typeRepas = mealType;
        this.ingredients = ingredients;
        this.calories = Integer.parseInt(calories);
        this.image = image;
        this.video = video;
        this.utilisateurId = utilisateurId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTypeRepas() {
        return typeRepas;
    }

    public void setTypeRepas(String typeRepas) {
        this.typeRepas = typeRepas;
    }

    public String getIngredients() {
        return ingredients;
    }

    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }

    public int getCalories() {
        return calories;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }



    public String getImage() {
        if (image == null || image.isEmpty()) {
            Log.d(TAG, "Image path is null or empty");
            return "plat1"; // Image par défaut
        }

        // Si c'est une URL, la retourner telle quelle
        if (image.startsWith("http") || image.startsWith("https")) {
            return image;
        }

        // Si c'est un chemin de fichier, le retourner tel quel
        if (image.contains("/") || image.contains("\\")) {
            return image;
        }

        // Si c'est juste un nom de ressource (sans extension)
        if (!image.contains(".")) {
            return image;
        }

        // Si c'est un nom de fichier avec extension, enlever l'extension
        return image.substring(0, image.lastIndexOf("."));
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getVideo() {
        return video;
    }

    public void setVideo(String video) {
        this.video = video;
    }

    public Date getDateAjout() {
        return dateAjout;
    }

    public void setDateAjout(Date dateAjout) {
        this.dateAjout = dateAjout;
    }

    public String getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(String utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Integer getExternalId() {
        return externalId;
    }

    public void setExternalId(Integer externalId) {
        this.externalId = externalId;
    }
}