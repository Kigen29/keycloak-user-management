package com.example.keycloak_user_management.service;

import com.example.keycloak_user_management.dto.OrganizationDto;
import com.example.keycloak_user_management.entity.Organization;
import com.example.keycloak_user_management.repository.OrganizationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class OrganizationService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrganizationService.class);
    
    @Autowired
    private OrganizationRepository organizationRepository;
    
    @Autowired
    private KeycloakService keycloakService;
    
    public OrganizationDto createOrganization(OrganizationDto dto) {
        logger.info("Creating organization: {}", dto.getName());
        
        // Check if organization already exists
        if (organizationRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Organization with name " + dto.getName() + " already exists");
        }
        
        // Create organization in database
        Organization organization = new Organization();
        organization.setName(dto.getName());
        organization.setDescription(dto.getDescription());
        organization.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        
        // Create realm in Keycloak (using organization name as realm name)
        String realmName = dto.getName().toLowerCase().replaceAll("[^a-z0-9]", "-");
        try {
            keycloakService.createRealm(realmName);
            organization.setKeycloakGroupId(realmName);
        } catch (Exception e) {
            logger.error("Failed to create realm in Keycloak: ", e);
            throw new RuntimeException("Failed to create organization realm: " + e.getMessage());
        }
        
        Organization saved = organizationRepository.save(organization);
        logger.info("Organization created successfully with ID: {}", saved.getId());
        
        return OrganizationDto.fromEntity(saved);
    }
    
    public List<OrganizationDto> getAllOrganizations() {
        List<Organization> organizations = organizationRepository.findAllOrderByCreatedAtDesc();
        return organizations.stream()
                .map(OrganizationDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    public OrganizationDto getOrganizationById(Long id) {
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organization not found with ID: " + id));
        
        OrganizationDto dto = OrganizationDto.fromEntity(organization);
        
        // Get user count from Keycloak if realm exists
        if (organization.getKeycloakGroupId() != null) {
            try {
                List<com.example.keycloak_user_management.dto.UserResponse> users = 
                    keycloakService.getUsersByOrganization(organization.getKeycloakGroupId());
                dto.setUserCount(users.size());
            } catch (Exception e) {
                logger.warn("Could not fetch user count for organization {}: {}", id, e.getMessage());
                dto.setUserCount(0);
            }
        }
        
        return dto;
    }
    
    public OrganizationDto updateOrganization(Long id, OrganizationDto dto) {
        logger.info("Updating organization with ID: {}", id);
        
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organization not found with ID: " + id));
        
        // Check if name is being changed and if new name already exists
        if (!organization.getName().equals(dto.getName()) && 
            organizationRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Organization with name " + dto.getName() + " already exists");
        }
        
        // Update organization fields
        if (dto.getName() != null && !dto.getName().equals(organization.getName())) {
            // Note: Changing organization name doesn't change the Keycloak realm name
            // This is by design to maintain consistency
            logger.warn("Organization name change requested. Note that Keycloak realm name will remain: {}", 
                       organization.getKeycloakGroupId());
            organization.setName(dto.getName());
        }
        
        if (dto.getDescription() != null) {
            organization.setDescription(dto.getDescription());
        }
        
        if (dto.getEnabled() != null) {
            organization.setEnabled(dto.getEnabled());
        }
        
        Organization updated = organizationRepository.save(organization);
        logger.info("Organization updated successfully");
        
        return OrganizationDto.fromEntity(updated);
    }
    
    public void deleteOrganization(Long id) {
        logger.info("Deleting organization with ID: {}", id);
        
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organization not found with ID: " + id));
        
        // Check if organization has users
        if (organization.getKeycloakGroupId() != null) {
            try {
                List<com.example.keycloak_user_management.dto.UserResponse> users = 
                    keycloakService.getUsersByOrganization(organization.getKeycloakGroupId());
                if (!users.isEmpty()) {
                    throw new RuntimeException("Cannot delete organization with existing users. " +
                                             "Please delete or migrate all users first.");
                }
            } catch (RuntimeException e) {
                if (e.getMessage().contains("Cannot delete")) {
                    throw e;
                }
                logger.warn("Could not check users in Keycloak realm: {}", e.getMessage());
            }
        }
        
        // Delete realm from Keycloak
        if (organization.getKeycloakGroupId() != null) {
            try {
                keycloakService.deleteRealm(organization.getKeycloakGroupId());
            } catch (Exception e) {
                logger.error("Failed to delete realm from Keycloak: ", e);
                throw new RuntimeException("Failed to delete organization realm: " + e.getMessage());
            }
        }
        
        // Delete from database
        organizationRepository.delete(organization);
        logger.info("Organization deleted successfully");
    }
    
    public OrganizationDto enableOrganization(Long id) {
        logger.info("Enabling organization with ID: {}", id);
        
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organization not found with ID: " + id));
        
        organization.setEnabled(true);
        Organization updated = organizationRepository.save(organization);
        
        logger.info("Organization enabled successfully");
        return OrganizationDto.fromEntity(updated);
    }
    
    public OrganizationDto disableOrganization(Long id) {
        logger.info("Disabling organization with ID: {}", id);
        
        Organization organization = organizationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Organization not found with ID: " + id));
        
        organization.setEnabled(false);
        Organization updated = organizationRepository.save(organization);
        
        logger.info("Organization disabled successfully");
        return OrganizationDto.fromEntity(updated);
    }
    
    public OrganizationDto getOrganizationByName(String name) {
        Organization organization = organizationRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Organization not found with name: " + name));
        return OrganizationDto.fromEntity(organization);
    }
    
    public List<OrganizationDto> searchOrganizationsByName(String name) {
        List<Organization> organizations = organizationRepository.searchByName(name);
        return organizations.stream()
                .map(OrganizationDto::fromEntity)
                .collect(Collectors.toList());
    }
    
    public List<OrganizationDto> getEnabledOrganizations() {
        List<Organization> organizations = organizationRepository.findByEnabled(true);
        return organizations.stream()
                .map(OrganizationDto::fromEntity)
                .collect(Collectors.toList());
    }
}