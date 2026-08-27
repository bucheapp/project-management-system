package io.github.bucheapp.projectmanagementsystem.security;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.github.bucheapp.projectmanagementsystem.services.JwtService;


@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtService jwtService;

	JwtAuthenticationFilter(JwtService jwtService) {
		this.jwtService = jwtService;
	}

	@Override
	protected void doFilterInternal(
		HttpServletRequest request,
		HttpServletResponse response,
		FilterChain filterChain
	) throws ServletException, IOException {

		String authHeader = request.getHeader("Authorization");

		if (authHeader != null && authHeader.startsWith("Bearer ")) {

			String token = authHeader.substring(7);

			if (SecurityContextHolder.getContext().getAuthentication() == null) {

				if (jwtService.isTokenValid(token)) {

					long id = jwtService.extractUserId(token);

					List<String> permissions = jwtService.extractPermissions(token);

					List<GrantedAuthority> authorities = new ArrayList<>();

					authorities.addAll(
						permissions.stream()
						.map(permission -> new SimpleGrantedAuthority(permission))
						.toList()
					);

					UsernamePasswordAuthenticationToken authToken =
						new UsernamePasswordAuthenticationToken(
							id,
							null,
							authorities
						);

					SecurityContextHolder.getContext()
						.setAuthentication(authToken);
				}
			}
		}

		filterChain.doFilter(request, response);
	}
}