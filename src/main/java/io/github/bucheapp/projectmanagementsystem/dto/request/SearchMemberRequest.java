package io.github.bucheapp.projectmanagementsystem.dto.request;

import org.springframework.data.domain.Sort;

import io.github.bucheapp.projectmanagementsystem.models.MemberState;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SearchMemberRequest {
	private int page;
	private int size;
	private String sortBy;
	private Sort.Direction direction;
	private MemberState state;
}
