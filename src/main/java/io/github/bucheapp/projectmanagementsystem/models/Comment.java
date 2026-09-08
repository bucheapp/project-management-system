package io.github.bucheapp.projectmanagementsystem.models;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "comments")
public class Comment {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column
	private long id;
	
	@Column(unique=true)
	@NotNull
	private String displayId;
	
	@Column
	@NotNull
	private String locationDisplayId;
	
	@Column
	@NotNull
	private CommentLocation location;
	
	@NotNull
	@ManyToOne
	@JoinColumn(name = "creator_id")
	private Member creator;
	
	@ManyToOne
	@JoinColumn(name = "target_member_id")
	private Member targetMember;
	
	@Column
	@NotBlank
	private String content;
	
	@Column
	@NotNull
	Set<String> filePaths = new HashSet<>();
	
	@Column
	@NotNull
	private Instant createdAt;

	@Column
	private Instant updatedAt;

	@Column
	private Instant deletedAt;
}
