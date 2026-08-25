package com.example.pigge_server.dto;

public class CommunityCommentRequest {

    private String userEmail;
    private String content;

    public CommunityCommentRequest() {}

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
