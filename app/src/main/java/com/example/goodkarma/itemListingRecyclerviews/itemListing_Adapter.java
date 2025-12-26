package com.example.goodkarma.itemListingRecyclerviews;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.goodkarma.R;

import java.util.List;

public class itemListing_Adapter extends RecyclerView.Adapter<itemListing_viewHolder> {

    Context context;
    List<itemListing> item_listings;
    private final itemListing_viewHolder.OnItemClickListener listener;

    public itemListing_Adapter(Context context, List<itemListing> item_listings, itemListing_viewHolder.OnItemClickListener listener) {
        this.context = context;
        this.item_listings = item_listings;
        this.listener = listener;
    }

    @NonNull
    @Override
    public itemListing_viewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_listing_cards, parent, false);
        return new itemListing_viewHolder(view, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull itemListing_viewHolder holder, int position) {
        Log.d("AdapterDebug", "Binding item at position: " + position);

        itemListing listing = item_listings.get(position);
        Log.d("AdapterDebug", "Title: " + listing.getHomeTitle() + " | Image URL: " + listing.getHomeImageUrl() + " | Status: " + listing.getListingId());

        holder.itemListingTitle.setText(listing.getHomeTitle());
        holder.itemListingCategory.setText(listing.getHomeCategory());
        holder.itemShippingStatus.setText(listing.getHomeShipping());
        holder.listingId.setText(listing.getListingId());

        Glide.with(context)
                .load(listing.getHomeImageUrl())
                .placeholder(R.drawable.imageuploadpink)
                .into(holder.itemListingImage);
    }

    @Override
    public int getItemCount() {
        Log.d("AdapterDebug", "Adapter Item Count: " + item_listings.size());
        return item_listings.size();
    }
}