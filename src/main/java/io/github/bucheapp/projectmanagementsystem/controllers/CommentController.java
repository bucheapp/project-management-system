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

import io.github.bucheapp.projectmanagementsystem.dto.request.CommentRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.SearchCommentRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateCommentRequest;
import io.github.bucheapp.projectmanagementsystem.dto.response.CommentResponse;
import io.github.bucheapp.projectmanagementsystem.dto.response.CommentResponses;
import io.github.bucheapp.projectmanagementsystem.models.Comment;
import io.github.bucheapp.projectmanagementsystem.services.CommentService;

@RestController
@RequestMapping("api/projects/{projectDisplayId}/comments")
public class CommentController {
	final CommentService commentService;
	
	public CommentController(CommentService commentService) {
		this.commentService = commentService;
	}
	
	@GetMapping("{commentDisplayId}")
	public ResponseEntity<CommentResponse> getComment(
			@PathVariable String projectDisplayId,
			@PathVariable String commentDisplayId,
			@ModelAttribute SearchCommentRequest searchCommentRequest) {
		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		Comment comment = commentService.get(userId,projectDisplayId,commentDisplayId,searchCommentRequest);
		CommentResponse commentResponse = new CommentResponse(comment);

		return ResponseEntity.ok(commentResponse);
	}
	
	@GetMapping
	public ResponseEntity<CommentResponses> getAll(
			@PathVariable String projectDisplayId,
			@ModelAttribute SearchCommentRequest searchCommentRequest) {
		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		Set<Comment> comments = new HashSet<>(commentService.getAll(userId,projectDisplayId,searchCommentRequest).getContent());
		CommentResponses commentResponses = new CommentResponses(comments);

		return ResponseEntity.ok(commentResponses);
	}

	@PostMapping
	public ResponseEntity<CommentResponse> createComment(
			@PathVariable String projectDisplayId,
			@ModelAttribute CommentRequest commentRequest) {

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		Comment comment = commentService.create(
				userId,
				projectDisplayId,
				commentRequest
		);

		CommentResponse commentResponse = new CommentResponse(comment);

		return ResponseEntity.ok(commentResponse);
	}

	@PutMapping("{commentDisplayId}")
	public ResponseEntity<Void> updateComment(
			@PathVariable String projectDisplayId,
			@PathVariable String commentDisplayId,
			@RequestBody UpdateCommentRequest updateCommentRequest) {

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		commentService.update(
				userId,
				projectDisplayId,
				commentDisplayId,
				updateCommentRequest
		);

		return ResponseEntity.ok().build();
	}

	@DeleteMapping("{commentDisplayId}")
	public ResponseEntity<Void> deleteComment(
			@PathVariable String projectDisplayId,
			@PathVariable String commentDisplayId) {

		Authentication authentication =
				SecurityContextHolder.getContext().getAuthentication();

		long userId = (Long) authentication.getPrincipal();

		commentService.delete(
				userId,
				projectDisplayId,
				commentDisplayId
		);

		return ResponseEntity.ok().build();
	}
}
