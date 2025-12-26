package com.example.goodkarma;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.goodkarma.databinding.ActivityLoginBinding;
import com.example.goodkarma.utils.AdminPrefManager;
import com.example.goodkarma.utils.NetworkUtils;
import com.example.goodkarma.utils.PrefManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private PrefManager prefManager;
    private AdminPrefManager adminPrefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        checkNetwork();

        // Initializing ViewBinding
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initializing Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        prefManager = new PrefManager(this);
        adminPrefManager = new AdminPrefManager(this);

        // Handling Edge-to-Edge layout properly
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Auto-login check
        if (prefManager.isLoggedIn()) {
            navigateToMain();
        } else if (adminPrefManager.isLoggedIn()) {
            startActivity(new Intent(LoginActivity.this, AdminDashboardActivity.class));
            finish();
        }

        // Login button click
        binding.loginBtn.setOnClickListener(view -> handleLogin());

        binding.adminsinin.setOnClickListener(view -> navigateToAdmin());

        // Sign-up link
        binding.LoginLink.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
            overridePendingTransition(R.anim.heart_enter, R.anim.heart_exit);
        });

        // Forgot password link
        binding.forgotpasswordRedirect.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
            overridePendingTransition(R.anim.heart_enter, R.anim.heart_exit);
        });
    }

    private void handleLogin() {
        String email = binding.loginEmail.getText().toString().trim();
        String password = binding.loginPassword.getText().toString().trim();

        if (email.isEmpty()) {
            showToast("Please enter your email");
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Please enter a valid email address");
        } else if (password.isEmpty()) {
            showToast("Please enter your password");
        } else if (!password.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$")) {
            showToast("Password must have at least 8 characters, 1 uppercase letter, 1 number, and 1 special character");
        } else {
            auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            fetchUserData(email);
                        } else {
                            showToast("Sign-in failed: " + task.getException().getMessage());
                        }
                    });
        }
    }

    private void fetchUserData(String email) {
        String userID = auth.getCurrentUser().getUid();

        db.collection("users").document(userID).get()
                .addOnSuccessListener(this::handleUserData)
                .addOnFailureListener(e -> showToast("Failed to fetch user data: " + e.getMessage()));
    }

    private void handleUserData(DocumentSnapshot documentSnapshot) {
        if (documentSnapshot.exists()) {
            HashMap<String, Object> user = new HashMap<>();
            user.put("name", safeGet(documentSnapshot, "name"));
            user.put("email", safeGet(documentSnapshot, "email"));
            user.put("mobile", safeGet(documentSnapshot, "mobile"));

            prefManager.saveUser(user);
            navigateToMain();
        } else {
            showToast("No user data found!");
        }
    }

    private void navigateToMain() {
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finish();
    }
    private void navigateToAdmin() {
        startActivity(new Intent(LoginActivity.this, AdminSignInActivity.class));
        finish();
    }

    private void showToast(String message) {
        Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
    }

    private String safeGet(DocumentSnapshot doc, String key) {
        return doc.contains(key) ? doc.getString(key) : "";
    }

    private void checkNetwork(){
        if (NetworkUtils.isNetworkAvailable(this)) {

        }else{
            Toast.makeText(this, "No Internet Connection", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(LoginActivity.this, NoNetworkActivity.class);
            startActivity(intent);
        }
    }
}
