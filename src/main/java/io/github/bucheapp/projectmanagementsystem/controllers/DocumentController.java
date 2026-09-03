package io.github.bucheapp.projectmanagementsystem.controllers;

import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.bucheapp.projectmanagementsystem.dto.response.DocumentResponse;
import io.github.bucheapp.projectmanagementsystem.dto.response.DocumentResponses;
import io.github.bucheapp.projectmanagementsystem.services.DocumentService;

@RestController
@RequestMapping("api/projects/{projectDisplayId}/documents")
public class DocumentController {
	final DocumentService documentService;
	
	public DocumentController(
			DocumentService documentService
			) {
		this.documentService = documentService;
	}
	
	@GetMapping
	public ResponseEntity<DocumentResponses> getAll(
			@PathVariable String projectDisplayId
			) {
		Set<String> documentPaths = documentService.getAll(projectDisplayId);
		DocumentResponses documentResponses = new DocumentResponses(documentPaths);
		
		return ResponseEntity.ok(documentResponses);
	}
	
	@PostMapping
	public ResponseEntity<DocumentResponse> createDocument(
			@PathVariable String projectDisplayId
			) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		String documentPath = documentService.create(userId, projectDisplayId);
		
		DocumentResponse documentResponse = new DocumentResponse(documentPath);
		
		
		return ResponseEntity.ok(documentResponse);
	}
	
	@DeleteMapping
	public void deleteDocument(
			@PathVariable String projectDisplayId
			) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		documentService.delete(userId, projectDisplayId);
	}
}
