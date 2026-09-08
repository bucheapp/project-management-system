package io.github.bucheapp.projectmanagementsystem.controllers;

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

import io.github.bucheapp.projectmanagementsystem.dto.request.EventRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.SearchEventRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateEventRequest;
import io.github.bucheapp.projectmanagementsystem.dto.response.EventResponse;
import io.github.bucheapp.projectmanagementsystem.dto.response.EventResponses;
import io.github.bucheapp.projectmanagementsystem.models.Event;
import io.github.bucheapp.projectmanagementsystem.services.EventService;

@RestController
@RequestMapping("api/projects/{projectDisplayId}/events")
public class EventController {
	final EventService eventService;
	
	public EventController(EventService eventService) {
		this.eventService = eventService;
	}
	
	@GetMapping("{eventDisplayId}")
	public ResponseEntity<EventResponse> getEvent(
			@PathVariable String projectDisplayId,
			@PathVariable String eventDisplayId) {
		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		Event event = eventService.get(userId,projectDisplayId,eventDisplayId);
		EventResponse eventResponse = new EventResponse(event);

		return ResponseEntity.ok(eventResponse);
	}
	
	@GetMapping
	public ResponseEntity<EventResponses> getAll(
			@PathVariable String projectDisplayId,
			@ModelAttribute SearchEventRequest searchEventRequest) {
		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		Set<Event> events = eventService.getAll(userId,projectDisplayId,searchEventRequest);
		EventResponses eventResponses = new EventResponses(events);

		return ResponseEntity.ok(eventResponses);
	}

	@PostMapping
	public ResponseEntity<EventResponse> createEvent(
			@PathVariable String projectDisplayId,
			@RequestBody EventRequest eventRequest) {

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		Event event = eventService.create(
				userId,
				projectDisplayId,
				eventRequest
		);

		EventResponse eventResponse = new EventResponse(event);

		return ResponseEntity.ok(eventResponse);
	}

	@PutMapping("{eventDisplayId}")
	public ResponseEntity<Void> updateEvent(
			@PathVariable String projectDisplayId,
			@PathVariable String eventDisplayId,
			@RequestBody UpdateEventRequest updateEventRequest) {

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		eventService.update(
				userId,
				projectDisplayId,
				eventDisplayId,
				updateEventRequest
		);

		return ResponseEntity.ok().build();
	}

	@DeleteMapping("{eventDisplayId}")
	public ResponseEntity<Void> deleteEvent(
			@PathVariable String projectDisplayId,
			@PathVariable String eventDisplayId) {

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		eventService.delete(
				userId,
				projectDisplayId,
				eventDisplayId
		);

		return ResponseEntity.ok().build();
	}
}
