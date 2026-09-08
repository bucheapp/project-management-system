package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.MemberState;
import io.github.bucheapp.projectmanagementsystem.models.ProjectPermission;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class MemberResponse {
	String displayId;
	UserResponse user;
	Set<String> projectPermissions = new HashSet<>();
	MemberState state;
	Instant createdAt;
	Instant updatedAt;
	
	public MemberResponse(Member member) {
		this.displayId = member.getDisplayId();
		this.user = new UserResponse(member.user);
		Set<ProjectPermission> projectPermissions = member.getAllProjectPermissions();
		this.state = member.getState();
		this.createdAt = member.getCreatedAt();
;		
		for(ProjectPermission projectPermission : projectPermissions) {
			this.projectPermissions.add(projectPermission.getName());
		}
	}
}
