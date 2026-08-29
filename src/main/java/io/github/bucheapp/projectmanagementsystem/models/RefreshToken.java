package io.github.bucheapp.projectmanagementsystem.models;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class RefreshToken {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column
	private long Id;

	@Column(unique = true)
	@NotNull
	private String token;
	
	@Column
	@NotNull
	@OneToOne
	private User user;

	@Column
	@NotNull
	private Instant expiryDate;

	@Column
	private boolean revoked = false;
}