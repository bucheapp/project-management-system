package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Member;

public class MemberResponses {
	Set<MemberResponse> members;
	
	public MemberResponses(Set<Member> members) {
		for(Member member : members) {
			members.add(member);
		}
	}
}
