package io.github.bucheapp.projectmanagementsystem.security;

import java.io.IOException;
import java.time.Instant;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import io.github.bucheapp.projectmanagementsystem.models.RefreshToken;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.RefreshTokenRepository;
import io.github.bucheapp.projectmanagementsystem.services.JwtService;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
	final RefreshTokenRepository refreshTokenRepository;
	
	private final JwtService jwtService;
	
	@Value("${app.frontend.origin}")
	private String frontendOrigin;

	OAuth2SuccessHandler(JwtService jwtService, RefreshTokenRepository refreshTokenRepository) {
		this.jwtService = jwtService;
		this.refreshTokenRepository = refreshTokenRepository;
	}
	
	public void onAuthenticationSuccess(
			HttpServletRequest request,
			HttpServletResponse response,
			Authentication authentication
			) throws IOException {
		
		CustomOAuth2User principal = (CustomOAuth2User) authentication.getPrincipal();
		
		User user = principal.getUser();
		
		String refreshTokenText = jwtService.generateRefreshToken();

		RefreshToken refreshToken = new RefreshToken();
		refreshToken.setToken(refreshTokenText);
		refreshToken.setExpiryDate(Instant.now().plusMillis(60 * 60 * 24 * 7 * 1000));
		refreshToken.setUser(user);
		
		refreshTokenRepository.save(refreshToken);

		Cookie refreshCookie = new Cookie("refreshToken", refreshTokenText);
		refreshCookie.setHttpOnly(true);
		// TODO : Https化にした時はtrueにする
		refreshCookie.setSecure(false);
		refreshCookie.setPath("/");
		refreshCookie.setMaxAge(60 * 60 * 24 * 7);

		response.addCookie(refreshCookie);

		// TODO : フロントにログイン成功のリダイレクトを行う
		getRedirectStrategy().sendRedirect(request, response, 
				frontendOrigin + "/oauth/callback");
	}
}
