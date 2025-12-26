package com.example.goodkarma;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.goodkarma.databinding.FragmentAdminHomeBinding;
import com.example.goodkarma.utils.AdminPrefManager;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class AdminHomeFragment extends Fragment {

    private FragmentAdminHomeBinding binding;
    private FirebaseFirestore db;
    private AdminPrefManager adminPrefManager;
    private AlertDialog logoutDialog;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAdminHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        adminPrefManager = new AdminPrefManager(requireContext());

        checkLoginStatus();
        loadAdminHomeData();

        binding.reportsLink1.setOnClickListener(v -> redirectToReports());
        binding.reportsLink2.setOnClickListener(v -> redirectToReports());
    }

    private void checkLoginStatus() {
        if (!adminPrefManager.isLoggedIn()) {
            redirectToLogin();
        }
    }

    private void redirectToLogin() {
        startActivity(new Intent(requireContext(), LoginActivity.class));
        requireActivity().finish();
    }

    private void loadAdminHomeData() {
        long thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000);

        // Load user count (last 30 days)
        db.collection("users")
                .whereGreaterThan("timestamp", thirtyDaysAgo)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    long userCount = querySnapshot.size();
                    binding.newUsersNumber.setText(String.valueOf(userCount));
                })
                .addOnFailureListener(e -> {
                    showToast("Failed to load users: " + e.getMessage());
                });

        // Load listing count (last 30 days)
        db.collection("listings")
                .whereGreaterThan("timestamp", thirtyDaysAgo)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    long listingCount = querySnapshot.size();
                    binding.newListingsNumber.setText(String.valueOf(listingCount));

                    long revAmount = listingCount * 250;
                    binding.revenueAmount.setText(String.valueOf("LKR " + revAmount));
                })
                .addOnFailureListener(e -> {
                    showToast("Failed to load listings: " + e.getMessage());
                });

        db.collection("donationpayments")
                .whereGreaterThan("timestamp", String.valueOf(thirtyDaysAgo)) // Ensure timestamp is a string
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    long totalAmount = 0;
                    for (DocumentSnapshot document : querySnapshot) {
                        Long amount = document.getLong("amount");
                        if (amount != null) {
                            totalAmount += amount;
                        }
                    }
                    binding.donationsAmount.setText(String.valueOf("LKR "+ totalAmount));
                })
                .addOnFailureListener(e -> {
                    showToast("Failed to load donations: " + e.getMessage());
                });
    }



    private void redirectToReports() {
        // Replace the current fragment with AdminReports fragment
        FragmentManager fragmentManager = getParentFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.AdminFrameContainer, new AdminReports());
        transaction.addToBackStack(null);
        transaction.commit();
    }

    private void showToast(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        // Clean up resources
        if (logoutDialog != null && logoutDialog.isShowing()) {
            logoutDialog.dismiss();
        }
        binding = null;
        super.onDestroyView();
    }

}