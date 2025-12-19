package com.partsdepot.user.controller;

import com.partsdepot.user.model.*;
import com.partsdepot.user.model.dto.ChangePasswordRequest;
import com.partsdepot.user.service.LocalStorageService;
import com.partsdepot.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;
    private final LocalStorageService storageService;

    @PostMapping(params="role=customer")
    @ResponseStatus(HttpStatus.CREATED)
    public User createCustomer(@Valid @RequestBody Customer customer) {
        logger.debug("Received request to create a new customer: {}", customer);
        customer.setRole(Role.CUSTOMER);
        User newCustomer = userService.registerUser(customer);
        logger.debug("Successfully created new customer with ID: {}", newCustomer.getId());
        return newCustomer;
    }

    @PostMapping(params="role=vendor")
    @ResponseStatus(HttpStatus.CREATED)
    public User createVendor(@Valid @RequestBody Vendor vendor) {
        logger.debug("Received request to create a new vendor: {}", vendor);
        vendor.setRole(Role.VENDOR);
        User newVendor = userService.registerUser(vendor);
        logger.debug("Successfully created new vendor with ID: {}", newVendor.getId());
        return newVendor;
    }

    @PostMapping(params="role=admin")
    @ResponseStatus(HttpStatus.CREATED)
    public User createAdmin(@Valid @RequestBody Admin admin) {
        logger.debug("Received request to create a new admin: {}", admin);
        admin.setRole(Role.ADMIN);
        User newAdmin = userService.registerUser(admin);
        logger.debug("Successfully created new admin with ID: {}", newAdmin.getId());
        return newAdmin;
    }

    @GetMapping("/email/{email}")
    public User getUserByEmail(@PathVariable String email) {
        logger.debug("Received request to get user by email: {}", email);
        User user = userService.findUserByEmail(email);
        logger.debug("Found user: {} with email: {}", user.getId(), user.getEmail());
        return user;
    }

    @GetMapping("/profile/{userId}")
    public User getUserProfile(@PathVariable Long userId) {
        logger.debug("Received request to get profile for user ID: {}", userId);
        User user = userService.findUserById(userId);
        logger.debug("Found profile for user: {}", user.getId());
        return user;
    }

    @PutMapping("/profile/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public User updateUserProfile(@PathVariable Long userId, @RequestBody Map<String, Object> updates) {
        logger.debug("Received request to update profile for user ID: {} with updates: {}", userId, updates);
        User updatedUser = userService.updateUserProfile(userId, updates);
        logger.debug("Successfully updated profile for user: {}", updatedUser.getId());
        return updatedUser;
    }

    @PutMapping("/{userId}/last-login")
    @ResponseStatus(HttpStatus.OK)
    public void updateLastLogin(@PathVariable Long userId) {
        logger.debug("Received request to update last login for user ID: {}", userId);
        userService.updateLastLoginAt(userId);
        logger.debug("Successfully processed request to update last login for user: {}", userId);
    }

    @PostMapping("/{userId}/profile-picture")
    public ResponseEntity<?> uploadProfilePicture(@PathVariable Long userId, @RequestParam("file") MultipartFile file) {
        String uniqueFilename = storageService.store(file);
        String fileUrl = "/api/users/images/" + uniqueFilename;

        userService.updateUserProfile(userId, Map.of("profilePictureUrl", fileUrl));

        return ResponseEntity.ok().body(Map.of("url", fileUrl));
    }

    @PutMapping("/{userId}/password") // Keep the path the same
    @ResponseStatus(HttpStatus.OK)
// FIX: Change the method signature to accept a simple String from the request body.
    public void updateUserPassword(@PathVariable Long userId, @RequestBody String newHashedPassword) {
        logger.info("Received direct request to update hashed password for user ID: {}", userId);
        // Call a new, simpler service method.
        userService.updateHashedPassword(userId, newHashedPassword);
        logger.info("Successfully updated hashed password for user ID: {}", userId);
    }
}
