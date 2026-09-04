package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.Project;

public interface ProjectRepository extends JpaRepository<Project,Long> {
    Optional<Project> findByNameAndDeletedAtIsNull(String name);
    Optional<Project> findByDisplayIdAndDeletedAtIsNull(String displayId);
}
