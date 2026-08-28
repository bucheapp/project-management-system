package io.github.bucheapp.projectmanagementsystem.dto.response;

import io.github.bucheapp.projectmanagementsystem.models.Member;
import lombok.Data;

@Data
public class MemberResponse {
	UserResponse userResponse;
	
	public MemberResponse(Member member) {
		this.userResponse = new UserResponse(member.getUser());
	}
}
