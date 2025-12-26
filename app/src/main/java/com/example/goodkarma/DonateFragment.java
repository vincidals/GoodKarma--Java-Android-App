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
import com.example.goodkarma.databinding.FragmentDonateBinding;
import com.example.goodkarma.userDonations.Donation;
import com.example.goodkarma.userDonations.DonationAdapter;
import com.example.goodkarma.utils.AdminPrefManager;
import com.example.goodkarma.utils.PrefManager;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class DonateFragment extends Fragment {
    private FragmentDonateBinding binding;
    private FirebaseFirestore db;
    private PrefManager prefManager;
    private RecyclerView donationsRecycler;
    private DonationAdapter donationAdapter;
    private final List<Donation> donationList = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDonateBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        prefManager = new PrefManager(requireContext());

        checkLoginStatus();
        donationsRecycler = binding.donationRecyclerView;
        donationsRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        donationAdapter = new DonationAdapter(requireContext(), donationList);
        donationsRecycler.setAdapter(donationAdapter);


        loadRecyclerData();
    }

    private void checkLoginStatus() {
        if (!prefManager.isLoggedIn()) {
            redirectToLogin();
        }
    }

    private void redirectToLogin() {
        startActivity(new Intent(requireContext(), LoginActivity.class));
        requireActivity().finish();
    }

    private void loadRecyclerData() {
        if (db == null || !isAdded() || isDetached() || getActivity() == null) {
            return;
        }
        db.collection("donations")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        donationList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            try {
                                String donationId = document.getId();
                                String title = document.getString("title");
                                String imageUrl = document.getString("imageUrl");
                                String charity = document.getString("charity");

                                // Create Donation object
                                Donation donation = new Donation(donationId, title, charity, imageUrl);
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

}