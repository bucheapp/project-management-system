package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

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

	public CustomOAuth2UserService(RoleRepository roleRepository, UserRepository userRepository) {
		this.roleRepository = roleRepository;
		this.userRepository = userRepository;
	}

	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
		OAuth2User oAuth2User = super.loadUser(userRequest);

		String provider = userRequest.getClientRegistration().getRegistrationId();

		User user = null;

		if ("github".equals(provider)) {
			String providerId = String.valueOf(oAuth2User.getAttribute("id"));
			String name = oAuth2User.getAttribute("name");
			String email = oAuth2User.getAttribute("email");
			String avatarUrl = oAuth2User.getAttribute("avatar_url");

			user = userRepository.findByProviderAndUserStateAndProviderIdAndDeletedAtIsNull(Provider.GITHUB,providerId,UserState.ACTIVE)
					.orElseGet(() -> {
						User newUser = new User();
						newUser.setCreateAt(Instant.now());
						newUser.setName(name);
						newUser.setEmail(email);
						newUser.setIconUrl(avatarUrl);
						newUser.setState(UserState.ACTIVE);

						// TODO: displayIdを生成するサービスを作成
						newUser.setDisplayId(UUID.randomUUID().toString());

						Role userRole = roleRepository.findByName("ROLE_USER")
						.orElseThrow();

						Set<Role> roles = new HashSet<Role>();
						roles.add(userRole);

						newUser.setRoles(roles);

						return userRepository.save(newUser);
					});
		}

		return new CustomOAuth2User(
			user,
			oAuth2User.getAttributes()
		);
	}
}
