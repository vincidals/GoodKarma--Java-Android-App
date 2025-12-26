package com.example.goodkarma;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.goodkarma.databinding.FragmentSortBinding;
import com.example.goodkarma.homeListingRecyclerviews.profileListingRecyclerviews.homeListing;
import com.example.goodkarma.homeListingRecyclerviews.profileListingRecyclerviews.homeListing_Adapter;
import com.example.goodkarma.utils.PrefManager;
import com.example.goodkarma.utils.ShakeToRefreshHelper;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class SortFragment extends Fragment {
    private FragmentSortBinding binding;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private PrefManager prefManager;
    private AlertDialog logoutDialog;
    private ShakeToRefreshHelper shakeToRefreshHelper;
    private FusedLocationProviderClient fusedLocationClient;
    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private GoogleMap googleMap;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSortBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        prefManager = new PrefManager(requireContext());
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext());

        shakeToRefreshHelper = new ShakeToRefreshHelper(requireContext());

        checkLoginStatus();
        loadSpinners();
        setupSortButton();
        seekbardistance();
        initializeMap();
        loadmap();
    }

    private void checkLoginStatus() {
        if (!prefManager.isLoggedIn()) {
            redirectToLogin();
        }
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

    private void setupSortButton() {
        binding.sortBtnitems.setOnClickListener(v -> {
            int selectedCategory = binding.categorySpinner.getSelectedItemPosition();
            int selectedCondition = binding.conditionSpinner.getSelectedItemPosition();

            // No need to enforce selection of category or condition
            loadSortedListings(selectedCategory, selectedCondition);
        });
    }

    private void seekbardistance() {
        binding.locationSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int radius = progress + 1; // Ensure minimum radius is 1 km
                binding.distanceText.setText(radius + " km");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                // Optional: Handle start of tracking
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }

    private void initializeMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.mapframe);

        if (mapFragment == null) {
            mapFragment = SupportMapFragment.newInstance();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.mapframe, mapFragment)
                    .commit();
        }

        mapFragment.getMapAsync(googleMap -> {
            this.googleMap = googleMap;
            googleMap.getUiSettings().setZoomControlsEnabled(true);
            googleMap.getUiSettings().setMyLocationButtonEnabled(true);

            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                googleMap.setMyLocationEnabled(true);
            }
        });
    }

    private void loadmap() {
        binding.mapframe.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
                return;
            }

            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(requireActivity(), location -> {
                        if (location != null) {
                            currentLatitude = location.getLatitude();
                            currentLongitude = location.getLongitude();

                            // Set marker on the map
                            setMarker(currentLatitude, currentLongitude);

                            // Draw a circle with the selected radius
                            int radius = binding.locationSlider.getProgress() + 1; // Radius in km
                            drawCircle(currentLatitude, currentLongitude, radius);
                        } else {
                            Toast.makeText(requireContext(), "Unable to get current location", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    private void setMarker(double latitude, double longitude) {
        if (googleMap != null) {
            LatLng currentLocation = new LatLng(latitude, longitude);
            googleMap.clear(); // Clear previous markers
            googleMap.addMarker(new MarkerOptions().position(currentLocation).title("You are here"));
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12)); // Zoom level
        }
    }

    private void drawCircle(double latitude, double longitude, int radius) {
        if (googleMap != null) {
            LatLng currentLocation = new LatLng(latitude, longitude);
            googleMap.clear(); // Clear previous circles
            googleMap.addCircle(new CircleOptions()
                    .center(currentLocation)
                    .radius(radius * 1000) // Convert km to meters
                    .strokeColor(Color.RED)
                    .fillColor(Color.argb(70, 255, 0, 0)));
        }
    }

    private void loadSortedListings(int category, int condition) {
        binding.sortProgressBar.setVisibility(View.VISIBLE);

        RecyclerView sortRecyclerView = binding.recyclerSortView;
        sortRecyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));

        List<homeListing> sortedListingList = new ArrayList<>();
        homeListing_Adapter adapter = new homeListing_Adapter(requireContext(), sortedListingList, (position, listingId) -> {
            Log.d("SortFragment", "Item clicked at position: " + position + " | Listing ID: " + listingId);
            Bundle bundle = new Bundle();
            bundle.putString("listingId", listingId);
            SingleItemFragment singleItemFragment = new SingleItemFragment();
            singleItemFragment.setArguments(bundle);
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.FrameContainer, singleItemFragment)
                    .addToBackStack(null)
                    .commit();
        });
        sortRecyclerView.setAdapter(adapter);

        // Build Firestore query based on selected filters
        Query query = db.collection("listings")
                .whereEqualTo("status", 1); // Only active listings

        if (category > 0) {
            query = query.whereEqualTo("category", category);
        }
        if (condition > 0) {
            query = query.whereEqualTo("condition", condition);
        }

        query.get()
                .addOnCompleteListener(task -> {
                    binding.sortProgressBar.setVisibility(View.GONE);

                    if (task.isSuccessful()) {
                        sortedListingList.clear();

                        for (DocumentSnapshot document : task.getResult()) {
                            double listingLatitude = document.getDouble("latitude");
                            double listingLongitude = document.getDouble("longitude");

                            // Check if location-based filtering should be applied
                            boolean includeListing = true;

                            if (currentLatitude != 0.0 && currentLongitude != 0.0 && listingLatitude != 0.0 && listingLongitude != 0.0) {
                                // Calculate distance between current location and listing location
                                float[] results = new float[1];
                                Location.distanceBetween(currentLatitude, currentLongitude,
                                        listingLatitude, listingLongitude, results);
                                float distanceInKm = results[0] / 1000; // Convert meters to kilometers

                                int selectedRadius = binding.locationSlider.getProgress() + 1; // Selected radius in km

                                // Include listing only if it's within the selected radius
                                includeListing = distanceInKm <= selectedRadius;
                            }

                            if (includeListing) {
                                String title = document.getString("title");
                                List<String> imageUrls = (List<String>) document.get("imageUrls");
                                String imageUrl = (imageUrls != null && !imageUrls.isEmpty()) ? imageUrls.get(0) : null;
                                String listingId = document.getId();

                                // Handle shipping safely
                                Long shippingValue = document.getLong("shipping");
                                String shipping = (shippingValue != null && shippingValue == 1) ? "Pick Up" : "Delivery";

                                sortedListingList.add(new homeListing(title, shipping, getCategoryFromValue((long) category), imageUrl, listingId));
                            }
                        }

                        adapter.notifyDataSetChanged();

                        // Show "No listings" message if no results are found
                        if (sortedListingList.isEmpty()) {
                            binding.noListingsText.setVisibility(View.VISIBLE);
                        } else {
                            binding.noListingsText.setVisibility(View.GONE);
                        }

                        Log.d("Firestore", "Loaded " + sortedListingList.size() + " sorted listings.");
                    } else {
                        Log.e("Firestore", "Error loading sorted listings", task.getException());
                        showToast("Failed to load sorted listings");
                    }
                });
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

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadmap(); // Retry loading the map after permission is granted
            } else {
                Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}