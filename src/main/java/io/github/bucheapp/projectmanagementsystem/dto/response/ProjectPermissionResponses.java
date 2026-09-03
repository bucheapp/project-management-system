package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.Set;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProjectPermissionResponses {
	Set<String> projectPermissions;
	
	public ProjectPermissionResponses(Set<String> projectPermissions) {
		this.projectPermissions = projectPermissions;
	}
}
