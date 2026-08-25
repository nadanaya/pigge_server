package com.example.pigge_server.service;

import com.example.pigge_server.domain.Review;
import com.example.pigge_server.dto.ReviewRequest;
import com.example.pigge_server.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository repository;

    public ReviewService(ReviewRepository repository) {
        this.repository = repository;
    }

    public Review save(ReviewRequest request) {
        int rating = Math.max(1, Math.min(5, request.getRating()));
        Review review = new Review(request.getUserEmail(), rating, request.getContent());
        return repository.save(review);
    }

    public List<Review> getAll() {
        return repository.findAllByOrderByCreatedAtDesc();
    }
}
