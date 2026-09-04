package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.ProjectRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateProjectRequest;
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
				.orElseThrow();
		
		User user = userRepository
				.findById(userId)
				.orElseThrow();

		memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow();
		
		return projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();
	}

	@Override
	public Set<Project> getAll(long userId,String projectDisplayId) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();
		
		User user = userRepository
				.findById(userId)
				.orElseThrow();

		memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow();
		
		return new HashSet<>(projectRepository.findAll());
	}

	@Override
	public Project create(long userId,ProjectRequest projectRequest) {
		User user = userRepository.findById(userId).orElseThrow();
		
		ProjectRole superAdminProjectRole = projectRoleRepository.findByName("SUPER_ADMIN").orElseThrow();
		
		Member creator = new Member();
		creator.setUser(user);
		creator.setState(MemberState.JOINING);
		creator.getProjectRoles().add(superAdminProjectRole);
		
		Project project = new Project();
		project.setTitle(projectRequest.getTitle());
		project.setCreator(creator);
		project.setOwner(creator);
		project.setDescription(projectRequest.getDescription());
		project.setStartDate(projectRequest.getStartDate());
		project.setEndDate(projectRequest.getEndDate());
		project.setCreatedAt(Instant.now());
		project.setDisplayId(UUID.randomUUID().toString());
		
		creator.setProject(project);
		
		return projectRepository.save(project);
	}

	@Override
	public void update(long userId,String projectDisplayId, UpdateProjectRequest updateProjectRequest) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();
		
		User user = userRepository.findById(userId).orElseThrow();
		Member member = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user,project).orElseThrow();
		
		ProjectPermission editProjectPermission = projectPermissionRepository.findByName("EDIT").orElseThrow();
		
		if(!member.getAllProjectPermissions().contains(editProjectPermission)) {
			//TODO : 403エラーを出す
		}
		
		if(user.getId() == project.getId()) {
			return;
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
		
		projectRepository.save(project);
	}

	@Override
	public void delete(long userId,String projectDisplayId) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();
		
		User user = userRepository.findById(userId).orElseThrow();
		Member member = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user,project).orElseThrow();
		
		ProjectPermission deleteProjectPermission = projectPermissionRepository.findByName("DELETE").orElseThrow();
		
		if(!member.getAllProjectPermissions().contains(deleteProjectPermission)) {
			//403エラー
		}
		
		if(user.getId() == project.getId()) {
			return;
		}
		
		projectRepository.delete(project);
	}
}
