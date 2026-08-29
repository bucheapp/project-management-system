package io.github.bucheapp.projectmanagementsystem.services;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.ProjectRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateProjectRequest;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.ProjectPermission;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.MemberRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectPermissionRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;

@Service
public class ProjectServiceImpl implements ProjectService {
	final ProjectRepository projectRepository;
	final UserRepository userRepository;
	final MemberRepository memberRepository;
	final ProjectPermissionRepository projectPermissionRepository;

	ProjectServiceImpl(
			ProjectRepository projectRepository,
			UserRepository userRepository,
			MemberRepository memberRepository,
			ProjectPermissionRepository projectPermissionRepository
			) {
		this.projectRepository = projectRepository;
		this.userRepository = userRepository;
		this.memberRepository = memberRepository;
		this.projectPermissionRepository = projectPermissionRepository;
	}
	
	@Override
	public Project get(String projectDisplayId) {
		return projectRepository.findByDisplayId(projectDisplayId)
				.orElseThrow();
	}

	@Override
	public Set<Project> getAll() {
		Set<Project> projects = new HashSet<>(projectRepository.findAll());
		return projects;
	}

	@Override
	public Project create(long userId,ProjectRequest projectRequest) {
		User user = userRepository.findById(userId).orElseThrow();
		Member creator = new Member();
		creator.setUser(user);
		
		Project project = new Project();
		project.setName(projectRequest.getName());
		project.setCreator(creator);
		project.setOwner(creator);
		project.setDescription(projectRequest.getDescription());
		project.setStartDate(projectRequest.getStartDate());
		project.setEndDate(projectRequest.getEndDate());
		
		return projectRepository.save(project);
	}

	@Override
	public void update(long userId,String projectDisplayId, UpdateProjectRequest updateProjectRequest) {
		User user = userRepository.findById(userId).orElseThrow();
		Member member = memberRepository.findByUser(user).orElseThrow();
		
		Project project = projectRepository.findByDisplayId(projectDisplayId)
							.orElseThrow();
		
		ProjectPermission editProjectPermission = projectPermissionRepository.findByName("EDIT").orElseThrow();
		
		if(member.getAllProjectPermissions().contains(editProjectPermission)) {
			if(user.getId() == project.getId()) {
				return;
			}
			
			if(updateProjectRequest.getName() != null) {
				project.setName(updateProjectRequest.getName());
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
		} else {
			//TODO : 403エラーを出す
		}
	}

	@Override
	public void delete(long userId,String projectDisplayId) {
		User user = userRepository.findById(userId).orElseThrow();
		Member member = memberRepository.findByUser(user).orElseThrow();
		
		Project project = projectRepository.findByDisplayId(projectDisplayId)
				.orElseThrow();
		
		ProjectPermission deleteProjectPermission = projectPermissionRepository.findByName("DELETE").orElseThrow();
		
		if(member.getAllProjectPermissions().contains(deleteProjectPermission)) {
			if(user.getId() == project.getId()) {
				return;
			}
			
			projectRepository.delete(project);
		} else {
			//TODO : 403エラーを出す
		}
	}
}
