package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.time.Instant;
import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Comment;
import io.github.bucheapp.projectmanagementsystem.models.CommentLocation;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CommentResponse {
	private String displayId;
	private CommentLocation location;
	private Member targetMember;
	private String content;
	Set<String> paths;
	private Instant createdAt;
	private Instant updatedAt;
	private Instant deletedAt;
	
	public CommentResponse(Comment comment) {
		this.displayId = comment.getDisplayId();
		this.location = comment.getLocation();
		this.targetMember = comment.getTargetMember();
		this.content = comment.getContent();
		this.paths = comment.getPaths();
		this.createdAt = comment.getCreatedAt();
		this.updatedAt = comment.getUpdatedAt();
		this.deletedAt = comment.getDeletedAt();
	}
}
