package com.example.goodkarma;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import com.bumptech.glide.Glide;
import com.example.goodkarma.databinding.FragmentSingleDonationBinding;
import com.example.goodkarma.utils.PayHere_Hash;
import com.example.goodkarma.utils.PrefManager;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.DecimalFormat;
import java.util.HashMap;
import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.StatusResponse;

public class SingleDonationFragment extends Fragment {

    private FragmentSingleDonationBinding binding;
    private PrefManager prefManager;
    private String donationId;
    private static final int PAYHERE_REQUEST = 400;
    private FirebaseFirestore db;
    private int Amount = 0;

    // Factory method to create a new instance of SingleDonationFragment
    public static SingleDonationFragment newInstance(String donationId) {
        SingleDonationFragment fragment = new SingleDonationFragment();
        Bundle args = new Bundle();
        args.putString("donationId", donationId); // Pass donationId as an argument
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSingleDonationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefManager = new PrefManager(requireContext());

        // Retrieve donationId from arguments
        if (getArguments() != null) {
            donationId = getArguments().getString("donationId");
        }

        db = FirebaseFirestore.getInstance();
        loadDonationDetails();

        // Set click listener for the payment button
        binding.donationPaymentBtn.setOnClickListener(v -> {
            getAmount(); // Get the selected amount
            if (Amount > 0) {
                makePayment();
            } else {
                showToast("Please select an amount");
            }
        });
    }

    private void loadDonationDetails() {
        db.collection("donations").document(donationId)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String listingName = document.getString("title");
                        binding.donationMainTitle.setText(listingName);
                        binding.donationTitle.setText(listingName);
                        Long categoryValue = document.getLong("category");
                        binding.donationCategory.setText(getCategoryFromValue(categoryValue));
                        binding.donationDescription.setText(document.getString("description"));
                        Glide.with(requireContext())
                                .load(document.getString("imageUrl"))
                                .into(binding.donationImageMain);
                    } else {
                        showToast("Listing not found.");
                    }
                })
                .addOnFailureListener(e -> {
                    showToast("Failed to load listing data: " + e.getMessage());
                });
    }

    private String getCategoryFromValue(Long categoryValue) {
        if (categoryValue == null) return "Other";
        switch (categoryValue.intValue()) {
            case 1: return "Education";
            case 2: return "Health & Medical";
            case 3: return "Human Rights";
            case 4: return "Social Justice";
            case 5: return "Disaster Relief";
            case 6: return "Humanitarian";
            case 7: return "Arts & Culture";
            case 8: return "Community Development";
            case 9: return "Children & Youth";
            default: return "Other";
        }
    }

    private void makePayment() {
        String merchatId = "1229021";
        String merchantSecret = "MzEzMDkwMzYwODQ3OTMwMzg5MDM1NTY3MTE3MjgxODYxMzg0NzE=";
        HashMap<String, String> user = prefManager.getUser();
        String name = user.get("name");
        String email = user.get("email");
        String mobile = user.get("mobile");
        String listingPrice = new DecimalFormat("0.00").format(Amount);
        String merchantHash = PayHere_Hash.generateMD5(merchatId + donationId + listingPrice + "LKR" + (merchantSecret).toUpperCase());

        InitRequest req = new InitRequest();
        req.setMerchantId(merchatId);       // Merchant ID
        req.setCurrency("LKR");             // Currency code LKR/USD/GBP/EUR/AUD
        req.setAmount(Double.parseDouble(listingPrice)); // Final Amount to be charged
        req.setOrderId(donationId);        // Unique Reference ID
        req.setItemsDescription("Donation Payment");  // Item description title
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

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PAYHERE_REQUEST && data != null && data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)) {
            showToast("PayHere data has been received and redirecting to handlePayHereResponse()");
            handlePayHereResponse(data);
        } else {
            showToast("PayHere payment unsuccessful");
        }
    }

    private void handlePayHereResponse(Intent data) {
        PHResponse<StatusResponse> response = (PHResponse<StatusResponse>) data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);

        if (response != null && response.isSuccess()) {
            uploadPaymentDetails();
            showToast("Payment successful");
        } else {
            showToast("Payment failed");
        }
    }

    private void uploadPaymentDetails() {
        HashMap<String, Object> payment = new HashMap<>();
        payment.put("amount", Amount);
        payment.put("donationid", donationId);
        payment.put("timestamp", String.valueOf(System.currentTimeMillis()));
        payment.put("userid", prefManager.getUser().get("userId")); // Ensure "userId" is stored in PrefManager

        db.collection("donationpayments")
                .add(payment)
                .addOnSuccessListener(documentReference -> {
                    showToast("Payment details uploaded successfully");
                    resetInputs();
                })
                .addOnFailureListener(e -> {
                    showToast("Failed to upload payment details: " + e.getMessage());
                });
    }

    private void getAmount() {
        int checkedId = binding.donationChips.getCheckedChipId();
        if (checkedId == R.id.chip500) {
            Amount = 500;
        } else if (checkedId == R.id.chip1000) {
            Amount = 1000;
        } else if (checkedId == R.id.chip2000) {
            Amount = 2000;
        } else if (checkedId == R.id.chip5000) {
            Amount = 5000;
        } else {
            String customAmount = binding.donationAmount.getText().toString().trim();
            if (!customAmount.isEmpty()) {
                try {
                    Amount = Integer.parseInt(customAmount);
                } catch (NumberFormatException e) {
                    Amount = 0;
                    Toast.makeText(requireContext(), "Invalid amount", Toast.LENGTH_SHORT).show();
                }
            } else {
                Amount = 0;
            }
        }

        Log.d("getAmount", "Selected Amount: " + Amount);
    }

    private void resetInputs(){
        binding.donationChips.clearCheck();
        binding.donationAmount.setText("");
    }

    private void showToast(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}