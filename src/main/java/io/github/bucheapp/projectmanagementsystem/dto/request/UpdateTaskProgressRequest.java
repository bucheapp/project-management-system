package io.github.bucheapp.projectmanagementsystem.dto.request;

import io.github.bucheapp.projectmanagementsystem.models.TaskProgress;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateTaskProgressRequest {
	private TaskProgress progress;
}
