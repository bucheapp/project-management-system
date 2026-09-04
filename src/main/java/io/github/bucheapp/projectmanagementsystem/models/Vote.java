package io.github.bucheapp.projectmanagementsystem.models;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "votes")
public class Vote {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column
	private long id;
	
	@Column(unique=true)
	@NotNull
	private String displayId;
	
	@Column
	private CommentLocation location;
	
	@Column
	@NotBlank
	private String title;
	
	@Column
	@NotBlank
	private String content;
	
	@Column
	@NotNull
	private Instant createdAt;

	@Column
	private Instant updatedAt;

	@Column
	private Instant deletedAt;
}
