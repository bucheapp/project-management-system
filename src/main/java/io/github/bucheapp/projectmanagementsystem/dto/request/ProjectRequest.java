package io.github.bucheapp.projectmanagementsystem.dto.request;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProjectRequest {
	@NotBlank(message = "PROJECT_TITLE_REQUIRED")
	@Pattern(
		regexp = "^[\\p{L}]+$",
		message = "PROJECT_TITLE_INVALID"
	)
	@Size(
		min = 1,
		max = 39,
		message = "PROJECT_TITLE_INVALID"
	)
	private String title;
	
	@Size(
		max = 1000,
		message = "PROJECT_DESCRIPTION_INVALID"
	)
	private String description;
	
	@NotNull(message = "PROJECT_START_DATE_REQUIRED")
	private Instant startDate;
	
	private Instant endDate;
}
