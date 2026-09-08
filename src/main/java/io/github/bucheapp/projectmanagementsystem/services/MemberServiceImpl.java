package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.SearchRequest;
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.MemberState;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.ProjectRole;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.MemberRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRoleRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;

@Service
public class MemberServiceImpl implements MemberService {
	final UserRepository userRepository;
	final ProjectRepository projectRepository;
	final MemberRepository memberRepository;
	final ProjectRoleRepository projectRoleRepository;

	public MemberServiceImpl(
			UserRepository userRepository,
			ProjectRepository projectRepository,
			MemberRepository memberRepository,
			ProjectRoleRepository projectRoleRepository
			) {
		this.userRepository = userRepository;
		this.projectRepository = projectRepository;
		this.memberRepository = memberRepository;
		this.projectRoleRepository = projectRoleRepository;
	}

	@Override
	public Page<Member> getAll(
			long userId,
			String projectDisplayId,
			SearchRequest searchRequest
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

		memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.MEMBER_NOT_FOUND,
								"Member not found"
						)
				);

		Pageable pageable = PageRequest.of(
				searchRequest.getPage(),
				searchRequest.getSize(),
				Sort.by(
						searchRequest.getDirection(),
						searchRequest.getSortBy()
				)
		);
		
		return memberRepository.findByProjectAndStateAndDeletedAtIsNull(
				project,
				MemberState.JOINING,
				pageable
		);
	}

	@Override
	public Member join(long userId, String projectDisplayId) {
		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
						)
				);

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

		Member member = new Member();
		member.setProject(project);
		member.setUser(user);
		member.setCreatedAt(Instant.now());
		member.setState(MemberState.JOINING);
		member.setDisplayId(UUID.randomUUID().toString());

		ProjectRole userProjectRole = projectRoleRepository
				.findByName("USER")
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_ROLE_NOT_FOUND,
								"Project role not found"
						)
				);

		member.getProjectRoles().add(userProjectRole);

		return memberRepository.save(member);
	}
}
