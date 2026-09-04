package io.github.bucheapp.projectmanagementsystem.dto.request;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DocumentRequest {
	MultipartFile documentFile;
}
