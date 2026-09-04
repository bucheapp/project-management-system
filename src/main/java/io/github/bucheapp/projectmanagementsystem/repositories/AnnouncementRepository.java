package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.Announcement;
import io.github.bucheapp.projectmanagementsystem.models.Project;

public interface AnnouncementRepository extends JpaRepository<Announcement,Long> {
	Optional<Announcement> findByDisplayId(String displayId);
	Set<Announcement> findByProject(Project project);
}
