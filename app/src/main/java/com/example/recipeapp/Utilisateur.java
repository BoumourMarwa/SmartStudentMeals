package com.example.recipeapp;

import java.io.Serializable;
import java.util.Date;

public class Utilisateur implements Serializable {
    private String id; // uid Firebase
    private String nom;
    private String email;
    private String motDePasse;
    private String photoUrl;
    private Date dateInscription;
    private String tokenFCM;


    public Utilisateur() {
    }
    public Utilisateur(String id, String nom, String email, String motDePasse,String photoUrl, Date dateInscription, String tokenFCM) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.photoUrl = photoUrl;
        this.dateInscription = dateInscription;
        this.tokenFCM = tokenFCM;
        this.motDePasse=motDePasse;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public Date getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(Date dateInscription) {
        this.dateInscription = dateInscription;
    }

    public String getTokenFCM() {
        return tokenFCM;
    }

    public void setTokenFCM(String tokenFCM) {
        this.tokenFCM = tokenFCM;
    }
}
