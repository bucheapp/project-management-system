package io.github.bucheapp.projectmanagementsystem.services;

import org.springframework.data.domain.Page;

import io.github.bucheapp.projectmanagementsystem.dto.request.SearchRequest;
import io.github.bucheapp.projectmanagementsystem.models.Member;

public interface MemberService {
	public Page<Member> getAll(long userId,String projectDisplayId,SearchRequest searchRequest);
	public Member join(long userId,String projectDisplayId);
}
