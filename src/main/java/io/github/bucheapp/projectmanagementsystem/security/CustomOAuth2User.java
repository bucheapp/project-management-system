package io.github.bucheapp.projectmanagementsystem.security;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import io.github.bucheapp.projectmanagementsystem.models.User;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomOAuth2User implements OAuth2User {
	private User user;
	private Map<String, Object> attributes;

	public CustomOAuth2User(User user, Map<String, Object> attributes) {
		this.user = user;
		this.attributes = attributes;
	}

	@Override
	public Map<String, Object> getAttributes() {
		return attributes;
	}
    
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		List<GrantedAuthority> authorities = new ArrayList<>();

		authorities.addAll(
			user.getAllPermissions().stream()
			.map(permission -> new SimpleGrantedAuthority(permission.getName()))
			.toList()
		);
		
		return authorities;
	}

	@Override
	public String getName() {
        return String.valueOf(user.getId());
	}
}