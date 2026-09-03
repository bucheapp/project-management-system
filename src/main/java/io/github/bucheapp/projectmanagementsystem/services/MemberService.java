package io.github.bucheapp.projectmanagementsystem.services;

import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Member;

public interface MemberService {
	public Set<Member> getAll(String projectDisplayId);
}
