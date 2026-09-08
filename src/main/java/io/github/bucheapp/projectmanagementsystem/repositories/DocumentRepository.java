package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.Document;
import io.github.bucheapp.projectmanagementsystem.models.Project;

public interface DocumentRepository extends JpaRepository<Document,Long> {
	Page<Document> findByProjectAndDeletedAtIsNull(Project project,Pageable pageable);
	Optional<Document> findByUrlAndDeletedAtIsNull(String url);
}
