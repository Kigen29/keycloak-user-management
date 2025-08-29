package com.example.keycloak_user_management.controller;

import com.example.keycloak_user_management.dto.OrganizationDto;
import com.example.keycloak_user_management.service.OrganizationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizations")
@CrossOrigin(origins = "*", maxAge = 3600)
public class OrganizationController {
    
    private static final Logger logger = LoggerFactory.getLogger(OrganizationController.class);
    
    @Autowired
    private OrganizationService organizationService;
    
    // Create an organization
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrganizationDto> createOrganization(@Valid @RequestBody OrganizationDto organizationDto) {
        logger.info("Creating organization: {}", organizationDto.getName());
        
        try {
            OrganizationDto created = organizationService.createOrganization(organizationDto);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            logger.error("Error creating organization: ", e);
            throw new RuntimeException("Failed to create organization: " + e.getMessage());
        }
    }
    
    // List all organizations
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrganizationDto>> getAllOrganizations() {
        logger.info("Fetching all organizations");
        
        try {
            List<OrganizationDto> organizations = organizationService.getAllOrganizations();
            return ResponseEntity.ok(organizations);
        } catch (Exception e) {
            logger.error("Error fetching organizations: ", e);
            throw new RuntimeException("Failed to fetch organizations: " + e.getMessage());
        }
    }
    
    // Get details of a specific organization
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrganizationDto> getOrganizationById(@PathVariable Long id) {
        logger.info("Fetching organization with ID: {}", id);
        
        try {
            OrganizationDto organization = organizationService.getOrganizationById(id);
            return ResponseEntity.ok(organization);
        } catch (Exception e) {
            logger.error("Error fetching organization: ", e);
            return ResponseEntity.notFound().build();
        }
    }
    
    // Update the organization
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrganizationDto> updateOrganization(
            @PathVariable Long id,
            @Valid @RequestBody OrganizationDto organizationDto) {
        
        logger.info("Updating organization with ID: {}", id);
        
        try {
            OrganizationDto updated = organizationService.updateOrganization(id, organizationDto);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            logger.error("Error updating organization: ", e);
            throw new RuntimeException("Failed to update organization: " + e.getMessage());
        }
    }
    
    // Delete an organization
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteOrganization(@PathVariable Long id) {
        logger.info("Deleting organization with ID: {}", id);
        
        try {
            organizationService.deleteOrganization(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Error deleting organization: ", e);
            throw new RuntimeException("Failed to delete organization: " + e.getMessage());
        }
    }
    
    // Disable an organization
    @PutMapping("/{id}/disable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrganizationDto> disableOrganization(@PathVariable Long id) {
        logger.info("Disabling organization with ID: {}", id);
        
        try {
            OrganizationDto disabled = organizationService.disableOrganization(id);
            return ResponseEntity.ok(disabled);
        } catch (Exception e) {
            logger.error("Error disabling organization: ", e);
            throw new RuntimeException("Failed to disable organization: " + e.getMessage());
        }
    }
    
    // Enable an organization
    @PutMapping("/{id}/enable")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrganizationDto> enableOrganization(@PathVariable Long id) {
        logger.info("Enabling organization with ID: {}", id);
        
        try {
            OrganizationDto enabled = organizationService.enableOrganization(id);
            return ResponseEntity.ok(enabled);
        } catch (Exception e) {
            logger.error("Error enabling organization: ", e);
            throw new RuntimeException("Failed to enable organization: " + e.getMessage());
        }
    }
    
    // Search organizations by name
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrganizationDto>> searchOrganizations(@RequestParam String name) {
        logger.info("Searching organizations with name: {}", name);
        
        try {
            List<OrganizationDto> organizations = organizationService.searchOrganizationsByName(name);
            return ResponseEntity.ok(organizations);
        } catch (Exception e) {
            logger.error("Error searching organizations: ", e);
            throw new RuntimeException("Failed to search organizations: " + e.getMessage());
        }
    }
    
    // Get enabled organizations
    @GetMapping("/enabled")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrganizationDto>> getEnabledOrganizations() {
        logger.info("Fetching enabled organizations");
        
        try {
            List<OrganizationDto> organizations = organizationService.getEnabledOrganizations();
            return ResponseEntity.ok(organizations);
        } catch (Exception e) {
            logger.error("Error fetching enabled organizations: ", e);
            throw new RuntimeException("Failed to fetch enabled organizations: " + e.getMessage());
        }
    }
}