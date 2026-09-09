package io.github.bucheapp.projectmanagementsystem.controllers;

import java.util.HashSet;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.bucheapp.projectmanagementsystem.dto.request.SearchMemberRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateMemberStateRequest;
import io.github.bucheapp.projectmanagementsystem.dto.response.MemberResponse;
import io.github.bucheapp.projectmanagementsystem.dto.response.MemberResponses;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.services.MemberService;

@RestController
@RequestMapping("api/projects/{projectDisplayId}/members")
public class MemberController {
	final MemberService memberService;

	MemberController(MemberService memberService) {
		this.memberService = memberService;
	}
	
	@GetMapping
	public ResponseEntity<MemberResponses> getAll(
			@PathVariable String projectDisplayId,
			@ModelAttribute SearchMemberRequest searchMemberRequest
			) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		Set<Member> members = new HashSet<>(memberService.getAll(userId,projectDisplayId,searchMemberRequest).getContent());
		MemberResponses memberResponses = new MemberResponses(members);
		
		return ResponseEntity.ok(memberResponses);
	}
	
	@PostMapping
	public ResponseEntity<MemberResponse> joinProject(
			@PathVariable String projectDisplayId
			) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		Member member = memberService.join(userId, projectDisplayId);
		
		MemberResponse memberResponse = new MemberResponse(member);
		
		return ResponseEntity.ok(memberResponse);
	}
	
	
	@PatchMapping("{memberDisplayId}/state")
	public void updateMemberState(
			@PathVariable String projectDisplayId,
			@PathVariable String memberDisplayId,
			@RequestBody UpdateMemberStateRequest updateMemberStateRequest
			) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		memberService.updateState(userId, projectDisplayId, memberDisplayId, updateMemberStateRequest);
	}
}
