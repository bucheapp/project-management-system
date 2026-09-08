package io.github.bucheapp.projectmanagementsystem.dto.request;

import org.springframework.data.domain.Sort;

import io.github.bucheapp.projectmanagementsystem.models.CommentLocation;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SearchCommentRequest {
	private String locationDisplayId;
	private CommentLocation location;
	private int page;
	private int size;
	private String sortBy;
	private Sort.Direction direction;
}
