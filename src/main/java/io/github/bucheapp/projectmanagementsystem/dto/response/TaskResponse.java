package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.time.Instant;

import io.github.bucheapp.projectmanagementsystem.models.Task;
import io.github.bucheapp.projectmanagementsystem.models.TaskPriority;
import io.github.bucheapp.projectmanagementsystem.models.TaskState;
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
	TaskState state;
	TaskPriority priority;
	Instant startDate;
	Instant endDate;
	Instant createdAt;
	Instant updatedAt;
	Instant deletedAt;
	
	public TaskResponse(Task task) {
		
	}
}
