package com.example.goodkarma.userDonations;

public class Donation {
    private String donationId;
    private String title;
    private String charity;
    private String imageUrl;

    public Donation() {
    }

    public Donation(String donationId, String title, String charity, String imageUrl) {
        this.donationId = donationId;
        this.title = title;
        this.charity = charity;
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

    public String getCharity() {
        return charity;
    }

    public void setCharity(String charity) {
        this.charity = charity;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}