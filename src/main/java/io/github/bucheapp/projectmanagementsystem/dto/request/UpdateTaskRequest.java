package io.github.bucheapp.projectmanagementsystem.dto.request;

import java.time.Instant;
import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.TaskPriority;
import io.github.bucheapp.projectmanagementsystem.models.TaskState;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTaskRequest {
	String title;
	String description;
	Set<Member> assigneeMembers;
	TaskState state;
	TaskPriority priority;
	Instant startDate;
	Instant endDate;
}
