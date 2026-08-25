package com.example.pigge_server.controller;

import com.example.pigge_server.domain.Review;
import com.example.pigge_server.dto.ReviewRequest;
import com.example.pigge_server.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public ResponseEntity<Review> create(@RequestBody ReviewRequest request) {
        return ResponseEntity.ok(reviewService.save(request));
    }

    @GetMapping
    public ResponseEntity<List<Review>> getAll() {
        return ResponseEntity.ok(reviewService.getAll());
    }
}
