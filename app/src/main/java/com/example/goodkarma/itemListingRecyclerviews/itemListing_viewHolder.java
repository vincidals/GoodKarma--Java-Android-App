package com.example.goodkarma.itemListingRecyclerviews;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodkarma.R;

public class itemListing_viewHolder extends RecyclerView.ViewHolder {
    CardView itemListingCard;
    ImageView itemListingImage;
    TextView itemListingTitle, itemListingCategory, itemShippingStatus, listingId;

    public itemListing_viewHolder(@NonNull View itemView, final OnItemClickListener listener) {
        super(itemView);
        itemListingImage = itemView.findViewById(R.id.UserProfileImage);
        itemListingTitle = itemView.findViewById(R.id.chatUserName);
        itemListingCategory = itemView.findViewById(R.id.itemListingStatus);
        itemShippingStatus = itemView.findViewById(R.id.chatLastMessage);
        listingId = itemView.findViewById(R.id.ChatId);

        itemListingCard = itemView.findViewById(R.id.itemListingCardView);
        itemListingCard.setOnClickListener(v -> {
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