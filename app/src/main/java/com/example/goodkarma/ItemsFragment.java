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
import com.example.goodkarma.databinding.FragmentItemsBinding;
import com.example.goodkarma.itemListingRecyclerviews.itemListing;
import com.example.goodkarma.itemListingRecyclerviews.itemListing_Adapter;
import com.example.goodkarma.utils.PrefManager;
import com.example.goodkarma.utils.ShakeToRefreshHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.List;

public class ItemsFragment extends Fragment {

    private FragmentItemsBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private PrefManager prefManager;
    private AlertDialog logoutDialog;
    private ShakeToRefreshHelper shakeToRefreshHelper;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentItemsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (shakeToRefreshHelper != null) {
            shakeToRefreshHelper.disableShakeToRefresh();
        }

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        prefManager = new PrefManager(requireContext());

        shakeToRefreshHelper = new ShakeToRefreshHelper(requireContext());
        shakeToRefreshHelper.enableShakeToRefresh(this::loadItemListingRecyclerViews2);
        checkLoginStatus();
        loadItemListingRecyclerViews();
    }

    private void checkLoginStatus() {
        if (!prefManager.isLoggedIn()) {
            redirectToLogin();
        }
    }

    private void loadItemListingRecyclerViews2() {
        if (auth == null || db == null || binding == null) {
            Log.e("ItemsFragment", "Initialization error: auth, db, or binding is null.");
            return;
        }

        String currentUserId = auth.getUid();
        if (currentUserId == null) {
            Log.e("ItemsFragment", "Current user ID is null.");
            showToast("User not logged in.");
            return;
        }

        RecyclerView itemRecyclerview = binding.itemRecyclerView;
        if (itemRecyclerview == null) {
            Log.e("ItemsFragment", "RecyclerView is null.");
            return;
        }

        itemRecyclerview.setLayoutManager(new LinearLayoutManager(requireContext()));

        List<itemListing> itemListingList = new ArrayList<>();
        itemListing_Adapter adapter = new itemListing_Adapter(requireContext(), itemListingList, (position, listingId) -> {
            Log.d("ItemFragment", "Item clicked at position: " + position + " | Listing ID: " + listingId);
            Bundle bundle = new Bundle();
            bundle.putString("listingId", listingId);
            SingleItemFragment singleItemFragment = new SingleItemFragment();
            singleItemFragment.setArguments(bundle);
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.FrameContainer, singleItemFragment)
                    .addToBackStack(null)
                    .commit();
        });
        itemRecyclerview.setAdapter(adapter);

        db.collection("wishlist")
                .whereEqualTo("userId", currentUserId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        List<String> wishlistListingIds = new ArrayList<>();
                        for (DocumentSnapshot document : task.getResult()) {
                            String listingId = document.getString("listingId");
                            if (listingId != null) {
                                wishlistListingIds.add(listingId);
                            }
                        }

                        if (wishlistListingIds.isEmpty()) {
                            Log.d("Firestore", "No wishlist items found.");
                            showToast("No wishlist items found.");
                            return;
                        }

                        db.collection("listings")
                                .whereIn(FieldPath.documentId(), wishlistListingIds)
                                .get()
                                .addOnCompleteListener(listingTask -> {
                                    if (listingTask.isSuccessful() && listingTask.getResult() != null) {
                                        itemListingList.clear();

                                        for (DocumentSnapshot document : listingTask.getResult()) {
                                            String title = document.getString("title");
                                            List<String> imageUrls = (List<String>) document.get("imageUrls");
                                            String imageUrl = (imageUrls != null && !imageUrls.isEmpty()) ? imageUrls.get(0) : null;
                                            String listingId = document.getId();

                                            Long categoryValue = document.getLong("category");
                                            String category = getCategoryFromValue(categoryValue);

                                            Long shippingValue = document.getLong("shipping");
                                            String shipping = (shippingValue != null && shippingValue == 1) ? "Pick Up" : "Delivery";

                                            itemListingList.add(new itemListing(title, shipping, category, imageUrl, listingId));
                                        }

                                        adapter.notifyDataSetChanged();
                                        Log.d("Firestore", "Loaded " + itemListingList.size() + " wishlist listings.");
                                    } else {
                                        Log.e("Firestore", "Error loading wishlist listings", listingTask.getException());
                                        showToast("Failed to load wishlist listings");
                                    }
                                });
                    } else {
                        Log.e("Firestore", "Error fetching wishlist", task.getException());
                        showToast("Failed to fetch wishlist items");
                    }
                });
    }

    private void loadItemListingRecyclerViews() {
        if (binding == null) {
            Log.e("ItemsFragment", "Binding is null.");
            return;
        }

        binding.itemsprogressBar.setVisibility(View.VISIBLE);

        String currentUserId = auth.getUid();
        if (currentUserId == null) {
            Log.e("ItemsFragment", "Current user ID is null.");
            showToast("User not logged in.");
            binding.itemsprogressBar.setVisibility(View.GONE);
            return;
        }

        RecyclerView itemRecyclerview = binding.itemRecyclerView;
        if (itemRecyclerview == null) {
            Log.e("ItemsFragment", "RecyclerView is null.");
            binding.itemsprogressBar.setVisibility(View.GONE);
            return;
        }

        itemRecyclerview.setLayoutManager(new LinearLayoutManager(requireContext()));

        List<itemListing> itemListingList = new ArrayList<>();
        itemListing_Adapter adapter = new itemListing_Adapter(requireContext(), itemListingList, (position, listingId) -> {
            Log.d("ItemFragment", "Item clicked at position: " + position + " | Listing ID: " + listingId);
            Bundle bundle = new Bundle();
            bundle.putString("listingId", listingId);
            SingleItemFragment singleItemFragment = new SingleItemFragment();
            singleItemFragment.setArguments(bundle);
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.FrameContainer, singleItemFragment)
                    .addToBackStack(null)
                    .commit();
        });
        itemRecyclerview.setAdapter(adapter);

        db.collection("wishlist")
                .whereEqualTo("userId", currentUserId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        List<String> wishlistListingIds = new ArrayList<>();
                        for (DocumentSnapshot document : task.getResult()) {
                            String listingId = document.getString("listingId");
                            if (listingId != null) {
                                wishlistListingIds.add(listingId);
                            }
                        }

                        if (wishlistListingIds.isEmpty()) {
                            binding.itemsprogressBar.setVisibility(View.GONE);
                            Log.d("Firestore", "No wishlist items found.");
                            showToast("No wishlist items found.");
                            return;
                        }

                        db.collection("listings")
                                .whereIn(FieldPath.documentId(), wishlistListingIds)
                                .get()
                                .addOnCompleteListener(listingTask -> {
                                    binding.itemsprogressBar.setVisibility(View.GONE);

                                    if (listingTask.isSuccessful() && listingTask.getResult() != null) {
                                        itemListingList.clear();

                                        for (DocumentSnapshot document : listingTask.getResult()) {
                                            String title = document.getString("title");
                                            List<String> imageUrls = (List<String>) document.get("imageUrls");
                                            String imageUrl = (imageUrls != null && !imageUrls.isEmpty()) ? imageUrls.get(0) : null;
                                            String listingId = document.getId();

                                            Long categoryValue = document.getLong("category");
                                            String category = getCategoryFromValue(categoryValue);

                                            Long shippingValue = document.getLong("shipping");
                                            String shipping = (shippingValue != null && shippingValue == 1) ? "Pick Up" : "Delivery";

                                            itemListingList.add(new itemListing(title, shipping, category, imageUrl, listingId));
                                        }

                                        adapter.notifyDataSetChanged();
                                        Log.d("Firestore", "Loaded " + itemListingList.size() + " wishlist listings.");
                                    } else {
                                        Log.e("Firestore", "Error loading wishlist listings", listingTask.getException());
                                        showToast("Failed to load wishlist listings");
                                    }
                                });
                    } else {
                        binding.itemsprogressBar.setVisibility(View.GONE);
                        Log.e("Firestore", "Error fetching wishlist", task.getException());
                        showToast("Failed to fetch wishlist items");
                    }
                });
    }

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
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    private void redirectToLogin() {
        if (getActivity() != null) {
            startActivity(new Intent(getActivity(), LoginActivity.class));
            getActivity().finish();
        }
    }

    @Override
    public void onDestroyView() {
        if (logoutDialog != null && logoutDialog.isShowing()) {
            logoutDialog.dismiss();
        }
        if (shakeToRefreshHelper != null) {
            shakeToRefreshHelper.disableShakeToRefresh();
        }
        binding = null;
        super.onDestroyView();
    }
}