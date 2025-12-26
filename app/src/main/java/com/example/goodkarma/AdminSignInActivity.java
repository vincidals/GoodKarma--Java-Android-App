package com.example.goodkarma;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.goodkarma.databinding.ActivityAdminSignInBinding;
import com.example.goodkarma.utils.AdminPrefManager;
import com.example.goodkarma.utils.NetworkUtils;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;

public class AdminSignInActivity extends AppCompatActivity {
    private static final String TAG = "AdminSignInActivity";
    private FirebaseFirestore db;
    private ActivityAdminSignInBinding binding;
    private AdminPrefManager adminPrefManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        checkNetwork();
        binding = ActivityAdminSignInBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        adminPrefManager = new AdminPrefManager(this);

        if (binding != null) {
            binding.adminLoginBtn.setOnClickListener(v -> handleLogin());
            binding.userLoginLink.setOnClickListener(v -> redirectToUserSide());
        } else {
            Log.e(TAG, "Binding is null. Cannot proceed with login.");
        }
    }

    private void handleLogin() {
        if (binding == null) {
            showToast("Binding is null. Cannot proceed with login.");
            return;
        }

        String username = binding.adminUsername.getText().toString().trim();
        String password = binding.adminPassword.getText().toString().trim();

        if (username.isEmpty()) {
            showToast("Please enter your username");
            binding.adminUsername.requestFocus();
        } else if (!username.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$")) {
            showToast("Please enter a valid username");
            binding.adminUsername.requestFocus();
        } else if (password.isEmpty()) {
            showToast("Please enter your password");
            binding.adminPassword.requestFocus();
        } else if (!password.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$")) {
            showToast("Password must have at least 8 characters, 1 uppercase letter, 1 number, and 1 special character");
            binding.adminPassword.requestFocus();
        } else {
            fetchUserData(username, password);
        }
    }

    private void fetchUserData(String username, String password) {
        if (db == null) {
            showToast("Firestore is not initialized.");
            return;
        }

        db.collection("admin")
                .whereEqualTo("username", username)
                .whereEqualTo("password", password)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot documentSnapshot = queryDocumentSnapshots.getDocuments().get(0);
                        handleAdminData(documentSnapshot);
                    } else {
                        showToast("Invalid username or password");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to fetch admin data", e);
                    showToast("Failed to fetch admin data: " + e.getMessage());
                });
    }

    private void handleAdminData(DocumentSnapshot documentSnapshot) {
        if (documentSnapshot.exists()) {
            HashMap<String, Object> admin = new HashMap<>();
            admin.put("username", safeGet(documentSnapshot, "username"));
            admin.put("password", safeGet(documentSnapshot, "password"));

            if (adminPrefManager != null) {
                adminPrefManager.saveAdmin(admin);
                navigateToAdminDashboard();
            } else {
                showToast("AdminPrefManager is not initialized.");
            }
        } else {
            showToast("No admin data found!");
        }
    }

    private void navigateToAdminDashboard() {
        Intent intent = new Intent(AdminSignInActivity.this, AdminDashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    private void redirectToUserSide() {
        Intent intent = new Intent(AdminSignInActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        overridePendingTransition(R.anim.heart_enter, R.anim.heart_exit);
        finish();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private String safeGet(DocumentSnapshot doc, String key) {
        return doc.contains(key) ? doc.getString(key) : "";
    }

    @Override
    protected void onDestroy() {
        Log.d(TAG, "AdminSignInActivity is being destroyed");
        super.onDestroy();
    }

    private void checkNetwork(){
        if (NetworkUtils.isNetworkAvailable(this)) {

        }else{
            Toast.makeText(this, "No Internet Connection", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(AdminSignInActivity.this, NoNetworkActivity.class);
            startActivity(intent);
        }
    }
}