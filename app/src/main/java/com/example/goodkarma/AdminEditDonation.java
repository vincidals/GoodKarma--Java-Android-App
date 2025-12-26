package com.example.goodkarma;

import static android.app.Activity.RESULT_OK;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.activity.OnBackPressedCallback;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.goodkarma.databinding.FragmentAdminEditDonationBinding;
import com.example.goodkarma.donationsRecycler.Donation;
import com.example.goodkarma.utils.AdminPrefManager;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AdminEditDonation extends Fragment {

    private FragmentAdminEditDonationBinding binding;
    private FirebaseFirestore db;
    private AdminPrefManager adminPrefManager;
    private final Donation donation;
    private Uri selectedImage;

    private final String donationId;

    private static final int IMAGE_REQUEST = 100;
    private static final int UCROP_REQUEST = 200;

    public AdminEditDonation(Donation donation) {
        this.donation = donation;
        this.donationId = donation.getDonationId();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAdminEditDonationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        adminPrefManager = new AdminPrefManager(requireContext());

        checkLoginStatus();
        loadSpinners();
        prefillFields();
        imageLoad();
        updateDonation();

        binding.donationCancel.setOnClickListener(v -> redirectToCharityManagement());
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

    private void redirectToCharityManagement() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Confirmation")
                .setMessage("Are you sure you want to leave? Unsaved changes will be lost!")
                .setPositiveButton("Yes, exit", (dialog, which) -> {
                    requireActivity().getSupportFragmentManager().popBackStack();
                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    public void onResume() {
        super.onResume();
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                redirectToCharityManagement();
            }
        });
    }

    private void prefillFields() {
        if (donationId == null) {
            showToast("Donation ID is missing!");
            return;
        }

        db.collection("donations").document(donationId)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        binding.donationTitle.setText(document.getString("title"));
                        binding.donationCharity.setText(document.getString("charity"));
                        binding.donationDescription.setText(document.getString("description"));

                        Long categoryValue = document.getLong("category");
                        if (categoryValue != null) {
                            binding.donationCategorySpinner.setSelection(categoryValue.intValue());
                        }

                        String imageUrl = document.getString("imageUrl");
                        if (imageUrl != null && !imageUrl.isEmpty()) {
                            Glide.with(requireContext()).load(imageUrl).into(binding.donationLogoImage);
                        }
                    } else {
                        showToast("Donation not found!");
                    }
                })
                .addOnFailureListener(e -> {
                    showToast("Failed to load donation details!");
                    Log.e("AdminEditDonation", "Error loading donation details", e);
                });
    }

    private void updateDonation() {
        binding.adddonationBtn.setOnClickListener(view -> {
            String title = binding.donationTitle.getText().toString().trim();
            String charity = binding.donationCharity.getText().toString().trim();
            String description = binding.donationDescription.getText().toString().trim();
            int categoryPosition = binding.donationCategorySpinner.getSelectedItemPosition();

            if (validateFields(title, charity, description, categoryPosition)) {
                saveUpdatedDonation(title, charity, description, categoryPosition);
            }
        });
    }

    private boolean validateFields(String title, String charity, String description, int categoryPosition) {
        if (title.isEmpty() || title.length() < 10) {
            showToast("Please add a valid Title (at least 10 characters)");
            return false;
        } else if (charity.isEmpty()) {
            showToast("Please add a Charity Organizer");
            return false;
        } else if (description.length() < 10) {
            showToast("Please add a valid Description (at least 10 characters)");
            return false;
        } else if (categoryPosition == 0) {
            showToast("Please select a Category for your Donation");
            return false;
        }
        return true;
    }

    private void saveUpdatedDonation(String title, String charity, String description, int categoryPosition) {
        Map<String, Object> donationData = new HashMap<>();
        donationData.put("title", title);
        donationData.put("charity", charity);
        donationData.put("description", description);
        donationData.put("category", categoryPosition);

        db.collection("donations").document(donationId)
                .update(donationData)
                .addOnSuccessListener(aVoid -> {
                    showToast("Donation updated successfully!");
                    if (selectedImage != null) {
                        uploadImageAndSave(donationId, selectedImage);
                    } else {
                        requireActivity().getSupportFragmentManager().popBackStack();
                    }
                })
                .addOnFailureListener(e -> {
                    showToast("Failed to update donation.");
                    Log.e("AdminEditDonation", "Error updating donation", e);
                });
    }

    private void uploadImageAndSave(String docId, Uri imageUri) {
        StorageReference storageReference = FirebaseStorage.getInstance().getReference();
        StorageReference imageRef = storageReference.child("donation_images/" + docId + ".png");

        imageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> imageRef.getDownloadUrl().addOnSuccessListener(downloadUri -> {
                    db.collection("donations").document(docId)
                            .update("imageUrl", downloadUri.toString())
                            .addOnSuccessListener(unused -> {
                                showToast("Image updated successfully!");
                                requireActivity().getSupportFragmentManager().popBackStack();
                            })
                            .addOnFailureListener(e -> {
                                showToast("Failed to update image URL.");
                                Log.e("AdminEditDonation", "Error updating image URL", e);
                            });
                }))
                .addOnFailureListener(e -> {
                    showToast("Failed to upload image.");
                    Log.e("AdminEditDonation", "Error uploading image", e);
                });
    }

    private void imageLoad() {
        binding.donationLogoImage.setOnClickListener(view -> selectImage());
    }

    private void selectImage() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, IMAGE_REQUEST);
    }

    private void startCrop(Uri sourceUri) {
        String destinationFileName = "cropped_image_" + System.currentTimeMillis() + ".jpg";
        File file = new File(requireContext().getCacheDir(), destinationFileName);
        Uri destinationUri = Uri.fromFile(file);

        UCrop.of(sourceUri, destinationUri)
                .withAspectRatio(1, 1)
                .withMaxResultSize(500, 500)
                .withOptions(getCropOptions())
                .start(requireContext(), this, UCROP_REQUEST);
    }

    private UCrop.Options getCropOptions() {
        UCrop.Options options = new UCrop.Options();
        options.setCompressionQuality(50);
        options.setHideBottomControls(false);
        options.setFreeStyleCropEnabled(false);
        return options;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == IMAGE_REQUEST && data != null && data.getData() != null) {
                startCrop(data.getData());
            } else if (requestCode == UCROP_REQUEST && data != null) {
                handleCroppedImage(UCrop.getOutput(data));
            }
        } else if (resultCode == UCrop.RESULT_ERROR) {
            if (data != null) {
                Throwable error = UCrop.getError(data);
                if (error != null) {
                    showToast("Image cropping failed: " + error.getMessage());
                }
            }
        }
    }

    private void handleCroppedImage(Uri croppedUri) {
        if (croppedUri != null) {
            selectedImage = croppedUri;
            binding.donationLogoImage.setImageURI(croppedUri);
        }
    }

    private void loadSpinners() {
        ArrayList<String> category = new ArrayList<>();
        category.add("Select Category");
        category.add("Education");
        category.add("Health & Medical");
        category.add("Human Rights");
        category.add("Social Justice");
        category.add("Disaster Relief");
        category.add("Humanitarian");
        category.add("Arts & Culture");
        category.add("Community Development");
        category.add("Children & Youth");
        category.add("Other");

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, category);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        binding.donationCategorySpinner.setAdapter(categoryAdapter);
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