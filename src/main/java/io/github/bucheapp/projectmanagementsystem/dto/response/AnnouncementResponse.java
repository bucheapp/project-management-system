package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.time.Instant;

import io.github.bucheapp.projectmanagementsystem.models.Announcement;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AnnouncementResponse {
	private String displayId;
	private String title;
	private String description;
	Project project;
	private Instant createdAt;
	private Instant updatedAt;
	private Instant deletedAt;
	
	public AnnouncementResponse(Announcement announcement) {
		this.displayId = announcement.getDisplayId();
		this.title = announcement.getTitle();
		this.description = announcement.getDescription();
		this.project = announcement.getProject();
		this.createdAt = announcement.getCreatedAt();
		this.updatedAt = announcement.getUpdatedAt();
		this.deletedAt = announcement.getDeletedAt();
	}
}
