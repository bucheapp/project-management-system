package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.SearchTaskRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.TaskRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateTaskProgressRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateTaskRequest;
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.MemberState;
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

	@Override
	public Task get(long userId, String projectDisplayId, String taskDisplayId) {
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

		return taskRepository
				.findByDisplayIdAndDeletedAtIsNull(taskDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.TASK_NOT_FOUND,
								"Task not found"
						)
				);
	}

	@Override
	public Page<Task> getAll(
			long userId,
			String projectDisplayId,
			SearchTaskRequest searchTaskRequest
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

		Pageable pageable = PageRequest.of(
				searchTaskRequest.getPage(),
				searchTaskRequest.getSize(),
				Sort.by(
						searchTaskRequest.getDirection(),
						searchTaskRequest.getSortBy()
				)
		);

		return taskRepository.findByProjectAndProgressAndDeletedAtIsNull(
				project,
				searchTaskRequest.getProgress(),
				pageable
		);
	}

	@Override
	public Task create(
			long userId,
			String projectDisplayId,
			TaskRequest taskRequest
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

		if (project.getArchivedAt() != null) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.PROJECT_ARCHIVED,
					"Project is archived"
			);
		}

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

		ProjectPermission createTaskProjectPermission = projectPermissionRepository
				.findByName("CREATE_TASK")
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
								"Project permission not found"
						)
				);

		if (!nowMember.getAllProjectPermissions().contains(createTaskProjectPermission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		Task task = new Task();
		task.setTitle(taskRequest.getTitle());
		task.setContent(taskRequest.getContent());
		task.setCreator(nowMember);
		task.setAssigneeMembers(taskRequest.getAssigneeMembers());
		task.setType(taskRequest.getType());
		task.setProgress(taskRequest.getProgress());
		task.setPriority(taskRequest.getPriority());

		if (task.getStartDate() == null) {
			task.setStartDate(Instant.now());
		} else {
			task.setStartDate(taskRequest.getStartDate());
		}

		task.setEndDate(taskRequest.getEndDate());
		task.setCreatedAt(Instant.now());
		task.setProject(project);
		task.setDisplayId(UUID.randomUUID().toString());

		taskRepository.save(task);

		return task;
	}

	@Override
	public void update(
			long userId,
			String projectDisplayId,
			String taskDisplayId,
			UpdateTaskRequest updateTaskRequest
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

		if (project.getArchivedAt() != null) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.PROJECT_ARCHIVED,
					"Project is archived"
			);
		}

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

		ProjectPermission editTaskProjectPermission = projectPermissionRepository
				.findByName("EDIT_TASK")
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
								"Project permission not found"
						)
				);

		if (!nowMember.getAllProjectPermissions().contains(editTaskProjectPermission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		Task task = taskRepository
				.findByDisplayIdAndDeletedAtIsNull(taskDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.TASK_NOT_FOUND,
								"Task not found"
						)
				);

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

	@Override
	public void updateProgress(
			long userId,
			String projectDisplayId,
			String taskDisplayId,
			UpdateTaskProgressRequest updateTaskProgressRequest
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

		Task task = taskRepository
				.findByDisplayIdAndDeletedAtIsNull(taskDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.TASK_NOT_FOUND,
								"Task not found"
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

		ProjectPermission editTaskProgressProjectPermission = projectPermissionRepository
				.findByName("EDIT_TASK_PROGRESS")
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
								"Project permission not found"
						)
				);

		if (!nowMember.getAllProjectPermissions().contains(editTaskProgressProjectPermission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		task.setProgress(updateTaskProgressRequest.getProgress());

		taskRepository.save(task);
	}

	@Override
	public void delete(
			long userId,
			String projectDisplayId,
			String taskDisplayId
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

		if (project.getArchivedAt() != null) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.PROJECT_ARCHIVED,
					"Project is archived"
			);
		}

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

		ProjectPermission deleteTaskProjectPermission = projectPermissionRepository
				.findByName("DELETE_TASK")
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
								"Project permission not found"
						)
				);

		if (!nowMember.getAllProjectPermissions().contains(deleteTaskProjectPermission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		Task task = taskRepository
				.findByDisplayIdAndDeletedAtIsNull(taskDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.TASK_NOT_FOUND,
								"Task not found"
						)
				);

		task.setDeletedAt(Instant.now());

		taskRepository.save(task);
	}
}
