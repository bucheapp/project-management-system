package io.github.bucheapp.projectmanagementsystem.dto.request;

import java.time.Instant;

import lombok.Data;

@Data
public class UpdateProjectRequest {
	String name;
	String description;
	Instant startDate;
	Instant endDate;
}
