package io.github.bucheapp.projectmanagementsystem.services;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import io.github.bucheapp.projectmanagementsystem.data.InitData;
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
public class FileServiceImpl implements FileService {
	@Override
	public String uploadDocument(MultipartFile documentFile) {
		try {
			String originalFilename = documentFile.getOriginalFilename();
			String extension = "";

			if (originalFilename != null && originalFilename.contains(".")) {
				extension = originalFilename.substring(originalFilename.lastIndexOf("."));
			}

			String fileName = UUID.randomUUID() + extension;

			Path uploadDir = Paths.get("documents");
			Files.createDirectories(uploadDir);

			Path filePath = uploadDir.resolve(fileName);
			Files.copy(documentFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

			return fileName;
		} catch (IOException e) {
			log.error("Failed to upload document.", e);

			throw new ApiException(
				HttpStatus.INTERNAL_SERVER_ERROR,
				"DOCUMENT_UPLOAD_FAILED",
				"Failed to upload the document."
			);
		}
	}
	
	@Override
	public InitData loadInitData() {
		Path dataDir = Paths.get("data");
		try {
			Files.createDirectories(dataDir);
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		ObjectMapper objectMapper = new ObjectMapper();
		File file = new File("data/init_data.json");
		
		InitData initData = null;
		
		if (file.exists()) {
			initData = objectMapper.readValue(file, InitData.class);
		}
		
		return initData;
	}
	
	@Override
	public void saveInitData(InitData initData) {
		Path dataDir = Paths.get("data");
		try {
			Files.createDirectories(dataDir);
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		ObjectMapper objectMapper = new ObjectMapper();
		objectMapper.writeValue(new File("data/init_data.json"), initData);
	}
}
