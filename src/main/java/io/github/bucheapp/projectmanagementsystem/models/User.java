package io.github.bucheapp.projectmanagementsystem.models;

import java.time.Instant;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column
	private long Id;
	
	@Column
	@NotNull
	private String displayId;
	
	@Column
	@Email
	private String email;
	
	@Column
	@NotBlank
	private String name;
	
	@Column
	private String iconUrl;

	@ManyToMany(fetch = FetchType.EAGER)
	private Set<Role> roles;
	
	@ManyToMany(fetch = FetchType.EAGER)
	private Set<Permission> permissions;
	
	@Column
	@NotNull
	private Provider provider;

	@Column
	@NotNull
	private Instant createAt;

	@Column
	private Instant updatedAt;

	@Column
	private Instant deletedAt;
}
