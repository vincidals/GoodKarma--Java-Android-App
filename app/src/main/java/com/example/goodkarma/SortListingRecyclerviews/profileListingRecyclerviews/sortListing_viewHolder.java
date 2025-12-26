package com.example.goodkarma.SortListingRecyclerviews.profileListingRecyclerviews;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodkarma.R;

public class sortListing_viewHolder extends RecyclerView.ViewHolder {
    CardView sortListingCard;
    ImageView sortListingImage;
    TextView sortListingTitle, sortListingCategory, sortShippingStatus, listingId;

    public sortListing_viewHolder(@NonNull View itemView, final OnItemClickListener listener) {
        super(itemView);
        sortListingImage = itemView.findViewById(R.id.sortListingImage);
        sortListingTitle = itemView.findViewById(R.id.sortlistingTitle);
        sortListingCategory = itemView.findViewById(R.id.sortListingCategory);
        sortShippingStatus = itemView.findViewById(R.id.sortShippingStatus);
        listingId = itemView.findViewById(R.id.listingId);

        sortListingCard = itemView.findViewById(R.id.sortListingCardView);
        sortListingCard.setOnClickListener(v -> {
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