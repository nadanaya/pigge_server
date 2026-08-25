package com.example.pigge_server.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class CommunityPost {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userEmail;
    @Column(length = 2000)
    private String content;
    private LocalDateTime createdAt;

    protected CommunityPost() {}

    public CommunityPost(String userEmail, String content) {
        this.userEmail = userEmail;
        this.content = content;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getUserEmail() { return userEmail; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
