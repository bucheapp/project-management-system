package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.HashSet;
import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Comment;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CommentResponses {
	Set<CommentResponse> comments = new HashSet<>();
	
	public CommentResponses(Set<Comment> comments) {
		for(Comment comment : comments) {
			this.comments.add(new CommentResponse(comment));
		}
	}
}
