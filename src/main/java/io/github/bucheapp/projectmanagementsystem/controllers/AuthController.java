package io.github.bucheapp.projectmanagementsystem.controllers;

import java.time.Instant;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.bucheapp.projectmanagementsystem.dto.request.AuthRequest;
import io.github.bucheapp.projectmanagementsystem.dto.response.LoginStatusResponse;
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
import io.github.bucheapp.projectmanagementsystem.models.RefreshToken;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.RefreshTokenRepository;
import io.github.bucheapp.projectmanagementsystem.security.CustomUserDetails;
import io.github.bucheapp.projectmanagementsystem.services.JwtService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	final AuthenticationManager authenticationManager;
	final JwtService jwtService;
	final RefreshTokenRepository refreshTokenRepository;
	
	public AuthController(
			AuthenticationManager authenticationManager,
			JwtService jwtService,
			RefreshTokenRepository refreshTokenRepository
			) {
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
		this.refreshTokenRepository = refreshTokenRepository;
	}

	@GetMapping("status")
	public ResponseEntity<LoginStatusResponse> isLogin(@CookieValue(required = false) String refreshToken) {
		if (refreshToken == null) {
			return ResponseEntity.ok(new LoginStatusResponse(false));
		}

		RefreshToken refreshTokenEntity = refreshTokenRepository
				.findByToken(refreshToken)
				.orElseThrow(() -> new ApiException(
						HttpStatus.UNAUTHORIZED,
						ErrorCode.REFRESH_TOKEN_NOT_FOUND,
						"Refresh token not found"
				));

		if (refreshTokenEntity.isRevoked()) {
			return ResponseEntity.ok(new LoginStatusResponse(false));
		}

		if (refreshTokenEntity.getExpiryDate().isBefore(Instant.now())) {
			return ResponseEntity.ok(new LoginStatusResponse(false));
		}

		return ResponseEntity.ok(new LoginStatusResponse(true));
	}

	
	@PostMapping("login")
	public void login(
			@RequestBody AuthRequest authRequest,
			HttpServletResponse response
			) {
		Authentication authentication =
				authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(
						authRequest.getDisplayName(),
						authRequest.getPassword()
					)
				);

		CustomUserDetails userDetails =
				(CustomUserDetails) authentication.getPrincipal();

		User user = userDetails.getUser();

		String refreshTokenText =
				jwtService.generateRefreshToken();

		RefreshToken refreshToken = new RefreshToken();

		refreshToken.setToken(refreshTokenText);
		refreshToken.setExpiryDate(
			Instant.now().plusSeconds(60 * 60 * 24 * 7)
		);
		refreshToken.setUser(user);

		refreshTokenRepository.save(refreshToken);

		Cookie refreshCookie =
				new Cookie("refreshToken", refreshTokenText);

		refreshCookie.setHttpOnly(true);
		refreshCookie.setSecure(false);
		refreshCookie.setPath("/");
		refreshCookie.setMaxAge(60 * 60 * 24 * 7);

		response.addCookie(refreshCookie);
	}
	
	@PostMapping("logout")
	public void logout(
			HttpServletRequest request,
			HttpServletResponse response) {

		Cookie[] cookies = request.getCookies();

		if (cookies != null) {
			for (Cookie cookie : cookies) {
				if ("refreshToken".equals(cookie.getName())) {
					refreshTokenRepository.deleteByToken(cookie.getValue());
					break;
				}
			}
		}

		Cookie refreshCookie = new Cookie("refreshToken", null);
		refreshCookie.setHttpOnly(true);
		refreshCookie.setSecure(false);
		refreshCookie.setPath("/");
		refreshCookie.setMaxAge(0);

		response.addCookie(refreshCookie);
	}
}
