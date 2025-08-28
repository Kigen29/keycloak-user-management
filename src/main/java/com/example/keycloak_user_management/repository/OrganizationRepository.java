package com.example.keycloak_user_management.repository;

import com.example.keycloak_user_management.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    
    Optional<Organization> findByName(String name);
    
    List<Organization> findByEnabled(Boolean enabled);
    
    boolean existsByName(String name);
    
    @Query("SELECT o FROM Organization o WHERE o.keycloakGroupId = ?1")
    Optional<Organization> findByKeycloakGroupId(String keycloakGroupId);
    
    @Query("SELECT o FROM Organization o WHERE LOWER(o.name) LIKE LOWER(CONCAT('%', ?1, '%'))")
    List<Organization> searchByName(String name);
    
    @Query("SELECT o FROM Organization o ORDER BY o.createdAt DESC")
    List<Organization> findAllOrderByCreatedAtDesc();
}