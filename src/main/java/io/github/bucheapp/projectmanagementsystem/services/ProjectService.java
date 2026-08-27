package io.github.bucheapp.projectmanagementsystem.services;

import java.util.List;

import io.github.bucheapp.projectmanagementsystem.dto.request.ProjectRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateProjectRequest;
import io.github.bucheapp.projectmanagementsystem.models.Project;

public interface ProjectService {
	public Project get(long id);
	public Project get(String projectDisplayId);
	public List<Project> getAll();
	public Project create(ProjectRequest projectRequest);
	public void update(String projectDisplayId,UpdateProjectRequest updateProjectRequest);
	public void delete(String projectDisplayId);
}
