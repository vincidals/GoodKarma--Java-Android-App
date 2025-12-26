package com.example.goodkarma;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.goodkarma.databinding.FragmentAdminDonationManagementBinding;
import com.example.goodkarma.donationsRecycler.Donation;
import com.example.goodkarma.donationsRecycler.DonationAdapter;
import com.example.goodkarma.utils.AdminPrefManager;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminDonationManagement extends Fragment {
    private FragmentAdminDonationManagementBinding binding;
    private FirebaseFirestore db;
    private AdminPrefManager adminPrefManager;
    private RecyclerView donationsRecycler;
    private DonationAdapter donationAdapter;
    private final List<Donation> donationList = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAdminDonationManagementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        adminPrefManager = new AdminPrefManager(requireContext());

        checkLoginStatus();

        // Initialize RecyclerView
        donationsRecycler = binding.donationsRecycler;
        donationsRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        donationAdapter = new DonationAdapter(requireContext(), donationList);
        donationsRecycler.setAdapter(donationAdapter);

        // Load donations
        loadRecyclerData();

        // Handle "Add New Donation" button click
        binding.addnewDonation.setOnClickListener(v -> redirectToAddDonation());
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

    private void loadRecyclerData() {
        if (db == null || !isAdded() || isDetached() || getActivity() == null) {
            return; // Ensure the fragment is still attached and Firestore is initialized
        }

        db.collection("donations")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        donationList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            try {
                                // Safely parse Firestore data
                                String donationId = document.getId();
                                String title = document.getString("title");
                                String imageUrl = document.getString("imageUrl");

                                // Convert status to string (handle null or missing status)
                                Long categoryValue = document.getLong("category");
                                String statusString = getCategoryFromValue(categoryValue);

                                // Create Donation object
                                Donation donation = new Donation(donationId, title, statusString, imageUrl);
                                donationList.add(donation);
                            } catch (Exception e) {
                                Log.e("AdminDonationManagement", "Error parsing donation data", e);
                                Toast.makeText(requireContext(), "Error loading donation data", Toast.LENGTH_SHORT).show();
                            }
                        }
                        donationAdapter.notifyDataSetChanged();
                    } else {
                        Log.e("AdminDonationManagement", "Error loading donations", task.getException());
                        Toast.makeText(requireContext(), "Failed to load donations", Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private String getCategoryFromValue(Long categoryValue) {
        if (categoryValue == null || categoryValue < 0 || categoryValue >= 11) return "Other";
        switch (categoryValue.intValue()) {
            case 1: return "Education";
            case 2: return "Health & Medical";
            case 3: return "Human Rights";
            case 4: return "Social Justice";
            case 5: return "Disaster Relief";
            case 6: return "Humanitarian";
            case 7: return "Arts & Culture";
            case 8: return "Community Development";
            case 9: return "Children & Youth";
            case 10: return "Other";
            default: return "Select Category";
        }
    }

    private void redirectToAddDonation() {
        FragmentManager fragmentManager = getParentFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.AdminFrameContainer, new AdminAddDonation());
        transaction.addToBackStack(null);
        transaction.commit();
    }
}