package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.UUID;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.data.InitData;
import io.github.bucheapp.projectmanagementsystem.models.Provider;
import io.github.bucheapp.projectmanagementsystem.models.Role;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.models.UserState;
import io.github.bucheapp.projectmanagementsystem.repositories.RoleRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;
import io.github.bucheapp.projectmanagementsystem.security.CustomOAuth2User;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {
	final UserRepository userRepository;

	final RoleRepository roleRepository;
	
	final FileService fileService;
	
	final DisplayNameService displayNameService;

	public CustomOAuth2UserService(RoleRepository roleRepository, UserRepository userRepository,FileService fileService,DisplayNameService displayNameService) {
		this.roleRepository = roleRepository;
		this.userRepository = userRepository;
		this.fileService = fileService;
		this.displayNameService = displayNameService;
	}

	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
		OAuth2User oAuth2User = super.loadUser(userRequest);

		String provider = userRequest.getClientRegistration().getRegistrationId();

		User user = null;

		if ("github".equals(provider)) {
			Object id = oAuth2User.getAttribute("id");
			String providerId = id != null ? id.toString() : null;
			String name = oAuth2User.getAttribute("name");
			String email = oAuth2User.getAttribute("email");
			String avatarUrl = oAuth2User.getAttribute("avatar_url");
			
			if (providerId == null) {
				throw new OAuth2AuthenticationException(new OAuth2Error("invalid_user_info"),"GitHub user ID is missing");
			}

			user = userRepository.findByProviderAndProviderId(Provider.GITHUB,providerId)
					.orElse(null);
			
			if (user == null) {
				User newUser = new User();
				newUser.setCreatedAt(Instant.now());
				newUser.setName(name);
				newUser.setEmail(email);
				newUser.setIconUrl(avatarUrl);
				newUser.setState(UserState.ACTIVE);
				newUser.setDisplayId(UUID.randomUUID().toString());
				newUser.setDisplayName(displayNameService.generate(name));
				
				InitData initData = fileService.loadInitData();
				
				if(initData == null || (initData != null && !initData.isInitialization())) {
					if(initData == null) {
						initData = new InitData();
					}
					
					Role superAdminRole = roleRepository.findByName("SUPER_ADMIN").orElseThrow();
					
					newUser.getRoles().add(superAdminRole);
					
					initData.setInitialization(true);
					fileService.saveInitData(initData);
				}

				Role userRole = roleRepository.findByName("USER")
				.orElseThrow();

				newUser.getRoles().add(userRole);
				
				newUser.setProvider(Provider.GITHUB);
				newUser.setProviderId(providerId);

				user = userRepository.save(newUser);
			}
		}
		
		if(user.getState() != UserState.ACTIVE || user.getDeletedAt() != null) {
			throw new OAuth2AuthenticationException(
					new OAuth2Error("account_unavailable"),
					"Account is not available"
				);
		}

		return new CustomOAuth2User(
			user,
			oAuth2User.getAttributes()
		);
	}
}
