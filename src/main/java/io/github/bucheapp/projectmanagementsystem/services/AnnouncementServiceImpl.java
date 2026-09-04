package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.AnnouncementRequest;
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
	public Announcement get(String announcementDisplayId) {
		return announcementRepository
				.findByDisplayId(announcementDisplayId)
				.orElseThrow();
	}

	@Override
	public Set<Announcement> getAll(String projectDisplayId) {
		Project project = projectRepository
				.findByDisplayId(projectDisplayId)
				.orElseThrow();

		return announcementRepository.findByProject(project);
	}

	@Override
	public Announcement create(
			long userId,
			String projectDisplayId,
			AnnouncementRequest announcementRequest) {

		Project project = projectRepository
				.findByDisplayId(projectDisplayId)
				.orElseThrow();

		User user = userRepository
				.findById(userId)
				.orElseThrow();

		Member member = memberRepository
				.findByUserAndProject(user, project)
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
		announcement.setDescription(announcementRequest.getDescription());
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
				.findByDisplayId(projectDisplayId)
				.orElseThrow();

		User user = userRepository
				.findById(userId)
				.orElseThrow();

		Member member = memberRepository
				.findByUserAndProject(user, project)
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
				.findByDisplayId(announcementDisplayId)
				.orElseThrow();

		if (updateAnnouncementRequest.getTitle() != null) {
			announcement.setTitle(updateAnnouncementRequest.getTitle());
		}

		if (updateAnnouncementRequest.getDescription() != null) {
			announcement.setDescription(updateAnnouncementRequest.getDescription());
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
				.findByDisplayId(projectDisplayId)
				.orElseThrow();

		User user = userRepository
				.findById(userId)
				.orElseThrow();

		Member member = memberRepository
				.findByUserAndProject(user, project)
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
				.findByDisplayId(announcementDisplayId)
				.orElseThrow();

		announcement.setDeletedAt(Instant.now());

		announcementRepository.save(announcement);
	}
}
