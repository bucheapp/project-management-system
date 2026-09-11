package io.github.bucheapp.projectmanagementsystem.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AnnouncementRequest {
	@NotBlank(message = "ANNOUNCEMENT_TITLE_REQUIRED")
	@Pattern(
		regexp = "^[\\p{L}]+$",
		message = "ANNOUNCEMENT_TITLE_INVALID"
	)
	@Size(
		min = 1,
		max = 39,
		message = "ANNOUNCEMENT_TITLE_INVALID"
	)
	private String title;
	
	@NotNull(message = "ANNOUNCEMENT_CONTENT_REQUIRED")
	@Size(
		min = 1,
		max = 1000,
		message = "ANNOUNCEMENT_CONTENT_INVALID"
	)
	private String content;
}

