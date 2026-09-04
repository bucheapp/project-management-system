package io.github.bucheapp.projectmanagementsystem.services;

import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.dto.request.DeleteDocumentRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.DocumentRequest;

public interface DocumentService {
	public Set<String> getAll(long userId,String projectDisplayId);
	public String create(long userId,String projectDisplayId,DocumentRequest documentRequest);
	public void delete(long userId,String projectDisplayId,DeleteDocumentRequest deleteDocumentRequest);
}
