package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.models.Member;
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
				.orElseThrow();
		
		User user = userRepository
				.findById(userId)
				.orElseThrow();

		memberRepository
				.findByUserAndProjectAndDeletedAtIsNull(user, project)
				.orElseThrow();
		
		return memberRepository.findByProjectAndDeletedAtIsNull(project);
	}

	@Override
	public Member join(long userId,String projectDisplayId) {
		User user = userRepository.findById(userId).orElseThrow();
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId).orElseThrow();
		Member member = new Member();
		member.setProject(project);
		member.setUser(user);
		member.setCreateAt(Instant.now());
		member.setDisplayId(UUID.randomUUID().toString());
		
		ProjectRole userProjectRole = projectRoleRepository.findByName("USER").orElseThrow();
		
		member.getProjectRoles().add(userProjectRole);
		return memberRepository.save(member);
	}
}
