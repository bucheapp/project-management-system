package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.Announcement;
import io.github.bucheapp.projectmanagementsystem.models.Project;

public interface AnnouncementRepository extends JpaRepository<Announcement,Long> {
	Optional<Announcement> findByDisplayIdAndDeletedAtIsNull(String displayId);
	Page<Announcement> findByProjectAndDeletedAtIsNull(Project project,Pageable pageable);
}
