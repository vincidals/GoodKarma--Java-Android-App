package com.example.goodkarma;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.goodkarma.databinding.ActivityAdminDashboardBinding;
import com.example.goodkarma.utils.AdminPrefManager;
import com.example.goodkarma.utils.NetworkUtils;
import com.google.android.material.navigation.NavigationView;

import java.util.HashMap;

public class AdminDashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    private static final String TAG = "AdminDashboardActivity";
    private ActivityAdminDashboardBinding binding;
    private AdminPrefManager adminPrefManager;
    private DrawerLayout drawerLayout;
    private Toolbar toolbar;
    private NavigationView navigationView;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        checkNetwork();

        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adminPrefManager = new AdminPrefManager(this);

        // Initialize views
        drawerLayout = binding.adminDrawerLayout;
        toolbar = binding.adminToolbar;
        navigationView = binding.adminNavView;

        setSupportActionBar(toolbar);

        navigationView.setNavigationItemSelectedListener(this);
        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.open_nav, R.string.close_nav);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Load the default fragment if no saved state
        if (savedInstanceState == null) {
            replaceFragment(new AdminHomeFragment());
            navigationView.setCheckedItem(R.id.nav_admin_dashboard);
        }

        // Check if the admin is logged in
        checkAdminLogIn();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        // Initialize fragments
        Fragment fragment = null;

        // Handle navigation item clicks
        int itemId = item.getItemId();
        if (itemId == R.id.nav_admin_dashboard) {
            fragment = new AdminHomeFragment();
        } else if (itemId == R.id.nav_item_Management) {
            fragment = new AdminListingManagement();
        } else if (itemId == R.id.nav_donation_management) {
            fragment = new AdminDonationManagement();
        } else if (itemId == R.id.nav_user_management) {
            fragment = new AdminUserManagement();
        } else if (itemId == R.id.nav_reports) {
            fragment = new AdminReports();
        } else if (itemId == R.id.nav_admin_logout) {
            logoutUser();
        }

        // Replace the fragment if not null
        if (fragment != null) {
            replaceFragment(fragment);
        }

        // Close the drawer after selection
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void logoutUser() {
        new AlertDialog.Builder(this)
                .setTitle("Logout Confirmation")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Yes, log me out", (dialog, which) -> {
                    if (adminPrefManager.getAdmin() != null) {
                        adminPrefManager.logoutAdmin();
                        showToast("Logged out successfully!");
                        redirectToLogin();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void redirectToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void replaceFragment(Fragment fragment) {
        try {
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            transaction.replace(R.id.AdminFrameContainer, fragment);
            transaction.addToBackStack(null); // Add to back stack for proper back navigation
            transaction.commitAllowingStateLoss(); // Avoid state loss crashes
        } catch (Exception e) {
            Log.e(TAG, "Error replacing fragment", e);
            showToast("Failed to load fragment.");
        }
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else if (getSupportFragmentManager().getBackStackEntryCount() > 1) {
            // Pop the back stack if there are fragments to go back to
            getSupportFragmentManager().popBackStack();
        } else {
            // Exit the app if no fragments are left in the back stack
            super.onBackPressed();
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void checkAdminLogIn() {
        if (adminPrefManager.isLoggedIn()) {
            // Admin is logged in, display a welcome message
            HashMap<String, String> admin = adminPrefManager.getAdmin();
            String name = admin.get("username");
            showToast("Welcome, " + (name != null ? name : "Admin") + "!");
        } else {
            // Admin is not logged in, redirect to AdminSignInActivity
            Log.d(TAG, "User not logged in. Redirecting to AdminSignInActivity");
            Intent intent = new Intent(this, AdminSignInActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            overridePendingTransition(R.anim.heart_enter, R.anim.heart_exit);
            finish();
        }
    }
    private void checkNetwork(){
        if (NetworkUtils.isNetworkAvailable(this)) {

        }else{
            Toast.makeText(this, "No Internet Connection", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(AdminDashboardActivity.this, NoNetworkActivity.class);
            startActivity(intent);
        }
    }
}