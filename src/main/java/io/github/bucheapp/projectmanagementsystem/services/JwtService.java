package io.github.bucheapp.projectmanagementsystem.services;

import java.util.List;

public interface JwtService {
	String generateAccessToken(long id,List<String> permissions);
	String generateRefreshToken();
	boolean isTokenValid(String token);
	long extractUserId(String token);
	List<String> extractPermissions(String token);
	String extractUserDisplayId(String token);
}