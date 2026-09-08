package io.github.bucheapp.projectmanagementsystem.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SearchEventRequest {
	int year;
	int month;
}
