package io.github.bucheapp.projectmanagementsystem.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;
import io.github.bucheapp.projectmanagementsystem.services.JwtService;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
	@Autowired
	private JwtService jwtService;
	
	@Autowired
	UserRepository userRepository;
	
	public void onAuthenticationSuccess(
			HttpServletRequest request,
			HttpServletResponse response,
			Authentication authentication
			) throws IOException {
		
		OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
		String provider = ((OAuth2AuthenticationToken) authentication).getAuthorizedClientRegistrationId();
		
		String email = oAuth2User.getAttribute("email");
		
		User user = userRepository.findByEmail(email)
				.orElseGet(() -> {
					User newUser = new User();
					newUser.setEmail(email);
					return userRepository.save(newUser);
				});
	}
}
