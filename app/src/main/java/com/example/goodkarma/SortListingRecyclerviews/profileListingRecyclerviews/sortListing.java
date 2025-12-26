package com.example.goodkarma.SortListingRecyclerviews.profileListingRecyclerviews;

public class sortListing {
    private String sortTitle;
    private String sortShipping;
    private String sortCategory;
    private String sortImageUrl;
    private String listingId;
    private String locationGeohash;
    private String sortCondition;

    public sortListing() {}

    public sortListing(String sortTitle, String sortShipping, String sortCategory, String sortImageUrl, String listingId, String locationGeohash, String sortCondition) {
        this.sortTitle = sortTitle;
        this.sortShipping = sortShipping;
        this.sortCategory = sortCategory;
        this.sortImageUrl = sortImageUrl;
        this.listingId = listingId;
        this.locationGeohash = locationGeohash;
        this.sortCondition = sortCondition;
    }

    public String getSortTitle() {
        return sortTitle;
    }

    public void setSortTitle(String sortTitle) {
        this.sortTitle = sortTitle;
    }

    public String getSortShipping() {
        return sortShipping;
    }

    public void setSortShipping(String sortShipping) {
        this.sortShipping = sortShipping;
    }

    public String getSortCategory() {
        return sortCategory;
    }

    public void setSortCategory(String sortCategory) {
        this.sortCategory = sortCategory;
    }

    public String getSortImageUrl() {
        return sortImageUrl;
    }

    public void setSortImageUrl(String sortImageUrl) {
        this.sortImageUrl = sortImageUrl;
    }

    public String getListingId() {
        return listingId;
    }

    public void setListingId(String listingId) {
        this.listingId = listingId;
    }

    public String getLocationGeohash() {
        return locationGeohash;
    }

    public void setLocationGeohash(String locationGeohash) {
        this.locationGeohash = locationGeohash;
    }

    public String getSortCondition() {
        return sortCondition;
    }

    public void setSortCondition(String sortCondition) {
        this.sortCondition = sortCondition;
    }
}