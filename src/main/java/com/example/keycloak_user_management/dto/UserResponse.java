package com.example.keycloak_user_management.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class UserResponse {
    
    private String id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private boolean enabled;
    private boolean emailVerified;
    private LocalDateTime createdTimestamp;
    private List<String> roles;
    private Map<String, List<String>> attributes;
    private String organizationName;
    
    // Constructors
    public UserResponse() {}
    
    public UserResponse(String id, String username, String email, String firstName, 
                       String lastName, boolean enabled, boolean emailVerified) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.enabled = enabled;
        this.emailVerified = emailVerified;
    }
    
    // Builder pattern for convenience
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private UserResponse userResponse = new UserResponse();
        
        public Builder id(String id) {
            userResponse.id = id;
            return this;
        }
        
        public Builder username(String username) {
            userResponse.username = username;
            return this;
        }
        
        public Builder email(String email) {
            userResponse.email = email;
            return this;
        }
        
        public Builder firstName(String firstName) {
            userResponse.firstName = firstName;
            return this;
        }
        
        public Builder lastName(String lastName) {
            userResponse.lastName = lastName;
            return this;
        }
        
        public Builder enabled(boolean enabled) {
            userResponse.enabled = enabled;
            return this;
        }
        
        public Builder emailVerified(boolean emailVerified) {
            userResponse.emailVerified = emailVerified;
            return this;
        }
        
        public Builder createdTimestamp(LocalDateTime createdTimestamp) {
            userResponse.createdTimestamp = createdTimestamp;
            return this;
        }
        
        public Builder roles(List<String> roles) {
            userResponse.roles = roles;
            return this;
        }
        
        public Builder attributes(Map<String, List<String>> attributes) {
            userResponse.attributes = attributes;
            return this;
        }
        
        public Builder organizationName(String organizationName) {
            userResponse.organizationName = organizationName;
            return this;
        }
        
        public UserResponse build() {
            return userResponse;
        }
    }
    
    // Getters and Setters
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    public boolean isEmailVerified() {
        return emailVerified;
    }
    
    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
    }
    
    public LocalDateTime getCreatedTimestamp() {
        return createdTimestamp;
    }
    
    public void setCreatedTimestamp(LocalDateTime createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }
    
    public List<String> getRoles() {
        return roles;
    }
    
    public void setRoles(List<String> roles) {
        this.roles = roles;
    }
    
    public Map<String, List<String>> getAttributes() {
        return attributes;
    }
    
    public void setAttributes(Map<String, List<String>> attributes) {
        this.attributes = attributes;
    }
    
    public String getOrganizationName() {
        return organizationName;
    }
    
    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }
}