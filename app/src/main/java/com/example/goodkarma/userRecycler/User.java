package com.example.goodkarma.userRecycler;

import com.google.firebase.firestore.PropertyName;

public class User {
    @PropertyName("name")
    private String name;

    @PropertyName("email")
    private String email;

    @PropertyName("mobile")
    private String mobile;

    @PropertyName("status")
    private int status;

    private String userId;

    public User() {}

    public User(String name, String email, String mobile, int status) {
        this.name = name;
        this.email = email;
        this.mobile = mobile;
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}