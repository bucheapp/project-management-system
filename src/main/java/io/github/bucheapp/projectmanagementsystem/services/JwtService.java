package io.github.bucheapp.projectmanagementsystem.services;

import java.io.IOException;
import java.util.List;

public interface JwtService {
	String generateAccessToken(long id,String displayId,List<String> permissions) throws IOException;
	String generateRefreshToken();
	boolean isTokenValid(String token) throws IOException;
	long extractUserId(String token) throws IOException;
	String extractUserDisplayId(String token) throws IOException;
	List<String> extractPermissions(String token) throws IOException;
}