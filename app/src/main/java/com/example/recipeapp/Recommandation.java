package com.example.recipeapp;

import java.io.Serializable;
import java.util.Date;

public class Recommandation implements Serializable {
    private int id;
    private int repasId;
    private String utilisateurId;
    private int rating; // Note entre 1 et 5
    private String commentaire;
    private Date dateRecommendation;

    public Recommandation() {
        // Constructeur vide
    }

    public Recommandation(int repasId, String utilisateurId, int rating, String commentaire, Date dateRecommendation) {
        this.repasId = repasId;
        this.utilisateurId = utilisateurId;
        this.rating = rating;
        this.commentaire = commentaire;
        this.dateRecommendation = dateRecommendation;
    }

    public Recommandation(int id, int repasId, String utilisateurId, int rating, String commentaire, Date dateRecommendation) {
        this.id = id;
        this.repasId = repasId;
        this.utilisateurId = utilisateurId;
        this.rating = rating;
        this.commentaire = commentaire;
        this.dateRecommendation = dateRecommendation;
    }

    // Getters et Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getRepasId() {
        return repasId;
    }

    public void setRepasId(int repasId) {
        this.repasId = repasId;
    }

    public String getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(String utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public Date getDateRecommendation() {
        return dateRecommendation;
    }

    public void setDateRecommendation(Date dateRecommendation) {
        this.dateRecommendation = dateRecommendation;
    }

    @Override
    public String toString() {
        return "Recommandation{" +
                "id=" + id +
                ", repasId=" + repasId +
                ", utilisateurId='" + utilisateurId + '\'' +
                ", rating=" + rating +
                ", commentaire='" + commentaire + '\'' +
                ", dateRecommendation=" + dateRecommendation +
                '}';
    }
}
