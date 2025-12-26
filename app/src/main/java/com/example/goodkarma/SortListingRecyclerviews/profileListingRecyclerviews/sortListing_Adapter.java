package com.example.goodkarma.SortListingRecyclerviews.profileListingRecyclerviews;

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

public class sortListing_Adapter extends RecyclerView.Adapter<sortListing_viewHolder> {

    Context context;
    List<sortListing> sort_listings;
    private final sortListing_viewHolder.OnItemClickListener listener;

    public sortListing_Adapter(Context context, List<sortListing> sort_listings, sortListing_viewHolder.OnItemClickListener listener) {
        this.context = context;
        this.sort_listings = sort_listings;
        this.listener = listener;
    }

    @NonNull
    @Override
    public sortListing_viewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.sort_listing_cards, parent, false);
        return new sortListing_viewHolder(view, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull sortListing_viewHolder holder, int position) {
        Log.d("AdapterDebug", "Binding item at position: " + position);

        sortListing listing = sort_listings.get(position);
        Log.d("AdapterDebug", "Title: " + listing.getSortTitle() + " | Image URL: " + listing.getSortImageUrl() + " | Status: " + listing.getListingId());

        holder.sortListingTitle.setText(listing.getSortTitle());
        holder.sortListingCategory.setText(listing.getSortCategory());
        holder.sortShippingStatus.setText(listing.getSortShipping());
        holder.listingId.setText(listing.getListingId());

        Glide.with(context)
                .load(listing.getSortImageUrl())
                .placeholder(R.drawable.imageuploadpink)
                .into(holder.sortListingImage);
    }

    @Override
    public int getItemCount() {
        Log.d("AdapterDebug", "Adapter Item Count: " + sort_listings.size());
        return sort_listings.size();
    }
}