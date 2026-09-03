package io.github.bucheapp.projectmanagementsystem.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
public class ProjecRole {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column
	private long id;
}
