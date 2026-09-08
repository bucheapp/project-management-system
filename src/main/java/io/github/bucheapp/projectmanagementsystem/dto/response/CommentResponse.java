package io.github.bucheapp.projectmanagementsystem.dto.response;

import java.time.Instant;
import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.models.Comment;
import io.github.bucheapp.projectmanagementsystem.models.CommentLocation;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CommentResponse {
	private String displayId;
	private String locationDisplayId;
	private CommentLocation location;
	private MemberResponse creator;
	private MemberResponse targetMember;
	private String content;
	Set<String> filePaths;
	private Instant createdAt;
	private Instant updatedAt;
	
	public CommentResponse(Comment comment) {
		this.displayId = comment.getDisplayId();
		this.location = comment.getLocation();
		if(comment.getTargetMember() != null) {
			this.targetMember = new MemberResponse(comment.getTargetMember());
		}
		this.content = comment.getContent();
		this.filePaths = comment.getFilePaths();
		this.createdAt = comment.getCreatedAt();
		this.updatedAt = comment.getUpdatedAt();
		this.creator = new MemberResponse(comment.getCreator());
	}
}
