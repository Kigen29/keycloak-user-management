package com.example.keycloak_user_management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "organizations")
public class Organization {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Column(unique = true)
    private String name;
    
    private String description;
    
    @Column(name = "is_enabled")
    private Boolean enabled = true;
    
    // Constructors, getters, setters
    public Organization() {}
    
    public Organization(String name, String description) {
        this.name = name;
        this.description = description;
    }
    
    // Add all getters and setters
}