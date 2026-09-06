package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.ProjectRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateProjectRequest;
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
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
public class ProjectServiceImpl implements ProjectService {
	final ProjectRepository projectRepository;
	final UserRepository userRepository;
	final MemberRepository memberRepository;
	final ProjectRoleRepository projectRoleRepository;
	final ProjectPermissionRepository projectPermissionRepository;

	public ProjectServiceImpl(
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
	public Project get(long userId,String projectDisplayId) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(HttpStatus.NOT_FOUND,"PROJECT_NOT_FOUND","Project not found")
						);
		
		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(HttpStatus.NOT_FOUND,"USER_NOT_FOUND","User not found")
						);

		memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow(
						() -> new ApiException(HttpStatus.NOT_FOUND,"Member_NOT_FOUND","Member not found")
						);
		
		return projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(HttpStatus.NOT_FOUND,"PROJECT_NOT_FOUND","Project not found")
						);
	}

	@Override
	public Set<Project> getAll(long userId,String projectDisplayId) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(HttpStatus.NOT_FOUND,"PROJECT_NOT_FOUND","Project not found")
						);
		
		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(HttpStatus.NOT_FOUND,"USER_NOT_FOUND","User not found")
						);

		memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow(
						() -> new ApiException(HttpStatus.NOT_FOUND,"MEMBER_NOT_FOUND","Member not found")
						);
		
		return new HashSet<>(projectRepository.findAll());
	}

	@Override
	public Project create(long userId,ProjectRequest projectRequest) {
		User user = userRepository.findById(userId).orElseThrow(
				() -> new ApiException(HttpStatus.NOT_FOUND,"USER_NOT_FOUND","User not found")
				);
		
		ProjectRole superAdminProjectRole = projectRoleRepository.findByName("SUPER_ADMIN").orElseThrow(
				() -> new ApiException(HttpStatus.NOT_FOUND,"PROJECT_ROLE_NOT_FOUND","Project role not found")
				);
		
		Project project = new Project();
		project.setTitle(projectRequest.getTitle());
		project.setDescription(projectRequest.getDescription());
		if(projectRequest.getStartDate() == null) {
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
		creator.setCreateAt(Instant.now());
		creator.setDisplayId(UUID.randomUUID().toString());
		creator.getProjectRoles().add(superAdminProjectRole);
		creator.setProject(project);
		
		creator = memberRepository.save(creator);
		
		project.setCreator(creator);
		project.setOwner(creator);
		
		return projectRepository.save(project);
	}

	@Override
	public void update(long userId,String projectDisplayId, UpdateProjectRequest updateProjectRequest) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(HttpStatus.NOT_FOUND,"PROJECT_NOT_FOUND","Project not found")
						);
		
		User user = userRepository.findById(userId).orElseThrow(
				() -> new ApiException(HttpStatus.NOT_FOUND,"USER_NOT_FOUND","User not found")
				);
		Member member = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user,project).orElseThrow(
				() -> new ApiException(HttpStatus.NOT_FOUND,"MEMBER_NOT_FOUND","Member not found")
				);
		
		ProjectPermission editProjectPermission = projectPermissionRepository.findByName("EDIT").orElseThrow(
				() -> new ApiException(HttpStatus.NOT_FOUND,"PROJECT_PERMISSION_NOT_FOUND","Project permission not found")
				);
		
		if(!member.getAllProjectPermissions().contains(editProjectPermission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					"PROJECT_PERMISSION_DENIED",
					"You do not have permission to perform this action on this project."
				);
		}
		
		if(updateProjectRequest.getTitle() != null) {
			project.setTitle(updateProjectRequest.getTitle());
		}
		
		if(updateProjectRequest.getDescription() != null) {
			project.setDescription(updateProjectRequest.getDescription());
		}
		
		if(updateProjectRequest.getStartDate() != null) {
			project.setStartDate(updateProjectRequest.getStartDate());
		}
		
		if(updateProjectRequest.getEndDate() != null) {
			project.setEndDate(updateProjectRequest.getEndDate());
		}
		
		if(updateProjectRequest.isArchive()) {
			project.setArchivedAt(Instant.now());
		} else {
			project.setArchivedAt(null);
		}
		
		projectRepository.save(project);
	}

	@Override
	public void delete(long userId,String projectDisplayId) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(HttpStatus.NOT_FOUND,"PROJECT_NOT_FOUND","Project not found")
						);
		
		User user = userRepository.findById(userId).orElseThrow(
				() -> new ApiException(HttpStatus.NOT_FOUND,"USER_NOT_FOUND","User not found")
				);
		Member member = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user,project).orElseThrow(
				() -> new ApiException(HttpStatus.NOT_FOUND,"MEMBER_NOT_FOUND","Member not found")
				);
		
		ProjectPermission deleteProjectPermission = projectPermissionRepository.findByName("DELETE").orElseThrow(
				() -> new ApiException(HttpStatus.NOT_FOUND,"PROJECT_PERMISSION_NOT_FOUND","Project permission not found")
				);
		
		if(!member.getAllProjectPermissions().contains(deleteProjectPermission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					"PROJECT_PERMISSION_DENIED",
					"You do not have permission to perform this action on this project."
				);
		}
		
		project.setDeletedAt(Instant.now());
		
		projectRepository.save(project);
	}
}
