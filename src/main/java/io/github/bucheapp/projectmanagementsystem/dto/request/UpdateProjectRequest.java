package io.github.bucheapp.projectmanagementsystem.dto.request;

import java.time.Instant;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateProjectRequest {
	String title;
	String description;
	Instant startDate;
	Instant endDate;
	boolean isArchive;
}
