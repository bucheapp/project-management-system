package io.github.bucheapp.projectmanagementsystem.dto.request;

import jakarta.validation.constraints.NotNull;

import io.github.bucheapp.projectmanagementsystem.models.TaskProgress;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateTaskProgressRequest {
	@NotNull(message = "TASK_PROGRESS_REQUIRED")
	private TaskProgress progress;
}
