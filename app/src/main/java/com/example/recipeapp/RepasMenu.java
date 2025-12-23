package com.example.recipeapp;

import java.io.Serializable;

public class RepasMenu implements Serializable {
    private int menuId;
    private int repasId;

    public RepasMenu() {
        // Constructeur vide
    }
    public RepasMenu(int menuId, int repasId) {
        this.menuId = menuId;
        this.repasId = repasId;
    }

    public int getMenuId() {
        return menuId;
    }

    public void setMenuId(int menuId) {
        this.menuId = menuId;
    }

    public int getRepasId() {
        return repasId;
    }

    public void setRepasId(int repasId) {
        this.repasId = repasId;
    }
}