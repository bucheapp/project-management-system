package io.github.bucheapp.projectmanagementsystem.services;

import org.springframework.data.domain.Page;

import io.github.bucheapp.projectmanagementsystem.dto.request.SearchMemberRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateMemberStateRequest;
import io.github.bucheapp.projectmanagementsystem.models.Member;

public interface MemberService {
	public Page<Member> getAll(long userId,String projectDisplayId,SearchMemberRequest searchMemberRequest);
	public Member join(long userId,String projectDisplayId);
	public void updateState(long userId,String projectDisplayId,String memberDisplayId,UpdateMemberStateRequest updateMemberStateRequest);
}
