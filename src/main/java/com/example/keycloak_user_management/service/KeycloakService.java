package com.example.keycloak_user_management.service;

import com.example.keycloak_user_management.dto.UserCreateRequest;
import com.example.keycloak_user_management.dto.UserResponse;
import com.example.keycloak_user_management.dto.UserUpdateRequest;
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
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class KeycloakService {
    
    private static final Logger logger = LoggerFactory.getLogger(KeycloakService.class);
    
    @Autowired
    private Keycloak keycloak;
    
    @Autowired
    private OrganizationRepository organizationRepository;
    
    @Autowired
    private EmailService emailService;
    
    @Value("${keycloak.admin-url}")
    private String keycloakUrl;
    
    // Create realm for organization
    public void createRealm(String realmName) {
        try {
            RealmRepresentation realm = new RealmRepresentation();
            realm.setRealm(realmName);
            realm.setEnabled(true);
            realm.setRegistrationAllowed(false);
            realm.setLoginWithEmailAllowed(true);
            realm.setDuplicateEmailsAllowed(false);
            realm.setResetPasswordAllowed(true);
            realm.setEditUsernameAllowed(false);
            
            // Add default roles
            RolesRepresentation roles = new RolesRepresentation();
            List<RoleRepresentation> realmRoles = new ArrayList<>();
            
            RoleRepresentation userRole = new RoleRepresentation();
            userRole.setName("USER");
            realmRoles.add(userRole);
            
            RoleRepresentation adminRole = new RoleRepresentation();
            adminRole.setName("ADMIN");
            realmRoles.add(adminRole);
            
            roles.setRealm(realmRoles);
            realm.setRoles(roles);
            
            keycloak.realms().create(realm);
            logger.info("Realm {} created successfully", realmName);
            
        } catch (Exception e) {
            logger.error("Error creating realm {}: ", realmName, e);
            throw new RuntimeException("Failed to create realm: " + e.getMessage());
        }
    }
    
    // Delete realm
    public void deleteRealm(String realmName) {
        try {
            keycloak.realm(realmName).remove();
            logger.info("Realm {} deleted successfully", realmName);
        } catch (Exception e) {
            logger.error("Error deleting realm {}: ", realmName, e);
            throw new RuntimeException("Failed to delete realm: " + e.getMessage());
        }
    }
    
    // User Management Methods
    public UserResponse createUser(String realmName, UserCreateRequest request, String temporaryPassword) {
        try {
            RealmResource realmResource = keycloak.realm(realmName);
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
            
            // Set credentials
            CredentialRepresentation credential = new CredentialRepresentation();
            credential.setType(CredentialRepresentation.PASSWORD);
            credential.setValue(temporaryPassword);
            credential.setTemporary(true);
            user.setCredentials(Collections.singletonList(credential));
            
            // Set attributes
            Map<String, List<String>> attributes = new HashMap<>();
            if (request.getPhoneNumber() != null) {
                attributes.put("phone", Collections.singletonList(request.getPhoneNumber()));
            }
            if (request.getOrganizationId() != null) {
                Organization org = organizationRepository.findById(request.getOrganizationId())
                    .orElseThrow(() -> new RuntimeException("Organization not found"));
                attributes.put("organizationId", Collections.singletonList(request.getOrganizationId().toString()));
                attributes.put("organizationName", Collections.singletonList(org.getName()));
            }
            user.setAttributes(attributes);
            
            // Create user
            Response response = usersResource.create(user);
            
            if (response.getStatus() != 201) {
                throw new RuntimeException("Failed to create user: " + response.getStatusInfo().toString());
            }
            
            // Get created user ID
            String userId = response.getLocation().getPath().replaceAll(".*/([^/]+)$", "$1");
            
            // Assign roles
            if (request.getRoles() != null && !request.getRoles().isEmpty()) {
                assignRolesToUser(realmName, userId, request.getRoles());
            } else {
                // Assign default USER role
                assignRolesToUser(realmName, userId, Collections.singletonList("USER"));
            }
            
            // Get organization name for email
            String organizationName = realmName;
            if (request.getOrganizationId() != null) {
                Organization org = organizationRepository.findById(request.getOrganizationId()).orElse(null);
                if (org != null) {
                    organizationName = org.getName();
                }
            }
            
            // Send welcome email with temporary password
            emailService.sendUserCreatedEmail(
                request.getEmail(), 
                request.getFirstName(), 
                request.getUsername(), 
                temporaryPassword,
                organizationName
            );
            
            // Get and return created user
            UserRepresentation createdUser = usersResource.get(userId).toRepresentation();
            return mapToUserResponse(createdUser, realmName);
            
        } catch (Exception e) {
            logger.error("Error creating user: ", e);
            throw new RuntimeException("Failed to create user: " + e.getMessage());
        }
    }
    
    public List<UserResponse> getUsersByOrganization(String realmName) {
        try {
            UsersResource usersResource = keycloak.realm(realmName).users();
            List<UserRepresentation> users = usersResource.list();
            return users.stream()
                    .map(user -> mapToUserResponse(user, realmName))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("Error fetching users for realm {}: ", realmName, e);
            throw new RuntimeException("Failed to fetch users");
        }
    }
    
    public UserResponse getUserById(String realmName, String userId) {
        try {
            UsersResource usersResource = keycloak.realm(realmName).users();
            UserRepresentation user = usersResource.get(userId).toRepresentation();
            return mapToUserResponse(user, realmName);
        } catch (Exception e) {
            logger.error("Error fetching user: ", e);
            throw new RuntimeException("User not found");
        }
    }
    
    public UserResponse updateUser(String realmName, String userId, UserUpdateRequest request) {
        try {
            UsersResource usersResource = keycloak.realm(realmName).users();
            UserResource userResource = usersResource.get(userId);
            UserRepresentation user = userResource.toRepresentation();
            
            // Store old email for notification
            String oldEmail = user.getEmail();
            
            // Update user fields
            if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
            if (request.getLastName() != null) user.setLastName(request.getLastName());
            if (request.getEmail() != null) user.setEmail(request.getEmail());
            if (request.getEnabled() != null) user.setEnabled(request.getEnabled());
            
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
                CredentialRepresentation credential = new CredentialRepresentation();
                credential.setType(CredentialRepresentation.PASSWORD);
                credential.setValue(request.getPassword());
                credential.setTemporary(false);
                userResource.resetPassword(credential);
            }
            
            // Update roles if provided
            if (request.getRoles() != null && !request.getRoles().isEmpty()) {
                updateUserRoles(realmName, userId, request.getRoles());
            }
            
            // Send update notification email
            emailService.sendUserUpdatedEmail(
                request.getEmail() != null ? request.getEmail() : oldEmail,
                user.getFirstName()
            );
            
            return mapToUserResponse(userResource.toRepresentation(), realmName);
        } catch (Exception e) {
            logger.error("Error updating user: ", e);
            throw new RuntimeException("Failed to update user: " + e.getMessage());
        }
    }
    
    public void deleteUser(String realmName, String userId) {
        try {
            UsersResource usersResource = keycloak.realm(realmName).users();
            UserResource userResource = usersResource.get(userId);
            
            // Get user details before deletion for email
            UserRepresentation user = userResource.toRepresentation();
            String email = user.getEmail();
            String firstName = user.getFirstName();
            
            // Delete user
            userResource.remove();
            
            // Send deletion notification email
            emailService.sendUserDeletedEmail(email, firstName);
            
            logger.info("User {} deleted successfully from realm {}", userId, realmName);
        } catch (Exception e) {
            logger.error("Error deleting user: ", e);
            throw new RuntimeException("Failed to delete user: " + e.getMessage());
        }
    }
    
    public void enableUser(String realmName, String userId) {
        try {
            UsersResource usersResource = keycloak.realm(realmName).users();
            UserResource userResource = usersResource.get(userId);
            UserRepresentation user = userResource.toRepresentation();
            
            user.setEnabled(true);
            userResource.update(user);
            
            // Send enable notification email
            emailService.sendUserEnabledEmail(user.getEmail(), user.getFirstName());
            
            logger.info("User {} enabled successfully in realm {}", userId, realmName);
        } catch (Exception e) {
            logger.error("Error enabling user: ", e);
            throw new RuntimeException("Failed to enable user: " + e.getMessage());
        }
    }
    
    public void disableUser(String realmName, String userId) {
        try {
            UsersResource usersResource = keycloak.realm(realmName).users();
            UserResource userResource = usersResource.get(userId);
            UserRepresentation user = userResource.toRepresentation();
            
            user.setEnabled(false);
            userResource.update(user);
            
            // Send disable notification email
            emailService.sendUserDisabledEmail(user.getEmail(), user.getFirstName());
            
            logger.info("User {} disabled successfully in realm {}", userId, realmName);
        } catch (Exception e) {
            logger.error("Error disabling user: ", e);
            throw new RuntimeException("Failed to disable user: " + e.getMessage());
        }
    }
    
    // Helper methods
    private void assignRolesToUser(String realmName, String userId, List<String> roleNames) {
        try {
            RealmResource realmResource = keycloak.realm(realmName);
            UserResource userResource = realmResource.users().get(userId);
            
            List<RoleRepresentation> rolesToAssign = new ArrayList<>();
            for (String roleName : roleNames) {
                RoleRepresentation role = realmResource.roles().get(roleName).toRepresentation();
                rolesToAssign.add(role);
            }
            
            userResource.roles().realmLevel().add(rolesToAssign);
        } catch (Exception e) {
            logger.error("Error assigning roles to user: ", e);
        }
    }
    
    private void updateUserRoles(String realmName, String userId, List<String> newRoles) {
        try {
            RealmResource realmResource = keycloak.realm(realmName);
            UserResource userResource = realmResource.users().get(userId);
            RoleScopeResource roleScopeResource = userResource.roles().realmLevel();
            
            // Remove all existing roles
            List<RoleRepresentation> existingRoles = roleScopeResource.listAll();
            roleScopeResource.remove(existingRoles);
            
            // Add new roles
            assignRolesToUser(realmName, userId, newRoles);
        } catch (Exception e) {
            logger.error("Error updating user roles: ", e);
        }
    }
    
    private UserResponse mapToUserResponse(UserRepresentation user, String realmName) {
        UserResponse response = UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .enabled(user.isEnabled())
                .emailVerified(user.isEmailVerified())
                .attributes(user.getAttributes())
                .organizationName(realmName)
                .build();
        
        if (user.getCreatedTimestamp() != null) {
            response.setCreatedTimestamp(
                LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(user.getCreatedTimestamp()),
                    ZoneId.systemDefault()
                )
            );
        }
        
        return response;
    }
    
    // Check if realm exists
    public boolean realmExists(String realmName) {
        try {
            keycloak.realm(realmName).toRepresentation();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}