package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Project;
import lombok.Data;

@Data
public class ProjectResponses {
	Set<ProjectResponse> projects;
	
	public ProjectResponses(Set<Project> projects) {
		for(Project project : projects) {
			this.projects.add(new ProjectResponse(project));
		}
	}
}
