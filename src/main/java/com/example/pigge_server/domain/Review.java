package com.example.pigge_server.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userEmail;
    private int rating; // 1~5
    @Column(length = 1000)
    private String content;
    private LocalDateTime createdAt;

    protected Review() {}

    public Review(String userEmail, int rating, String content) {
        this.userEmail = userEmail;
        this.rating = rating;
        this.content = content;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getUserEmail() { return userEmail; }
    public int getRating() { return rating; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
