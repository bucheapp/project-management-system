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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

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
	
	@Column(unique=true,length = 36)
	@NotNull
	@Pattern(regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$")
	@Size(max = 36)
	private String displayId;
	
	@Column(unique=true,length = 36)
	@NotNull
	@Pattern(regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$")
	@Size(max = 36)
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
	
	@Column(length = 1000)
	@Size(min = 1,max = 1000)
	@NotNull
	private String content;
	
	@Column
	Set<String> filePaths = new HashSet<>();
	
	@Column
	@NotNull
	private Instant createdAt;

	@Column
	private Instant updatedAt;

	@Column
	private Instant deletedAt;
}
