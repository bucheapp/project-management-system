package io.github.bucheapp.projectmanagementsystem.services;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.GrantProjectPermissionRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.RevokeProjectPermissionRequest;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.ProjectPermission;
import io.github.bucheapp.projectmanagementsystem.models.ProjectRole;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.MemberRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectPermissionRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRoleRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;

@Service
public class ProjectPermissionServiceImpl implements ProjectPermissionService {
	final ProjectRepository projectRepository;
	final UserRepository userRepository;
	final MemberRepository memberRepository;
	final ProjectRoleRepository projectRoleRepository;
	final ProjectPermissionRepository projectPermissionRepository;
	
	public ProjectPermissionServiceImpl(
			ProjectRepository projectRepository,
			UserRepository userRepository,
			MemberRepository memberRepository,
			ProjectRoleRepository projectRoleRepository,
			ProjectPermissionRepository projectPermissionRepository
			) {
		this.projectRepository = projectRepository;
		this.userRepository = userRepository;
		this.memberRepository = memberRepository;
		this.projectRoleRepository = projectRoleRepository;
		this.projectPermissionRepository = projectPermissionRepository;
	}

	@Override
	public Set<String> getAll(String memberDisplayId, String projectDisplayId) {
		Member member = memberRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId).orElseThrow();
		
		Set<ProjectPermission> projectPermissions = member.getAllProjectPermissions();

		Set<String> projectPermissionNames = projectPermissions.stream()
			.map(ProjectPermission::getName)
			.collect(Collectors.toSet());
		
		return projectPermissionNames;
	}

	@Override
	public void grant(long userId, String memberDisplayId, String projectDisplayId,
			GrantProjectPermissionRequest grantProjectPermissionRequest) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();

		User operator = userRepository.findById(userId).orElseThrow();

		Member operatorMember = memberRepository.findByUserAndProjectAndDeletedAtIsNull(operator, project)
				.orElseThrow();

		Member targetMember = memberRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();
		
		if (operator.getId() == targetMember.getUser().getId()) {
			throw new IllegalStateException();
		}

		if (!operatorMember.getAllProjectPermissions().stream()
				.anyMatch(permission -> permission.getName().equals("GRANT_PERMISSION"))) {
			throw new IllegalStateException();
		}

		if (!canChangeMember(operatorMember, targetMember)) {
			throw new IllegalStateException();
		}

		Set<ProjectPermission> operatorPermissions = operatorMember.getAllProjectPermissions();

		Set<ProjectPermission> permissionsToGrant = grantProjectPermissionRequest.getProjectPermissions().stream()
			.map(name -> projectPermissionRepository.findByName(name).orElseThrow())
			.collect(Collectors.toSet());

		if (!operatorPermissions.containsAll(permissionsToGrant)) {
			throw new IllegalStateException();
		}

		if (targetMember.getProjectPermissions() == null) {
			targetMember.setProjectPermissions(new HashSet<>());
		}

		targetMember.getProjectPermissions().addAll(permissionsToGrant);

		updateProjectRole(targetMember);

		memberRepository.save(targetMember);
	}

	@Override
	public void revoke(long userId, String memberDisplayId, String projectDisplayId,
			RevokeProjectPermissionRequest revokeProjectPermissionRequest) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();

		User operator = userRepository.findById(userId).orElseThrow();

		Member operatorMember = memberRepository.findByUserAndProjectAndDeletedAtIsNull(operator, project)
				.orElseThrow();

		Member targetMember = memberRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();
		
		if (operator.getId() == targetMember.getUser().getId()) {
			throw new IllegalStateException();
		}

		if (!operatorMember.getAllProjectPermissions().stream()
				.anyMatch(permission -> permission.getName().equals("REVOKE_PERMISSION"))) {
			throw new IllegalStateException();
		}

		if (!canChangeMember(operatorMember, targetMember)) {
			throw new IllegalStateException();
		}

		Set<ProjectPermission> operatorPermissions = operatorMember.getAllProjectPermissions();

		Set<ProjectPermission> permissionsToRevoke = revokeProjectPermissionRequest.getProjectPermissions().stream()
			.map(name -> projectPermissionRepository.findByName(name).orElseThrow())
			.collect(Collectors.toSet());

		if (!operatorPermissions.containsAll(permissionsToRevoke)) {
			throw new IllegalStateException();
		}

		if (targetMember.getProjectPermissions() == null) {
			targetMember.setProjectPermissions(new HashSet<>());
		}

		targetMember.getProjectPermissions().removeAll(permissionsToRevoke);

		updateProjectRole(targetMember);

		memberRepository.save(targetMember);
	}

	private boolean canChangeMember(Member operatorMember, Member targetMember) {
		int operatorRoleLevel = getRoleLevel(operatorMember);
		int targetRoleLevel = getRoleLevel(targetMember);

		return operatorRoleLevel > targetRoleLevel;
	}

	private int getRoleLevel(Member member) {
		if (member.getProjectRoles() == null) {
			return 0;
		}

		if (member.getProjectRoles().stream()
				.anyMatch(role -> role.getName().equals("SUPER_ADMIN"))) {
			return 3;
		}

		if (member.getProjectRoles().stream()
				.anyMatch(role -> role.getName().equals("ADMIN"))) {
			return 2;
		}

		return 1;
	}

	private void updateProjectRole(Member member) {
		Set<ProjectPermission> permissions = member.getAllProjectPermissions();

		ProjectRole superAdminProjectRole = projectRoleRepository.findByName("SUPER_ADMIN")
				.orElseThrow();

		ProjectRole adminProjectRole = projectRoleRepository.findByName("ADMIN")
				.orElseThrow();

		ProjectRole userProjectRole = projectRoleRepository.findByName("USER")
				.orElseThrow();

		if (member.getProjectRoles() == null) {
			member.setProjectRoles(new HashSet<>());
		}

		member.getProjectRoles().remove(superAdminProjectRole);
		member.getProjectRoles().remove(adminProjectRole);
		member.getProjectRoles().remove(userProjectRole);

		if (permissions.equals(adminProjectRole.getProjectPermissions())) {
			member.getProjectRoles().add(adminProjectRole);
		} else {
			member.getProjectRoles().add(userProjectRole);
		}
	}
}
