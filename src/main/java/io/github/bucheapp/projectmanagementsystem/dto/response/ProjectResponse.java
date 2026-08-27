package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.time.Instant;

import io.github.bucheapp.projectmanagementsystem.models.Project;
import lombok.Data;

@Data
public class ProjectResponse {
	String name;
	String description;
	Instant startDate;
	Instant endDate;
	Instant createdAt;
	Instant updatedAt;
	Instant deletedAt;
	
	public ProjectResponse(Project project) {
		name = project.getName();
		description = project.getDescription();
		startDate = project.getStartDate();
		endDate = project.getEndDate();
		createdAt = project.getCreatedAt();
		updatedAt = project.getUpdatedAt();
		deletedAt = project.getDeletedAt();
	}
}
