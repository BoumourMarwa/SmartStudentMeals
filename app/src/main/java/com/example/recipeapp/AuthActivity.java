package com.example.recipeapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;

public class AuthActivity extends AppCompatActivity {
    private static final int RC_SIGN_IN = 9001;
    private EditText inputEmail, inputPassword;
    private FirebaseAuth mAuth;
    private GoogleSignInClient mGoogleSignInClient;
    private static final String TAG = "AuthActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.auth);
        // Initialisation Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        // Configuration Google Sign In
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
        // Trouvez le bouton Sign Up
        TextView signUpTextView = findViewById(R.id.text_sign_up);

        // Configurez un OnClickListener pour changer de layout
        signUpTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AuthActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        });
        // Trouver les champs de saisie
        inputEmail = findViewById(R.id.input_email);
        inputPassword = findViewById(R.id.input_password);
        // Trouver le bouton de connexion
        AppCompatButton loginButton = findViewById(R.id.button_login);
        // Configurer un OnClickListener pour le bouton de connexion
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = inputEmail.getText().toString();
                String password = inputPassword.getText().toString();

                // Vérifier si les informations d'identification sont valides
                if (isValidCredentials(email, password)) {
                    // Si valides, rediriger vers l'activité Accueil
                    Intent intent = new Intent(AuthActivity.this, HomeActivity.class);
                    intent.putExtra("user_email", email);
                    startActivity(intent);
                    finish(); // Optionnel, pour fermer l'activité de connexion après la redirection
                } else {
                    // Afficher un message d'erreur si les identifiants sont incorrects
                    showAlert("Erreur", "Identifiants incorrects");
                }
            }
        });
        // Bouton Google Sign-In
        ImageView googleBtn = findViewById(R.id.img_google);
        googleBtn.setOnClickListener(v -> signInWithGoogle());

    }
    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account);
            } catch (ApiException e) {
                Log.w(TAG, "Google sign in failed", e);
                showAlert("Erreur", "Échec de la connexion Google");
            }
        }
    }
    private void firebaseAuthWithGoogle(GoogleSignInAccount acct) {
        AuthCredential credential = GoogleAuthProvider.getCredential(acct.getIdToken(), null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();

                        // Vérifier s’il existe déjà dans la base de données locale
                        DBHelper dbHelper = new DBHelper(AuthActivity.this);
                        Utilisateur utilisateur = dbHelper.getUtilisateurByEmail(user.getEmail());

                        if (utilisateur == null) {
                            // Ajouter l'utilisateur à la base locale
                            Utilisateur newUser = new Utilisateur();
                            newUser.setId(user.getUid());
                            newUser.setNom(user.getDisplayName());
                            newUser.setEmail(user.getEmail());
                            newUser.setMotDePasse(null); // Google sign-in = pas de mot de passe local
                            newUser.setPhotoUrl(user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : null);
                            newUser.setTokenFCM(null); // Tu peux gérer le token plus tard
                            dbHelper.insertUtilisateur(newUser);
                        }

                        // Afficher tous les utilisateurs de la base locale dans Logcat
                        dbHelper.logAllUtilisateurs();

                        // Rediriger vers la page d’accueil
                        Intent intent = new Intent(AuthActivity.this, HomeActivity.class);
                        intent.putExtra("user_email", user.getEmail());
                        startActivity(intent);
                        finish();
                    } else {
                        showAlert("Erreur", "Échec de l'authentification Firebase");
                    }
                });
    }


    public boolean isValidCredentials(String email, String password) {
        // Vérifier si les champs sont vides
        if (email.isEmpty() || password.isEmpty()) {
            return false;
        }
        // Si les validations sont passées, vérifier les informations dans la base de données
        DBHelper dbHelper = new DBHelper(AuthActivity.this);
        Utilisateur utilisateur = dbHelper.getUtilisateurByEmail(email);
        // Vérifier si l'utilisateur existe et si le mot de passe correspond
        if (utilisateur != null && utilisateur.getMotDePasse().equals(password)) {
            return true; // Identifiants valides
        } else {
            return false; // Identifiants invalides
        }
    }

    public void showAlert(String title, String message) {
        // Créer et afficher un AlertDialog
        new android.app.AlertDialog.Builder(AuthActivity.this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null) // Le bouton OK ferme le dialog
                .show();
    }
}