package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.time.Instant;

import io.github.bucheapp.projectmanagementsystem.models.Event;
import io.github.bucheapp.projectmanagementsystem.models.EventPriority;
import io.github.bucheapp.projectmanagementsystem.models.EventProgress;
import io.github.bucheapp.projectmanagementsystem.models.EventType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class EventResponse {
	private String displayId;
	private String title;
	private String description;
	private MemberResponse creator;
	private EventProgress progress;
	private EventType type;
	private EventPriority priority;
	private Instant startDate;
	private Instant endDate;
	private ProjectResponse project;
	private Instant createdAt;
	private Instant updatedAt;
	private Instant deletedAt;
	
	public EventResponse(Event event) {
		this.displayId = event.getDisplayId();
		this.title = event.getTitle();
		this.description = event.getDescription();
		this.creator = new MemberResponse(event.getCreator());
		this.progress = event.getProgress();
		this.type = event.getType();
		this.priority = event.getPriority();
		this.startDate = event.getStartDate();
		this.endDate = event.getEndDate();
		this.project = new ProjectResponse(event.getProject());
		this.createdAt = event.getCreatedAt();
		this.updatedAt = event.getUpdatedAt();
		this.deletedAt = event.getDeletedAt();
	}
}
