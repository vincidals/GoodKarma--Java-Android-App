package com.example.goodkarma;

import static android.app.Activity.RESULT_OK;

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
import androidx.fragment.app.Fragment;

import com.example.goodkarma.databinding.FragmentAdminAddDonationBinding;
import com.example.goodkarma.utils.AdminPrefManager;
import com.example.goodkarma.utils.PrefManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminAddDonation extends Fragment {

    private static final int IMAGE_REQUEST = 100;
    private static final int UCROP_REQUEST = 200;

    private FragmentAdminAddDonationBinding binding;
    private FirebaseFirestore db;
    private AdminPrefManager adminPrefManager;
    private Uri selectedImage;
    private final List<String> imageUrls = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAdminAddDonationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        adminPrefManager = new AdminPrefManager(requireContext());

        checkLoginStatus();
        loadSpinners();
        imageLoad();
        addDonation();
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

    private void addDonation() {
        binding.adddonationBtn.setOnClickListener(view -> donationValidations());
    }

    private void donationValidations() {
        String title = binding.donationTitle.getText().toString().trim();
        String charity = binding.donationCharity.getText().toString().trim();
        String description = binding.donationDescription.getText().toString().trim();
        int categoryPosition = binding.donationCategorySpinner.getSelectedItemPosition();

        if (title.isEmpty()) {
            showToast("Please add a Title");
            binding.donationTitle.requestFocus();
        } else if (title.length() < 10) {
            showToast("Please add a valid Title (at least 10 characters)");
            binding.donationTitle.requestFocus();
        } else if (charity.isEmpty()) {
            showToast("Please add a Charity Organizer");
            binding.donationCharity.requestFocus();
        } else if (description.length() < 10) {
            showToast("Please add a valid Description (at least 10 characters)");
            binding.donationDescription.requestFocus();
        } else if (categoryPosition == 0) {
            showToast("Please select a Category for your Donation");
        } else if (selectedImage == null) {
            showToast("Please select an Image for your Donation");
        } else {
            saveDonation(title, charity, description, categoryPosition);
        }
    }

    private void saveDonation(String title, String charity, String description, int categoryPosition) {
        HashMap<String, String> admin = adminPrefManager.getAdmin();
        String adminUname = admin.get("username");

        // Prepare donation data
        Map<String, Object> donationData = new HashMap<>();
        donationData.put("title", title);
        donationData.put("charity", charity);
        donationData.put("description", description);
        donationData.put("category", categoryPosition);
        donationData.put("admin", adminUname);
        donationData.put("status", 1);
        donationData.put("timestamp", System.currentTimeMillis());

        db.collection("donations")
                .add(donationData)
                .addOnSuccessListener(documentReference -> {
                    String docId = documentReference.getId();
                    Log.i("Firebase Log", "Document ID: " + docId);

                    // Upload image
                    uploadImageAndSave(docId, selectedImage);
                })
                .addOnFailureListener(e -> {
                    showToast("Failed to add donation.");
                    binding.adddonationBtn.setEnabled(true);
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
                                showToast("Donation added successfully!");
                                resetUI();
                            })
                            .addOnFailureListener(e -> {
                                showToast("Failed to update Firestore with image.");
                                resetUI();
                            });
                }))
                .addOnFailureListener(e -> {
                    showToast("Failed to upload image.");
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

    private void resetUI() {
        selectedImage = null;
        binding.donationLogoImage.setImageResource(R.drawable.imageuploadpink);
        binding.donationTitle.setText("");
        binding.donationCharity.setText("");
        binding.donationDescription.setText("");
        binding.donationCategorySpinner.setSelection(0);
        binding.adddonationBtn.setEnabled(true);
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