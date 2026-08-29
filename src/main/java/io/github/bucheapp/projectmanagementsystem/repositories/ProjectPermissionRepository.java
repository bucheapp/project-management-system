package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.ProjectPermission;

public interface ProjectPermissionRepository extends JpaRepository<ProjectPermission,Long> {
    Optional<ProjectPermission> findByName(String name);
}
