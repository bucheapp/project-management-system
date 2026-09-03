package io.github.bucheapp.projectmanagementsystem.dto.request;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProjectRequest {
	String title;
	String description;
	Instant startDate;
	Instant endDate;
}
