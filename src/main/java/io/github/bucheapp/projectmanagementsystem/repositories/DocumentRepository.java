package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.Document;
import io.github.bucheapp.projectmanagementsystem.models.Project;

public interface DocumentRepository extends JpaRepository<Document,Long> {
	Set<Document> findByProjectAndDeletedAtIsNull(Project project);
	Optional<Document> findByUrlAndDeletedAtIsNull(String url);
}
