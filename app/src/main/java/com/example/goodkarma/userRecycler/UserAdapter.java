package com.example.goodkarma.userRecycler;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.goodkarma.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {
    private static final String TAG = "UserAdapter";
    private static final int STATUS_ACTIVE = 1;
    private static final int STATUS_INACTIVE = 2;

    private final Context context;
    private final List<User> userList;
    private final FirebaseFirestore db;

    public UserAdapter(Context context, List<User> userList) {
        this.context = context;
        this.userList = userList;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        if (user == null) {
            Log.e(TAG, "User at position " + position + " is null");
            return;
        }

        // Bind data to views
        holder.userName.setText(user.getName() != null ? user.getName() : "No Name");
        holder.userEmail.setText(user.getEmail() != null ? user.getEmail() : "No Email");
        holder.userMobile.setText(user.getMobile() != null ? user.getMobile() : "No Mobile");
        holder.userStatus.setText(getStatusString(user.getStatus()));

        // Handle user status UI
        switch (user.getStatus()) {
            case STATUS_INACTIVE:
                holder.blockButton.setEnabled(true);
                holder.blockButton.setBackgroundColor(ContextCompat.getColor(context, R.color.pink));
                holder.blockButton.setText("Activate");
                holder.blockButton.setOnClickListener(v -> activateUser(user, position));
                break;
            default:
                holder.blockButton.setEnabled(true);
                holder.blockButton.setBackgroundColor(ContextCompat.getColor(context, R.color.grey));
                holder.blockButton.setText("Deactivate");
                holder.blockButton.setOnClickListener(v -> deactivateUser(user, position));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    private String getStatusString(int status) {
        switch (status) {
            case STATUS_ACTIVE:
                return "Active";
            case STATUS_INACTIVE:
                return "Inactive";
            default:
                return "Unknown";
        }
    }

    private void deactivateUser(User user, int position) {
        db.collection("users").document(user.getUserId())
                .update("status", STATUS_INACTIVE)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "User deactivated", Toast.LENGTH_SHORT).show();
                    user.setStatus(STATUS_INACTIVE);
                    notifyItemChanged(position);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to deactivate user", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error deactivating user", e);
                });
    }

    private void activateUser(User user, int position) {
        db.collection("users").document(user.getUserId())
                .update("status", STATUS_ACTIVE)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "User activated", Toast.LENGTH_SHORT).show();
                    user.setStatus(STATUS_ACTIVE);
                    notifyItemChanged(position);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to activate user", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error activating user", e);
                });
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        private final TextView userName, userEmail, userMobile, userStatus;
        private final Button blockButton;

        public UserViewHolder(View itemView) {
            super(itemView);
            userName = itemView.findViewById(R.id.userName);
            userEmail = itemView.findViewById(R.id.userEmail);
            userMobile = itemView.findViewById(R.id.userMobile);
            userStatus = itemView.findViewById(R.id.userStatus);
            blockButton = itemView.findViewById(R.id.blockButton);
        }
    }
}