package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.HashSet;
import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.ProjectPermission;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MemberResponse {
	UserResponse user;
	Set<String> projectPermissions = new HashSet<>();
	
	public MemberResponse(Member member) {
		user = new UserResponse(member.user);
		Set<ProjectPermission> projectPermissions = member.getAllProjectPermissions();
		
		for(ProjectPermission projectPermission : projectPermissions) {
			this.projectPermissions.add(projectPermission.getName());
		}
	}
}
