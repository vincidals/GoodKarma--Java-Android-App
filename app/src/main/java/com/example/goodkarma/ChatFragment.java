package com.example.goodkarma;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.goodkarma.chatRecyclerViews.ChatAdapter;
import com.example.goodkarma.chatRecyclerViews.ChatMessage;
import com.example.goodkarma.databinding.FragmentChatBinding;
import com.example.goodkarma.utils.PrefManager;
import com.example.goodkarma.utils.ShakeToRefreshHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ChatFragment extends Fragment {

    private FragmentChatBinding binding;
    private AlertDialog logoutDialog;
    private PrefManager prefManager;
    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private String sellerUserId;
    private final List<ChatMessage> chatMessages = new ArrayList<>();
    private String phoneNumber;
    private static final int REQUEST_CODE_CALL_PHONE = 1;
    private ChatAdapter chatAdapter;
    private String currentUserId, chatPartnerId;
    private ShakeToRefreshHelper shakeToRefreshHelper;

    private final Handler handler = new Handler();
    private final Runnable chatUpdater = new Runnable() {
        @Override
        public void run() {
            loadChatMessages();
            handler.postDelayed(this, 5000);
        }
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentChatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize Firebase and PrefManager
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        prefManager = new PrefManager(requireContext());

        // Retrieve sellerUserId from arguments
        if (getArguments() != null && getArguments().containsKey("userId")) {
            sellerUserId = getArguments().getString("userId");
        } else {
            showToast("Error: No user ID found.");
            return;
        }

        checkLoginStatus();
        fetchUserData();
        loadChatMessages();
        handler.post(chatUpdater);

        binding.sendMessageBtn.setOnClickListener(v -> sendMessage());
        shakeToRefreshHelper = new ShakeToRefreshHelper(requireContext());
        shakeToRefreshHelper.enableShakeToRefresh(this::loadChatMessages);

        binding.chatCallbtn.setOnClickListener(v -> makePhoneCall());
    }

    private void fetchUserData() {
        if (sellerUserId == null) {
            showToast("Invalid user ID");
            return;
        }

        db.collection("users").document(sellerUserId).get()
                .addOnSuccessListener(this::handleUserData)
                .addOnFailureListener(e -> showToast("Failed to fetch user data: " + e.getMessage()));
    }

    private String generateChatId(String senderId, String receiverId) {
        return senderId.compareTo(receiverId) < 0 ? senderId + "_" + receiverId : receiverId + "_" + senderId;
    }



    private void loadChatMessages() {
        currentUserId = auth.getUid();
        if (currentUserId == null || sellerUserId == null) {
            showToast("Invalid user IDs");
            return;
        }

        binding.chatprogressBar.setVisibility(View.VISIBLE); // Show loading indicator

        RecyclerView chatRecyclerView = binding.chatRecyclerView;
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        if (chatAdapter == null) {
            chatAdapter = new ChatAdapter(chatMessages, currentUserId);
            chatRecyclerView.setAdapter(chatAdapter);
        }

        chatPartnerId = sellerUserId;
        String chatId = generateChatId(currentUserId, chatPartnerId);
        Log.d("ChatFragment", "Chat ID: " + chatId);

        // Query to fetch messages where the current user is the sender or receiver
        db.collection("messages")
                .whereIn("senderId", List.of(currentUserId, chatPartnerId))
                .whereIn("receiverId", List.of(currentUserId, chatPartnerId))
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .limit(50)
                .addSnapshotListener((value, error) -> {
                    binding.chatprogressBar.setVisibility(View.GONE); // Hide loading indicator

                    if (error != null) {
                        Log.e("ChatError", "Failed to fetch messages", error);
                        showToast("Failed to load messages");
                        return;
                    }

                    if (value == null || value.isEmpty()) {
                        Log.d("ChatFragment", "No messages found");
                        return;
                    }

                    List<ChatMessage> newMessages = new ArrayList<>();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        ChatMessage message = doc.toObject(ChatMessage.class);
                        if (message != null) {
                            newMessages.add(message);
                            Log.d("ChatFragment", "Message received: " + message.getContent());
                        }
                    }

                    // Update the adapter with new messages
                    chatAdapter.updateMessages(newMessages);

                    // Scroll to the bottom of the RecyclerView to show the latest message
                    chatRecyclerView.scrollToPosition(newMessages.size() - 1);
                });
    }

    private void sendMessage() {
        String messageText = binding.MessageText.getText().toString().trim();
        if (messageText.isEmpty()) {
            showToast("Message cannot be empty");
            return;
        }

        if (currentUserId == null || chatPartnerId == null) {
            showToast("Invalid user IDs");
            return;
        }

        String chatId = generateChatId(currentUserId, chatPartnerId);
        ChatMessage message = new ChatMessage(currentUserId, chatPartnerId, messageText, System.currentTimeMillis());

        db.collection("messages")
                .add(message)
                .addOnSuccessListener(documentReference -> {
                    binding.MessageText.setText("");
                    Log.d("ChatFragment", "Message sent: " + messageText);
                })
                .addOnFailureListener(e -> {
                    Log.e("ChatError", "Message send failed", e);
                    showToast("Failed to send message");
                });
    }

    private void handleUserData(DocumentSnapshot documentSnapshot) {
        if (documentSnapshot.exists()) {
            binding.userName.setText(safeGet(documentSnapshot, "name"));
            phoneNumber = safeGet(documentSnapshot, "mobile");

            // Load profile image if available
            String profileImageUrl = documentSnapshot.getString("profileImageUrl");
            if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                Glide.with(requireContext())
                        .load(profileImageUrl)
                        .placeholder(R.drawable.placeholdergk)
                        .into(binding.chatProfileImage);
            }
        } else {
            showToast("No user data found!");
        }
    }

    private void makePhoneCall() {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            showToast("Phone number is not available.");
            return;
        }

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            Intent intent = new Intent(Intent.ACTION_CALL);
            intent.setData(Uri.parse("tel:" + phoneNumber));
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                showToast("No app found to handle this action.");
            }
        } else {
            ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.CALL_PHONE}, REQUEST_CODE_CALL_PHONE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQUEST_CODE_CALL_PHONE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                makePhoneCall();
            } else {
                showToast("Permission denied to make phone calls");
            }
        }
    }

    private void checkLoginStatus() {
        if (!prefManager.isLoggedIn()) {
            redirectToLogin();
        }
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    private String safeGet(DocumentSnapshot doc, String key) {
        return doc.contains(key) ? doc.getString(key) : "";
    }

    private void redirectToLogin() {
        if (getActivity() != null) {
            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finish();
        }
    }

    @Override
    public void onDestroyView() {
        if (logoutDialog != null && logoutDialog.isShowing()) {
            logoutDialog.dismiss();
        }
        binding = null;
        super.onDestroyView();
        handler.removeCallbacks(chatUpdater);
    }
}