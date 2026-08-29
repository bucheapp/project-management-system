package io.github.bucheapp.projectmanagementsystem.models;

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

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
public class Member {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column
	private long Id;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id")
	public User user;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "project_id")
	private Project project;
	
	
	@ManyToMany(fetch = FetchType.EAGER)
	Set<ProjectRole> projectRoles;
	
	
	@ManyToMany(fetch = FetchType.EAGER)
	Set<ProjectPermission> projectPermissions;
	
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