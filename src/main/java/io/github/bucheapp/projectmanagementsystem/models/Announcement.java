package io.github.bucheapp.projectmanagementsystem.models;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
public class Announcement {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column
	private long id;
	
	@Column(unique=true)
	@NotNull
	private String displayId;
	
	@Column
	@NotBlank
	private String title;
	
	@Column
	@NotBlank
	private String content;
	
	@ManyToOne
	@NotNull
	Project project;
	
	@Column
	@NotNull
	private Member creator;
	
	@Column
	@NotNull
	private Instant createdAt;
	
	@Column
	private Instant updatedAt;
	
	@Column
	private Instant deletedAt;
}
