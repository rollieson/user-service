package com.partsdepot.user.service;

import com.partsdepot.user.model.*;
import com.partsdepot.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User registerUser(User user){
        logger.debug("Attempting to register user: {}", user.getEmail());
        userRepository.findByEmail(user.getEmail()).ifPresent(u->{
            logger.debug("Email {} is already in use.", user.getEmail());
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already in use");
        });
        user.setCreatedAt(LocalDateTime.now());
        User registeredUser = userRepository.save(user);
        logger.debug("User {} successfully registered with ID: {}", registeredUser.getEmail(), registeredUser.getId());
        return registeredUser;
    }

    public User findUserByEmail(String email){
        logger.info("-> UserService: findUserByEmail started for email: {}", email);
        return userRepository.findByEmail(email)
                .map(user -> {
                    logger.info("-> UserService: Found user with email: {}. User details: {}", email, user);
                    return user;
                })
                .orElseThrow(()->{
                    logger.warn("<- UserService: No user found with email: {}. Throwing NOT_FOUND exception.", email);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found");
                });
    }

    public User findUserById(Long userId) {
        logger.debug("Attempting to find user by ID: {}", userId);
        return userRepository.findById(userId)
                .map(user -> {
                    logger.debug("Found user with ID: {}", userId);
                    return user;
                })
                .orElseThrow(() -> {
                    logger.debug("No user found with ID: {}", userId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
                });
    }

    public User updateUserProfile(Long userId, Map<String, Object> updates) {
        logger.debug("Attempting to update profile for user ID: {} with updates: {}", userId, updates);
        User user = findUserById(userId);

        updates.forEach((key, value) -> {
            logger.debug("Updating field: {} with value: {}", key, value);
            switch (key) {
                case "firstName":
                    if (user instanceof Customer) ((Customer) user).setFirstName((String) value);
                    break;
                case "lastName":
                    if (user instanceof Customer) ((Customer) user).setLastName((String) value);
                    break;
                case "businessName":
                    if (user instanceof Vendor) ((Vendor) user).setBusinessName((String) value);
                    break;
                case "phoneNumber":
                    user.setPhoneNumber((String) value);
                    break;
                case "address":
                    if (user instanceof Customer) {
                        ((Customer) user).setShippingAddress((String) value);
                    } else if (user instanceof Vendor) {
                        ((Vendor) user).setAddress((String) value);
                    } else if (user instanceof Admin) {
                        ((Admin) user).setAddress((String) value);
                    }
                    break;
                case "profilePictureUrl":
                    user.setProfilePictureUrl((String) value);
                    break;
            }
        });

        User updatedUser = userRepository.save(user);
        logger.debug("Successfully updated profile for user ID: {}", userId);
        return updatedUser;
    }

    @Transactional
    public void updateLastLoginAt(Long userId) {
        logger.debug("Attempting to update last login for user ID: {}", userId);
        userRepository.updateLastLoginAt(userId, LocalDateTime.now());
        logger.debug("Successfully updated last login for user ID: {}", userId);
    }

    @Transactional
    public void updateHashedPassword(Long userId, String newHashedPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User not found with ID: " + userId));

        // Directly set the new hashed password
        user.setPassword(newHashedPassword);

        // Save the updated user. The transaction ensures this is committed.
        userRepository.save(user);
    }
}
