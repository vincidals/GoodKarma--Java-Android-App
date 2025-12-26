package com.example.goodkarma;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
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

import com.example.goodkarma.databinding.FragmentMessagesBinding;
import com.example.goodkarma.messagesRecyclerviews.ChatUser;
import com.example.goodkarma.messagesRecyclerviews.ChatUserAdapter;
import com.example.goodkarma.utils.PrefManager;
import com.example.goodkarma.utils.ShakeToRefreshHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MessagesFragment extends Fragment {

    private ChatUserAdapter chatUserAdapter;
    private List<ChatUser> chatUsers;
    private FirebaseFirestore db;
    private AlertDialog logoutDialog;
    private FirebaseAuth auth;
    private FragmentMessagesBinding binding;
    private PrefManager prefManager;
    private ShakeToRefreshHelper shakeToRefreshHelper;
    private Set<String> processedUserIds;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMessagesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        prefManager = new PrefManager(requireContext());
        shakeToRefreshHelper = new ShakeToRefreshHelper(requireContext());
        shakeToRefreshHelper.enableShakeToRefresh(this::loadChatUsers);

        checkLoginStatus();
        setupRecyclerView();
        loadChatUsers();
    }

    private void checkLoginStatus() {
        if (!prefManager.isLoggedIn()) {
            redirectToLogin();
        }
    }

    private void setupRecyclerView() {
        if (binding == null) {
            Log.e("MessagesFragment", "Binding is null.");
            return;
        }

        binding.messagesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        chatUsers = new ArrayList<>();
        chatUserAdapter = new ChatUserAdapter(getContext(), chatUsers, this::onChatUserClick);
        binding.messagesRecyclerView.setAdapter(chatUserAdapter);
    }

    private void loadChatUsers() {
        if (binding == null || auth == null || db == null) {
            Log.e("MessagesFragment", "Binding, auth, or db is null.");
            return;
        }

        Log.d("MessagesFragment", "Loading chat users");
        binding.messageprogressBar.setVisibility(View.VISIBLE);
        chatUsers.clear();
        processedUserIds = new HashSet<>();

        String currentUserId = auth.getUid();
        if (currentUserId == null) {
            Log.e("MessagesFragment", "User not logged in");
            binding.messageprogressBar.setVisibility(View.GONE);
            return;
        }

        db.collection("messages")
                .whereEqualTo("senderId", currentUserId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            handleChatDocument(document);
                        }
                    } else {
                        Log.e("MessagesFragment", "Failed to load chat users", task.getException());
                    }
                    binding.messageprogressBar.setVisibility(View.GONE);
                });

        db.collection("messages")
                .whereEqualTo("receiverId", currentUserId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            handleChatDocument(document);
                        }
                    } else {
                        Log.e("MessagesFragment", "Failed to load chat users", task.getException());
                    }
                    binding.messageprogressBar.setVisibility(View.GONE);
                });
    }

    private void handleChatDocument(QueryDocumentSnapshot document) {
        if (auth == null || db == null) {
            Log.e("MessagesFragment", "Auth or db is null.");
            return;
        }

        String senderId = document.getString("senderId");
        String receiverId = document.getString("receiverId");
        String content = document.getString("content");

        if (senderId == null || receiverId == null || content == null) return;

        String currentUserId = auth.getUid();
        if (currentUserId == null) {
            Log.e("MessagesFragment", "Current user ID is null.");
            return;
        }

        String otherUserId = senderId.equals(currentUserId) ? receiverId : senderId;

        if (processedUserIds.contains(otherUserId)) return;
        processedUserIds.add(otherUserId);

        Log.d("MessagesFragment", "Fetching user data for: " + otherUserId);
        db.collection("users").document(otherUserId)
                .get()
                .addOnSuccessListener(userDocument -> {
                    String userName = safeGet(userDocument, "name");
                    String userProfileImageUrl = safeGet(userDocument, "profileImageUrl");

                    ChatUser chatUser = new ChatUser(otherUserId, userName, userProfileImageUrl, content, document.getId());
                    chatUsers.add(chatUser);
                    if (chatUserAdapter != null) {
                        chatUserAdapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> Log.e("MessagesFragment", "Error loading user data", e));
    }

    private void onChatUserClick(int position, String chatId) {
        if (position < 0 || position >= chatUsers.size()) return;

        ChatUser chatUser = chatUsers.get(position);
        if (chatUser == null) return;

        if (getActivity() == null) {
            Log.e("MessagesFragment", "Activity is null.");
            return;
        }

        ChatFragment chatFragment = new ChatFragment();
        Bundle bundle = new Bundle();
        bundle.putString("userId", chatUser.getUserId());
        chatFragment.setArguments(bundle);

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.FrameContainer, chatFragment)
                .addToBackStack(null)
                .commit();

        Log.d("MessagesFragment", "Chat clicked: " + chatId);
    }

    private String safeGet(DocumentSnapshot doc, String key) {
        if (doc == null || !doc.contains(key)) return "";
        Object value = doc.get(key);
        return value != null ? value.toString() : "";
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
    }
}