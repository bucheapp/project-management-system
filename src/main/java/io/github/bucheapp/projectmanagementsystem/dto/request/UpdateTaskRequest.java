package io.github.bucheapp.projectmanagementsystem.dto.request;

import java.time.Instant;
import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.TaskPriority;
import io.github.bucheapp.projectmanagementsystem.models.TaskProgress;
import io.github.bucheapp.projectmanagementsystem.models.TaskType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateTaskRequest {
	String title;
	String description;
	Set<Member> assigneeMembers;
	TaskProgress progress;
	TaskType type;
	TaskPriority priority;
	Instant startDate;
	Instant endDate;
}
