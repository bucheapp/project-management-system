package io.github.bucheapp.projectmanagementsystem.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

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
	@NotBlank
	private String name;
	
	@Column
	private String iconUrl;
	
	public User () {}
}
