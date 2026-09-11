package io.github.bucheapp.projectmanagementsystem.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateUserRequest {
	@Pattern(regexp = "^[\\p{L}]+$", message = "USER_NAME_INVALID")
	@Size(min = 1, max = 39, message = "USER_NAME_INVALID")
	@NotBlank(message = "USER_NAME_INVALID")
	private String name;
	
	@NotBlank(message = "DISPLAY_NAME_REQUIRED")
	@Size(min = 1, max = 50, message = "DISPLAY_NAME_INVALID")
	@Pattern(regexp = "^[a-zA-Z0-9-]+$", message = "DISPLAY_NAME_INVALID")
	private String displayName;
	private MultipartFile iconFile;
}