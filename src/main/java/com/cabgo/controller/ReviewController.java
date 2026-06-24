package com.cabgo.controller;

import com.cabgo.dto.request.ReviewRequest;
import com.cabgo.dto.response.ReviewResponse;
import com.cabgo.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping("/ride/{rideId}")
    public ResponseEntity<ReviewResponse> submitReview(
            Principal principal,
            @PathVariable Long rideId,
            @Valid @RequestBody ReviewRequest reviewRequest) {
        ReviewResponse response = reviewService.submitReview(principal.getName(), rideId, reviewRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/driver/{driverId}")
    public ResponseEntity<List<ReviewResponse>> getDriverReviews(@PathVariable Long driverId) {
        List<ReviewResponse> response = reviewService.getDriverReviews(driverId);
        return ResponseEntity.ok(response);
    }
}
