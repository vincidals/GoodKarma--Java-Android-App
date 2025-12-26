package com.example.goodkarma;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.goodkarma.databinding.ActivityForgotPasswordBinding;
import com.example.goodkarma.databinding.ActivityLoginBinding;
import com.example.goodkarma.utils.AdminPrefManager;
import com.example.goodkarma.utils.PrefManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class ForgotPasswordActivity extends AppCompatActivity {
    private ActivityForgotPasswordBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private PrefManager prefManager;
    private AdminPrefManager adminPrefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initializing ViewBinding
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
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
            startActivity(new Intent(ForgotPasswordActivity.this, AdminDashboardActivity.class));
            finish();
        }

        binding.forgotBtn.setOnClickListener(view -> forgotpwreset());
    }

    public void forgotpwreset() {
        String email = binding.forgotEmail.getText().toString().trim();
        if (email.isEmpty()) {
            showToast("Please enter your email");
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showToast("Please enter a valid email address");
        } else {
            auth.sendPasswordResetEmail(email);
            showToast("Password reset email sent!");
            navigateToMain();
        }
    }

    private void navigateToMain() {
        startActivity(new Intent(ForgotPasswordActivity.this, MainActivity.class));
        finish();
    }
    private void navigateToAdmin() {
        startActivity(new Intent(ForgotPasswordActivity.this, AdminSignInActivity.class));
        finish();
    }

    private void showToast(String message) {
        Toast.makeText(ForgotPasswordActivity.this, message, Toast.LENGTH_SHORT).show();
    }

    private String safeGet(DocumentSnapshot doc, String key) {
        return doc.contains(key) ? doc.getString(key) : "";
    }
    }