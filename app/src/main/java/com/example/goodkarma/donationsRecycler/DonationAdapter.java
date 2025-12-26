package com.example.goodkarma.donationsRecycler;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.goodkarma.AdminEditDonation;
import com.example.goodkarma.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class DonationAdapter extends RecyclerView.Adapter<DonationAdapter.DonationViewHolder> {

    private final Context context;
    private final List<Donation> donationList;
    private final FirebaseFirestore db;

    public DonationAdapter(Context context, List<Donation> donationList) {
        this.context = context;
        this.donationList = donationList;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public DonationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.admin_donations_cards, parent, false);
        return new DonationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DonationViewHolder holder, int position) {
        Donation donation = donationList.get(position);
        holder.donationTitle.setText(donation.getTitle());
        holder.donationStatus.setText(donation.getStatus());
        Glide.with(context).load(donation.getImageUrl()).into(holder.donationImage);

        holder.blockDonation.setOnClickListener(v -> {
            blockDonation(donation.getDonationId(), position);
        });

        holder.editDonation.setOnClickListener(v -> {
            FragmentManager fragmentManager = ((AppCompatActivity) context).getSupportFragmentManager();
            FragmentTransaction transaction = fragmentManager.beginTransaction();
            transaction.replace(R.id.AdminFrameContainer, new AdminEditDonation(donation));
            transaction.addToBackStack(null);
            transaction.commit();
        });
    }

    @Override
    public int getItemCount() {
        return donationList.size();
    }

    private void blockDonation(String donationId, int position) {
        db.collection("donations").document(donationId)
                .update("status", 2) // Set status to 2 (blocked)
                .addOnSuccessListener(aVoid -> {
                    donationList.get(position).setStatus("Blocked");
                    notifyItemChanged(position);
                    Toast.makeText(context, "Donation blocked successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Failed to block donation", Toast.LENGTH_SHORT).show();
                });
    }

    public static class DonationViewHolder extends RecyclerView.ViewHolder {
        TextView donationTitle, donationStatus;
        ImageView donationImage;
        Button editDonation, blockDonation;

        public DonationViewHolder(@NonNull View itemView) {
            super(itemView);
            donationTitle = itemView.findViewById(R.id.donationlistingTitle);
            donationStatus = itemView.findViewById(R.id.donationActiveStatus);
            donationImage = itemView.findViewById(R.id.donationListingImage);
            editDonation = itemView.findViewById(R.id.editDonation);
            blockDonation = itemView.findViewById(R.id.blockDonation);
        }
    }
}