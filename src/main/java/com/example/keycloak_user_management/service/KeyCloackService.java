package com.example.keycloak_user_management.service;

import com.example.keycloak_user_management.dto.UserCreateRequest;
import com.example.keycloak_user_management.dto.UserResponse;
import com.example.keycloak_user_management.entity.Organization;
import com.example.keycloak_user_management.repository.OrganizationRepository;
import jakarta.ws.rs.core.Response;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.*;
import org.keycloak.representations.idm.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class KeyCloackService {
    
    private static final Logger logger = LoggerFactory.getLogger(KeyCloackService.class);
    
    @Autowired
    private Keycloak keycloak;
    
    @Autowired
    private OrganizationRepository organizationRepository;
    
    @Autowired
    private EmailService emailService;
    
    @Value("${keycloak.realm:master}")
    private String realm;
    
    // User Management Methods
    public UserResponse createUser(UserCreateRequest request) {
        try {
            RealmResource realmResource = keycloak.realm(realm);
            UsersResource usersResource = realmResource.users();
            
            // Check if user already exists
            List<UserRepresentation> existingUsers = usersResource.search(request.getUsername());
            if (!existingUsers.isEmpty()) {
                throw new RuntimeException("User with username " + request.getUsername() + " already exists");
            }
            
            // Create user representation
            UserRepresentation user = new UserRepresentation();
            user.setEnabled(request.isEnabled());
            user.setUsername(request.getUsername());
            user.setEmail(request.getEmail());
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setEmailVerified(request.isEmailVerified());
            
            // Set attributes
            Map<String, List<String>> attributes = new HashMap<>();
            if (request.getPhoneNumber() != null) {
                attributes.put("phone", Collections.singletonList(request.getPhoneNumber()));
            }
            if (request.getOrganizationId() != null) {
                attributes.put("organizationId", Collections.singletonList(request.getOrganizationId().toString()));
            }
            user.setAttributes(attributes);
            
            // Create user
            Response response = usersResource.create(user);
            
            if (response.getStatus() != 201) {
                throw new RuntimeException("Failed to create user: " + response.getStatusInfo().toString());
            }
            
            // Get created user ID
            String userId = response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
            
            // Set password
            setUserPassword(userId, request.getPassword());
            
            // Assign roles
            if (request.getRoles() != null && !request.getRoles().isEmpty()) {
                assignRolesToUser(userId, request.getRoles());
            }
            
            // Assign to organization group if specified
            if (request.getOrganizationId() != null) {
                assignUserToOrganization(userId, request.getOrganizationId());
            }
            
            // Send welcome email
            emailService.sendWelcomeEmail(request.getEmail(), request.getFirstName());
            
            // Get and return created user
            UserRepresentation createdUser = usersResource.get(userId).toRepresentation();
            return mapToUserResponse(createdUser);
            
        } catch (Exception e) {
            logger.error("Error creating user: ", e);
            throw new RuntimeException("Failed to create user: " + e.getMessage());
        }
    }
    
    public UserResponse getUserById(String userId) {
        try {
            UsersResource usersResource = keycloak.realm(realm).users();
            UserRepresentation user = usersResource.get(userId).toRepresentation();
            return mapToUserResponse(user);
        } catch (Exception e) {
            logger.error("Error fetching user: ", e);
            throw new RuntimeException("User not found");
        }
    }
    
    public List<UserResponse> getAllUsers() {
        try {
            UsersResource usersResource = keycloak.realm(realm).users();
            List<UserRepresentation> users = usersResource.list();
            return users.stream()
                    .map(this::mapToUserResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Error fetching users: ", e);
            throw new RuntimeException("Failed to fetch users");
        }
    }
    
    public UserResponse updateUser(String userId, UserCreateRequest request) {
        try {
            UsersResource usersResource = keycloak.realm(realm).users();
            UserResource userResource = usersResource.get(userId);
            UserRepresentation user = userResource.toRepresentation();
            
            // Update user fields
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setEmail(request.getEmail());
            user.setEnabled(request.isEnabled());
            
            // Update attributes
            Map<String, List<String>> attributes = user.getAttributes();
            if (attributes == null) {
                attributes = new HashMap<>();
            }
            if (request.getPhoneNumber() != null) {
                attributes.put("phone", Collections.singletonList(request.getPhoneNumber()));
            }
            user.setAttributes(attributes);
            
            userResource.update(user);
            
            // Update password if provided
            if (request.getPassword() != null && !request.getPassword().isEmpty()) {
                setUserPassword(userId, request.getPassword());
            }
            
            return mapToUserResponse(userResource.toRepresentation());
        } catch (Exception e) {
                        logger.error("Error updating user: ", e);
                    }
                }
            }