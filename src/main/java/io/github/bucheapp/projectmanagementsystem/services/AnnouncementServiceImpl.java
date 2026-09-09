package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.AnnouncementRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.SearchRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateAnnouncementRequest;
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import io.github.bucheapp.projectmanagementsystem.models.Announcement;
import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.MemberState;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.ProjectPermission;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.AnnouncementRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.MemberRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectPermissionRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;

@Service
public class AnnouncementServiceImpl implements AnnouncementService {

	private final AnnouncementRepository announcementRepository;
	private final ProjectRepository projectRepository;
	private final UserRepository userRepository;
	private final MemberRepository memberRepository;
	private final ProjectPermissionRepository projectPermissionRepository;

	public AnnouncementServiceImpl(
			AnnouncementRepository announcementRepository,
			ProjectRepository projectRepository,
			UserRepository userRepository,
			MemberRepository memberRepository,
			ProjectPermissionRepository projectPermissionRepository
			) {
		this.announcementRepository = announcementRepository;
		this.projectRepository = projectRepository;
		this.userRepository = userRepository;
		this.memberRepository = memberRepository;
		this.projectPermissionRepository = projectPermissionRepository;
	}

	@Override
	public Announcement get(
			long userId,
			String projectDisplayId,
			String announcementDisplayId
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
			member.setState(MemberState.JOINING);
		} else {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_ALREADY_EXISTS,
					"Member already exists"
			);
		}

		return getAnnouncement(announcementDisplayId);
	}

	@Override
	public Page<Announcement> getAll(
			long userId,
			String projectDisplayId,
			SearchRequest searchRequest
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
			member.setState(MemberState.JOINING);
		} else {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_ALREADY_EXISTS,
					"Member already exists"
			);
		}

		Pageable pageable = PageRequest.of(
				searchRequest.getPage(),
				searchRequest.getSize(),
				Sort.by(
						searchRequest.getDirection(),
						searchRequest.getSortBy()
				)
		);

		return announcementRepository.findByProjectAndDeletedAtIsNull(
				project,
				pageable
		);
	}

	@Override
	public Announcement create(
			long userId,
			String projectDisplayId,
			AnnouncementRequest announcementRequest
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
			member.setState(MemberState.JOINING);
		} else {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_ALREADY_EXISTS,
					"Member already exists"
			);
		}

		checkPermission(
				member,
				"CREATE_ANNOUNCEMENT"
		);

		Announcement announcement = new Announcement();

		announcement.setDisplayId(UUID.randomUUID().toString());
		announcement.setTitle(announcementRequest.getTitle());
		announcement.setContent(announcementRequest.getContent());
		announcement.setProject(project);
		announcement.setCreatedAt(Instant.now());

		return announcementRepository.save(announcement);
	}

	@Override
	public void update(
			long userId,
			String projectDisplayId,
			String announcementDisplayId,
			UpdateAnnouncementRequest updateAnnouncementRequest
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
			member.setState(MemberState.JOINING);
		} else {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_ALREADY_EXISTS,
					"Member already exists"
			);
		}

		checkPermission(
				member,
				"EDIT_ANNOUNCEMENT"
		);

		Announcement announcement = getAnnouncement(announcementDisplayId);

		if (updateAnnouncementRequest.getTitle() != null) {
			announcement.setTitle(updateAnnouncementRequest.getTitle());
		}

		if (updateAnnouncementRequest.getContent() != null) {
			announcement.setContent(updateAnnouncementRequest.getContent());
		}

		announcement.setUpdatedAt(Instant.now());

		announcementRepository.save(announcement);
	}

	@Override
	public void delete(
			long userId,
			String projectDisplayId,
			String announcementDisplayId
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
			member.setState(MemberState.JOINING);
		} else {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_ALREADY_EXISTS,
					"Member already exists"
			);
		}

		checkPermission(
				member,
				"DELETE_ANNOUNCEMENT"
		);

		Announcement announcement = getAnnouncement(announcementDisplayId);

		announcement.setDeletedAt(Instant.now());

		announcementRepository.save(announcement);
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

	private Member getMember(
			long userId,
			Project project
			) {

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

	private Announcement getAnnouncement(String announcementDisplayId) {
		return announcementRepository
				.findByDisplayIdAndDeletedAtIsNull(announcementDisplayId)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.ANNOUNCEMENT_NOT_FOUND,
						"Announcement not found"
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

	private void checkPermission(
			Member member,
			String permissionName
			) {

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
	}
}
