package com.example.goodkarma.userDonations;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.goodkarma.R;
import com.example.goodkarma.SingleDonationFragment;
import java.util.List;

public class DonationAdapter extends RecyclerView.Adapter<DonationAdapter.DonationViewHolder> {

    private final Context context;
    private final List<Donation> donationList;

    public DonationAdapter(Context context, List<Donation> donationList) {
        this.context = context;
        this.donationList = donationList;
    }

    @NonNull
    @Override
    public DonationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.donations_cards, parent, false);
        return new DonationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DonationViewHolder holder, int position) {
        Donation donation = donationList.get(position);
        holder.donationTitle.setText(donation.getTitle());
        holder.donationCharity.setText(donation.getCharity());
        Glide.with(context).load(donation.getImageUrl()).into(holder.donationImage);

        holder.donateBtn.setOnClickListener(v -> {
            if (context instanceof AppCompatActivity) {
                FragmentManager fragmentManager = ((AppCompatActivity) context).getSupportFragmentManager();
                FragmentTransaction transaction = fragmentManager.beginTransaction();

                // Use the factory method to create the fragment
                SingleDonationFragment fragment = SingleDonationFragment.newInstance(donation.getDonationId());
                transaction.replace(R.id.FrameContainer, fragment);
                transaction.addToBackStack(null); // Add to back stack for navigation
                transaction.commit();
            }
        });
    }

    @Override
    public int getItemCount() {
        return donationList.size();
    }

    public static class DonationViewHolder extends RecyclerView.ViewHolder {
        TextView donationTitle, donationCharity;
        ImageView donationImage;
        Button donateBtn;

        public DonationViewHolder(@NonNull View itemView) {
            super(itemView);
            donationTitle = itemView.findViewById(R.id.donationTitle);
            donationCharity = itemView.findViewById(R.id.donationCharity);
            donationImage = itemView.findViewById(R.id.donationImage);
            donateBtn = itemView.findViewById(R.id.donateBtn);
        }
    }
}