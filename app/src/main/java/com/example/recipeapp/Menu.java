package com.example.recipeapp;

import java.io.Serializable;
public class Menu implements Serializable {
    private int id;
    private String jourSemaine;
    private String utilisateurId;

    public Menu(String jourSemaine, String utilisateurId) {
        this.jourSemaine = jourSemaine;
        this.utilisateurId = utilisateurId;
    }

    public Menu() {
        super();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getJourSemaine() {
        return jourSemaine;
    }

    public void setJourSemaine(String jourSemaine) {
        this.jourSemaine = jourSemaine;
    }

    public String getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(String utilisateurId) {
        this.utilisateurId = utilisateurId;
    }
}
