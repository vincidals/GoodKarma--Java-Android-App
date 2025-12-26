package com.example.goodkarma;

import static androidx.core.content.ContextCompat.getSystemService;

import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.goodkarma.databinding.FragmentHomeBinding;
import com.example.goodkarma.databinding.FragmentSingleItemViewBinding;
import com.example.goodkarma.utils.PrefManager;
import com.example.goodkarma.utils.ShakeToRefreshHelper;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SingleItemFragment extends Fragment {
    private FragmentSingleItemViewBinding binding;
    private String listingId;
    private AlertDialog logoutDialog;
    private PrefManager prefManager;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private String sellerUserId;
    private String listingName;
    private static final String CHANNEL_ID = "C1";
    private static final int NOTIFICATION_ID = 1;
    private static final int REQUEST_CODE_NOTIF = 100;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSingleItemViewBinding.inflate(inflater, container, false);
        View view = binding.getRoot();
        if (getArguments() != null) {
            listingId = getArguments().getString("listingId");
        }
        return view;
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        prefManager = new PrefManager(requireContext());


        checkLoginStatus();
        loadItemDetails();
        wishlistManagement();
        sendMessage();
    }
    private void checkLoginStatus() {
        if (!prefManager.isLoggedIn()) {
            redirectToLogin();
        }
    }
    private void loadItemDetails() {
        db.collection("listings").document(listingId)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        listingName=document.getString("title");
                        binding.ItemMainTitle.setText(listingName);
                        binding.singleItemTitle.setText(listingName);


                        sellerUserId = document.getString("userId");
                        binding.singleItemUser.setText(sellerUserId);

                        Long categoryValue = document.getLong("category");
                        Long conditionValue = document.getLong("condition");
                        binding.singleCategory.setText(getCategoryFromValue(categoryValue));
                        binding.singleCondition.setText(getConditionFromValue(conditionValue));
                        binding.singleItemDescription.setText(document.getString("description"));

                        List<String> imageUrls = (List<String>) document.get("imageUrls");
                        if (imageUrls != null && !imageUrls.isEmpty()) {
                            Glide.with(requireContext()).load(imageUrls.get(0)).into(binding.listingImage1);
                            if (imageUrls.size() > 1) Glide.with(requireContext()).load(imageUrls.get(1)).into(binding.listingImage2);
                            if (imageUrls.size() > 2) Glide.with(requireContext()).load(imageUrls.get(2)).into(binding.listingImage3);
                        }

                        loadMainImage(imageUrls, 0);

                        loadMap(document.getDouble("latitude"), document.getDouble("longitude"));
                    } else {
                        Log.e("Firestore", "No such document exists");
                        showToast("Listing not found.");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error loading listing", e);
                    showToast("Failed to load listing data: " + e.getMessage());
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
    private String getConditionFromValue(Long conditionValue) {
        if (conditionValue == null) return "Other";
        switch (conditionValue.intValue()) {
            case 1: return "New and Unused";
            case 2: return "Gently Used Like New";
            case 3: return "Slightly Used and Functional";
            case 4: return "Well Used But Functional";
            case 5: return "Not Functional";
            default: return "Other";
        }
    }

    private void loadMap(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            Log.e("Map", "Invalid location data");
            return;
        }
        binding.mapView.onCreate(null);
        binding.mapView.getMapAsync(googleMap -> {
            LatLng location = new LatLng(latitude, longitude);
            googleMap.addMarker(new MarkerOptions()
                    .position(location)
                    .title("Listing Location"));
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(location, 12f));

            googleMap.setOnMarkerClickListener(marker -> {
                openGoogleMaps(latitude, longitude);
                return true;
            });
        });
        binding.mapView.setOnClickListener(v -> openGoogleMaps(latitude, longitude));
    }

    private void openGoogleMaps(Double latitude, Double longitude) {
        Uri gmmIntentUri = Uri.parse("google.navigation:q=" + latitude + "," + longitude);
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");


        if (mapIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {

            showToast("Google Maps app is not installed.");
        }
    }

    // Handle image click event
    private void loadImage(List<String> imageUrls) {
        if (imageUrls == null || imageUrls.isEmpty()) return;

        binding.listingImage1.setOnClickListener(v -> loadMainImage(imageUrls, 0));
        if (imageUrls.size() > 1) binding.listingImage2.setOnClickListener(v -> loadMainImage(imageUrls, 1));
        if (imageUrls.size() > 2) binding.listingImage3.setOnClickListener(v -> loadMainImage(imageUrls, 2));
    }

    // Update main image view
    private void loadMainImage(List<String> imageUrls, int index) {
        if (imageUrls == null || imageUrls.isEmpty() || index >= imageUrls.size()) return;
        Glide.with(requireContext()).load(imageUrls.get(index)).into(binding.lisingImageMain);
    }

    private void wishlistManagement() {
        db.collection("wishlist")
                .whereEqualTo("userId", auth.getUid())
                .whereEqualTo("listingId", listingId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        binding.addToWishlist.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.pink));
                        binding.addToWishlist.setColorFilter(ContextCompat.getColor(requireContext(), R.color.pink));
                        binding.addToWishlist.setOnClickListener(view -> removeFromWishlist());
                    } else {
                        // Item not in wishlist, set transparent background and pink text
                        binding.addToWishlist.setBackgroundColor(Color.TRANSPARENT);
                        binding.addToWishlist.setColorFilter(ContextCompat.getColor(requireContext(), R.color.grey));
                        binding.addToWishlist.setOnClickListener(view -> addToWishlist());
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("Wishlist", "Failed to check wishlist", e);
                    showToast("Error checking wishlist");
                });
    }

    private void addToWishlist() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Add to Your Collection?")
                .setMessage("Do you want to save this item to Your Collection?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    Map<String, Object> wishlistItem = new HashMap<>();
                    wishlistItem.put("userId", auth.getUid());
                    wishlistItem.put("listingId", listingId);
                    wishlistItem.put("timestamp", System.currentTimeMillis());

                    db.collection("wishlist")
                            .add(wishlistItem)
                            .addOnSuccessListener(documentReference -> {
                                showToast("Added to Wishlist!");
                                wishlistManagement();
                                showWishlistNotification();
                            })
                            .addOnFailureListener(e -> {
                                showToast("Failed to add to Your Collection");
                                Log.e("Wishlist", "Error adding to wishlist", e);
                            });
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void showWishlistNotification() {
        //NOTIF PERMISSION
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, REQUEST_CODE_NOTIF);
                return;
            }
        }

        NotificationManager notificationManager = (NotificationManager) requireContext().getSystemService(Context.NOTIFICATION_SERVICE);

        if (notificationManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel notificationChannel = new NotificationChannel(
                        CHANNEL_ID,
                        "Wishlist Notifications",
                        NotificationManager.IMPORTANCE_DEFAULT
                );
                notificationManager.createNotificationChannel(notificationChannel);
            }

            Intent intent = new Intent(requireContext(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                    requireContext(),
                    100,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(requireContext(), CHANNEL_ID)
                    .setContentTitle("Item Added to Your Collection")
                    .setContentText(listingName + " has been added to Your Collection!")
                    .setSmallIcon(R.mipmap.ic_launcher_round)
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true);

            notificationManager.notify(NOTIFICATION_ID, notificationBuilder.build());
        }
    }


    private void removeFromWishlist() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Remove from Your Collection?")
                .setMessage("Are you sure you want to remove this item from Your Collection?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    db.collection("wishlist")
                            .whereEqualTo("userId", auth.getUid())
                            .whereEqualTo("listingId", listingId)
                            .get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {
                                if (queryDocumentSnapshots.isEmpty()) {
                                    showToast("Item not in Wishlist!");
                                    return;
                                }

                                for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                                    db.collection("wishlist").document(document.getId()).delete()
                                            .addOnSuccessListener(aVoid -> {
                                                showToast("Removed from Wishlist 💔");
                                                wishlistManagement(); // Refresh button style
                                            })
                                            .addOnFailureListener(e -> Log.e("Wishlist", "Error removing from wishlist", e));
                                }
                            })
                            .addOnFailureListener(e -> {
                                showToast("Failed to remove from Your Collection");
                                Log.e("Wishlist", "Error removing item", e);
                            });
                })
                .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void sendMessage() {
        binding.chatwithSeller.setOnClickListener(v ->{
            if (sellerUserId == null) {
                showToast("Error: Unable to start chat, seller not found.");

            } else if(sellerUserId.equals(auth.getUid())){
                showToast("You cannot chat with yourself.");
            }
            else {
                startChat();
            }
        });
    }

    private void startChat() {
        ChatFragment chatFragment = new ChatFragment();

        Bundle bundle = new Bundle();
        bundle.putString("userId", sellerUserId);
        chatFragment.setArguments(bundle);

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.FrameContainer, chatFragment)
                .addToBackStack(null)
                .commit();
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

