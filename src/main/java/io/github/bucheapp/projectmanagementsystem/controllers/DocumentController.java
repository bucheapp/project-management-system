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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.bucheapp.projectmanagementsystem.dto.request.DeleteDocumentRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.DocumentRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.SearchRequest;
import io.github.bucheapp.projectmanagementsystem.dto.response.DocumentResponse;
import io.github.bucheapp.projectmanagementsystem.dto.response.DocumentResponses;
import io.github.bucheapp.projectmanagementsystem.models.Document;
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
			@PathVariable String projectDisplayId,
			@ModelAttribute SearchRequest searchRequest
			) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		Set<Document> documents = new HashSet<>(documentService.getAll(userId,projectDisplayId,searchRequest).getContent());
		DocumentResponses documentResponses = new DocumentResponses(documents);
		
		return ResponseEntity.ok(documentResponses);
	}
	
	@PostMapping
	public ResponseEntity<DocumentResponse> createDocument(
			@PathVariable String projectDisplayId,
			@ModelAttribute DocumentRequest documentRequest
			) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		Document document = documentService.create(userId, projectDisplayId,documentRequest);
		
		DocumentResponse documentResponse = new DocumentResponse(document);
		
		return ResponseEntity.ok(documentResponse);
	}
	
	@DeleteMapping
	public void deleteDocument(
			@PathVariable String projectDisplayId,
			@ModelAttribute DeleteDocumentRequest deleteDocumentRequest
			) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		long userId = (Long) authentication.getPrincipal();
		
		documentService.delete(userId, projectDisplayId,deleteDocumentRequest);
	}
}
