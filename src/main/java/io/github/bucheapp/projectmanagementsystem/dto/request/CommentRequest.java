package io.github.bucheapp.projectmanagementsystem.dto.request;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.web.multipart.MultipartFile;

import io.github.bucheapp.projectmanagementsystem.models.CommentLocation;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CommentRequest {
	@NotBlank(message = "COMMENT_LOCATION_DISPLAY_ID_REQUIRED")
	@Pattern(
		regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$",
		message = "COMMENT_LOCATION_DISPLAY_ID_INVALID"
	)
	@Size(
		max = 36,
		message = "COMMENT_LOCATION_DISPLAY_ID_INVALID"
	)
	private String locationDisplayId;
	
	@NotNull(message = "COMMENT_LOCATION_REQUIRED")
	private CommentLocation location;
	
	private Member targetMember;
	
	@NotBlank(message = "COMMENT_CONTENT_REQUIRED")
	@Size(
		min = 1,
		max = 1000,
		message = "COMMENT_CONTENT_INVALID"
	)
	private String content;
	
	private Set<MultipartFile> commentFiles;
}
