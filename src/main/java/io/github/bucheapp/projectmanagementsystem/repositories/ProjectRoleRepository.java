package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.ProjectRole;

public interface ProjectRoleRepository extends JpaRepository<ProjectRole,Long> {
    Optional<ProjectRole> findByName(String name);
}
