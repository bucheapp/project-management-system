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
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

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
	
	@Column(length = 39)
	@Pattern(regexp = "^[\\p{L}]+$")
	@Size(min = 1, max = 39)
	@NotBlank
	private String name;
	
	@Column(unique=true,length = 39)
	@NotBlank
	@Size(min = 1, max = 50)
	@Pattern(regexp = "^[a-zA-Z0-9-]+$")
	private String displayName;
	
	@Column(unique=true,length = 36)
	@NotNull
	@Pattern(regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$")
	@Size(max = 36)
	private String displayId;

	@Column(unique=true,length = 254)
	@Email
	@Size(max = 254)
	private String email;
	
	@Column(length = 50)
	@Pattern(regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}$")
	@Size(max = 50)
	private String iconUrl;

	@ManyToMany(fetch = FetchType.EAGER)
	private Set<Role> roles = new HashSet<>();
	
	@ManyToMany(fetch = FetchType.EAGER)
	private Set<Permission> permissions = new HashSet<>();
	
	@Column
	@NotNull
	@Enumerated(EnumType.STRING)
	private Provider provider;

	@Column(length = 50)
	@NotNull
	private String providerId;
	
	@Column(length = 30)
	@Pattern(regexp = "^[a-zA-Z0-9_]+$")
	@Size(min = 1,max = 30)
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
