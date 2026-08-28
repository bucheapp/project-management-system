package io.github.bucheapp.projectmanagementsystem.models;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToOne;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@Entity
public class Member {
	@OneToOne(cascade = CascadeType.REMOVE)
	private User user;
	
	@ManyToMany(mappedBy = "members")
	 private Set<Project> projects = new HashSet<>();
}
