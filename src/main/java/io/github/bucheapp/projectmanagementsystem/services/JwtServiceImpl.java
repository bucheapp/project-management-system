package io.github.bucheapp.projectmanagementsystem.services;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtServiceImpl implements JwtService {
	private final SecretKeyService secretKeyService;

	public JwtServiceImpl(SecretKeyService secretKeyService) {
		this.secretKeyService = secretKeyService;
	}

	@Override
	public String generateAccessToken(long id,String displayId, List<String> permissions) throws IOException {
		String secretKey = secretKeyService.getOrCreate();
		long now = System.currentTimeMillis();

		return Jwts.builder()
		.claim("id", id)
		.claim("displayId",displayId)
		.claim("permissions", permissions)
		.issuedAt(new Date(now))
		.expiration(new Date(now + 60 * 60 * 1000))
		.signWith(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8)))
		.compact();
	}

	@Override
	public String generateRefreshToken() {
		UUID uuid = UUID.randomUUID();
		return uuid.toString();
	}

	@Override
	public boolean isTokenValid(String token) throws IOException {
		try {
			String secretKey = secretKeyService.getOrCreate();

			SecretKey key = Keys.hmacShaKeyFor(
				secretKey.getBytes(StandardCharsets.UTF_8)
			);

			Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token);

			return true;
		} catch (JwtException | IllegalArgumentException e) {
			return false;
		}
	}

	@Override
	public long extractUserId(String token) throws IOException {
		return extractClaims(token).get("id", Long.class);
	}

	@Override
	public String extractUserDisplayId(String token) throws IOException {
		return extractClaims(token).get("displayId", String.class);
	}

	@Override
	@SuppressWarnings("unchecked")
	public List<String> extractPermissions(String token) throws IOException {
		return extractClaims(token).get("permissions", List.class);
	}

	private Claims extractClaims(String token) throws IOException {
		String secretKey = secretKeyService.getOrCreate();

		SecretKey key = Keys.hmacShaKeyFor(
			secretKey.getBytes(StandardCharsets.UTF_8)
		);

		return Jwts.parser()
			.verifyWith(key)
			.build()
			.parseSignedClaims(token)
			.getPayload();
	}

}
