package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.ProjectPermission;
import io.github.bucheapp.projectmanagementsystem.models.User;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MemberResponse {
	User user;
	Set<String> projectPermissions;
	
	public MemberResponse(Member member) {
		user = member.user;
		Set<ProjectPermission> projectPermissions = member.getAllProjectPermissions();
		
		for(ProjectPermission projectPermission : projectPermissions) {
			this.projectPermissions.add(projectPermission.getName());
		}
	}
}
