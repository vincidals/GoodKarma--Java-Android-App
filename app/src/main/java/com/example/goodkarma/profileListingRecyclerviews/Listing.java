package com.example.goodkarma.profileListingRecyclerviews;

public class Listing {
    private String title;
    private String shipping;
    private String status;
    private String imageUrl;

    private String listingId;

    public Listing(){}
    public Listing(String title, String shipping, String status, String imageUrl, String listingId){
        this.title = title;
        this.shipping = shipping;
        this.status = status;
        this.imageUrl = imageUrl;
        this.listingId = listingId;

    }

    public String getListingId() {
        return listingId;
    }

    public void setListingId(String listingId) {
        this.listingId = listingId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getShipping() {
        return shipping;
    }

    public void setShipping(String shipping) {
        this.shipping = shipping;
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
