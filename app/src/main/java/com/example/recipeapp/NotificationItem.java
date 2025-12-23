package com.example.recipeapp;

import java.util.Date;

public class NotificationItem {
    private int id;
    private String title;
    private String message;
    private Date date;
    private boolean isRead;
    private Repas repas;

    public NotificationItem(int id, String title, String message, Date date, boolean isRead, Repas repas) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.date = date;
        this.isRead = isRead;
        this.repas = repas;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public Date getDate() {
        return date;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public Repas getRepas() {
        return repas;
    }
} 