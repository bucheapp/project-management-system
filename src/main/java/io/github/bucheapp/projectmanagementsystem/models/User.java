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

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
@Entity
@Table(
	uniqueConstraints = {
		@UniqueConstraint(columnNames = {"provider", "provider_id"})
	}
)
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column
	private long id;
	
	@Column(unique=true)
	@NotNull
	@Setter
	private String displayId;
	
	@Column
	@NotBlank
	@Setter
	private String name;

	@Column(unique=true)
	@Setter
	private String email;
	
	@Column
	@Setter
	private String iconUrl;

	@ManyToMany(fetch = FetchType.EAGER)
	@Setter
	private Set<Role> roles;
	
	@ManyToMany(fetch = FetchType.EAGER)
	@Setter
	private Set<Permission> permissions;
	
	@Column
	@NotNull
	@Enumerated(EnumType.STRING)
	@Setter
	private Provider provider;

	@Column
	@NotNull
	@Setter
	private String providerId;

	@Column
	@NotNull
	@Enumerated(EnumType.STRING)
	@Setter
	private UserState state;

	@Column
	@NotNull
	@Setter
	private Instant createAt;

	@Column
	@Setter
	private Instant updatedAt;

	@Column
	@Setter
	private Instant deletedAt;

	public Set<Permission> getAllPermissions() {
		Set<Permission> allPermissions = new HashSet<>();

		Set<Permission> rolePermissions = roles.stream()
			.flatMap(role -> role.getPermissions().stream())
			.collect(Collectors.toSet());
		
		allPermissions.addAll(rolePermissions);
		allPermissions.addAll(permissions);
		
		return permissions;
	}
}
