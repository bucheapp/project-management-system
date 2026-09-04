package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Comment;

public class CommentResponses {
	Set<CommentResponse> comments;
	
	public CommentResponses(Set<Comment> comments) {
		for(Comment comment : comments) {
			this.comments.add(new CommentResponse(comment));
		}
	}
}
