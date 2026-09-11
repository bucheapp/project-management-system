package io.github.bucheapp.projectmanagementsystem.models;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "events")
public class Event {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column
	private long id;
	
	@Column(unique=true,length = 36)
	@NotNull
	@Pattern(regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$")
	@Size(max = 36)
	private String displayId;

	@Column(length = 39)
	@Pattern(regexp = "^[\\p{L}]+$")
	@Size(min = 1, max = 39)
	@NotBlank
	private String title;
	
	@Column(length = 1000)
	@Size(min = 1,max = 1000)
	private String content;
	
	@ManyToOne
	@JoinColumn(name = "creator_id", nullable = false)
	private Member creator;
	
	@Column
	@NotNull
	@Enumerated(EnumType.STRING)
	private EventProgress progress;
	
	@Column
	@NotNull
	@Enumerated(EnumType.STRING)
	private EventType type;
	
	@Column
	@NotNull
	@Enumerated(EnumType.STRING)
	private EventPriority priority;
	
	@Column
	@NotNull
	private Instant startDate;
	
	@Column
	@NotNull
	private Instant endDate;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "project_id", nullable = false)
	private Project project;
	
	@Column
	@NotNull
	private Instant createdAt;
	
	@Column
	private Instant archivedAt;

	@Column
	private Instant updatedAt;

	@Column
	private Instant deletedAt;
}
