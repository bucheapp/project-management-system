package io.github.bucheapp.projectmanagementsystem.services;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.GrantProjectPermissionRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.RevokeProjectPermissionRequest;
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.MemberState;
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
	public Set<String> getMemberAll(long userId,String memberDisplayId, String projectDisplayId) {
		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
						)
				);
		
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_NOT_FOUND,
								"Project not found"
						)
				);
		
		Member nowMember = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user, project).orElseThrow(
				() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.MEMBER_NOT_FOUND,
						"Member not found"
				)
				);
		
		if(nowMember.getState() == MemberState.BANNED) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}
		
		if(nowMember.getState() == MemberState.PENDING) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_PENDING,
					"Member approval is pending"
			);
		}
		
		if(nowMember.getState() != MemberState.JOINING) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}
		
		Member targetMember = memberRepository.findByDisplayIdAndDeletedAtIsNull(memberDisplayId).orElseThrow(
				() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.MEMBER_NOT_FOUND,
						"Member not found"
				)
				);

		Set<ProjectPermission> projectPermissions = targetMember.getAllProjectPermissions();

		Set<String> projectPermissionNames = projectPermissions.stream()
				.map(ProjectPermission::getName)
				.collect(Collectors.toSet());

		return projectPermissionNames;
	}

	@Override
	public void grant(
			long userId,
			String memberDisplayId,
			String projectDisplayId,
			GrantProjectPermissionRequest grantProjectPermissionRequest
			) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_NOT_FOUND,
								"Project not found"
						)
				);

		User operator = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
						)
				);

		Member operatorMember = memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(operator, project)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.MEMBER_NOT_FOUND,
								"Member not found"
						)
				);
		
		if(operatorMember.getState() == MemberState.BANNED) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}
		
		if(operatorMember.getState() == MemberState.PENDING) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_PENDING,
					"Member approval is pending"
			);
		}
		
		if(operatorMember.getState() != MemberState.JOINING) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}

		Member targetMember = memberRepository
				.findByDisplayIdAndDeletedAtIsNull(memberDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.MEMBER_NOT_FOUND,
								"Member not found"
						)
				);
		
		if(targetMember.getState() == MemberState.BANNED) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}
		
		if(targetMember.getState() == MemberState.PENDING) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_PENDING,
					"Member approval is pending"
			);
		}
		
		if(targetMember.getState() != MemberState.JOINING) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}

		if (Objects.equals(operator.getId(), targetMember.getUser().getId())) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.MEMBER_ACCESS_DENIED,
					"You cannot perform this action on yourself."
			);
		}

		if (!operatorMember.getAllProjectPermissions().stream()
				.anyMatch(permission -> permission.getName().equals("GRANT_PERMISSION"))) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		if (!canChangeMember(operatorMember, targetMember)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.MEMBER_ACCESS_DENIED,
					"You do not have permission to perform this action on this member."
			);
		}

		Set<ProjectPermission> operatorPermissions =
				operatorMember.getAllProjectPermissions();

		Set<ProjectPermission> permissionsToGrant =
				grantProjectPermissionRequest.getProjectPermissions().stream()
						.map(name -> projectPermissionRepository.findByName(name)
								.orElseThrow(
										() -> new ApiException(
												HttpStatus.NOT_FOUND,
												ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
												"Project permission not found"
										)
								)
						)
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
	public void revoke(
			long userId,
			String memberDisplayId,
			String projectDisplayId,
			RevokeProjectPermissionRequest revokeProjectPermissionRequest
			) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_NOT_FOUND,
								"Project not found"
						)
				);

		User operator = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
						)
				);

		Member operatorMember = memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(operator, project)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.MEMBER_NOT_FOUND,
								"Member not found"
						)
				);

		Member targetMember = memberRepository
				.findByDisplayIdAndDeletedAtIsNull(memberDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.MEMBER_NOT_FOUND,
								"Member not found"
						)
				);

		if (Objects.equals(operator.getId(), targetMember.getUser().getId())) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.MEMBER_ACCESS_DENIED,
					"You cannot perform this action on yourself."
			);
		}

		if (!operatorMember.getAllProjectPermissions().stream()
				.anyMatch(permission -> permission.getName().equals("GRANT_PERMISSION"))) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		if (!canChangeMember(operatorMember, targetMember)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.MEMBER_ACCESS_DENIED,
					"You do not have permission to perform this action on this member."
			);
		}

		Set<ProjectPermission> operatorPermissions =
				operatorMember.getAllProjectPermissions();

		Set<ProjectPermission> permissionsToRevoke =
				revokeProjectPermissionRequest.getProjectPermissions().stream()
						.map(name -> projectPermissionRepository.findByName(name)
								.orElseThrow(
										() -> new ApiException(
												HttpStatus.NOT_FOUND,
												ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
												"Project permission not found"
										)
								)
						)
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

	private boolean canChangeMember(
			Member operatorMember,
			Member targetMember
			) {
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

		ProjectRole superAdminProjectRole = projectRoleRepository
				.findByName("SUPER_ADMIN")
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_ROLE_NOT_FOUND,
								"Project role not found"
						)
				);

		ProjectRole adminProjectRole = projectRoleRepository
				.findByName("ADMIN")
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_ROLE_NOT_FOUND,
								"Project role not found"
						)
				);

		ProjectRole userProjectRole = projectRoleRepository
				.findByName("USER")
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_ROLE_NOT_FOUND,
								"Project role not found"
						)
				);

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

	@Override
	public Set<String> getMeAll(long userId, String projectDisplayId) {
		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
						)
				);
		
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_NOT_FOUND,
								"Project not found"
						)
				);
		
		Member nowMember = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user, project).orElseThrow(
				() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.MEMBER_NOT_FOUND,
						"Member not found"
				)
				);
		
		if(nowMember.getState() == MemberState.BANNED) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}
		
		if(nowMember.getState() == MemberState.PENDING) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_PENDING,
					"Member approval is pending"
			);
		}
		
		if(nowMember.getState() != MemberState.JOINING) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}

		Set<ProjectPermission> projectPermissions = nowMember.getAllProjectPermissions();

		Set<String> projectPermissionNames = projectPermissions.stream()
				.map(ProjectPermission::getName)
				.collect(Collectors.toSet());

		return projectPermissionNames;
	}
}
