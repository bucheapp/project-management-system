package io.github.bucheapp.projectmanagementsystem.services;

import org.springframework.data.domain.Page;

import io.github.bucheapp.projectmanagementsystem.dto.request.SearchTaskRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.TaskRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateTaskProgressRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateTaskRequest;
import io.github.bucheapp.projectmanagementsystem.models.Task;

public interface TaskService {
	public Task get(long userId,String projectDisplayId,String taskDisplayId);
	
	public Page<Task> getAll(long userId,String projectDisplayId,SearchTaskRequest searchTaskRequest);
	
	public Task create(long userId,String projectDisplayId,TaskRequest taskRequest);
	
	public void update(long userId,String projectDisplayId,String taskDisplayId,UpdateTaskRequest updateTaskRequest);
	public void updateProgress(long userId,String projectDisplayId,String taskDisplayId,UpdateTaskProgressRequest updateTaskProgressRequest);
	public void delete(long userId,String projectDisplayId,String taskDisplayId);
}
