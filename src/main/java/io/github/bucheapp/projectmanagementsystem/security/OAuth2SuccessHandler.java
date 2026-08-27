package io.github.bucheapp.projectmanagementsystem.security;

import java.io.IOException;
import java.time.Instant;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import io.github.bucheapp.projectmanagementsystem.models.RefreshToken;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;
import io.github.bucheapp.projectmanagementsystem.services.JwtService;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
	private final JwtService jwtService;
	
	final UserRepository userRepository;

	OAuth2SuccessHandler(UserRepository userRepository, JwtService jwtService) {
		this.userRepository = userRepository;
		this.jwtService = jwtService;
	}
	
	public void onAuthenticationSuccess(
			HttpServletRequest request,
			HttpServletResponse response,
			Authentication authentication
			) throws IOException {
		
		CustomOAuth2User principal = (CustomOAuth2User) authentication.getPrincipal();
		User user = principal.getUser();
		
		String refreshTokenText = jwtService.generateRefreshToken();
		String accessTokenText = jwtService.generateAccessToken(user.getId(),
			user.getDisplayId(),
			user.getAllPermissions().stream()
			.map(permission -> permission.getName())
			.toList()
		);

		RefreshToken refreshToken = new RefreshToken();
		refreshToken.setToken(refreshTokenText);
		refreshToken.setExpiryDate(Instant.now().plusMillis(60 * 60 * 24 * 7 * 1000));

		Cookie refreshCookie = new Cookie("refreshToken", refreshTokenText);
		refreshCookie.setHttpOnly(true);
		// TODO : Https化にした時はtrueにする
		refreshCookie.setSecure(false);
		refreshCookie.setPath("/");
		refreshCookie.setMaxAge(60 * 60 * 24 * 7);

		response.addCookie(refreshCookie);


		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		response.getWriter().write(
			"{\"accessToken\":" + accessTokenText + "}"
		);

		// TODO : フロントにログイン成功のリダイレクトを行う
		getRedirectStrategy().sendRedirect(request, response, "");
	}
}
