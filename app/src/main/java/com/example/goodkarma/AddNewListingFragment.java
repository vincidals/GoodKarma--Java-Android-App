package com.example.goodkarma;

import static android.app.Activity.RESULT_OK;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.example.goodkarma.utils.PayHere_Hash;
import com.example.goodkarma.databinding.FragmentAddNewListingBinding;
import com.example.goodkarma.utils.PrefManager;
import com.example.goodkarma.utils.ShakeToRefreshHelper;
import com.firebase.geofire.GeoFireUtils;
import com.firebase.geofire.GeoLocation;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.StatusResponse;

public class AddNewListingFragment extends Fragment {

    private static final String TAG = "AddNewListingFragment";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private static final int IMAGE_REQUEST_1 = 100;
    private static final int IMAGE_REQUEST_2 = 200;
    private static final int IMAGE_REQUEST_3 = 300;
    private static final int PAYHERE_REQUEST = 400;
    private static final int UCROP_REQUEST_1 = 500;
    private static final int UCROP_REQUEST_2 = 600;
    private static final int UCROP_REQUEST_3 = 700;

    private FragmentAddNewListingBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private PrefManager prefManager;
    private GoogleMap mMap;
    private Marker currentMarker;
    private FusedLocationProviderClient fusedLocationProviderClient;
    private Uri selectedImage_1, selectedImage_2, selectedImage_3;
    private final List<Uri> imageUriList = new ArrayList<>();
    private final List<String> imageUrls = new ArrayList<>();
    private ShakeToRefreshHelper shakeToRefreshHelper;



    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAddNewListingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        cancelRedirect();
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        showExitConfirmation();
                    }
                });

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        prefManager = new PrefManager(requireContext());
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(requireContext());

        shakeToRefreshHelper = new ShakeToRefreshHelper(requireContext());
        shakeToRefreshHelper.enableShakeToRefresh(this::resetUI);


        checkLoginStatus();
        loadSpinners();
        loadMap();
        imageLoad();
        addListing();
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

    private void addListing() {
        binding.addlistingBtn.setOnClickListener(view -> itemValidations());
    }

    private void loadMap() {
        SupportMapFragment supportMapFragment = new SupportMapFragment();
        FragmentManager fragmentManager = getChildFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.add(R.id.MapFrame, supportMapFragment);
        fragmentTransaction.commit();

        supportMapFragment.getMapAsync(googleMap -> {
            mMap = googleMap;
            mMap.getUiSettings().setZoomControlsEnabled(true);

            if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
                return;
            }

            mMap.setMyLocationEnabled(true);
            getUserLocation();
            mMap.setOnMapClickListener(this::updateMarker);
        });
    }

    private void getUserLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationProviderClient.getLastLocation()
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            updateMarker(new LatLng(location.getLatitude(), location.getLongitude()));
                        }
                    });
        }
    }

    private void updateMarker(LatLng latLng) {
        if (mMap == null) return;
        if (currentMarker != null) currentMarker.remove();
        currentMarker = mMap.addMarker(new MarkerOptions().position(latLng).title("Selected Location"));
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));
    }

    private void imageLoad() {
        binding.itemImage1.setOnClickListener(view -> selectImage(IMAGE_REQUEST_1));
        binding.itemImage2.setOnClickListener(view -> selectImage(IMAGE_REQUEST_2));
        binding.itemImage3.setOnClickListener(view -> selectImage(IMAGE_REQUEST_3));
    }

    private void itemValidations() {
        String title = binding.itemTitle.getText().toString().trim();
        String description = binding.itemDescription.getText().toString().trim();
        int categoryPosition = binding.categorySpinner.getSelectedItemPosition();
        int conditionPosition = binding.conditionSpinner.getSelectedItemPosition();
        boolean isShippingOptionSelected = binding.ShippingOption.getCheckedChipId() != -1;

        if (title.isEmpty()) {
            showToast("Please add a Title");
            binding.itemTitle.requestFocus();
        } else if (title.length() < 10) {
            showToast("Please add a valid Title (at least 10 characters)");
            binding.itemTitle.requestFocus();
        } else if (description.length() < 10) {
            showToast("Please add a valid Description (at least 10 characters)");
            binding.itemDescription.requestFocus();
        } else if (categoryPosition == 0) {
            showToast("Please select a Category for your Item");
        } else if (conditionPosition == 0) {
            showToast("Please select the Condition of your Item");
        } else if (!isShippingOptionSelected) {
            showToast("Please select a Shipping Option");
        } else if (currentMarker == null) {
            showToast("Please select a Location on the Map");
        } else {
            String merchatId = "1229021";//Minis ID
            String merchantSecret = "MzEzMDkwMzYwODQ3OTMwMzg5MDM1NTY3MTE3MjgxODYxMzg0NzE="; //Minis Secret
            String listingId = db.collection("listings").document().getId();
            HashMap<String, String> user = prefManager.getUser();
            String name = user.get("name");
            String email = user.get("email");
            String mobile = user.get("mobile");
            String listingPrice = new DecimalFormat("0.00").format(Double.parseDouble("250"));
            String merchantHash = PayHere_Hash.generateMD5(merchatId + listingId + listingPrice + "LKR" + (merchantSecret).toUpperCase());

            InitRequest req = new InitRequest();
            req.setMerchantId(merchatId);       // Merchant ID
            req.setCurrency("LKR");             // Currency code LKR/USD/GBP/EUR/AUD
            req.setAmount(250.00);             // Final Amount to be charged
            req.setOrderId(listingId);        // Unique Reference ID
            req.setItemsDescription(description);  // Item description title
            req.setCustom1("");
            req.setCustom2("2");
            req.getCustomer().setFirstName(name);
            req.getCustomer().setLastName("");
            req.setMerchantSecret(merchantHash);
            req.getCustomer().setEmail(email);
            req.getCustomer().setPhone(mobile);
            req.getCustomer().getAddress().setAddress("");
            req.getCustomer().getAddress().setCity("");
            req.getCustomer().getAddress().setCountry("Sri Lanka");

            Intent intent = new Intent(requireContext(), PHMainActivity.class);
            intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);
            PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);
            startActivityForResult(intent, PAYHERE_REQUEST);
        }
    }
    private void selectImage(int requestCode) {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, requestCode);
    }

    private void startCrop(Uri sourceUri, int requestCode) {
        String destinationFileName = "cropped_image_" + System.currentTimeMillis() + ".jpg";
        File file = new File(requireContext().getCacheDir(), destinationFileName);
        Uri destinationUri = Uri.fromFile(file);

        UCrop.of(sourceUri, destinationUri)
                .withAspectRatio(1, 1)
                .withMaxResultSize(500, 500)
                .withOptions(getCropOptions())
                .start(requireContext(), this, requestCode);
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
            if (requestCode == IMAGE_REQUEST_1 && data != null && data.getData() != null) {
                startCrop(data.getData(), UCROP_REQUEST_1);
            } else if (requestCode == IMAGE_REQUEST_2 && data != null && data.getData() != null) {
                startCrop(data.getData(), UCROP_REQUEST_2);
            } else if (requestCode == IMAGE_REQUEST_3 && data != null && data.getData() != null) {
                startCrop(data.getData(), UCROP_REQUEST_3);
            } else if (requestCode == UCROP_REQUEST_1 && data != null) {
                handleCroppedImage(UCrop.getOutput(data), 1);
            } else if (requestCode == UCROP_REQUEST_2 && data != null) {
                handleCroppedImage(UCrop.getOutput(data), 2);
            } else if (requestCode == UCROP_REQUEST_3 && data != null) {
                handleCroppedImage(UCrop.getOutput(data), 3);
            } else if (requestCode == PAYHERE_REQUEST && data != null && data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)) {
                showToast("Payhere data has been received and redirecting to handlePayHereResponse()");
                handlePayHereResponse(data);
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



    private void cancelRedirect() {
        if (binding != null) {
            binding.cancelBtn.setOnClickListener(view -> showExitConfirmation());
        }
    }

    private void showExitConfirmation() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Exit listing creation?")
                .setMessage("Are you sure you want to leave? Any unsaved listing will be lost!")
                .setPositiveButton("Yes, leave", (dialog, which) -> navigateToProfileListing())
                .setNegativeButton("No, continue", null)
                .show();
    }

    private void navigateToProfileListing() {
        if (getActivity() != null) {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.FrameContainer, new ProfileListingFragment())
                    .addToBackStack(null)
                    .commit();
        }
    }


    private void handleCroppedImage(Uri croppedUri, int imageNumber) {
        if (croppedUri != null) {
            switch (imageNumber) {
                case 1:
                    selectedImage_1 = croppedUri;
                    binding.itemImage1.setImageURI(croppedUri);
                    binding.itemImageMain.setImageURI(croppedUri);
                    break;
                case 2:
                    selectedImage_2 = croppedUri;
                    binding.itemImage2.setImageURI(croppedUri);
                    break;
                case 3:
                    selectedImage_3 = croppedUri;
                    binding.itemImage3.setImageURI(croppedUri);
                    break;
            }
        }
    }
    private void handlePayHereResponse(Intent data) {
        PHResponse<StatusResponse> response = (PHResponse<StatusResponse>) data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);

        if (response != null && response.isSuccess()) {
            double latitude = mMap.getCameraPosition().target.latitude;
            double longitude = mMap.getCameraPosition().target.longitude;
            String geohash = GeoFireUtils.getGeoHashForLocation(new GeoLocation(latitude, longitude));
            String userId = auth.getCurrentUser().getUid();

            // Prepare listing data
            Map<String, Object> listingData = new HashMap<>();
            listingData.put("title", binding.itemTitle.getText().toString().trim());
            listingData.put("description", binding.itemDescription.getText().toString().trim());
            listingData.put("category", binding.categorySpinner.getSelectedItemPosition());
            listingData.put("condition", binding.conditionSpinner.getSelectedItemPosition());
            listingData.put("shipping", binding.ShippingOption.getCheckedChipId() == R.id.Pick_Up ? 1 : 2);
            listingData.put("userId", userId);
            listingData.put("latitude", latitude);
            listingData.put("longitude", longitude);
            listingData.put("geohash", geohash);
            listingData.put("status", 1);
            listingData.put("timestamp", System.currentTimeMillis());

            db.collection("listings")
                    .add(listingData)
                    .addOnSuccessListener(documentReference -> {
                        String docId = documentReference.getId();
                        Log.i("Firebase Log", "Document ID: " + docId);

                        // Add images only if they exist
                        List<Uri> imageUriList = new ArrayList<>();
                        if (selectedImage_1 != null) imageUriList.add(selectedImage_1);
                        if (selectedImage_2 != null) imageUriList.add(selectedImage_2);
                        if (selectedImage_3 != null) imageUriList.add(selectedImage_3);

                        if (imageUriList.isEmpty()) {
                            showToast("Listing saved without images.");
                            resetUI();
                            return;
                        }

                        uploadImagesAndSave(docId, imageUriList);
                    })
                    .addOnFailureListener(e -> {
                        showToast("Failed to list the advertisement.");
                        binding.addlistingBtn.setEnabled(true);
                    });
        } else {
            String failureMessage = response != null && response.getData() != null
                    ? response.getData().toString()
                    : "Unknown error";
            showToast("Payment failed: " + failureMessage);
        }
    }

    private void uploadImagesAndSave(String docId, List<Uri> imageUriList) {
        StorageReference storageReference = FirebaseStorage.getInstance().getReference();
        final List<String> uploadedImageUrls = new ArrayList<>();

        for (int i = 0; i < imageUriList.size(); i++) {
            Uri uri = imageUriList.get(i);
            StorageReference imageRef = storageReference.child("images/" + docId + "_" + (i + 1) + ".png");

            int finalI = i;
            imageRef.putFile(uri)
                    .addOnSuccessListener(taskSnapshot -> imageRef.getDownloadUrl().addOnSuccessListener(downloadUri -> {
                        uploadedImageUrls.add(downloadUri.toString());

                        if (uploadedImageUrls.size() == imageUriList.size()) {
                            db.collection("listings").document(docId)
                                    .update("imageUrls", uploadedImageUrls)
                                    .addOnSuccessListener(unused -> {
                                        showToast("Listing saved successfully!");
                                        resetUI();
                                        redirectToProfileListings();
                                    })
                                    .addOnFailureListener(e -> {
                                        showToast("Failed to update Firestore with images.");
                                        resetUI();
                                    });
                        }
                    }))
                    .addOnFailureListener(e -> {
                        showToast("Failed to upload image " + (finalI + 1));
                    });
        }
    }
    private void resetUI() {
        selectedImage_1 = null;
        selectedImage_2 = null;
        selectedImage_3 = null;

        binding.itemImage1.setImageResource(R.drawable.addimage);
        binding.itemImage2.setImageResource(R.drawable.addimage);
        binding.itemImage3.setImageResource(R.drawable.addimage);
        binding.itemImageMain.setImageResource(R.drawable.imageupload);

        binding.categorySpinner.setSelection(0);
        binding.conditionSpinner.setSelection(0);
        binding.itemTitle.setText("");
        binding.itemDescription.setText("");

        binding.addlistingBtn.setEnabled(true);
    }

    private void loadSpinners() {
        ArrayList<String> category = new ArrayList<>();
        category.add("Select Category");
        category.add("Furniture");
        category.add("Clothing");
        category.add("Electronics");
        category.add("Books and Stationery");
        category.add("Baby Items");
        category.add("Medical Equipment");
        category.add("Office Supplies");
        category.add("Other");

        ArrayList<String> condition = new ArrayList<>();
        condition.add("Select Condition");
        condition.add("New and Unused");
        condition.add("Gently Used like New");
        condition.add("Slightly Used and Functional");
        condition.add("Well Used But Functional");
        condition.add("Not Functional");

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, category);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        ArrayAdapter<String> conditionAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, condition);
        conditionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        binding.categorySpinner.setAdapter(categoryAdapter);
        binding.conditionSpinner.setAdapter(conditionAdapter);
    }

    private void redirectToProfileListings(){
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.FrameContainer, new ProfileListingFragment())
                .addToBackStack(null)
                .commit();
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