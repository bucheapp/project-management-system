package io.github.bucheapp.projectmanagementsystem.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.User;

public interface MemberRepository extends JpaRepository<Member,Long> {
	Optional<Member> findByUser(User user);
}
