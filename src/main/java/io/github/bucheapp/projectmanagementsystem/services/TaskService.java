package io.github.bucheapp.projectmanagementsystem.services;

import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.dto.request.TaskRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateTaskRequest;
import io.github.bucheapp.projectmanagementsystem.models.Task;

public interface TaskService {
	public Task get(long userId,String projectDisplayId,String taskDisplayId);
	
	public Set<Task> getAll(long userId,String projectDisplayId);
	
	public Task create(long userId,String projectDisplayId,TaskRequest taskRequest);
	
	public void update(long userId,String projectDisplayId,String taskDisplayId,UpdateTaskRequest updateTaskRequest);
	public void delete(long userId,String projectDisplayId,String taskDisplayId);
}
