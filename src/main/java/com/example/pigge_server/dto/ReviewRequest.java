package com.example.pigge_server.dto;

public class ReviewRequest {

    private String userEmail;
    private int rating;
    private String content;

    public ReviewRequest() {}

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
