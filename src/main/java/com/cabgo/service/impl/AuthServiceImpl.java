package com.cabgo.service.impl;

import com.cabgo.dto.request.AuthRequest;
import com.cabgo.dto.request.DriverRegisterRequest;
import com.cabgo.dto.request.RegisterRequest;
import com.cabgo.dto.response.DriverResponse;
import com.cabgo.dto.response.JwtResponse;
import com.cabgo.dto.response.UserResponse;
import com.cabgo.entity.Driver;
import com.cabgo.entity.Role;
import com.cabgo.entity.User;
import com.cabgo.enums.DriverStatus;
import com.cabgo.enums.RoleType;
import com.cabgo.exception.BadRequestException;
import com.cabgo.exception.UnauthorizedException;
import com.cabgo.mapper.DtoMapper;
import com.cabgo.repository.DriverRepository;
import com.cabgo.repository.RoleRepository;
import com.cabgo.repository.UserRepository;
import com.cabgo.security.JwtUtils;
import com.cabgo.security.UserDetailsImpl;
import com.cabgo.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    @Transactional
    public JwtResponse login(AuthRequest authRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequest.getEmail(), authRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        String refreshToken = jwtUtils.generateRefreshToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return new JwtResponse(jwt, refreshToken, userDetails.getId(), userDetails.getUsername(), roles);
    }

    @Override
    @Transactional
    public UserResponse registerUser(RegisterRequest registerRequest) {
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BadRequestException("Error: Email is already in use!");
        }

        User user = User.builder()
                .name(registerRequest.getName())
                .email(registerRequest.getEmail())
                .password(encoder.encode(registerRequest.getPassword()))
                .phone(registerRequest.getPhone())
                .build();

        Set<Role> roles = new HashSet<>();
        Role userRole = getOrCreateRole(RoleType.ROLE_USER);
        roles.add(userRole);
        user.setRoles(roles);

        User savedUser = userRepository.save(user);
        return DtoMapper.toUserResponse(savedUser);
    }

    @Override
    @Transactional
    public DriverResponse registerDriver(DriverRegisterRequest driverRegisterRequest) {
        if (userRepository.existsByEmail(driverRegisterRequest.getEmail())) {
            throw new BadRequestException("Error: Email is already in use!");
        }

        User user = User.builder()
                .name(driverRegisterRequest.getName())
                .email(driverRegisterRequest.getEmail())
                .password(encoder.encode(driverRegisterRequest.getPassword()))
                .phone(driverRegisterRequest.getPhone())
                .build();

        Set<Role> roles = new HashSet<>();
        Role driverRole = getOrCreateRole(RoleType.ROLE_DRIVER);
        roles.add(driverRole);
        user.setRoles(roles);

        User savedUser = userRepository.save(user);

        Driver driver = Driver.builder()
                .user(savedUser)
                .licenseNumber(driverRegisterRequest.getLicenseNumber())
                .rating(5.0)
                .status(DriverStatus.OFFLINE)
                .build();

        Driver savedDriver = driverRepository.save(driver);
        return DtoMapper.toDriverResponse(savedDriver);
    }

    @Override
    public JwtResponse refreshToken(String refreshToken) {
        if (jwtUtils.validateJwtToken(refreshToken)) {
            String username = jwtUtils.getUserNameFromJwtToken(refreshToken);
            User user = userRepository.findByEmail(username)
                    .orElseThrow(() -> new UnauthorizedException("Invalid refresh token user"));

            String newAccessToken = jwtUtils.generateTokenFromUsername(username);
            List<String> roles = user.getRoles().stream()
                    .map(role -> role.getName().name())
                    .collect(Collectors.toList());

            return new JwtResponse(newAccessToken, refreshToken, user.getId(), user.getEmail(), roles);
        }
        throw new UnauthorizedException("Invalid or expired refresh token");
    }

    private Role getOrCreateRole(RoleType roleType) {
        return roleRepository.findByName(roleType)
                .orElseGet(() -> roleRepository.save(Role.builder().name(roleType).build()));
    }
}
