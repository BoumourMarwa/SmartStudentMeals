package com.example.recipeapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class AccueilActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Assure-toi de lier le layout XML pour cette activité
        setContentView(R.layout.activity_accueil);
    }
}
