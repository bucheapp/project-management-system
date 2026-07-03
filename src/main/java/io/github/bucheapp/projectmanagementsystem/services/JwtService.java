package io.github.bucheapp.projectmanagementsystem.services;

public interface JwtService {
    String generateAccessToken();
    String generateRefreshToken();
    boolean isTokenValid(String token);
    long extractUserId(String token);
    String extractUserDisplayId(String token);
}