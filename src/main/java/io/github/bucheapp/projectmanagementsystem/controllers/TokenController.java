package io.github.bucheapp.projectmanagementsystem.controllers;

import java.io.IOException;
import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.bucheapp.projectmanagementsystem.dto.response.AccessTokenResponse;
import io.github.bucheapp.projectmanagementsystem.models.RefreshToken;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.RefreshTokenRepository;
import io.github.bucheapp.projectmanagementsystem.services.JwtService;

@RestController
@RequestMapping("/api/auth")
public class TokenController {
	final JwtService jwtService;
	
	final RefreshTokenRepository refreshTokenRepository;

	TokenController(RefreshTokenRepository refreshTokenRepository, JwtService jwtService) {
		this.refreshTokenRepository = refreshTokenRepository;
		this.jwtService = jwtService;
	}
	
	@PostMapping("/refresh")
	public ResponseEntity<AccessTokenResponse> refreshToken(@CookieValue(name = "refreshToken", required = false) String refreshTokenText) {
		if (refreshTokenText == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		
		RefreshToken refreshToken = refreshTokenRepository
									.findByToken(refreshTokenText)
									.orElseThrow();
		
		if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		
		User user = refreshToken.getUser();
		
		String accessToken = null;
		
		try {
			accessToken = jwtService.generateAccessToken(
					user.getId(),
					user.getDisplayId(),
					user.getAllPermissions().stream()
					.map(permission -> permission.getName())
					.toList()
					);
		} catch (IOException e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
		
		AccessTokenResponse accessTokenResponse = new AccessTokenResponse();
		accessTokenResponse.setToken(accessToken);
		
		return ResponseEntity.ok(accessTokenResponse);
	}
}
