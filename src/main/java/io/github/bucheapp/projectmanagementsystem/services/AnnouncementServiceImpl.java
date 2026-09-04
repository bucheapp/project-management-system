package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.AnnouncementRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.SearchRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateAnnouncementRequest;
import io.github.bucheapp.projectmanagementsystem.models.Announcement;
import io.github.bucheapp.projectmanagementsystem.models.Member;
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
	final AnnouncementRepository announcementRepository;
	final ProjectRepository projectRepository;
	final UserRepository userRepository;
	final MemberRepository memberRepository;
	final ProjectPermissionRepository projectPermissionRepository;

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
	public Announcement get(long userId,String projectDisplayId,String announcementDisplayId) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();
		
		User user = userRepository
				.findById(userId)
				.orElseThrow();

		memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow();
		
		return announcementRepository
				.findByDisplayIdAndDeletedAtIsNull(announcementDisplayId)
				.orElseThrow();
	}

	@Override
	public Page<Announcement> getAll(long userId,String projectDisplayId,SearchRequest searchRequest) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();
		
		User user = userRepository
				.findById(userId)
				.orElseThrow();

		memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow();
		
		Pageable pageable = PageRequest.of(
				searchRequest.getPage(),
				searchRequest.getSize(),
				Sort.by(
					searchRequest.getDirection(),
					searchRequest.getSortBy()
				)
			);

		Page<Announcement> page = announcementRepository.findByProjectAndDeletedAtIsNull(
			project,
			pageable
		);
		
		return page;
	}

	@Override
	public Announcement create(
			long userId,
			String projectDisplayId,
			AnnouncementRequest announcementRequest) {

		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();

		User user = userRepository
				.findById(userId)
				.orElseThrow();

		Member member = memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow();

		ProjectPermission createAnnouncementProjectPermission =
				projectPermissionRepository
						.findByName("CREATE_ANNOUNCEMENT")
						.orElseThrow();

		if (!member.getAllProjectPermissions()
				.contains(createAnnouncementProjectPermission)) {
			// TODO : 403エラーを出す
		}

		Announcement announcement = new Announcement();

		announcement.setDisplayId(UUID.randomUUID().toString());
		announcement.setTitle(announcementRequest.getTitle());
		announcement.setContent(announcementRequest.getContent());
		announcement.setProject(project);
		announcement.setCreatedAt(Instant.now());

		announcementRepository.save(announcement);

		return announcement;
	}

	@Override
	public void update(
			long userId,
			String projectDisplayId,
			String announcementDisplayId,
			UpdateAnnouncementRequest updateAnnouncementRequest) {

		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();

		User user = userRepository
				.findById(userId)
				.orElseThrow();

		Member member = memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow();

		ProjectPermission editAnnouncementProjectPermission =
				projectPermissionRepository
						.findByName("EDIT_ANNOUNCEMENT")
						.orElseThrow();

		if (!member.getAllProjectPermissions()
				.contains(editAnnouncementProjectPermission)) {
			// TODO : 403エラーを出す
		}

		Announcement announcement = announcementRepository
				.findByDisplayIdAndDeletedAtIsNull(announcementDisplayId)
				.orElseThrow();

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
			String announcementDisplayId) {

		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow();

		User user = userRepository
				.findById(userId)
				.orElseThrow();

		Member member = memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow();

		ProjectPermission deleteAnnouncementProjectPermission =
				projectPermissionRepository
						.findByName("DELETE_ANNOUNCEMENT")
						.orElseThrow();

		if (!member.getAllProjectPermissions()
				.contains(deleteAnnouncementProjectPermission)) {
			// TODO : 403エラーを出す
		}

		Announcement announcement = announcementRepository
				.findByDisplayIdAndDeletedAtIsNull(announcementDisplayId)
				.orElseThrow();

		announcement.setDeletedAt(Instant.now());

		announcementRepository.save(announcement);
	}
}
