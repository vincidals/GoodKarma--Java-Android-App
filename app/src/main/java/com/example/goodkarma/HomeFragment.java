package com.example.goodkarma;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.goodkarma.databinding.FragmentHomeBinding;
import com.example.goodkarma.homeListingRecyclerviews.profileListingRecyclerviews.homeListing;
import com.example.goodkarma.homeListingRecyclerviews.profileListingRecyclerviews.homeListing_Adapter;
import com.example.goodkarma.utils.PrefManager;
import com.example.goodkarma.utils.ShakeToRefreshHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private PrefManager prefManager;
    private AlertDialog logoutDialog;
    private ShakeToRefreshHelper shakeToRefreshHelper;
    private boolean isViewCreated = false;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        isViewCreated = true;

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        prefManager = new PrefManager(requireContext());

        initializeShakeToRefresh();
        checkLoginStatus();
        loadHomeListingRecyclerViews();
        binding.sortBtn.setOnClickListener(v -> redirectToSort());
    }

    private void checkLoginStatus() {
        if (!prefManager.isLoggedIn()) {
            redirectToLogin();
        }
    }

    private void initializeShakeToRefresh() {
        shakeToRefreshHelper = new ShakeToRefreshHelper(requireContext());
        shakeToRefreshHelper.enableShakeToRefresh(() -> {
            if (isAdded() && binding != null) {
                loadHomeListingRecyclerViews();
            }
        });
    }

    private void loadHomeListingRecyclerViews() {
        binding.homeprogressBar.setVisibility(View.VISIBLE);

        if (!isViewCreated || binding == null || !isAdded()) {
            Log.w("HomeFragment", "Attempted to load listings while view is not ready");
            return;
        }

        RecyclerView homeRecyclerview = binding.homeRecyclerView;
        if (homeRecyclerview == null) {
            Log.e("HomeFragment", "RecyclerView not found in binding");
            return;
        }
        homeRecyclerview.setLayoutManager(new GridLayoutManager(requireContext(), 2));

        List<homeListing> homeListingList = new ArrayList<>();
        homeListing_Adapter adapter = new homeListing_Adapter(requireContext(), homeListingList, (position, listingId) -> {
            if (!isAdded()) return;

            Log.d("HomeFragment", "Item clicked at position: " + position + " | Listing ID: " + listingId);
            Bundle bundle = new Bundle();
            bundle.putString("listingId", listingId);
            SingleItemFragment singleItemFragment = new SingleItemFragment();
            singleItemFragment.setArguments(bundle);
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.FrameContainer, singleItemFragment)
                    .addToBackStack(null)
                    .commit();
        });
        homeRecyclerview.setAdapter(adapter);

        db.collection("listings")
                .whereEqualTo("status",1)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .addOnCompleteListener(task -> {
                    binding.homeprogressBar.setVisibility(View.GONE);

                    if (!isAdded() || binding == null) {
                        Log.w("HomeFragment", "Fragment no longer active, ignoring Firestore response");
                        return;
                    }

                    if (task.isSuccessful()) {
                        QuerySnapshot queryDocumentSnapshots = task.getResult();
                        if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                            homeListingList.clear();

                            for (DocumentSnapshot document : queryDocumentSnapshots) {
                                String title = document.getString("title");
                                List<String> imageUrls = (List<String>) document.get("imageUrls");
                                String imageUrl = (imageUrls != null && !imageUrls.isEmpty()) ? imageUrls.get(0) : null;
                                String listingId = document.getId();

                                // Handle category safely
                                Long categoryValue = document.getLong("category");
                                String category = getCategoryFromValue(categoryValue);

                                // Handle shipping safely
                                Long shippingValue = document.getLong("shipping");
                                String shipping = (shippingValue != null && shippingValue == 1) ? "Pick Up" : "Delivery";

                                homeListingList.add(new homeListing(title, shipping, category, imageUrl, listingId));
                            }

                            adapter.notifyDataSetChanged();
                            Log.d("Firestore", "Loaded " + homeListingList.size() + " listings.");
                        } else {
                            Log.d("Firestore", "No listings found.");
                        }
                    } else {
                        Log.e("Firestore", "Error loading listings", task.getException());
                        showToast("Failed to load listings");
                    }
                });
    }

    @Override
    public void onDestroyView() {
        isViewCreated = false;
        if (shakeToRefreshHelper != null) {
            shakeToRefreshHelper.disableShakeToRefresh();
        }
        if (logoutDialog != null && logoutDialog.isShowing()) {
            logoutDialog.dismiss();
        }
        binding = null;
        super.onDestroyView();
    }


    // Helper method for category conversion
    private String getCategoryFromValue(Long categoryValue) {
        if (categoryValue == null) return "Other";
        switch (categoryValue.intValue()) {
            case 1: return "Furniture";
            case 2: return "Clothing";
            case 3: return "Electronics";
            case 4: return "Books and Stationery";
            case 5: return "Baby Items";
            case 6: return "Medical Equipment";
            case 7: return "Office Supplies";
            default: return "Other";
        }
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

    private void redirectToSort(){
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.FrameContainer, new SortFragment())
                .addToBackStack(null)
                .commit();
    }



}