package com.cabgo.service;

import com.cabgo.dto.request.ReviewRequest;
import com.cabgo.dto.response.ReviewResponse;

import java.util.List;

public interface ReviewService {
    ReviewResponse submitReview(String passengerEmail, Long rideId, ReviewRequest reviewRequest);
    List<ReviewResponse> getDriverReviews(Long driverId);
}
