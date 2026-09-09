package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.SearchMemberRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateMemberStateRequest;
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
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
public class MemberServiceImpl implements MemberService {
	final UserRepository userRepository;
	final ProjectRepository projectRepository;
	final MemberRepository memberRepository;
	final ProjectPermissionRepository projectPermissionRepository;
	final ProjectRoleRepository projectRoleRepository;

	public MemberServiceImpl(
			UserRepository userRepository,
			ProjectRepository projectRepository,
			MemberRepository memberRepository,
			ProjectRoleRepository projectRoleRepository,
			ProjectPermissionRepository projectPermissionRepository
			) {
		this.userRepository = userRepository;
		this.projectRepository = projectRepository;
		this.memberRepository = memberRepository;
		this.projectRoleRepository = projectRoleRepository;
		this.projectPermissionRepository = projectPermissionRepository;
	}

	@Override
	public Page<Member> getAll(
			long userId,
			String projectDisplayId,
			SearchMemberRequest searchMemberRequest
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
				searchMemberRequest.getPage(),
				searchMemberRequest.getSize(),
				Sort.by(
						searchMemberRequest.getDirection(),
						searchMemberRequest.getSortBy()
				)
		);
		
		return memberRepository.findByProjectAndStateAndDeletedAtIsNull(
				project,
				searchMemberRequest.getState(),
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
		
		Optional<Member> nowMember = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user, project);

		if (project.getArchivedAt() != null) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.PROJECT_ARCHIVED,
					"Project is archived"
			);
		}
		
		Member newMember = null;
		
		if(!nowMember.isPresent()) {
			newMember = new Member();
			newMember.setProject(project);
			newMember.setUser(user);
			newMember.setCreatedAt(Instant.now());
			newMember.setState(MemberState.PENDING);
			newMember.setDisplayId(UUID.randomUUID().toString());

			ProjectRole userProjectRole = projectRoleRepository
					.findByName("USER")
					.orElseThrow(
							() -> new ApiException(
									HttpStatus.NOT_FOUND,
									ErrorCode.PROJECT_ROLE_NOT_FOUND,
									"Project role not found"
							)
					);
			
			ProjectPermission viewProjectCommentProjectPermission = projectPermissionRepository
					.findByName("VIEW_PROJECT_COMMENT")
					.orElseThrow(
							() -> new ApiException(
									HttpStatus.NOT_FOUND,
									ErrorCode.PROJECT_ROLE_NOT_FOUND,
									"Project role not found"
							)
					);

			newMember.getProjectRoles().add(userProjectRole);
			newMember.getProjectPermissions().add(viewProjectCommentProjectPermission);
		} else {
			newMember = nowMember.get();
			
			if(newMember.getState() == MemberState.BANNED) {
				throw new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.MEMBER_NOT_FOUND,
						"Member not found"
				);
			}
			
			if(newMember.getState() == MemberState.PENDING) {
				throw new ApiException(
						HttpStatus.CONFLICT,
						ErrorCode.MEMBER_PENDING,
						"Member approval is pending"
				);
			}
			
			if(newMember.getState() != MemberState.JOINING) {
				newMember.setState(MemberState.JOINING);
			} else {
				throw new ApiException(
						HttpStatus.CONFLICT,
						ErrorCode.MEMBER_ALREADY_EXISTS,
						"Member already exists"
				);
			}
		}
		
		return memberRepository.save(newMember);
	}
	
	@Override
	public void updateState(long userId,String projectDisplayId,String memberDisplayId,UpdateMemberStateRequest updateMemberStateRequest) {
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
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}


		ProjectPermission memberApprovalProjectPermission = projectPermissionRepository
				.findByName("MEMBER_APPROVAL")
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
								"Project permission not found"
						)
				);
		
		Member targetMember = memberRepository.findByDisplayIdAndDeletedAtIsNull(memberDisplayId).orElseThrow(
				() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.MEMBER_NOT_FOUND,
						"Member not found"
				)
				);
		
		if(targetMember.getState() == MemberState.PENDING) {
			if (!nowMember.getAllProjectPermissions().contains(memberApprovalProjectPermission)) {
				throw new ApiException(
						HttpStatus.FORBIDDEN,
						ErrorCode.PROJECT_PERMISSION_DENIED,
						"You do not have permission to perform this action on this project."
				);
			}
			
			targetMember.setState(MemberState.JOINING);
			
			memberRepository.save(targetMember);
		}
	}
}
