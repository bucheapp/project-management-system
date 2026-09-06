package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.HashSet;
import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Project;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProjectResponses {
	Set<ProjectResponse> projects = new HashSet<>();
	
	public ProjectResponses(Set<Project> projects) {
		for(Project project : projects) {
			this.projects.add(new ProjectResponse(project));
		}
	}
}
