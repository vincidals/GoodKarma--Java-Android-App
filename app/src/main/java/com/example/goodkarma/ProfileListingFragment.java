package com.example.goodkarma;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import com.example.goodkarma.profileListingRecyclerviews.Listing;
import com.example.goodkarma.profileListingRecyclerviews.profileListing_Adapter;
import com.example.goodkarma.databinding.FragmentProfileListingBinding;
import com.example.goodkarma.utils.PrefManager;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProfileListingFragment extends Fragment {
    private FragmentProfileListingBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private PrefManager prefManager;
    private AlertDialog logoutDialog;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentProfileListingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        prefManager = new PrefManager(requireContext());

        checkLoginStatus();
        setupListeners();
        loadListingRecyclerViews();
    }

    private void checkLoginStatus() {
        if (!prefManager.isLoggedIn()) {
            redirectToLogin();
        }
    }

    private void setupListeners() {
        binding.adddonationBtn.setOnClickListener(view -> redirectToAddListingFragment());
    }

    private void redirectToAddListingFragment() {
        db.collection("users")
                .document(auth.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Long status = documentSnapshot.getLong("status");
                        if (status != null && status == 1) {
                            requireActivity().getSupportFragmentManager().beginTransaction()
                                    .replace(R.id.FrameContainer, new AddNewListingFragment())
                                    .addToBackStack(null)
                                    .commit();
                        } else {
                            Snackbar.make(binding.getRoot(), "You cannot add listings because you're blocked by our admins.", Snackbar.LENGTH_LONG).show();
                        }
                    } else {
                        showToast("Failed to fetch user data.");
                    }
                })
                .addOnFailureListener(e -> {
                    showToast("Failed to fetch user data.");
                    Log.e("addListingFragmentRedirect", "Error fetching user data", e);
                });
    }

    private void blockListing(String userId) {
        if (db == null || !isAdded() || isDetached() || getActivity() == null) {
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", 3);

        db.collection("listings")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                            db.collection("listings")
                                    .document(document.getId())
                                    .update(updates)
                                    .addOnSuccessListener(aVoid -> {
                                        showToast("Listing(s) blocked successfully");
                                        loadListingRecyclerViews();
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.e("AdminUserManagement", "Error blocking listing", e);
                                        showToast("Failed to block listing");
                                    });
                        }
                    } else {
                        showToast("No listings found for this user");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("AdminUserManagement", "Error fetching listings", e);
                    showToast("Failed to fetch listings");
                });
    }

    private void unBlockListing(String userId) {
        if (db == null || !isAdded() || isDetached() || getActivity() == null) {
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("status", 1);

        db.collection("listings")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                            db.collection("listings")
                                    .document(document.getId())
                                    .update(updates)
                                    .addOnSuccessListener(aVoid -> {
                                        showToast("Listing(s) blocked successfully");
                                        loadListingRecyclerViews();
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.e("AdminUserManagement", "Error blocking listing", e);
                                        showToast("Failed to block listing");
                                    });
                        }
                    } else {
                        showToast("No listings found for this user");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("AdminUserManagement", "Error fetching listings", e);
                    showToast("Failed to fetch listings");
                });
    }


    private void loadListingRecyclerViews() {
        binding.profilelistingprogressBar.setVisibility(View.VISIBLE);
        RecyclerView listingRecyclerView = binding.listingsRecyclerview;
        listingRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        List<Listing> listingList = new ArrayList<>();
        profileListing_Adapter adapter = new profileListing_Adapter(requireContext(), listingList);
        listingRecyclerView.setAdapter(adapter);

        db.collection("listings")
                .whereEqualTo("userId", auth.getUid())
                .orderBy("timestamp", Query.Direction.DESCENDING) // Sort by timestamp (newest first)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    binding.profilelistingprogressBar.setVisibility(View.GONE);
                    if (!queryDocumentSnapshots.isEmpty()) {
                        listingList.clear(); // Clear the old data first

                        for (DocumentSnapshot document : queryDocumentSnapshots) {
                            String title = safeGet(document, "title");
                            List<String> imageUrls = (List<String>) document.get("imageUrls");
                            String imageUrl = (imageUrls != null && !imageUrls.isEmpty()) ? imageUrls.get(0) : null;
                            String listingId = document.getId();
                            int statusValue = safeGetInt(document, "status");
                            String status = (statusValue == 1) ? "Active" : (statusValue == 2) ? "Inactive" : "Blocked";
                            int shippingValue = safeGetInt(document, "shipping");
                            String shipping = (shippingValue == 1) ? "Pick Up" : "Delivery";
                            listingList.add(new Listing(title, shipping, status, imageUrl, listingId));
                        }

                        adapter.notifyDataSetChanged();
                        Log.d("Firestore", "Loaded " + listingList.size() + " listings.");
                    } else {
                        Log.d("Firestore", "No listings found.");
                    }
                })
                .addOnFailureListener(e -> {
                    binding.profilelistingprogressBar.setVisibility(View.GONE);
                    showToast("Failed to load listings");
                    Log.e("Firestore", "Error loading listings", e);
                });
    }

    private void showToast(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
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

    private void redirectToLogin() {
        startActivity(new Intent(requireContext(), LoginActivity.class));
        requireActivity().finish();
    }

    @Override
    public void onDestroyView() {
        if (logoutDialog != null && logoutDialog.isShowing()) {
            logoutDialog.dismiss();
        }
        binding = null;
        super.onDestroyView();
    }
}