package io.github.bucheapp.projectmanagementsystem.controllers;

import java.util.HashSet;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.bucheapp.projectmanagementsystem.dto.request.AnnouncementRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.SearchRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateAnnouncementRequest;
import io.github.bucheapp.projectmanagementsystem.dto.response.AnnouncementResponse;
import io.github.bucheapp.projectmanagementsystem.dto.response.AnnouncementResponses;
import io.github.bucheapp.projectmanagementsystem.models.Announcement;
import io.github.bucheapp.projectmanagementsystem.services.AnnouncementService;

@RestController
@RequestMapping("api/projects/{projectDisplayId}/announcements")
public class AnnouncementController {
	final AnnouncementService announcementService;
	
	public AnnouncementController(AnnouncementService announcementService) {
		this.announcementService = announcementService;
	}
	
	@GetMapping("{announcementDisplayId}")
	public ResponseEntity<AnnouncementResponse> getAnnouncement(
			@PathVariable String projectDisplayId,
			@PathVariable String announcementDisplayId) {
		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		Announcement announcement = announcementService.get(userId,projectDisplayId,announcementDisplayId);
		AnnouncementResponse announcementResponse = new AnnouncementResponse(announcement);

		return ResponseEntity.ok(announcementResponse);
	}
	
	@GetMapping
	public ResponseEntity<AnnouncementResponses> getAll(
			@PathVariable String projectDisplayId,
			@ModelAttribute SearchRequest searchRequest) {
		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		Set<Announcement> announcements = new HashSet<>(announcementService.getAll(userId,projectDisplayId,searchRequest).getContent());
		AnnouncementResponses announcementResponses = new AnnouncementResponses(announcements);

		return ResponseEntity.ok(announcementResponses);
	}

	@PostMapping
	public ResponseEntity<AnnouncementResponse> createAnnouncement(
			@PathVariable String projectDisplayId,
			@RequestBody AnnouncementRequest announcementRequest) {

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		Announcement announcement = announcementService.create(
				userId,
				projectDisplayId,
				announcementRequest
		);

		AnnouncementResponse announcementResponse = new AnnouncementResponse(announcement);

		return ResponseEntity.ok(announcementResponse);
	}

	@PutMapping("{announcementDisplayId}")
	public ResponseEntity<Void> updateAnnouncement(
			@PathVariable String projectDisplayId,
			@PathVariable String announcementDisplayId,
			@RequestBody UpdateAnnouncementRequest updateAnnouncementRequest) {

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		announcementService.update(
				userId,
				projectDisplayId,
				announcementDisplayId,
				updateAnnouncementRequest
		);

		return ResponseEntity.ok().build();
	}

	@DeleteMapping("{announcementDisplayId}")
	public ResponseEntity<Void> deleteAnnouncement(
			@PathVariable String projectDisplayId,
			@PathVariable String announcementDisplayId) {

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		announcementService.delete(
				userId,
				projectDisplayId,
				announcementDisplayId
		);

		return ResponseEntity.ok().build();
	}
}
