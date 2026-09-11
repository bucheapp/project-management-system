package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import io.github.bucheapp.projectmanagementsystem.models.MemberState;
import io.github.bucheapp.projectmanagementsystem.models.Project;

public interface ProjectRepository extends JpaRepository<Project,Long> {
	Optional<Project> findByTitleAndDeletedAtIsNull(String title);
	Optional<Project> findByDisplayIdAndDeletedAtIsNull(String displayId);
	
	@Query("""
			SELECT m.project
			FROM Member m
			WHERE m.user.id = :userId
				AND m.state = :state
				AND m.project.deletedAt IS NULL
		""")
	Page<Project> findProjectsByUserIdAndStateAndDeletedAtIsNull(
			@Param("userId") long userId,
			@Param("state") MemberState state,
			Pageable pageable
	);
}
