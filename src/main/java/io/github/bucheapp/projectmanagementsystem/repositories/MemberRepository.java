package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.MemberState;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.User;

public interface MemberRepository extends JpaRepository<Member,Long> {
	Optional<Member> findByUserAndProjectAndDeletedAtIsNull(User user, Project project);
	Page<Member> findByProjectAndStateAndDeletedAtIsNull(Project project,MemberState state,Pageable pageable);
	Set<Member> findByProjectAndStateAndDeletedAtIsNull(Project project,MemberState state);
	Optional<Member> findByDisplayIdAndDeletedAtIsNull(String displayId);
}
