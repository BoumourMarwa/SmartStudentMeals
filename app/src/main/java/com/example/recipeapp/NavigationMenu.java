package com.example.recipeapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class NavigationMenu extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageButton menuButton;
    private ImageButton closeDrawerButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.navigation); // Votre layout principal

        // Initialiser les vues
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        menuButton = findViewById(R.id.menuButton);
        closeDrawerButton = findViewById(R.id.closeDrawerButton);

        // Configurer le bouton de menu pour ouvrir le tiroir
        menuButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!drawerLayout.isDrawerOpen(navigationView)) {
                    drawerLayout.openDrawer(navigationView);
                }
            }
        });

        // Configurer le bouton de fermeture
        closeDrawerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (drawerLayout.isDrawerOpen(navigationView)) {
                    drawerLayout.closeDrawer(navigationView);
                }
            }
        });

        // Configurer les éléments du menu de navigation
        setupNavigationItems();
    }

    private void setupNavigationItems() {
        // Configuration des boutons du menu de navigation
        LinearLayout profileItem = findViewById(R.id.profileItem);
        LinearLayout calendarItem = findViewById(R.id.calendarItem);
        LinearLayout addRecipeItem = findViewById(R.id.addRecipeItem);
        LinearLayout notificationsItem = findViewById(R.id.notificationsItem);

        // Exemple pour un élément du menu
        profileItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Action pour l'élément profil
                // Par exemple : naviguer vers l'écran de profil
                drawerLayout.closeDrawer(navigationView);
                // Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                // startActivity(intent);
            }
        });

        // Ajoutez des OnClickListener similaires pour les autres éléments du menu
        calendarItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Action pour l'élément calendrier
                drawerLayout.closeDrawer(navigationView);
                // Naviguer vers l'écran de calendrier
            }
        });

        addRecipeItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Action pour l'élément ajouter recette
                drawerLayout.closeDrawer(navigationView);

                // Naviguer vers l'écran d'ajout de recette
            }
        });

        notificationsItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Action pour l'élément notifications
                drawerLayout.closeDrawer(navigationView);
                // Naviguer vers l'écran de notifications
            }
        });
    }
}