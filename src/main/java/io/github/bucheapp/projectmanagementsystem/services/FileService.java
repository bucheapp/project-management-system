package io.github.bucheapp.projectmanagementsystem.services;

import org.springframework.web.multipart.MultipartFile;

import io.github.bucheapp.projectmanagementsystem.data.InitData;

public interface FileService {
	public String uploadDocument(MultipartFile documentFile);
	public String createIcon(MultipartFile iconFile);
	public InitData loadInitData();
	public void saveInitData(InitData initData);
}
