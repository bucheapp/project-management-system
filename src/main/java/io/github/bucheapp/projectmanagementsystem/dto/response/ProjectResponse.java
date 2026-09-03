package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.time.Instant;

import io.github.bucheapp.projectmanagementsystem.models.Project;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProjectResponse {
	String displayId;
	String title;
	String description;
	Instant startDate;
	Instant endDate;
	Instant createdAt;
	Instant updatedAt;
	Instant deletedAt;
	
	public ProjectResponse(Project project) {
		title = project.getTitle();
		description = project.getDescription();
		startDate = project.getStartDate();
		endDate = project.getEndDate();
		createdAt = project.getCreatedAt();
		updatedAt = project.getUpdatedAt();
		deletedAt = project.getDeletedAt();
	}
}
