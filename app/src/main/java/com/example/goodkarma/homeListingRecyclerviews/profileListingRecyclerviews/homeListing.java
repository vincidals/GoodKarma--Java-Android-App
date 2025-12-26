package com.example.goodkarma.homeListingRecyclerviews.profileListingRecyclerviews;

public class homeListing {
    private String homeTitle;
    private String homeShipping;
    private String homeCategory;
    private String homeImageUrl;
    private String listingId;

    public homeListing() {}

    public homeListing(String homeTitle, String homeShipping, String homeCategory, String homeImageUrl, String listingId) {
        this.homeTitle = homeTitle;
        this.homeShipping = homeShipping;
        this.homeCategory = homeCategory;
        this.homeImageUrl = homeImageUrl;
        this.listingId = listingId;
    }

    // Getters and Setters
    public String getListingId() {
        return listingId;
    }

    public void setListingId(String listingId) {
        this.listingId = listingId;
    }

    public String getHomeTitle() {
        return homeTitle;
    }

    public void setHomeTitle(String homeTitle) {
        this.homeTitle = homeTitle;
    }

    public String getHomeShipping() {
        return homeShipping;
    }

    public void setHomeShipping(String homeShipping) {
        this.homeShipping = homeShipping;
    }

    public String getHomeCategory() {
        return homeCategory;
    }

    public void setHomeCategory(String homeCategory) {
        this.homeCategory = homeCategory;
    }

    public String getHomeImageUrl() {
        return homeImageUrl;
    }

    public void setHomeImageUrl(String homeImageUrl) {
        this.homeImageUrl = homeImageUrl;
    }
}