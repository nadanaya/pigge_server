package com.example.pigge_server.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class CommunityComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long postId;
    private String userEmail;
    @Column(length = 1000)
    private String content;
    private LocalDateTime createdAt;

    protected CommunityComment() {}

    public CommunityComment(Long postId, String userEmail, String content) {
        this.postId = postId;
        this.userEmail = userEmail;
        this.content = content;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getPostId() { return postId; }
    public String getUserEmail() { return userEmail; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
