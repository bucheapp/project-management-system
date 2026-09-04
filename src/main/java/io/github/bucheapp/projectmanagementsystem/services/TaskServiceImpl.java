package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.TaskRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateTaskRequest;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.ProjectPermission;
import io.github.bucheapp.projectmanagementsystem.models.Task;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.MemberRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectPermissionRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.TaskRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;

@Service
public class TaskServiceImpl implements TaskService {
	final TaskRepository taskRepository;
	final ProjectRepository projectRepository;
	final UserRepository userRepository;
	final MemberRepository memberRepository;
	final ProjectPermissionRepository projectPermissionRepository;
	
	public TaskServiceImpl(
			TaskRepository taskRepository,
			ProjectRepository projectRepository,
			UserRepository userRepository,
			MemberRepository memberRepository,
			ProjectPermissionRepository projectPermissionRepository
			) {
		this.taskRepository = taskRepository;
		this.projectRepository = projectRepository;
		this.userRepository = userRepository;
		this.memberRepository = memberRepository;
		this.projectPermissionRepository = projectPermissionRepository;
	}
	
	public Task get(long userId,String projectDisplayId,String taskDisplayId) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();
		
		User user = userRepository
				.findById(userId)
				.orElseThrow();

		memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow();
		
		return taskRepository.findByDisplayIdAndDeletedAtIsNull(taskDisplayId).orElseThrow();
	}
	
	public Set<Task> getAll(long userId,String projectDisplayId) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();
		
		User user = userRepository
				.findById(userId)
				.orElseThrow();

		memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow();
		
		return taskRepository.findByProjectAndDeletedAtIsNull(project);
	}
	
	public Task create(long userId,String projectDisplayId,TaskRequest taskRequest) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();
		
		User user = userRepository.findById(userId).orElseThrow();
		Member member = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user,project).orElseThrow();
		
		ProjectPermission createTaskProjectPermission = projectPermissionRepository.findByName("CREATE_TASK").orElseThrow();
		
		if(!member.getAllProjectPermissions().contains(createTaskProjectPermission)) {
			//TODO : 403エラーを出す
		}
		
		Task task = new Task();
		task.setTitle(taskRequest.getTitle());
		task.setContent(taskRequest.getContent());
		task.setCreator(member);
		task.setAssigneeMembers(taskRequest.getAssigneeMembers());
		task.setType(taskRequest.getType());
		task.setProgress(taskRequest.getProgress());
		task.setPriority(taskRequest.getPriority());
		task.setStartDate(taskRequest.getStartDate());
		task.setEndDate(taskRequest.getEndDate());
		task.setCreatedAt(Instant.now());
		task.setProject(project);
		task.setDisplayId(UUID.randomUUID().toString());
		
		taskRepository.save(task);
		
		return task;
	}
	
	public void update(long userId,String projectDisplayId,String taskDisplayId,UpdateTaskRequest updateTaskRequest) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();
		
		User user = userRepository.findById(userId).orElseThrow();
		Member member = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user,project).orElseThrow();
		
		ProjectPermission editTaskProjectPermission = projectPermissionRepository.findByName("EDIT_TASK").orElseThrow();
		
		if(!member.getAllProjectPermissions().contains(editTaskProjectPermission)) {
			//TODO : 403エラーを出す
		}
		
		Task task = taskRepository.findByDisplayIdAndDeletedAtIsNull(taskDisplayId).orElseThrow();
		
		if (updateTaskRequest.getTitle() != null) {
			task.setTitle(updateTaskRequest.getTitle());
		}
		
		if (updateTaskRequest.getContent() != null) {
			task.setContent(updateTaskRequest.getContent());
		}
		
		if (updateTaskRequest.getAssigneeMembers() != null) {
			task.setAssigneeMembers(updateTaskRequest.getAssigneeMembers());
		}
		
		if (updateTaskRequest.getType() != null) {
			task.setType(updateTaskRequest.getType());
		}
		
		if (updateTaskRequest.getProgress() != null) {
			task.setProgress(updateTaskRequest.getProgress());
		}
		
		if (updateTaskRequest.getPriority() != null) {
			task.setPriority(updateTaskRequest.getPriority());
		}
		
		if (updateTaskRequest.getStartDate() != null) {
			task.setStartDate(updateTaskRequest.getStartDate());
		}
		
		if (updateTaskRequest.getEndDate() != null) {
			task.setEndDate(updateTaskRequest.getEndDate());
		}
		
		taskRepository.save(task);
	}
	
	public void delete(long userId,String projectDisplayId,String taskDisplayId) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();
		
		User user = userRepository.findById(userId).orElseThrow();
		Member member = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user,project).orElseThrow();
		
		ProjectPermission deleteTaskProjectPermission = projectPermissionRepository.findByName("DELETE_TASK").orElseThrow();
		
		if(!member.getAllProjectPermissions().contains(deleteTaskProjectPermission)) {
			//TODO : 403エラーを出す
		}
		
		Task task = taskRepository.findByDisplayIdAndDeletedAtIsNull(taskDisplayId).orElseThrow();
		task.setDeletedAt(Instant.now());
		
		taskRepository.save(task);
	}
}
