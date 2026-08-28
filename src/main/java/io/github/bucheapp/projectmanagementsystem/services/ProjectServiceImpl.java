package io.github.bucheapp.projectmanagementsystem.services;

import java.util.List;

import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.ProjectRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateProjectRequest;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRepository;

@Service
public class ProjectServiceImpl implements ProjectService {
	final ProjectRepository projectRepository;

	ProjectServiceImpl(ProjectRepository projectRepository) {
		this.projectRepository = projectRepository;
	}
	
	@Override
	public Project get(String projectDisplayId) {
		return projectRepository.findByDisplayId(projectDisplayId)
				.orElseThrow();
	}

	@Override
	public List<Project> getAll() {
		List<Project> projects = projectRepository.findAll();
		return projects;
	}

	@Override
	public Project create(ProjectRequest projectRequest) {
		Project project = new Project();
		project.setName(projectRequest.getName());
		project.setDescription(projectRequest.getDescription());
		project.setStartDate(projectRequest.getStartDate());
		project.setEndDate(projectRequest.getEndDate());
		
		return projectRepository.save(project);
	}

	@Override
	public void update(String projectDisplayId, UpdateProjectRequest updateProjectRequest) {
		Project project = projectRepository.findByDisplayId(projectDisplayId)
							.orElseThrow();
		
		if(updateProjectRequest.getName() != null) {
			project.setName(updateProjectRequest.getName());
		}
		
		if(updateProjectRequest.getDescription() != null) {
			project.setDescription(updateProjectRequest.getDescription());
		}
		
		if(updateProjectRequest.getStartDate() != null) {
			project.setStartDate(updateProjectRequest.getStartDate());
		}
		
		if(updateProjectRequest.getEndDate() != null) {
			project.setEndDate(updateProjectRequest.getEndDate());
		}
		
		projectRepository.save(project);
	}

	@Override
	public void delete(String projectDisplayId) {
		Project project = projectRepository.findByDisplayId(projectDisplayId)
				.orElseThrow();
		
		projectRepository.delete(project);
	}
}
