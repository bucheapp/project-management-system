package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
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
	public Set<Member> getAll(long userId,String projectDisplayId) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_NOT_FOUND", "Project not found"));
		
		User user = userRepository
				.findById(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));

		memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "MEMBER_NOT_FOUND", "Member not found"));
		
		return memberRepository.findByProjectAndDeletedAtIsNull(project);
	}

	@Override
	public Member join(long userId,String projectDisplayId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "User not found"));
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_NOT_FOUND", "Project not found"));
		
		if(project.getArchivedAt() != null) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					"PROJECT_ARCHIVED",
					"Project is archived"
			);
		}
		
		Member member = new Member();
		member.setProject(project);
		member.setUser(user);
		member.setCreateAt(Instant.now());
		member.setState(MemberState.JOINING);
		member.setDisplayId(UUID.randomUUID().toString());
		
		ProjectRole userProjectRole = projectRoleRepository.findByName("USER")
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PROJECT_ROLE_NOT_FOUND", "Project role not found"));
		
		member.getProjectRoles().add(userProjectRole);
		return memberRepository.save(member);
	}
}