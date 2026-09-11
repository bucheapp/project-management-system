package io.github.bucheapp.projectmanagementsystem.dto.request;

import java.time.Instant;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.TaskPriority;
import io.github.bucheapp.projectmanagementsystem.models.TaskProgress;
import io.github.bucheapp.projectmanagementsystem.models.TaskType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateTaskRequest {
	@NotBlank(message = "TASK_TITLE_REQUIRED")
	@Size(min = 1, max = 39, message = "TASK_TITLE_INVALID")
	String title;
	
	@Size(max = 1000, message = "TASK_CONTENT_INVALID")
	String content;
	
	Set<Member> assigneeMembers;
	
	@NotNull(message = "TASK_PROGRESS_REQUIRED")
	TaskProgress progress;
	
	@NotNull(message = "TASK_TYPE_REQUIRED")
	TaskType type;
	
	@NotNull(message = "TASK_PRIORITY_REQUIRED")
	TaskPriority priority;
	
	@NotNull(message = "TASK_START_DATE_REQUIRED")
	Instant startDate;
	
	Instant endDate;
}
