package io.github.bucheapp.projectmanagementsystem.models;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "project_roles")
public class ProjectRole {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column
	private long id;

	@Column(unique=true,length = 50)
	@NotBlank
	private String name;
	
	@ManyToMany(fetch = FetchType.EAGER)
	private Set<ProjectPermission> projectPermissions = new HashSet<>();
	
	public ProjectRole(String name) {
		this.name = name;
	}
}
