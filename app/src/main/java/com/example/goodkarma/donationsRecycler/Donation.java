package com.example.goodkarma.donationsRecycler;

public class Donation {
    private String donationId;
    private String title;
    private String status;
    private String imageUrl;

    // Default constructor required for calls to DataSnapshot.getValue(Donation.class)
    public Donation() {
    }

    public Donation(String donationId, String title, String status, String imageUrl) {
        this.donationId = donationId;
        this.title = title;
        this.status = status;
        this.imageUrl = imageUrl;
    }

    public String getDonationId() {
        return donationId;
    }

    public void setDonationId(String donationId) {
        this.donationId = donationId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}