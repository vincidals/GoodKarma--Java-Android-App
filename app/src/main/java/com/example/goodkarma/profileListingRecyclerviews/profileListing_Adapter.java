package com.example.goodkarma.profileListingRecyclerviews;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.goodkarma.R;
import com.example.goodkarma.UpdateListingFragment;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class profileListing_Adapter extends RecyclerView.Adapter<profileListing_viewHolder> {

    private static final String TAG = "profileListing_Adapter";
    private final Context context;
    private final List<Listing> listings;
    private final FirebaseFirestore db;

    public profileListing_Adapter(Context context, List<Listing> listings) {
        this.context = context;
        this.listings = listings;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public profileListing_viewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.profile_listing_cards, parent, false);
        return new profileListing_viewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull profileListing_viewHolder holder, int position) {
        Listing listing = listings.get(position);
        if (listing == null) {
            Log.e(TAG, "Listing at position " + position + " is null");
            return;
        }

        // Bind data to views
        holder.listingTitle.setText(listing.getTitle());
        holder.listingStatus.setText(listing.getStatus());
        holder.ShippingStatus.setText(listing.getShipping());
        holder.listingId.setText(listing.getListingId());

        // Load image using Glide
        Glide.with(context)
                .load(listing.getImageUrl())
                .placeholder(R.drawable.imageupload)
                .into(holder.profileListingImage);

        // Handle listing status UI
        switch (listing.getStatus()) {
            case "Blocked":
                holder.cardView.setAlpha(0.8f);
                holder.blockListingBtn.setEnabled(true);
                holder.blockListingBtn.setBackgroundColor(ContextCompat.getColor(context, R.color.yellow));
                holder.blockListingBtn.setOnClickListener(v -> unblockListing(listing, position));
                break;
            case "Inactive":
                holder.cardView.setAlpha(0.5f);
                holder.blockListingBtn.setVisibility(View.INVISIBLE);
                holder.editListingBtn.setVisibility(View.INVISIBLE);
                break;
            default:
                holder.cardView.setAlpha(1.0f);
                holder.blockListingBtn.setVisibility(View.VISIBLE);
                holder.editListingBtn.setVisibility(View.VISIBLE);
                holder.blockListingBtn.setEnabled(true);
                holder.blockListingBtn.setBackgroundColor(ContextCompat.getColor(context, R.color.grey));
                holder.blockListingBtn.setOnClickListener(v -> blockListing(listing, position));
                break;
        }

        // Edit Listing Button Click
        holder.editListingBtn.setOnClickListener(v -> {
            if (listing.getListingId() == null) {
                Log.e(TAG, "Listing ID is null");
                Toast.makeText(context, "Error: Listing not found", Toast.LENGTH_SHORT).show();
                return;
            }

            UpdateListingFragment fragment = new UpdateListingFragment();
            Bundle args = new Bundle();
            args.putString("listingId", listing.getListingId());
            fragment.setArguments(args);

            FragmentActivity activity = (FragmentActivity) v.getContext();
            if (activity != null) {
                activity.getSupportFragmentManager().beginTransaction()
                        .replace(R.id.FrameContainer, fragment)
                        .addToBackStack(null)
                        .commit();
            }
        });
    }

    @Override
    public int getItemCount() {
        return listings.size();
    }

    private void blockListing(Listing listing, int position) {
        db.collection("listings").document(listing.getListingId())
                .update("status", 3)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Listing blocked", Toast.LENGTH_SHORT).show();
                    listing.setStatus("Blocked");
                    notifyItemChanged(position);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to block listing", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error blocking listing", e);
                });
    }

    private void unblockListing(Listing listing, int position) {
        db.collection("listings").document(listing.getListingId())
                .update("status", 1)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Listing unblocked", Toast.LENGTH_SHORT).show();
                    listing.setStatus("Active");
                    notifyItemChanged(position);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to unblock listing", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Error unblocking listing", e);
                });
    }
}