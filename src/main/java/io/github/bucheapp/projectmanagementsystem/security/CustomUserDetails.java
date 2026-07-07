package io.github.bucheapp.projectmanagementsystem.security;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import io.github.bucheapp.projectmanagementsystem.models.User;

public class CustomUserDetails implements UserDetails {
	private final User user;
	
	public CustomUserDetails(User user) {
		this.user = user;
	}

	public User getUser() {
		return user;
	}

	public long getId() {
		return user.getId();
	}

	@Override
	public String getUsername() {
		return user.getDisplayId();
	}

	@Override
	public String getPassword() {
		// OAuthを使用するため、パスワードは使用しない。
		return "";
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
}