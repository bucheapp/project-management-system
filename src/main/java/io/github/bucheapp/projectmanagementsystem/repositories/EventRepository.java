package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.Event;
import io.github.bucheapp.projectmanagementsystem.models.Project;

public interface EventRepository extends JpaRepository<Event,Long> {
	Optional<Event> findByDisplayId(String displayId);
	Set<Event> findByProject(Project project);
}
