package com.example.goodkarma.adminListingsRecycler;

public class adminItemListing {
    private String adminListingTitle;

    private String adminListingStatus;

    private String adminListingImageUrl;

    private String listingId;

    public adminItemListing() {}

    public adminItemListing(String adminListingTitle, String adminListingStatus, String adminListingImageUrl, String listingId) {
        this.adminListingTitle = adminListingTitle;
        this.adminListingStatus = adminListingStatus;
        this.adminListingImageUrl = adminListingImageUrl;
        this.listingId = listingId;
    }

    public String getAdminListingTitle() {
        return adminListingTitle;
    }

    public void setAdminListingTitle(String adminListingTitle) {
        this.adminListingTitle = adminListingTitle;
    }

    public String getAdminListingStatus() {
        return adminListingStatus;
    }

    public void setAdminListingStatus(String adminListingStatus) {
        this.adminListingStatus = adminListingStatus;
    }

    public String getAdminListingImageUrl() {
        return adminListingImageUrl;
    }

    public void setAdminListingImageUrl(String adminListingImageUrl) {
        this.adminListingImageUrl = adminListingImageUrl;
    }

    public String getListingId() {
        return listingId;
    }

    public void setListingId(String listingId) {
        this.listingId = listingId;
    }
}