package com.example.goodkarma;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodkarma.databinding.FragmentAdminListingManagementBinding;
import com.example.goodkarma.adminListingsRecycler.adminItemListing;
import com.example.goodkarma.adminListingsRecycler.adminItemListing_Adapter;
import com.example.goodkarma.profileListingRecyclerviews.profileListing_Adapter;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminListingManagement extends Fragment {

    private FragmentAdminListingManagementBinding binding;
    private FirebaseFirestore db;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAdminListingManagementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        loadListings();
    }

    private void loadListings() {
        RecyclerView listingRecyclerView = binding.adminListingRecyclerView;
        listingRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        List<adminItemListing> adminItemListing = new ArrayList<>();
        adminItemListing_Adapter adapter = new adminItemListing_Adapter(requireContext(),adminItemListing);
        listingRecyclerView.setAdapter(adapter);

        db.collection("listings")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        adminItemListing.clear();

                        for (DocumentSnapshot document : queryDocumentSnapshots) {
                            String title = safeGet(document, "title");
                            List<String> imageUrls = (List<String>) document.get("imageUrls");
                            String imageUrl = (imageUrls != null && !imageUrls.isEmpty()) ? imageUrls.get(0) : null;
                            String listingId = document.getId();
                            int statusValue = safeGetInt(document, "status");
                            String status = (statusValue == 1) ? "Active" : (statusValue == 2) ? "Inactive" : "Blocked by User";
                            int shippingValue = safeGetInt(document, "shipping");
                            String shipping = (shippingValue == 1) ? "Pick Up" : "Delivery";
                            adminItemListing.add(new adminItemListing(title, status, imageUrl, listingId));
                        }

                        adapter.notifyDataSetChanged();
                        Log.d("Firestore", "Loaded " + adminItemListing.size() + " listings.");
                    } else {
                        Log.d("Firestore", "No listings found.");
                    }
                })
                .addOnFailureListener(e -> {
                    showToast("Failed to load listings");
                    Log.e("Firestore", "Error loading listings", e);
                });
    }


    private String safeGet(DocumentSnapshot doc, String key) {
        return doc.contains(key) ? doc.getString(key) : "";
    }

    private int safeGetInt(DocumentSnapshot doc, String key) {
        if (doc.contains(key)) {
            Object value = doc.get(key);
            if (value instanceof Long) {
                return ((Long) value).intValue();
            } else if (value instanceof Integer) {
                return (Integer) value;
            }
        }
        return 0;
    }
    private void showToast(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}