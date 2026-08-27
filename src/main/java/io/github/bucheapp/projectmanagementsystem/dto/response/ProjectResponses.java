package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.List;

import io.github.bucheapp.projectmanagementsystem.models.Project;
import lombok.Data;

@Data
public class ProjectResponses {
	List<ProjectResponse> projects;
	
	public ProjectResponses(List<Project> projects) {
		for(Project project : projects) {
			this.projects.add(new ProjectResponse(project));
		}
	}
}
