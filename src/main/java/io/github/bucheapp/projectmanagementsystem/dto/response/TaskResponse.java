package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.time.Instant;

import io.github.bucheapp.projectmanagementsystem.models.Task;
import io.github.bucheapp.projectmanagementsystem.models.TaskPriority;
import io.github.bucheapp.projectmanagementsystem.models.TaskProgress;
import io.github.bucheapp.projectmanagementsystem.models.TaskType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaskResponse {
	String displayId;
	String title;
	String description;
	MemberResponse creator;
	MemberResponses assigneeMembers;
	TaskType type;
	TaskProgress progress;
	TaskPriority priority;
	Instant startDate;
	Instant endDate;
	Instant createdAt;
	Instant updatedAt;
	Instant deletedAt;
	
	public TaskResponse(Task task) {
		this.displayId = task.getDisplayId();
		this.title = task.getTitle();
		this.description = task.getDescription();
		this.creator = new MemberResponse(task.getCreator());
		this.assigneeMembers = new MemberResponses(task.getAssigneeMembers());
		this.type = task.getType();
		this.progress = task.getProgress();
		this.priority = task.getPriority();
		this.startDate = task.getStartDate();
		this.endDate = task.getEndDate();
		this.createdAt = task.getCreatedAt();
		this.updatedAt = task.getUpdatedAt();
		this.deletedAt = task.getDeletedAt();
	}
}
