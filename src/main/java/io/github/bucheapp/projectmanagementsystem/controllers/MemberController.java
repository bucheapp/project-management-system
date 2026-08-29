package io.github.bucheapp.projectmanagementsystem.controllers;

import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.bucheapp.projectmanagementsystem.dto.response.MemberResponses;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.services.MemberService;

@RestController
@RequestMapping("api/projects")
public class MemberController {
	final MemberService memberService;

	MemberController(MemberService memberService) {
		this.memberService = memberService;
	}
	
	@GetMapping("{projectDisplayId}")
	public ResponseEntity<MemberResponses> getAll(
			@PathVariable String projectDisplayId
			) {
		Set<Member> members = memberService.getAll(projectDisplayId);
		MemberResponses memberResponses = new MemberResponses(members);
		
		return ResponseEntity.ok(memberResponses);
	}
}
