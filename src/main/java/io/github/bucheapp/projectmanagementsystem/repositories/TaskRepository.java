package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.Task;
import io.github.bucheapp.projectmanagementsystem.models.TaskProgress;

public interface TaskRepository extends JpaRepository<Task,Long> {
	Optional<Task> findByTitleAndDeletedAtIsNull(String title);
	Optional<Task> findByDisplayIdAndDeletedAtIsNull(String displayId);
	Set<Task> findByProjectAndDeletedAtIsNull(Project project);
	Page<Task> findByProjectAndProgressAndDeletedAtIsNull(Project project,TaskProgress progress,Pageable pageable);
	Set<Task> findByProjectAndProgressAndDeletedAtIsNull(Project project,TaskProgress progress);
}
