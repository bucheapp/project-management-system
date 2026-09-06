package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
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
import io.github.bucheapp.projectmanagementsystem.models.Member;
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
	final CommentRepository commentRepository;
	final ProjectRepository projectRepository;
	final UserRepository userRepository;
	final MemberRepository memberRepository;
	final ProjectPermissionRepository projectPermissionRepository;
	
	public CommentServiceImpl(
			CommentRepository commentRepository,
			ProjectRepository projectRepository,
			UserRepository userRepository,
			MemberRepository memberRepository,
			ProjectPermissionRepository projectPermissionRepository
			) {
		this.commentRepository = commentRepository;
		this.projectRepository = projectRepository;
		this.userRepository = userRepository;
		this.memberRepository = memberRepository;
		this.projectPermissionRepository = projectPermissionRepository;
	}
	
	@Override
	public Comment get(
			long userId,
			String projectDisplayId,
			String commentDisplayId,
			SearchCommentRequest searchCommentRequest
	) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_NOT_FOUND", "Project not found"));

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));

		Member member = memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND", "Member not found"));

		Comment comment = commentRepository
				.findByDisplayIdAndDeletedAtIsNull(commentDisplayId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "COMMENT_NOT_FOUND", "Comment not found"));

		if (searchCommentRequest.getLocation().equals(CommentLocation.PROJECT)) {
			ProjectPermission viewProjectCommentProjectPermission = projectPermissionRepository
					.findByName("VIEW_PROJECT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(viewProjectCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (searchCommentRequest.getLocation().equals(CommentLocation.TASK)) {
			ProjectPermission viewTaskCommentProjectPermission = projectPermissionRepository
					.findByName("VIEW_TASK_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(viewTaskCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (searchCommentRequest.getLocation().equals(CommentLocation.EVENT)) {
			ProjectPermission viewEventCommentProjectPermission = projectPermissionRepository
					.findByName("VIEW_EVENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(viewEventCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (searchCommentRequest.getLocation().equals(CommentLocation.DOCUMENT)) {
			ProjectPermission viewDocumentCommentProjectPermission = projectPermissionRepository
					.findByName("VIEW_DOCUMENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(viewDocumentCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (searchCommentRequest.getLocation().equals(CommentLocation.ANNOUNCEMENT)) {
			ProjectPermission viewAnnouncementCommentProjectPermission = projectPermissionRepository
					.findByName("VIEW_ANNOUNCEMENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(viewAnnouncementCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (searchCommentRequest.getLocation().equals(CommentLocation.MEMBER)) {
			ProjectPermission viewMemberCommentProjectPermission = projectPermissionRepository
					.findByName("VIEW_MEMBER_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(viewMemberCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		}

		return comment;
	}


	@Override
	public Page<Comment> getAll(
			long userId,
			String projectDisplayId,
			SearchCommentRequest searchCommentRequest
			) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_NOT_FOUND", "Project not found"));

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));

		Member member = memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND", "Member not found"));

		if (searchCommentRequest.getLocation().equals(CommentLocation.PROJECT)) {
			ProjectPermission viewProjectCommentProjectPermission = projectPermissionRepository
					.findByName("VIEW_PROJECT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(viewProjectCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (searchCommentRequest.getLocation().equals(CommentLocation.TASK)) {
			ProjectPermission viewTaskCommentProjectPermission = projectPermissionRepository
					.findByName("VIEW_TASK_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(viewTaskCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (searchCommentRequest.getLocation().equals(CommentLocation.EVENT)) {
			ProjectPermission viewEventCommentProjectPermission = projectPermissionRepository
					.findByName("VIEW_EVENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(viewEventCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (searchCommentRequest.getLocation().equals(CommentLocation.DOCUMENT)) {
			ProjectPermission viewDocumentCommentProjectPermission = projectPermissionRepository
					.findByName("VIEW_DOCUMENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(viewDocumentCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (searchCommentRequest.getLocation().equals(CommentLocation.ANNOUNCEMENT)) {
			ProjectPermission viewAnnouncementCommentProjectPermission = projectPermissionRepository
					.findByName("VIEW_ANNOUNCEMENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(viewAnnouncementCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (searchCommentRequest.getLocation().equals(CommentLocation.MEMBER)) {
			ProjectPermission viewMemberCommentProjectPermission = projectPermissionRepository
					.findByName("VIEW_MEMBER_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(viewMemberCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		}
		
		Pageable pageable = PageRequest.of(
				searchCommentRequest.getPage(),
				searchCommentRequest.getSize(),
				Sort.by(
					searchCommentRequest.getDirection(),
					searchCommentRequest.getSortBy()
				)
			);

		Page<Comment> page = commentRepository.findByLocationAndDeletedAtIsNull(
			searchCommentRequest.getLocation(),
			pageable
		);
		
		return page;
	}

	@Override
	public Comment create(long userId, String projectDisplayId, CommentRequest commentRequest) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_NOT_FOUND", "Project not found"));
		
		if(project.getArchivedAt() != null) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					"PROJECT_ARCHIVED",
					"Project is archived"
			);
		}
		
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));
		Member member = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user,project)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND", "Member not found"));
		
		if (commentRequest.getLocation().equals(CommentLocation.PROJECT)) {
			ProjectPermission createProjectCommentProjectPermission = projectPermissionRepository
					.findByName("CREATE_PROJECT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(createProjectCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (commentRequest.getLocation().equals(CommentLocation.TASK)) {
			ProjectPermission createTaskCommentProjectPermission = projectPermissionRepository
					.findByName("CREATE_TASK_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(createTaskCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (commentRequest.getLocation().equals(CommentLocation.EVENT)) {
			ProjectPermission createEventCommentProjectPermission = projectPermissionRepository
					.findByName("CREATE_EVENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(createEventCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (commentRequest.getLocation().equals(CommentLocation.DOCUMENT)) {
			ProjectPermission createDocumentCommentProjectPermission = projectPermissionRepository
					.findByName("CREATE_DOCUMENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(createDocumentCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (commentRequest.getLocation().equals(CommentLocation.ANNOUNCEMENT)) {
			ProjectPermission createAnnouncementCommentProjectPermission = projectPermissionRepository
					.findByName("CREATE_ANNOUNCEMENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(createAnnouncementCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (commentRequest.getLocation().equals(CommentLocation.MEMBER)) {
			ProjectPermission createMemberCommentProjectPermission = projectPermissionRepository
					.findByName("CREATE_MEMBER_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(createMemberCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		}
		
		Comment comment = new Comment();
		comment.setDisplayId(UUID.randomUUID().toString());
		comment.setLocation(commentRequest.getLocation());
		comment.setTargetMember(commentRequest.getTargetMember());
		comment.setContent(commentRequest.getContent());
		comment.setCreatedAt(Instant.now());
		
		commentRepository.save(comment);
		
		return comment;
	}

	@Override
	public void update(long userId, String projectDisplayId, String commentDisplayId,
			UpdateCommentRequest updateCommentRequest) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_NOT_FOUND", "Project not found"));
		
		if(project.getArchivedAt() != null) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					"PROJECT_ARCHIVED",
					"Project is archived"
			);
		}

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));
		Member member = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND", "Member not found"));

		Comment comment = commentRepository.findByDisplayIdAndDeletedAtIsNull(commentDisplayId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "COMMENT_NOT_FOUND", "Comment not found"));

		if (comment.getLocation().equals(CommentLocation.PROJECT)) {
			ProjectPermission updateProjectCommentProjectPermission = projectPermissionRepository
					.findByName("UPDATE_PROJECT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(updateProjectCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (comment.getLocation().equals(CommentLocation.TASK)) {
			ProjectPermission updateTaskCommentProjectPermission = projectPermissionRepository
					.findByName("UPDATE_TASK_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(updateTaskCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (comment.getLocation().equals(CommentLocation.EVENT)) {
			ProjectPermission updateEventCommentProjectPermission = projectPermissionRepository
					.findByName("UPDATE_EVENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(updateEventCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (comment.getLocation().equals(CommentLocation.DOCUMENT)) {
			ProjectPermission updateDocumentCommentProjectPermission = projectPermissionRepository
					.findByName("UPDATE_DOCUMENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(updateDocumentCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (comment.getLocation().equals(CommentLocation.ANNOUNCEMENT)) {
			ProjectPermission updateAnnouncementCommentProjectPermission = projectPermissionRepository
					.findByName("UPDATE_ANNOUNCEMENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(updateAnnouncementCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (comment.getLocation().equals(CommentLocation.MEMBER)) {
			ProjectPermission updateMemberCommentProjectPermission = projectPermissionRepository
					.findByName("UPDATE_MEMBER_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(updateMemberCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		}

		comment.setContent(updateCommentRequest.getContent());

		commentRepository.save(comment);
	}

	@Override
	public void delete(long userId, String projectDisplayId, String commentDisplayId) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_NOT_FOUND", "Project not found"));
		
		if(project.getArchivedAt() != null) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					"PROJECT_ARCHIVED",
					"Project is archived"
			);
		}

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));
		Member member = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND", "Member not found"));

		Comment comment = commentRepository.findByDisplayIdAndDeletedAtIsNull(commentDisplayId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "COMMENT_NOT_FOUND", "Comment not found"));

		if (comment.getLocation().equals(CommentLocation.PROJECT)) {
			ProjectPermission deleteProjectCommentProjectPermission = projectPermissionRepository
					.findByName("DELETE_PROJECT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(deleteProjectCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (comment.getLocation().equals(CommentLocation.TASK)) {
			ProjectPermission deleteTaskCommentProjectPermission = projectPermissionRepository
					.findByName("DELETE_TASK_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(deleteTaskCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (comment.getLocation().equals(CommentLocation.EVENT)) {
			ProjectPermission deleteEventCommentProjectPermission = projectPermissionRepository
					.findByName("DELETE_EVENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(deleteEventCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (comment.getLocation().equals(CommentLocation.DOCUMENT)) {
			ProjectPermission deleteDocumentCommentProjectPermission = projectPermissionRepository
					.findByName("DELETE_DOCUMENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(deleteDocumentCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (comment.getLocation().equals(CommentLocation.ANNOUNCEMENT)) {
			ProjectPermission deleteAnnouncementCommentProjectPermission = projectPermissionRepository
					.findByName("DELETE_ANNOUNCEMENT_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(deleteAnnouncementCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		} else if (comment.getLocation().equals(CommentLocation.MEMBER)) {
			ProjectPermission deleteMemberCommentProjectPermission = projectPermissionRepository
					.findByName("DELETE_MEMBER_COMMENT")
					.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_PERMISSION_NOT_FOUND", "Project permission not found"));

			if (!member.getAllProjectPermissions().contains(deleteMemberCommentProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						"PROJECT_PERMISSION_DENIED",
						"You do not have permission to perform this action on this project."
					);
			}
		}

		comment.setDeletedAt(Instant.now());

		commentRepository.save(comment);
	}
}
