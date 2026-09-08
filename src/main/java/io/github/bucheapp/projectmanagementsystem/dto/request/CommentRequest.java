package io.github.bucheapp.projectmanagementsystem.dto.request;

import java.util.Set;

import org.springframework.web.multipart.MultipartFile;

import io.github.bucheapp.projectmanagementsystem.models.CommentLocation;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CommentRequest {
	private String locationDisplayId;
	private CommentLocation location;
	private Member targetMember;
	private String content;
	private Set<MultipartFile> commentFiles;
}
