package com.example.keycloak_user_management.controller;

import com.example.keycloak_user_management.dto.UserCreateRequest;
import com.example.keycloak_user_management.dto.UserUpdateRequest;
import com.example.keycloak_user_management.dto.UserResponse;
import com.example.keycloak_user_management.service.KeycloakService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    
    @Autowired
    private KeycloakService keycloakService;
    
    // Create a user in the specified realm/organization
    @PostMapping("/{realm}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createUser(
            @PathVariable String realm,
            @Valid @RequestBody UserCreateRequest request) {
        
        logger.info("Creating user {} in realm {}", request.getUsername(), realm);
        
        // Generate temporary password if not provided
        String temporaryPassword = request.getPassword() != null ? 
            request.getPassword() : generateTemporaryPassword();
        
        try {
            UserResponse response = keycloakService.createUser(realm, request, temporaryPassword);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            logger.error("Error creating user: ", e);
            throw new RuntimeException("Failed to create user: " + e.getMessage());
        }
    }
    
    // List all users in the specified organization
    @GetMapping("/organization/{realm}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getUsersByOrganization(@PathVariable String realm) {
        logger.info("Fetching users for realm: {}", realm);
        
        try {
            List<UserResponse> users = keycloakService.getUsersByOrganization(realm);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            logger.error("Error fetching users: ", e);
            throw new RuntimeException("Failed to fetch users: " + e.getMessage());
        }
    }
    
    // Get details of a specific user
    @GetMapping("/{realm}/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable String realm,
            @PathVariable String userId) {
        
        logger.info("Fetching user {} from realm {}", userId, realm);
        
        try {
            UserResponse user = keycloakService.getUserById(realm, userId);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            logger.error("Error fetching user: ", e);
            return ResponseEntity.notFound().build();
        }
    }
    
    // Update a user's details
    @PutMapping("/{realm}/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable String realm,
            @PathVariable String userId,
            @Valid @RequestBody UserUpdateRequest request) {
        
        logger.info("Updating user {} in realm {}", userId, realm);
        
        try {
            UserResponse response = keycloakService.updateUser(realm, userId, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error updating user: ", e);
            throw new RuntimeException("Failed to update user: " + e.getMessage());
        }
    }
    
    // Delete a user
    @DeleteMapping("/{realm}/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String realm,
            @PathVariable String userId) {
        
        logger.info("Deleting user {} from realm {}", userId, realm);
        
        try {
            keycloakService.deleteUser(realm, userId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Error deleting user: ", e);
            throw new RuntimeException("Failed to delete user: " + e.getMessage());
        }
    }
    
    // Disable a user
    @PutMapping("/{realm}/{userId}/disable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> disableUser(
            @PathVariable String realm,
            @PathVariable String userId) {
        
        logger.info("Disabling user {} in realm {}", userId, realm);
        
        try {
            keycloakService.disableUser(realm, userId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("Error disabling user: ", e);
            throw new RuntimeException("Failed to disable user: " + e.getMessage());
        }
    }
    
    // Enable a user
    @PutMapping("/{realm}/{userId}/enable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> enableUser(
            @PathVariable String realm,
            @PathVariable String userId) {
        
        logger.info("Enabling user {} in realm {}", userId, realm);
        
        try {
            keycloakService.enableUser(realm, userId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("Error enabling user: ", e);
            throw new RuntimeException("Failed to enable user: " + e.getMessage());
        }
    }
    
    // Helper method to generate temporary password
    private String generateTemporaryPassword() {
        return "Temp@" + UUID.randomUUID().toString().substring(0, 8);
    }
}