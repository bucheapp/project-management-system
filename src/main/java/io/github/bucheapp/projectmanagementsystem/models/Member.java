package io.github.bucheapp.projectmanagementsystem.models;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "members")
public class Member {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column
	private long id;
	
	@Column(unique=true,length = 36)
	@NotNull
	@Pattern(regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$")
	@Size(max = 36)
	private String displayId;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id")
	public User user;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "project_id")
	private Project project;
	
	@ManyToMany(fetch = FetchType.EAGER)
	Set<ProjectRole> projectRoles = new HashSet<>();
	
	
	@ManyToMany(fetch = FetchType.EAGER)
	Set<ProjectPermission> projectPermissions = new HashSet<>();
	
	@Column
	@NotNull
	MemberState state;
	
	@Column
	@NotNull
	private Instant createdAt;

	@Column
	private Instant updatedAt;

	@Column
	private Instant deletedAt;
	
	public Set<ProjectPermission> getAllProjectPermissions() {
		Set<ProjectPermission> allPermissions = new HashSet<>();

		Set<ProjectPermission> rolePermissions = projectRoles.stream()
			.flatMap(role -> role.getProjectPermissions().stream())
			.collect(Collectors.toSet());

		allPermissions.addAll(rolePermissions);
		allPermissions.addAll(projectPermissions);

		return allPermissions;
	}
}