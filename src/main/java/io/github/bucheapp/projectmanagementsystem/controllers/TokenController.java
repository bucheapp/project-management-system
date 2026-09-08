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
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
import io.github.bucheapp.projectmanagementsystem.models.RefreshToken;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.RefreshTokenRepository;
import io.github.bucheapp.projectmanagementsystem.services.JwtService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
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
									.orElseThrow(
											() -> new ApiException(HttpStatus.NOT_FOUND,ErrorCode.REFRESH_TOKEN_NOT_FOUND, "RefreshToken not found")
											);
		
		if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
			throw new ApiException(
					HttpStatus.UNAUTHORIZED,
					ErrorCode.REFRESH_TOKEN_NOT_FOUND,
					"Refresh token has expired."
				);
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
			log.error("Failed to generate access token.", e);

			throw new ApiException(
				HttpStatus.INTERNAL_SERVER_ERROR,
				ErrorCode.ACCESS_TOKEN_GENERATION_FAILED,
				"Failed to generate access token."
			);
		}
		
		AccessTokenResponse accessTokenResponse = new AccessTokenResponse();
		accessTokenResponse.setToken(accessToken);
		
		return ResponseEntity.ok(accessTokenResponse);
	}
}
