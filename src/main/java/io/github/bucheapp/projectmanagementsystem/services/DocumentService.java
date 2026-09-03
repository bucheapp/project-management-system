package io.github.bucheapp.projectmanagementsystem.services;

import java.util.Set;

public interface DocumentService {
	public Set<String> getAll(String projectDisplayId);
	public String create(long userId,String projectDisplayId);
	public void delete(long userId,String projectDisplayId);
}
