package io.github.bucheapp.projectmanagementsystem.services;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.models.UserState;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;
import io.github.bucheapp.projectmanagementsystem.security.CustomUserDetails;

@Service
public class CustomUserDetailsService implements UserDetailsService {
	private final UserRepository userRepository;

	public CustomUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}
	
	public UserDetails loadUserById(long id) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new UsernameNotFoundException("User not found: " + id));
		
		return new CustomUserDetails(user);
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepository.findByDisplayName(username)
				.orElseThrow(() -> new UsernameNotFoundException(
						"User not found: " + username
					));
		
		if (user.getState() != UserState.ACTIVE || user.getDeletedAt() != null) {
			throw new UsernameNotFoundException("Account is not available");
		}
		
		return new CustomUserDetails(user);
	}
}
