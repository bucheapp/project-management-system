package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.List;

import io.github.bucheapp.projectmanagementsystem.models.Member;
import lombok.Data;

@Data
public class MemberResponses {
	List<MemberResponse> members;
	
	public MemberResponses(List<Member> members) {
		for(Member member : members) {
			this.members.add(new MemberResponse(member));
		}
	}
}
