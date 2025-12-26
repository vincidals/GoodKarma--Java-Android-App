package com.example.goodkarma;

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

import com.example.goodkarma.databinding.FragmentAdminUserManagementBinding;
import com.example.goodkarma.userRecycler.UserAdapter;
import com.example.goodkarma.userRecycler.User;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminUserManagement extends Fragment {

    private FragmentAdminUserManagementBinding binding;
    private FirebaseFirestore db;
    private final List<User> userList = new ArrayList<>();
    private UserAdapter userAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAdminUserManagementBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();

        // Initialize RecyclerView
        RecyclerView recyclerView = binding.userRecyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        userAdapter = new UserAdapter(requireContext(),userList);
        recyclerView.setAdapter(userAdapter);

        // Load users
        loadUsers();
    }

    private void loadUsers() {
        if (db == null || !isAdded() || isDetached() || getActivity() == null) {
            return;
        }

        db.collection("users")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        userList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            try {
                                User user = document.toObject(User.class);
                                user.setUserId(document.getId());
                                userList.add(user);
                            } catch (Exception e) {
                                Log.e("AdminUserManagement", "Error parsing user data", e);
                                Toast.makeText(requireContext(), "Error loading user data", Toast.LENGTH_SHORT).show();
                            }
                        }
                        userAdapter.notifyDataSetChanged();
                    } else {
                        Log.e("AdminUserManagement", "Error loading users", task.getException());
                        Toast.makeText(requireContext(), "Failed to load users", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    @Override
    public void onDestroyView() {
        binding = null;
        super.onDestroyView();
    }
}