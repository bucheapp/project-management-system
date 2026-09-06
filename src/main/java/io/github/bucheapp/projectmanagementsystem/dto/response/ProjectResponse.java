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
	MemberResponse creator;
	MemberResponse owner;
	Instant startDate;
	Instant endDate;
	Instant createdAt;
	Instant archivedAt;
	Instant updatedAt;
	Instant deletedAt;
	
	public ProjectResponse(Project project) {
		displayId = project.getDisplayId();
		title = project.getTitle();
		creator = new MemberResponse(project.getCreator());
		owner = new MemberResponse(project.getOwner());
		description = project.getDescription();
		startDate = project.getStartDate();
		endDate = project.getEndDate();
		createdAt = project.getCreatedAt();
		archivedAt = project.getArchivedAt();
		updatedAt = project.getUpdatedAt();
		deletedAt = project.getDeletedAt();
	}
}
