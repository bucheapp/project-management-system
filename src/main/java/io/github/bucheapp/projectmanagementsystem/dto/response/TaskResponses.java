package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Task;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TaskResponses {
	Set<TaskResponse> tasks;
	
	public TaskResponses(Set<Task> tasks) {
		for(Task task : tasks) {
			this.tasks.add(new TaskResponse(task));
		}
	}
}
