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
import jakarta.validation.constraints.Size;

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
	
	@Column(unique=true,length = 50)
	@NotBlank
	private String url;
	
	@Column(length = 100)
	@NotBlank
	@Size(min = 1,max = 30)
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
