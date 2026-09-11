package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.CommentRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.SearchCommentRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateCommentRequest;
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import io.github.bucheapp.projectmanagementsystem.models.Comment;
import io.github.bucheapp.projectmanagementsystem.models.CommentLocation;
import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.MemberState;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.ProjectPermission;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.CommentRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.MemberRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectPermissionRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;

@Service
public class CommentServiceImpl implements CommentService {

	private final CommentRepository commentRepository;
	private final ProjectRepository projectRepository;
	private final UserRepository userRepository;
	private final MemberRepository memberRepository;
	private final ProjectPermissionRepository projectPermissionRepository;
	private final FileService fileService;

	public CommentServiceImpl(
			CommentRepository commentRepository,
			ProjectRepository projectRepository,
			UserRepository userRepository,
			MemberRepository memberRepository,
			ProjectPermissionRepository projectPermissionRepository,
			FileService fileService
			) {
		this.commentRepository = commentRepository;
		this.projectRepository = projectRepository;
		this.userRepository = userRepository;
		this.memberRepository = memberRepository;
		this.projectPermissionRepository = projectPermissionRepository;
		this.fileService = fileService;
	}

	@Override
	public Comment get(
			long userId,
			String projectDisplayId,
			String commentDisplayId,
			SearchCommentRequest searchCommentRequest
			) {

		Project project = getProject(projectDisplayId);
		Member member = getMember(userId, project);
		
		if(member.getState() == MemberState.BANNED) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}
		
		if(member.getState() == MemberState.PENDING) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_PENDING,
					"Member approval is pending"
			);
		}
		
		if(member.getState() != MemberState.JOINING) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}

		Comment comment = commentRepository
				.findByDisplayIdAndDeletedAtIsNull(commentDisplayId)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.COMMENT_NOT_FOUND,
						"Comment not found"
				));

		String permissionName = getPermissionName(comment.getLocation(), PermissionAction.VIEW);

		ProjectPermission permission = projectPermissionRepository
				.findByName(permissionName)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
						"Project permission not found"
				));

		if (!member.getAllProjectPermissions().contains(permission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		return comment;
	}

	@Override
	public Page<Comment> getAll(
			long userId,
			String projectDisplayId,
			SearchCommentRequest searchCommentRequest
			) {

		Project project = getProject(projectDisplayId);
		Member member = getMember(userId, project);
		
		if(member.getState() == MemberState.BANNED) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}
		
		if(member.getState() == MemberState.PENDING) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_PENDING,
					"Member approval is pending"
			);
		}
		
		if(member.getState() != MemberState.JOINING) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}

		String permissionName = getPermissionName(searchCommentRequest.getLocation(), PermissionAction.VIEW);

		ProjectPermission permission = projectPermissionRepository
				.findByName(permissionName)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
						"Project permission not found"
				));

		if (!member.getAllProjectPermissions().contains(permission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		Pageable pageable = PageRequest.of(
				searchCommentRequest.getPage(),
				searchCommentRequest.getSize(),
				Sort.by(
						searchCommentRequest.getDirection(),
						searchCommentRequest.getSortBy()
				)
		);

		return commentRepository.findByLocationDisplayIdAndLocationAndDeletedAtIsNull(
				searchCommentRequest.getLocationDisplayId(),
				searchCommentRequest.getLocation(),
				pageable
		);
	}

	@Override
	public Comment create(
			long userId,
			String projectDisplayId,
			CommentRequest commentRequest
			) {

		Project project = getProject(projectDisplayId);

		checkProjectArchived(project);

		Member member = getMember(userId, project);
		
		if(member.getState() == MemberState.BANNED) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}
		
		if(member.getState() == MemberState.PENDING) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_PENDING,
					"Member approval is pending"
			);
		}
		
		if(member.getState() != MemberState.JOINING) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}

		String permissionName = getPermissionName(commentRequest.getLocation(), PermissionAction.CREATE);

		ProjectPermission permission = projectPermissionRepository
				.findByName(permissionName)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
						"Project permission not found"
				));

		if (!member.getAllProjectPermissions().contains(permission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		Comment comment = new Comment();

		comment.setDisplayId(UUID.randomUUID().toString());
		comment.setLocation(commentRequest.getLocation());
		comment.setLocationDisplayId(commentRequest.getLocationDisplayId());
		comment.setCreator(member);
		comment.setTargetMember(commentRequest.getTargetMember());
		comment.setContent(commentRequest.getContent());
		comment.setCreatedAt(Instant.now());
		Set<String> filePaths = null;
		if(commentRequest.getCommentFiles() != null) {
			filePaths = fileService.createCommentFile(commentRequest.getCommentFiles());
		}
		comment.setFilePaths(filePaths);

		return commentRepository.save(comment);
	}

	@Override
	public void update(
			long userId,
			String projectDisplayId,
			String commentDisplayId,
			UpdateCommentRequest updateCommentRequest
			) {

		Project project = getProject(projectDisplayId);

		checkProjectArchived(project);

		Member member = getMember(userId, project);
		
		if(member.getState() == MemberState.BANNED) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}
		
		if(member.getState() == MemberState.PENDING) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_PENDING,
					"Member approval is pending"
			);
		}
		
		if(member.getState() != MemberState.JOINING) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}

		Comment comment = getComment(commentDisplayId);
		
		if(!comment.getCreator().getDisplayId().equals(member.getDisplayId())) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You can only edit your own comments");
		}
		
		boolean isUpdated = false;
		
		if(updateCommentRequest.getContent() != null) {
			isUpdated = true;
			comment.setContent(updateCommentRequest.getContent());
		}
		
		if(isUpdated) {
			comment.setUpdatedAt(Instant.now());
			commentRepository.save(comment);
		}
	}

	@Override
	public void delete(
			long userId,
			String projectDisplayId,
			String commentDisplayId
			) {

		Project project = getProject(projectDisplayId);

		checkProjectArchived(project);

		Member member = getMember(userId, project);
		
		if(member.getState() == MemberState.BANNED) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}
		
		if(member.getState() == MemberState.PENDING) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_PENDING,
					"Member approval is pending"
			);
		}
		
		if(member.getState() != MemberState.JOINING) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}

		Comment comment = getComment(commentDisplayId);
		
		String permissionName = getPermissionName(comment.getLocation(), PermissionAction.DELETE);

		ProjectPermission permission = projectPermissionRepository
				.findByName(permissionName)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
						"Project permission not found"
				));

		if (
				!member.getDisplayId().equals(member.getDisplayId())
				&&
				!member.getAllProjectPermissions().contains(permission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		comment.setDeletedAt(Instant.now());

		commentRepository.save(comment);
	}

	private Project getProject(String projectDisplayId) {
		return projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.PROJECT_NOT_FOUND,
						"Project not found"
				));
	}

	private Member getMember(long userId, Project project) {
		User user = userRepository
				.findById(userId)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.USER_NOT_FOUND,
						"User not found"
				));

		return memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.MEMBER_NOT_FOUND,
						"Member not found"
				));
	}

	private Comment getComment(String commentDisplayId) {
		return commentRepository
				.findByDisplayIdAndDeletedAtIsNull(commentDisplayId)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.COMMENT_NOT_FOUND,
						"Comment not found"
				));
	}

	private void checkProjectArchived(Project project) {
		if (project.getArchivedAt() != null) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.PROJECT_ARCHIVED,
					"Project is archived"
			);
		}
	}

	private String getPermissionName(
			CommentLocation location,
			PermissionAction action
			) {

		return switch (location) {
			case PROJECT -> switch (action) {
				case VIEW -> "VIEW_PROJECT_COMMENT";
				case CREATE -> "CREATE_PROJECT_COMMENT";
				case DELETE -> "DELETE_PROJECT_COMMENT";
			};

			case TASK -> switch (action) {
				case VIEW -> "VIEW_TASK_COMMENT";
				case CREATE -> "CREATE_TASK_COMMENT";
				case DELETE -> "DELETE_TASK_COMMENT";
			};

			case EVENT -> switch (action) {
				case VIEW -> "VIEW_EVENT_COMMENT";
				case CREATE -> "CREATE_EVENT_COMMENT";
				case DELETE -> "DELETE_EVENT_COMMENT";
			};

			case DOCUMENT -> switch (action) {
				case VIEW -> "VIEW_DOCUMENT_COMMENT";
				case CREATE -> "CREATE_DOCUMENT_COMMENT";
				case DELETE -> "DELETE_DOCUMENT_COMMENT";
			};

			case ANNOUNCEMENT -> switch (action) {
				case VIEW -> "VIEW_ANNOUNCEMENT_COMMENT";
				case CREATE -> "CREATE_ANNOUNCEMENT_COMMENT";
				case DELETE -> "DELETE_ANNOUNCEMENT_COMMENT";
			};

			case MEMBER -> switch (action) {
				case VIEW -> "VIEW_MEMBER_COMMENT";
				case CREATE -> "CREATE_MEMBER_COMMENT";
				case DELETE -> "DELETE_MEMBER_COMMENT";
			};
		};
	}

	private enum PermissionAction {
		VIEW,
		CREATE,
		DELETE
	}
}
