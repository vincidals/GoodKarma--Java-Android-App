package com.example.goodkarma;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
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

import com.bumptech.glide.Glide;
import com.example.goodkarma.databinding.FragmentProfileBinding;
import com.example.goodkarma.profileListingRecyclerviews.Listing;
import com.example.goodkarma.profileListingRecyclerviews.profileListing_Adapter;
import com.example.goodkarma.utils.PrefManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private PrefManager prefManager;
    private AlertDialog logoutDialog;
    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int UCROP_REQUEST_CODE = 2;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        prefManager = new PrefManager(requireContext());

        checkLoginStatus();
        fetchUserData();
        setupLogoutButton();
        editProfileButton();
        profileListingRedirect();
        addNewPFP();
        loadListingRecyclerViews();
    }

    private void checkLoginStatus() {
        if (!prefManager.isLoggedIn()) {
            redirectToLogin();
        }
    }

    private void editProfileButton() {
        if (binding != null) {
            binding.profileEdit.setOnClickListener(v -> showUpdateUserDataConfirmation());
        }
    }

    private void setupLogoutButton() {
        if (binding != null) {
            binding.profileSignOut.setOnClickListener(v -> showLogoutConfirmation());
        }
    }

    private void addNewPFP() {
        if (binding != null) {
            binding.profileCard.setOnClickListener(v -> pickImageFromGallery());
        }
    }

    private void showUpdateUserDataConfirmation() {
        if (getContext() != null) {
            logoutDialog = new AlertDialog.Builder(requireContext())
                    .setTitle("Profile Update Confirmation")
                    .setMessage("Are you sure you want to update your data?")
                    .setPositiveButton("Yes", (dialog, which) -> editProfileProcess())
                    .setNegativeButton("Cancel", null)
                    .create();
            logoutDialog.show();
        }
    }

    private void showLogoutConfirmation() {
        if (getContext() != null) {
            logoutDialog = new AlertDialog.Builder(requireContext())
                    .setTitle("Do you really want to Log Out?")
                    .setMessage("Are you sure?")
                    .setPositiveButton("Yes", (dialog, which) -> logoutUser())
                    .setNegativeButton("Cancel", null)
                    .create();
            logoutDialog.show();
        }
    }

    private void logoutUser() {
        if (auth != null) {
            auth.signOut();
            prefManager.logoutUser();
            showToast("Logged out successfully!");
            redirectToLogin();
        }
    }

    private void redirectToLogin() {
        if (getActivity() != null) {
            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finish();
        }
    }

    private void loadListingRecyclerViews() {
        if (binding == null || auth == null || db == null) {
            Log.e("ProfileFragment", "Binding, auth, or db is null.");
            return;
        }

        RecyclerView listingRecyclerView = binding.profileRecyclerView;
        if (listingRecyclerView == null) {
            Log.e("ProfileFragment", "RecyclerView is null.");
            return;
        }

        listingRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        List<Listing> listingList = new ArrayList<>();
        profileListing_Adapter adapter = new profileListing_Adapter(requireContext(), listingList);
        listingRecyclerView.setAdapter(adapter);

        String userId = auth.getUid();
        if (userId == null) {
            Log.e("ProfileFragment", "User ID is null.");
            showToast("User not logged in.");
            return;
        }

        db.collection("listings")
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(1) // LAST ADDED
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                        listingList.clear();  // Clear the old data first

                        for (DocumentSnapshot document : queryDocumentSnapshots) {
                            String title = safeGet(document, "title");
                            List<String> imageUrls = (List<String>) document.get("imageUrls");
                            String imageUrl = (imageUrls != null && !imageUrls.isEmpty()) ? imageUrls.get(0) : null;
                            String listingId = document.getId();
                            int statusValue = safeGetInt(document, "status");
                            String status = (statusValue == 1) ? "Active" : "Inactive";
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
                    showToast("Failed to load listings");
                    Log.e("Firestore", "Error loading listings", e);
                });
    }

    private void fetchUserData() {
        if (auth == null || db == null) {
            Log.e("ProfileFragment", "Auth or db is null.");
            return;
        }

        String userID = auth.getUid();
        if (userID == null) {
            Log.e("ProfileFragment", "User ID is null.");
            showToast("User not logged in.");
            return;
        }

        db.collection("users").document(userID).get()
                .addOnSuccessListener(this::handleUserData)
                .addOnFailureListener(e -> showToast("Failed to fetch user data: " + e.getMessage()));
    }

    private void handleUserData(DocumentSnapshot documentSnapshot) {
        if (binding == null) {
            Log.e("ProfileFragment", "Binding is null.");
            return;
        }

        if (documentSnapshot.exists()) {
            binding.profileName.setText(safeGet(documentSnapshot, "name"));
            binding.profileNumber.setText(safeGet(documentSnapshot, "mobile"));
            binding.profileEmail.setText(safeGet(documentSnapshot, "email"));

            // Load profile image if available
            String profileImageUrl = documentSnapshot.getString("profileImageUrl");
            if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                Glide.with(requireContext())
                        .load(profileImageUrl)
                        .placeholder(R.drawable.placeholdergk) // Placeholder while loading
                        .into(binding.profileImage);
            }
        } else {
            showToast("No user data found!");
        }
    }

    private void pickImageFromGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            Uri sourceUri = data.getData();
            if (sourceUri != null) {
                startCropActivity(sourceUri);
            }
        } else if (requestCode == UCROP_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            Uri croppedUri = UCrop.getOutput(data);
            if (croppedUri != null) {
                uploadImageToFirebase(croppedUri);
            }
        }
    }

    private void startCropActivity(Uri sourceUri) {
        if (getContext() == null) {
            Log.e("ProfileFragment", "Context is null.");
            return;
        }

        Uri destinationUri = Uri.fromFile(new File(requireContext().getCacheDir(), "cropped.jpg"));

        UCrop.of(sourceUri, destinationUri)
                .withAspectRatio(1, 1)
                .withMaxResultSize(200, 200)
                .start(requireContext(), this, UCROP_REQUEST_CODE);
    }

    private void uploadImageToFirebase(Uri croppedUri) {
        if (auth == null) {
            Log.e("ProfileFragment", "Auth is null.");
            return;
        }

        String userID = auth.getUid();
        if (userID == null) {
            Log.e("ProfileFragment", "User ID is null.");
            showToast("User not logged in.");
            return;
        }

        StorageReference storageRef = FirebaseStorage.getInstance().getReference()
                .child("profilepictures/" + userID + ".jpg");

        storageRef.putFile(croppedUri)
                .addOnSuccessListener(taskSnapshot -> storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    saveProfileImageUrl(uri.toString());
                }))
                .addOnFailureListener(e -> showToast("Failed to upload profile picture: " + e.getMessage()));
    }

    private void saveProfileImageUrl(String downloadUrl) {
        if (auth == null || db == null) {
            Log.e("ProfileFragment", "Auth or db is null.");
            return;
        }

        String userID = auth.getUid();
        if (userID == null) {
            Log.e("ProfileFragment", "User ID is null.");
            showToast("User not logged in.");
            return;
        }

        db.collection("users").document(userID).update("profileImageUrl", downloadUrl)
                .addOnSuccessListener(aVoid -> {
                    showToast("Profile picture updated!");
                    if (binding != null) {
                        Glide.with(requireContext()).load(downloadUrl).into(binding.profileImage);
                    }
                })
                .addOnFailureListener(e -> showToast("Failed to save profile picture URL."));
    }

    private void editProfileProcess() {
        if (binding == null || auth == null || db == null) {
            Log.e("ProfileFragment", "Binding, auth, or db is null.");
            return;
        }

        String email = binding.profileEmail.getText().toString().trim();
        String name = binding.profileName.getText().toString().trim();
        String mobile = binding.profileNumber.getText().toString().trim();

        String userID = auth.getUid();
        if (userID == null) {
            Log.e("ProfileFragment", "User ID is null.");
            showToast("User not logged in.");
            return;
        }

        HashMap<String, Object> user = new HashMap<>();
        user.put("name", name);
        user.put("email", email);
        user.put("mobile", mobile);

        db.collection("users").document(userID).update(user)
                .addOnSuccessListener(aVoid -> {
                    Log.d("TAG", "User successfully updated!");
                    showToast("Profile updated successfully!");
                    prefManager.saveUser(user);
                })
                .addOnFailureListener(e -> {
                    Log.e("TAG", "Error updating user data", e);
                    showToast("Error saving changes.");
                });
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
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

    private void profileListingRedirect() {
        if (binding != null) {
            binding.listingsredirect.setOnClickListener(view -> {
                if (getActivity() != null) {
                    requireActivity().getSupportFragmentManager().beginTransaction()
                            .replace(R.id.FrameContainer, new ProfileListingFragment())
                            .addToBackStack(null)
                            .commit();
                }
            });
        }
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