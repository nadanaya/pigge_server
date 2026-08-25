package com.example.pigge_server.service;

import com.example.pigge_server.domain.CommunityComment;
import com.example.pigge_server.domain.CommunityPost;
import com.example.pigge_server.dto.CommunityCommentRequest;
import com.example.pigge_server.dto.CommunityPostRequest;
import com.example.pigge_server.repository.CommunityCommentRepository;
import com.example.pigge_server.repository.CommunityPostRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommunityService {

    private final CommunityPostRepository postRepository;
    private final CommunityCommentRepository commentRepository;

    public CommunityService(CommunityPostRepository postRepository, CommunityCommentRepository commentRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }

    public CommunityPost createPost(CommunityPostRequest request) {
        CommunityPost post = new CommunityPost(request.getUserEmail(), request.getContent());
        return postRepository.save(post);
    }

    public List<CommunityPost> getAllPosts() {
        return postRepository.findAllByOrderByCreatedAtDesc();
    }

    public CommunityComment addComment(Long postId, CommunityCommentRequest request) {
        CommunityComment comment = new CommunityComment(postId, request.getUserEmail(), request.getContent());
        return commentRepository.save(comment);
    }

    public List<CommunityComment> getComments(Long postId) {
        return commentRepository.findByPostIdOrderByCreatedAtAsc(postId);
    }
}
