package io.github.bucheapp.projectmanagementsystem.dto.request;

import java.time.Instant;

import io.github.bucheapp.projectmanagementsystem.models.EventPriority;
import io.github.bucheapp.projectmanagementsystem.models.EventProgress;
import io.github.bucheapp.projectmanagementsystem.models.EventType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEventRequest {
	private String title;
	private String description;
	private EventProgress progress;
	private EventType type;
	private EventPriority priority;
	private Instant startDate;
	private Instant endDate;
}
