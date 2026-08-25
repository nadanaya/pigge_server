package com.example.pigge_server.controller;

import com.example.pigge_server.domain.CommunityComment;
import com.example.pigge_server.domain.CommunityPost;
import com.example.pigge_server.dto.CommunityCommentRequest;
import com.example.pigge_server.dto.CommunityPostRequest;
import com.example.pigge_server.service.CommunityService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/community")
@RequiredArgsConstructor
public class CommunityController {

    private final CommunityService communityService;

    @PostMapping("/posts")
    public ResponseEntity<CommunityPost> createPost(@RequestBody CommunityPostRequest request) {
        return ResponseEntity.ok(communityService.createPost(request));
    }

    @GetMapping("/posts")
    public ResponseEntity<List<CommunityPost>> getPosts() {
        return ResponseEntity.ok(communityService.getAllPosts());
    }

    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<CommunityComment> addComment(
            @PathVariable Long postId,
            @RequestBody CommunityCommentRequest request
    ) {
        return ResponseEntity.ok(communityService.addComment(postId, request));
    }

    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<List<CommunityComment>> getComments(@PathVariable Long postId) {
        return ResponseEntity.ok(communityService.getComments(postId));
    }
}
