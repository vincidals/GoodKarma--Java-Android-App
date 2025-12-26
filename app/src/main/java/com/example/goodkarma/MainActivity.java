package com.example.goodkarma;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.goodkarma.databinding.ActivityMainBinding;
import com.example.goodkarma.utils.AdminPrefManager;
import com.example.goodkarma.utils.NetworkUtils;
import com.example.goodkarma.utils.PrefManager;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private PrefManager prefManager;
    private AdminPrefManager adminPrefManager;
    private NetworkUtils networkUtils;

    private static final int PERMISSION_REQUEST_CODE = 100;
    private final String[] permissions = {
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.INTERNET,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.POST_NOTIFICATIONS
    };

    @SuppressLint("NonConstantResourceId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        checknetwork();

        // INITIALIZE VIEWBINDING, SHAREDPREFERENCES
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        prefManager = new PrefManager(this);
        adminPrefManager = new AdminPrefManager(this);
        setContentView(binding.getRoot());
        checkAndRequestPermissions();
        networkUtils = new NetworkUtils();

        getDeviceToken();

        Fragment homeFragment = new HomeFragment();
        Fragment donateFragment = new DonateFragment();
        Fragment profileFragment = new ProfileFragment();
        Fragment itemsFragment = new ItemsFragment();
        Fragment messagesFragment = new MessagesFragment();


        binding.bottomNavigation.setOnItemSelectedListener(menuItem -> {
            int itemId = menuItem.getItemId();
            if (itemId == R.id.bottom_home) {
                replacementFragment(homeFragment);
            } else if (itemId == R.id.bottom_donate) {
                replacementFragment(donateFragment);
            } else if (itemId == R.id.bottom_profile) {
                replacementFragment(profileFragment);
            } else if (itemId == R.id.bottom_items) {
                replacementFragment(itemsFragment);
            } else if (itemId == R.id.bottom_message) {
                replacementFragment(messagesFragment);
            } else {
                return false;
            }
            return true;
        });

        replacementFragment(homeFragment);

        // CHECK USER DATA FOR LOGIN
        if (prefManager.isLoggedIn()) {
            HashMap<String, String> user = prefManager.getUser();
            String name = user.get("name");
            Toast.makeText(this, "Welcome, " + (name != null ? name : "User") + "!", Toast.LENGTH_SHORT).show();
        } else if (adminPrefManager.isLoggedIn()) {
            startActivity(new Intent(MainActivity.this, AdminDashboardActivity.class));
            finish();
        } else {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        }
    }

    private void checknetwork(){
        if (NetworkUtils.isNetworkAvailable(this)) {

        }else{
            Toast.makeText(this, "No Internet Connection", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, NoNetworkActivity.class);
            startActivity(intent);
        }
    }

    private void checkAndRequestPermissions() {
        List<String> permissionsToRequest = new ArrayList<>();

        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(permission);
            }
        }

        if (!permissionsToRequest.isEmpty()) {
            ActivityCompat.requestPermissions(this, permissionsToRequest.toArray(new String[0]), PERMISSION_REQUEST_CODE);
        } else {

        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allPermissionsGranted = true;

            for (int grantResult : grantResults) {
                if (grantResult != PackageManager.PERMISSION_GRANTED) {
                    allPermissionsGranted = false;
                    break;
                }
            }

            if (!allPermissionsGranted) {
            }
        }
    }

    private void replacementFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(binding.FrameContainer.getId(), fragment)
                .commit();
    }

    private void getDeviceToken(){
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                return;
            }
            String token = task.getResult();
            Log.d("Token", token);
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}