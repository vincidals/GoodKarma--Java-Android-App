package com.example.goodkarma.homeListingRecyclerviews.profileListingRecyclerviews;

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

public class homeListing_Adapter extends RecyclerView.Adapter<homeListing_viewHolder> {

    Context context;
    List<homeListing> home_listings;
    private final homeListing_viewHolder.OnItemClickListener listener;

    public homeListing_Adapter(Context context, List<homeListing> home_listings, homeListing_viewHolder.OnItemClickListener listener) {
        this.context = context;
        this.home_listings = home_listings;
        this.listener = listener;
    }

    @NonNull
    @Override
    public homeListing_viewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.home_listing_cards, parent, false);
        return new homeListing_viewHolder(view, listener);
    }

    @Override
    public void onBindViewHolder(@NonNull homeListing_viewHolder holder, int position) {
        Log.d("AdapterDebug", "Binding item at position: " + position);

        homeListing listing = home_listings.get(position);
        Log.d("AdapterDebug", "Title: " + listing.getHomeTitle() + " | Image URL: " + listing.getHomeImageUrl() + " | Status: " + listing.getListingId());

        holder.homeListingTitle.setText(listing.getHomeTitle());
        holder.homeListingCategory.setText(listing.getHomeCategory());
        holder.homeShippingStatus.setText(listing.getHomeShipping());
        holder.listingId.setText(listing.getListingId());

        Glide.with(context)
                .load(listing.getHomeImageUrl())
                .placeholder(R.drawable.imageuploadpink)
                .into(holder.homeListingImage);
    }

    @Override
    public int getItemCount() {
        Log.d("AdapterDebug", "Adapter Item Count: " + home_listings.size());
        return home_listings.size();
    }
}