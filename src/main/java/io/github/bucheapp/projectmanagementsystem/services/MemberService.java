package io.github.bucheapp.projectmanagementsystem.services;

import java.util.List;

import io.github.bucheapp.projectmanagementsystem.models.Member;

public interface MemberService {
	public List<Member> getAll(String projectDisplayId);
}
