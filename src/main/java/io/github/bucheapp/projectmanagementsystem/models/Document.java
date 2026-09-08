package io.github.bucheapp.projectmanagementsystem.models;

import java.time.Instant;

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
@Table(name = "documents")
public class Document {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column
	private long id;
	
	@Column(unique=true)
	@NotBlank
	private String url;
	
	@Column
	@NotBlank
	private String filename;
	
	@ManyToOne
	@JoinColumn(name = "creator_id", nullable = false)
	private Member creator;
	
	@ManyToOne
	@NotNull
	Project project;
	
	@Column
	@NotNull
	private Instant createdAt;
	
	@Column
	private Instant deletedAt;
}
