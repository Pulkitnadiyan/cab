package com.cabgo.service.impl;

import com.cabgo.dto.request.ReviewRequest;
import com.cabgo.dto.response.ReviewResponse;
import com.cabgo.entity.Driver;
import com.cabgo.entity.Review;
import com.cabgo.entity.Ride;
import com.cabgo.enums.RideStatus;
import com.cabgo.exception.BadRequestException;
import com.cabgo.exception.ResourceNotFoundException;
import com.cabgo.mapper.DtoMapper;
import com.cabgo.repository.DriverRepository;
import com.cabgo.repository.ReviewRepository;
import com.cabgo.repository.RideRepository;
import com.cabgo.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Override
    @Transactional
    public ReviewResponse submitReview(String passengerEmail, Long rideId, ReviewRequest reviewRequest) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found with id: " + rideId));

        if (ride.getStatus() != RideStatus.COMPLETED) {
            throw new BadRequestException("Ride must be completed before submitting a review!");
        }

        if (!ride.getPassenger().getEmail().equals(passengerEmail)) {
            throw new BadRequestException("You are not authorized to review this ride!");
        }

        // Check if review already exists
        reviewRepository.findByRideId(rideId).ifPresent(r -> {
            throw new BadRequestException("Review has already been submitted for this ride!");
        });

        Review review = Review.builder()
                .ride(ride)
                .rating(reviewRequest.getRating())
                .comment(reviewRequest.getComment())
                .build();

        Review savedReview = reviewRepository.save(review);

        // Recalculate average rating of the driver
        Driver driver = ride.getDriver();
        if (driver != null) {
            List<Review> reviews = reviewRepository.findAllByRideDriverId(driver.getId());
            double averageRating = reviews.stream()
                    .mapToDouble(Review::getRating)
                    .average()
                    .orElse(5.0);

            driver.setRating(Math.round(averageRating * 10.0) / 10.0); // round to 1 decimal place
            driverRepository.save(driver);
        }

        return DtoMapper.toReviewResponse(savedReview);
    }

    @Override
    public List<ReviewResponse> getDriverReviews(Long driverId) {
        if (!driverRepository.existsById(driverId)) {
            throw new ResourceNotFoundException("Driver not found with id: " + driverId);
        }

        List<Review> reviews = reviewRepository.findAllByRideDriverId(driverId);
        return reviews.stream()
                .map(DtoMapper::toReviewResponse)
                .collect(Collectors.toList());
    }
}
