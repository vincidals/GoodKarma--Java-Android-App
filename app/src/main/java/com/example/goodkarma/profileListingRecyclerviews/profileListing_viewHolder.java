package com.example.goodkarma.profileListingRecyclerviews;

import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodkarma.R;

public class profileListing_viewHolder extends RecyclerView.ViewHolder {
    ImageView profileListingImage;
    TextView listingTitle, listingStatus, ShippingStatus, listingId;
    Button editListingBtn, blockListingBtn;
    CardView cardView;

    public profileListing_viewHolder(@NonNull View itemView) {
        super(itemView);
        profileListingImage = itemView.findViewById(R.id.profileListingImage);
        listingTitle = itemView.findViewById(R.id.profilelistingTitle);
        listingStatus = itemView.findViewById(R.id.profileListingStatus);
        ShippingStatus = itemView.findViewById(R.id.profileShippingStatus);
        listingId = itemView.findViewById(R.id.ChatId);
        editListingBtn = itemView.findViewById(R.id.editlisting);
        blockListingBtn = itemView.findViewById(R.id.blockListing);
        cardView = itemView.findViewById(R.id.profileListingCardView);

    }
}