package io.github.bucheapp.projectmanagementsystem.dto.request;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import io.github.bucheapp.projectmanagementsystem.models.EventPriority;
import io.github.bucheapp.projectmanagementsystem.models.EventType;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateEventRequest {
	@NotBlank(message = "EVENT_TITLE_REQUIRED")
	@Pattern(
		regexp = "^[\\p{L}]+$",
		message = "EVENT_TITLE_INVALID"
	)
	@Size(
		min = 1,
		max = 39,
		message = "EVENT_TITLE_INVALID"
	)
	private String title;
	
	@Size(
			min = 1,
			max = 1000,
			message = "EVENT_CONTENT_INVALID"
		)
	private String content;
	
	@NotNull(message = "EVENT_TYPE_REQUIRED")
	private EventType type;
	
	@NotNull(message = "EVENT_PRIORITY_REQUIRED")
	private EventPriority priority;
	
	@NotNull(message = "EVENT_START_DATE_REQUIRED")
	private Instant startDate;
	
	@NotNull(message = "EVENT_END_DATE_REQUIRED")
	private Instant endDate;
}
