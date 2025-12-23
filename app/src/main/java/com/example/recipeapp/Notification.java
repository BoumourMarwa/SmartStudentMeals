package com.example.recipeapp;

import java.io.Serializable;
import java.util.Date;

public class Notification implements Serializable {
    private int id;
    private String titre;
    private String message;
    private Date dateEnvoi;
    private String utilisateurId;

    public Notification() {
        // Constructeur vide
    }

    public Notification(String titre, String message, Date dateEnvoi, String utilisateurId) {
        this.titre = titre;
        this.message = message;
        this.dateEnvoi = dateEnvoi;
        this.utilisateurId = utilisateurId;
    }

    public Notification(int id, String titre, String message, Date dateEnvoi, String utilisateurId) {
        this.id = id;
        this.titre = titre;
        this.message = message;
        this.dateEnvoi = dateEnvoi;
        this.utilisateurId = utilisateurId;
    }

    // Getters et Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getDateEnvoi() {
        return dateEnvoi;
    }

    public void setDateEnvoi(Date dateEnvoi) {
        this.dateEnvoi = dateEnvoi;
    }

    public String getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(String utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", message='" + message + '\'' +
                ", dateEnvoi=" + dateEnvoi +
                ", utilisateurId='" + utilisateurId + '\'' +
                '}';
    }
}
