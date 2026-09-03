package io.github.bucheapp.projectmanagementsystem.services;

import java.io.IOException;
import java.util.List;

public interface JwtService {
	public String generateAccessToken(long id,String displayId,List<String> permissions) throws IOException;
	public String generateRefreshToken();
	public boolean isTokenValid(String token) throws IOException;
	public long extractUserId(String token) throws IOException;
	public String extractUserDisplayId(String token) throws IOException;
	public List<String> extractPermissions(String token) throws IOException;
}