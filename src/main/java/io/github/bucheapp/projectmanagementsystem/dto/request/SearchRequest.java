package io.github.bucheapp.projectmanagementsystem.dto.request;

import org.springframework.data.domain.Sort;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SearchRequest {
	private int page;
	private int size;
	private String sortBy;
	private Sort.Direction direction;
}
