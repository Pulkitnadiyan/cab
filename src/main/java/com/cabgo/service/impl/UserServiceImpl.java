package com.cabgo.service.impl;

import com.cabgo.dto.request.ProfileUpdateRequest;
import com.cabgo.dto.response.RideResponse;
import com.cabgo.dto.response.UserResponse;
import com.cabgo.entity.Ride;
import com.cabgo.entity.User;
import com.cabgo.exception.ResourceNotFoundException;
import com.cabgo.mapper.DtoMapper;
import com.cabgo.repository.RideRepository;
import com.cabgo.repository.UserRepository;
import com.cabgo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RideRepository rideRepository;

    @Override
    public UserResponse getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return DtoMapper.toUserResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(String email, ProfileUpdateRequest profileUpdateRequest) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        user.setName(profileUpdateRequest.getName());
        user.setPhone(profileUpdateRequest.getPhone());

        User updatedUser = userRepository.save(user);
        return DtoMapper.toUserResponse(updatedUser);
    }

    @Override
    public List<RideResponse> getRideHistory(String email) {
        List<Ride> rides = rideRepository.findByPassengerEmail(email);
        return rides.stream()
                .map(DtoMapper::toRideResponse)
                .collect(Collectors.toList());
    }
}
