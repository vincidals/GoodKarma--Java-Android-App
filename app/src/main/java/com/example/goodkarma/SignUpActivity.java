package com.example.goodkarma;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import com.example.goodkarma.utils.NetworkUtils;
import com.example.goodkarma.utils.PrefManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.goodkarma.databinding.ActivitySignUpBinding;

import java.util.HashMap;

public class SignUpActivity extends AppCompatActivity {

    // VIEWBINDING, FIRESTORE, FIREAUTH, PREFRENCEMANAGER
    private ActivitySignUpBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private PrefManager prefManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        checkNetwork();
        EdgeToEdge.enable(this);

        // VIEWBINDING, FIRESTORE, FIREAUTH, PREFRENCEMANAGER
        binding = ActivitySignUpBinding.inflate(getLayoutInflater());
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        prefManager = new PrefManager(this);

        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // CHECK USER DATA FOR LOGIN
        if (prefManager.isLoggedIn()) {
            startActivity(new Intent(SignUpActivity.this, MainActivity.class));
            finish();
        }

        // SIGNUP PROCESS
        binding.signupBtn.setOnClickListener(view -> {
            String email = binding.signupEmail.getText().toString().trim();
            String name = binding.signupName.getText().toString().trim();
            String mobile = binding.signupMobile.getText().toString().trim();
            String password = binding.signupPassword.getText().toString().trim();

            // VALIDATIONS
            if (email.isEmpty()) {
                Toast.makeText(getApplicationContext(), "Please Enter Your Email", Toast.LENGTH_SHORT).show();
            } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(getApplicationContext(), "Please Enter a Valid Email Address", Toast.LENGTH_SHORT).show();
            } else if (name.isEmpty()) {
                Toast.makeText(getApplicationContext(), "Please Enter Your Name", Toast.LENGTH_SHORT).show();
            } else if (name.length() < 5) {
                Toast.makeText(getApplicationContext(), "Your Name is too Short", Toast.LENGTH_SHORT).show();
            } else if (mobile.isEmpty()) {
                Toast.makeText(getApplicationContext(), "Please Enter Your Mobile Number", Toast.LENGTH_SHORT).show();
            } else if (!mobile.matches("^07\\d{8}$")) {
                Toast.makeText(getApplicationContext(), "Mobile Number Must Be 10 Digits and Start with '07'", Toast.LENGTH_SHORT).show();
            } else if (password.isEmpty()) {
                Toast.makeText(getApplicationContext(), "Please Enter Your Password", Toast.LENGTH_SHORT).show();
            } else if (!password.matches("^(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$")) {
                Toast.makeText(getApplicationContext(), "Password Must Have at Least 8 Characters, 1 Uppercase Letter, 1 Number, and 1 Special Character", Toast.LENGTH_SHORT).show();
            } else {
                // Firebase Authentication
                auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener(this, task -> {
                            if (task.isSuccessful()) {
                                String userID = auth.getCurrentUser().getUid();

                                // USER HASHMAP
                                HashMap<String, Object> user = new HashMap<>();
                                user.put("name", name);
                                user.put("email", email);
                                user.put("mobile", mobile);
                                user.put("status", 1);
                                user.put("timestamp", System.currentTimeMillis());

                                // SAVE IN FIRESTORE
                                db.collection("users").document(userID).set(user)
                                        .addOnSuccessListener(aVoid -> {
                                            Log.d("TAG", "User successfully written in Collection!");
                                            Toast.makeText(this, "User Signed Up Successfully", Toast.LENGTH_SHORT).show();

                                            // SAVE IN SHARED PREFERENCES
                                            prefManager.saveUser(user);

                                            // Navigate to MainActivity
                                            Intent i = new Intent(SignUpActivity.this, MainActivity.class);
                                            startActivity(i);
                                            overridePendingTransition(R.anim.heart_enter, R.anim.heart_exit);
                                        })
                                        .addOnFailureListener(e -> {
                                            Log.e("TAG", "Error writing user to Firestore", e);
                                            Toast.makeText(this, "Failed to save user data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                        });

                            } else {
                                // SIGN UP FAILURE
                                Toast.makeText(this, "Sign Up failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });



        //LOGIN REDIRECT
        binding.LoginLink.setOnClickListener(view -> {
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.heart_enter, R.anim.heart_exit);
        });

    }

    private void checkNetwork(){
        if (NetworkUtils.isNetworkAvailable(this)) {

        }else{
            Toast.makeText(this, "No Internet Connection", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(SignUpActivity.this, NoNetworkActivity.class);
            startActivity(intent);
        }
    }
}
