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
@Table(name = "projects")
public class Project {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column
	private long id;
	
	@Column(unique=true)
	@NotNull
	private String displayId;

	@Column(unique=true)
	@NotBlank
	private String title;
	
	@Column
	private String description;
	
	@ManyToOne
	@JoinColumn(name = "creator_id", nullable = false)
	private Member creator;
	
	@ManyToOne
	@JoinColumn(name = "owner_id", nullable = false)
	private Member owner;
	
	@Column
	@NotNull
	private Instant startDate;
	
	@Column
	private Instant endDate;
	
	@Column
	@NotNull
	private Instant createdAt;

	@Column
	private Instant updatedAt;

	@Column
	private Instant deletedAt;
}
