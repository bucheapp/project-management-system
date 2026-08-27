package io.github.bucheapp.projectmanagementsystem.models;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
@Entity
public class Project {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column
	private long Id;

	@Column(unique=true)
	@NotNull
	private String name;
	
	@Column
	private String description;
	
	@Column
	@NotNull
	private Member creator;
	
	@Column
	private Member owner;
	
	@Column
	private Instant startDate;
	
	@Column
	private Instant endDate;
	
	@Column
	@NotNull
	@Setter
	private Instant createdAt;

	@Column
	@Setter
	private Instant updatedAt;

	@Column
	@Setter
	private Instant deletedAt;
}
