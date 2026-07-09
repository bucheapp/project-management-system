package io.github.bucheapp.projectmanagementsystem.services;

import java.io.IOException;

public interface SecretKeyService {
	public String getOrCreate() throws IOException;
}
