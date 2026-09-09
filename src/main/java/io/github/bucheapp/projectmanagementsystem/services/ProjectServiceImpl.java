package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.ProjectRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateProjectRequest;
import io.github.bucheapp.projectmanagementsystem.dto.response.ProjectInfoResponse;
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.MemberState;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.ProjectPermission;
import io.github.bucheapp.projectmanagementsystem.models.ProjectRole;
import io.github.bucheapp.projectmanagementsystem.models.Task;
import io.github.bucheapp.projectmanagementsystem.models.TaskProgress;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.MemberRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectPermissionRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRoleRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.TaskRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;

@Service
public class ProjectServiceImpl implements ProjectService {
	final ProjectRepository projectRepository;
	final UserRepository userRepository;
	final MemberRepository memberRepository;
	final ProjectRoleRepository projectRoleRepository;
	final ProjectPermissionRepository projectPermissionRepository;
	final TaskRepository taskRepository;

	public ProjectServiceImpl(
			ProjectRepository projectRepository,
			UserRepository userRepository,
			MemberRepository memberRepository,
			ProjectRoleRepository projectRoleRepository,
			ProjectPermissionRepository projectPermissionRepository,
			TaskRepository taskRepository
			) {
		this.projectRepository = projectRepository;
		this.userRepository = userRepository;
		this.memberRepository = memberRepository;
		this.projectRoleRepository = projectRoleRepository;
		this.projectPermissionRepository = projectPermissionRepository;
		this.taskRepository = taskRepository;
	}

	@Override
	public Project get(long userId, String projectDisplayId) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_NOT_FOUND,
								"Project not found"
						)
				);

		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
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
			nowMember.setState(MemberState.JOINING);
		} else {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_ALREADY_EXISTS,
					"Member already exists"
			);
		}
		
		if(nowMember.getState() == MemberState.PENDING) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_PENDING,
					"Member approval is pending"
			);
		}

		return projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_NOT_FOUND,
								"Project not found"
						)
				);
	}

	@Override
	public ProjectInfoResponse getProjectInfo(String projectDisplayId) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_NOT_FOUND,
								"Project not found"
						)
				);

		Set<Task> tasks = taskRepository.findByProjectAndDeletedAtIsNull(project);
		Set<Task> completedTasks = taskRepository
				.findByProjectAndProgressAndDeletedAtIsNull(
						project,
						TaskProgress.DONE
				);
		
		Set<Member> members = memberRepository
				.findByProjectAndStateAndDeletedAtIsNull(
						project,
						MemberState.JOINING
				);

		ProjectInfoResponse projectInfoResponse = new ProjectInfoResponse();
		projectInfoResponse.setTotalTaskCount(tasks.size());
		projectInfoResponse.setCompletedTaskCount(completedTasks.size());
		projectInfoResponse.setTotalMemberCount(members.size());

		return projectInfoResponse;
	}

	@Override
	public Set<Project> getAll(long userId, String projectDisplayId) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_NOT_FOUND,
								"Project not found"
						)
				);

		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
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
			nowMember.setState(MemberState.JOINING);
		} else {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_ALREADY_EXISTS,
					"Member already exists"
			);
		}

		return new HashSet<>(projectRepository.findAll());
	}

	@Override
	public Project create(long userId, ProjectRequest projectRequest) {
		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
						)
				);

		ProjectRole superAdminProjectRole = projectRoleRepository
				.findByName("SUPER_ADMIN")
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_ROLE_NOT_FOUND,
								"Project role not found"
						)
				);

		Project project = new Project();
		project.setTitle(projectRequest.getTitle());
		project.setDescription(projectRequest.getDescription());

		if (projectRequest.getStartDate() == null) {
			project.setStartDate(Instant.now());
		} else {
			project.setStartDate(projectRequest.getStartDate());
		}

		project.setEndDate(projectRequest.getEndDate());
		project.setCreatedAt(Instant.now());
		project.setDisplayId(UUID.randomUUID().toString());

		project = projectRepository.save(project);

		Member creator = new Member();
		creator.setUser(user);
		creator.setState(MemberState.JOINING);
		creator.setCreatedAt(Instant.now());
		creator.setDisplayId(UUID.randomUUID().toString());
		creator.getProjectRoles().add(superAdminProjectRole);
		creator.setProject(project);

		creator = memberRepository.save(creator);

		project.setCreator(creator);
		project.setOwner(creator);

		return projectRepository.save(project);
	}

	@Override
	public void update(
			long userId,
			String projectDisplayId,
			UpdateProjectRequest updateProjectRequest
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

		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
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
			nowMember.setState(MemberState.JOINING);
		} else {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_ALREADY_EXISTS,
					"Member already exists"
			);
		}

		ProjectPermission editProjectPermission = projectPermissionRepository
				.findByName("EDIT")
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
								"Project permission not found"
						)
				);

		if (!nowMember.getAllProjectPermissions().contains(editProjectPermission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		if (updateProjectRequest.getTitle() != null) {
			project.setTitle(updateProjectRequest.getTitle());
		}

		if (updateProjectRequest.getDescription() != null) {
			project.setDescription(updateProjectRequest.getDescription());
		}

		if (updateProjectRequest.getStartDate() != null) {
			project.setStartDate(updateProjectRequest.getStartDate());
		}

		if (updateProjectRequest.getEndDate() != null) {
			project.setEndDate(updateProjectRequest.getEndDate());
		}

		if (updateProjectRequest.isArchive()) {
			project.setArchivedAt(Instant.now());
		} else {
			project.setArchivedAt(null);
		}

		projectRepository.save(project);
	}

	@Override
	public void delete(long userId, String projectDisplayId) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_NOT_FOUND,
								"Project not found"
						)
				);

		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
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
			nowMember.setState(MemberState.JOINING);
		} else {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_ALREADY_EXISTS,
					"Member already exists"
			);
		}

		ProjectPermission deleteProjectPermission = projectPermissionRepository
				.findByName("DELETE")
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
								"Project permission not found"
						)
				);

		if (!nowMember.getAllProjectPermissions().contains(deleteProjectPermission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		project.setDeletedAt(Instant.now());

		projectRepository.save(project);
	}
}
