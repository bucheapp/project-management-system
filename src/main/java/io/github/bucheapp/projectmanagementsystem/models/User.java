package io.github.bucheapp.projectmanagementsystem.models;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(
	name = "users",
	uniqueConstraints = {
		@UniqueConstraint(columnNames = {"provider", "provider_id"})
	}
)
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column
	private long id;
	
	@Column
	@NotBlank
	private String name;
	
	@Column(unique=true)
	@NotBlank
	private String displayName;
	
	@Column(unique=true)
	@NotNull
	private String displayId;

	@Column(unique=true)
	private String email;
	
	@Column
	private String iconUrl;

	@ManyToMany(fetch = FetchType.EAGER)
	private Set<Role> roles = new HashSet<>();
	
	@ManyToMany(fetch = FetchType.EAGER)
	private Set<Permission> permissions = new HashSet<>();
	
	@Column
	@NotNull
	@Enumerated(EnumType.STRING)
	private Provider provider;

	@Column
	@NotNull
	private String providerId;
	
	@Column
	private String password;

	@Column
	@NotNull
	@Enumerated(EnumType.STRING)
	private UserState state;

	@Column
	@NotNull
	private Instant createdAt;

	@Column
	private Instant updatedAt;

	@Column
	private Instant deletedAt;

	public Set<Permission> getAllPermissions() {
		Set<Permission> allPermissions = new HashSet<>();

		Set<Permission> rolePermissions = roles.stream()
			.flatMap(role -> role.getPermissions().stream())
			.collect(Collectors.toSet());
		
		allPermissions.addAll(rolePermissions);
		allPermissions.addAll(permissions);
		
		return allPermissions;
	}
}
