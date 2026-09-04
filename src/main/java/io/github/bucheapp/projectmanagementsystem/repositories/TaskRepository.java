package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.Task;

public interface TaskRepository extends JpaRepository<Task,Long> {
	Optional<Task> findByTitleAndDeletedAtIsNull(String title);
	Optional<Task> findByDisplayIdAndDeletedAtIsNull(String displayId);
	Set<Task> findByProjectAndDeletedAtIsNull(Project project);
}
