package io.github.bucheapp.projectmanagementsystem.services;

import org.springframework.data.domain.Page;

import io.github.bucheapp.projectmanagementsystem.dto.request.DeleteDocumentRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.DocumentRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.SearchRequest;
import io.github.bucheapp.projectmanagementsystem.models.Document;

public interface DocumentService {
	public Page<Document> getAll(long userId,String projectDisplayId,SearchRequest searchRequest);
	public Document create(long userId,String projectDisplayId,DocumentRequest documentRequest);
	public void delete(long userId,String projectDisplayId,DeleteDocumentRequest deleteDocumentRequest);
}
