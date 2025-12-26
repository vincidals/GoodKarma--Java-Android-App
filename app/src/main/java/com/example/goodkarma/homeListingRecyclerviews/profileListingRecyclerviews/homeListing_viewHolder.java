package com.example.goodkarma.homeListingRecyclerviews.profileListingRecyclerviews;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodkarma.R;

public class homeListing_viewHolder extends RecyclerView.ViewHolder {
    CardView homeListingCard;
    ImageView homeListingImage;
    TextView homeListingTitle, homeListingCategory, homeShippingStatus, listingId;

    public homeListing_viewHolder(@NonNull View itemView, final OnItemClickListener listener) {
        super(itemView);
        homeListingImage = itemView.findViewById(R.id.homeListingImage);
        homeListingTitle = itemView.findViewById(R.id.homelistingTitle);
        homeListingCategory = itemView.findViewById(R.id.homeListingCategory);
        homeShippingStatus = itemView.findViewById(R.id.homeShippingStatus);
        listingId = itemView.findViewById(R.id.ChatId);

        homeListingCard = itemView.findViewById(R.id.homeListingCardView);
        homeListingCard.setOnClickListener(v -> {
            if (listener != null) {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(position, listingId.getText().toString());
                    Log.d("ViewHolderDebug", "Item clicked at position: " + position + " | Listing ID: " + listingId.getText().toString());
                }
            }
        });
    }

    // Interface for item click listener
    public interface OnItemClickListener {
        void onItemClick(int position, String listingId);
    }
}