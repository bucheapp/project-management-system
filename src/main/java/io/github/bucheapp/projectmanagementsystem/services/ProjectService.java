package io.github.bucheapp.projectmanagementsystem.services;

import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.dto.request.ProjectRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateProjectRequest;
import io.github.bucheapp.projectmanagementsystem.dto.response.ProjectInfoResponse;
import io.github.bucheapp.projectmanagementsystem.models.Project;

public interface ProjectService {
	public Project get(long userId,String projectDisplayId);
	public ProjectInfoResponse getProjectInfo(String projectDisplayId);
	
	public Set<Project> getAll(long userId,String projectDisplayId);
	
	public Project create(long userId,ProjectRequest projectRequest);
	
	public void update(long userId,String projectDisplayId,UpdateProjectRequest updateProjectRequest);
	public void delete(long userId,String projectDisplayId);
}
