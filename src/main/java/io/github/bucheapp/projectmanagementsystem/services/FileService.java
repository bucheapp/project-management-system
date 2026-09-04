package io.github.bucheapp.projectmanagementsystem.services;

import org.springframework.web.multipart.MultipartFile;

public interface FileService {
	public String uploadDocument(MultipartFile documentFile);
}
