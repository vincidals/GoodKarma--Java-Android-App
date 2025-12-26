package com.example.goodkarma.adminListingsRecycler;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.goodkarma.R;
import com.example.goodkarma.profileListingRecyclerviews.profileListing_viewHolder;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class adminItemListing_Adapter extends RecyclerView.Adapter<itemListing_viewHolder> {

    private static final String TAG = "itemListing_Adapter";
    private static final String STATUS_BLOCKED = "Blocked";
    private static final String STATUS_INACTIVE = "Inactive";
    private static final String STATUS_ACTIVE = "Active";

    private final Context context;
    private final List<adminItemListing> itemListings;

    public adminItemListing_Adapter(Context context, List<adminItemListing> itemListings) {
        this.context = context;
        this.itemListings = itemListings;
    }

    @NonNull
    @Override
    public itemListing_viewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.admin_item_listing_cards, parent, false);
        return new itemListing_viewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull itemListing_viewHolder holder, int position) {
        adminItemListing listing = itemListings.get(position);
        if (listing == null) {
            Log.e(TAG, "Listing at position " + position + " is null");
            return;
        }


        holder.adminListingTitle.setText(listing.getAdminListingTitle() != null ? listing.getAdminListingTitle() : "No Title");
        holder.adminListingStatus.setText(listing.getAdminListingStatus() != null ? listing.getAdminListingStatus() : "No Status");
        holder.adminitemId.setText(listing.getListingId() != null ? listing.getListingId() : "No ID");

        if (listing.getAdminListingImageUrl() != null && !listing.getAdminListingImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(listing.getAdminListingImageUrl())
                    .placeholder(R.drawable.imageuploadpink)
                    .into(holder.adminListingImage);
        } else {
            holder.adminListingImage.setImageResource(R.drawable.imageuploadpink);
        }

        switch (listing.getAdminListingStatus()) {
            case STATUS_INACTIVE:
                holder.cardView.setAlpha(0.8f);
                holder.blockButton.setEnabled(true);
                holder.blockButton.setBackgroundColor(ContextCompat.getColor(context, R.color.pink));
                holder.blockButton.setText("Activate");
                holder.blockButton.setOnClickListener(v -> activateListing(listing, position));
                break;
            case STATUS_BLOCKED:
                holder.cardView.setAlpha(1.0f);
                holder.blockButton.setVisibility(View.VISIBLE);
                holder.blockButton.setEnabled(true);
                holder.blockButton.setBackgroundColor(ContextCompat.getColor(context, R.color.grey));
                holder.blockButton.setText("Deactivate");
                holder.blockButton.setOnClickListener(v -> deactivateListing(listing, position));
                break;
            default:
                holder.cardView.setAlpha(1.0f);
                holder.blockButton.setVisibility(View.VISIBLE);
                holder.blockButton.setEnabled(true);
                holder.blockButton.setBackgroundColor(ContextCompat.getColor(context, R.color.grey));
                holder.blockButton.setText("Deactivate");
                holder.blockButton.setOnClickListener(v -> deactivateListing(listing, position));
                break;
        }
    }

    @Override
    public int getItemCount() {
        return itemListings.size();
    }

    private void deactivateListing(adminItemListing listing, int position) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("listings").document(listing.getListingId())
                .update("status", 2)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Listing set to inactive", Toast.LENGTH_SHORT).show();
                    listing.setAdminListingStatus(STATUS_INACTIVE);
                    notifyItemChanged(position);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to block listing", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error blocking listing", e);
                });
    }

    private void activateListing(adminItemListing listing, int position) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("listings").document(listing.getListingId())
                .update("status", 1)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Listing set to Active", Toast.LENGTH_SHORT).show();
                    listing.setAdminListingStatus(STATUS_ACTIVE);
                    notifyItemChanged(position);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to set to Active", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error setting to Active", e);
                });
    }
}