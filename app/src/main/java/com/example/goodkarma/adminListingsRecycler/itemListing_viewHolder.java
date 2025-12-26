package com.example.goodkarma.adminListingsRecycler;

import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodkarma.R;

public class itemListing_viewHolder extends RecyclerView.ViewHolder {
    CardView itemListingCard;
    ImageView adminListingImage;
    TextView adminListingTitle, adminListingStatus, adminitemId;
    Button blockButton;
    CardView cardView;

    public itemListing_viewHolder(@NonNull View itemView) {
        super(itemView);
        adminListingImage = itemView.findViewById(R.id.adminListingImage);
        adminListingTitle = itemView.findViewById(R.id.adminListingTitle);
        adminListingStatus = itemView.findViewById(R.id.adminListingStatus);
        adminitemId = itemView.findViewById(R.id.adminitemId);
        blockButton = itemView.findViewById(R.id.blockButton);
        cardView = itemView.findViewById(R.id.adminItemListingCardView);
    }

}