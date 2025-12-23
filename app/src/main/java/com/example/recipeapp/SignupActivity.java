package com.example.recipeapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.UUID;

public class SignupActivity extends AppCompatActivity {

    private EditText emailInput, passwordInput, confirmPasswordInput;
    private Button signupButton;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signup_layout);

        emailInput = findViewById(R.id.input_email);
        passwordInput = findViewById(R.id.input_password);
        confirmPasswordInput = findViewById(R.id.input_confirm_password);
        signupButton = findViewById(R.id.btn_signup);
        dbHelper = new DBHelper(this);

        signupButton.setOnClickListener(view -> {
            // Ajoutez un log au début pour vérifier si l'événement est déclenché

            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString();
            String confirmPassword = confirmPasswordInput.getText().toString();

            // Log pour vérifier les valeurs
            Log.d("SignupActivity", "Email: " + email);
            Log.d("SignupActivity", "Password length: " + password.length());

            if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                new AlertDialog.Builder(SignupActivity.this)
                        .setTitle("Champs manquants")
                        .setMessage("Veuillez remplir tous les champs.")
                        .setPositiveButton("OK", null)
                        .show();
                return;
            }

            if (!password.equals(confirmPassword)) {
                new AlertDialog.Builder(SignupActivity.this)
                        .setTitle("Erreur")
                        .setMessage("Les mots de passe ne correspondent pas.")
                        .setPositiveButton("OK", null)
                        .show();
                return;
            }

            // Générer un UUID comme ID unique
            String id = UUID.randomUUID().toString();

            // Créer l’objet Utilisateur
            Utilisateur newUser = new Utilisateur();
            newUser.setId(id);
            newUser.setNom(email); // ou tu peux ajouter un champ nom dans ton layout
            newUser.setEmail(email);
            newUser.setMotDePasse(password);
            newUser.setPhotoUrl(null); // ou une valeur par défaut
            newUser.setTokenFCM(null); // si tu veux l'ajouter plus tard

            // Insérer dans la base de données
            boolean success = dbHelper.insertUtilisateur(newUser);

            if (success) {
                new AlertDialog.Builder(SignupActivity.this)
                        .setTitle("Succès")
                        .setMessage("Compte créé avec succès !")
                        .setPositiveButton("OK", (dialog, which) -> {
                            // Après avoir cliqué OK, tu peux rediriger
                            // Redirection vers AuthActivity
                            Intent intent = new Intent(SignupActivity.this, AuthActivity.class);
                            startActivity(intent);
                            finish();
                        })
                        .show();
            } else {
                new AlertDialog.Builder(SignupActivity.this)
                        .setTitle("Erreur")
                        .setMessage("Erreur lors de la création du compte.")
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }
}
