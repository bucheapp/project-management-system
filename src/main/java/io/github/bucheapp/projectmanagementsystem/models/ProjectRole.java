package io.github.bucheapp.projectmanagementsystem.models;

import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.validation.constraints.NotBlank;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
public class ProjectRole {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column
	private long id;

	@Column(unique=true)
	@NotBlank
	private String name;
	
	@ManyToMany(fetch = FetchType.EAGER)
	private Set<ProjectPermission> projectPermissions;
	
	public ProjectRole(String name) {
		this.name = name;
	}
}
