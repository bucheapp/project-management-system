package io.github.bucheapp.projectmanagementsystem.services;


import java.time.Instant;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.SearchRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateUserRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateUserStateRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UserRequest;
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
import io.github.bucheapp.projectmanagementsystem.models.MemberState;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.Provider;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.models.UserState;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;

@Service
public class UserServiceImpl implements UserService {
	final UserRepository userRepository;
	final PasswordEncoder passwordEncoder;
	final DisplayNameService displayNameService;
	final FileService fileService;
	final ProjectRepository projectRepository;

	public UserServiceImpl(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			DisplayNameService displayNameService,
			FileService fileService,
			ProjectRepository projectRepository
			) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.displayNameService = displayNameService;
		this.fileService = fileService;
		this.projectRepository = projectRepository;
	}
	
	@Override
	public User get(long userId) {
		return userRepository.findById(userId).orElseThrow(
				() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.USER_NOT_FOUND,
						"User not found"
				)
		);
	}

	@Override
	public User get(String userDisplayId) {
		return userRepository.findByDisplayIdAndStateAndDeletedAtIsNull(
				userDisplayId,
				UserState.ACTIVE
		).orElseThrow(
				() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.USER_NOT_FOUND,
						"User not found"
				)
		);
	}
	
	@Override
	public Page<Project> getAllProjects(
			long userId,
			SearchRequest searchRequest
			) {
		String sortBy = searchRequest.getSortBy();

		if (sortBy == null || sortBy.isBlank()) {
			sortBy = "createdAt";
		}
		
		Pageable pageable = PageRequest.of(
				searchRequest.getPage(),
				searchRequest.getSize(),
				Sort.by(
						searchRequest.getDirection(),
						"project." + sortBy
				)
		);

		return projectRepository.findProjectsByUserIdAndStateAndDeletedAtIsNull(
				userId,
				MemberState.JOINING,
				pageable
		);
	}
	
	@Override
	public User create(long userId, UserRequest userRequest) {
		Optional<User> user = userRepository.findByDisplayName(
				userRequest.getDisplayName()
		);
		
		if (user.isPresent()) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.DISPLAY_NAME_ALREADY_EXISTS,
					"This display name is already in use."
			);
		}

		if (userRequest.getEmail() != null && !userRequest.getEmail().isEmpty()) {
			Optional<User> emailUser = userRepository.findByEmail(
					userRequest.getEmail()
			);

			if (emailUser.isPresent()) {
				throw new ApiException(
						HttpStatus.CONFLICT,
						ErrorCode.EMAIL_ALREADY_EXISTS,
						"This email address is already in use."
				);
			}
		}

		User newUser = new User();
		newUser.setDisplayId(UUID.randomUUID().toString());
		newUser.setDisplayName(userRequest.getDisplayName());
		if(userRequest.getEmail() != null && !userRequest.getEmail().isEmpty()) {
			newUser.setEmail(userRequest.getEmail());
		}
		newUser.setName(userRequest.getName());
		newUser.setState(UserState.ACTIVE);
		newUser.setProvider(Provider.GITHUB);
		newUser.setProviderId(UUID.randomUUID().toString());
		newUser.setPassword(passwordEncoder.encode(userRequest.getPassword()));
		newUser.setCreatedAt(Instant.now());
		
		userRepository.save(newUser);
		
		return newUser;
	}

	@Override
	public void update(long userId, UpdateUserRequest updateUserRequest) {
		User user = userRepository.findById(userId).orElseThrow(
				() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.USER_NOT_FOUND,
						"User not found"
				)
		);

		if (updateUserRequest.getName() != null) {
			user.setName(updateUserRequest.getName());
		}
		
		if (updateUserRequest.getDisplayName() != null) {
			Optional<User> displayNameUser = userRepository.findByDisplayName(
					updateUserRequest.getDisplayName()
			);

			if (displayNameUser.isPresent()
					&& displayNameUser.get().getId() != user.getId()) {
				throw new ApiException(
						HttpStatus.CONFLICT,
						ErrorCode.DISPLAY_NAME_ALREADY_EXISTS,
						"This display name is already in use."
				);
			}

			user.setDisplayName(updateUserRequest.getDisplayName());
		}

		
		if (updateUserRequest.getIconFile() != null) {
			String ionUrl = fileService.createIcon(updateUserRequest.getIconFile());
			user.setIconUrl(ionUrl);
		}
		
		userRepository.save(user);
	}
	
	@Override
	public void update(String userDisplayId, UpdateUserRequest updateUserRequest) {
		User user = userRepository.findByDisplayIdAndStateAndDeletedAtIsNull(
				userDisplayId,
				UserState.ACTIVE
		).orElseThrow(
				() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.USER_NOT_FOUND,
						"User not found"
				)
		);
		
		boolean isUpdated = false;
		
		if (updateUserRequest.getName() != null) {
			isUpdated = true;
			user.setName(updateUserRequest.getName());
		}
		
		if (updateUserRequest.getDisplayName() != null) {
			Optional<User> displayNameUser = userRepository.findByDisplayName(
					updateUserRequest.getDisplayName()
			);

			if (displayNameUser.isPresent()
					&& displayNameUser.get().getId() != user.getId()) {
				throw new ApiException(
						HttpStatus.CONFLICT,
						ErrorCode.DISPLAY_NAME_ALREADY_EXISTS,
						"This display name is already in use."
				);
			}
			
			isUpdated = true;

			user.setDisplayName(updateUserRequest.getDisplayName());
		}

		
		if (updateUserRequest.getIconFile() != null) {
			isUpdated = true;
			String ionUrl = fileService.createIcon(updateUserRequest.getIconFile());
			user.setIconUrl(ionUrl);
		}
		
		if(isUpdated) {
			user.setUpdatedAt(Instant.now());
			userRepository.save(user);
		}
	}
	
	@Override
	public void updateState(
			String userDisplayId,
			UpdateUserStateRequest updateUserStateRequest
			) {
		User user = userRepository.findByDisplayId(userDisplayId).orElseThrow(
				() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.USER_NOT_FOUND,
						"User not found"
				)
		);

		user.setState(updateUserStateRequest.getState());
		userRepository.save(user);
	}

	@Override
	public void delete(long userId) {		
		User user = userRepository.findById(userId).orElseThrow(
				() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.USER_NOT_FOUND,
						"User not found"
				)
		);

		user.setDeletedAt(Instant.now());
		userRepository.save(user);
	}
	
	@Override
	public void delete(String userDisplayId) {
		User user = userRepository.findByDisplayIdAndStateAndDeletedAtIsNull(
				userDisplayId,
				UserState.ACTIVE
		).orElseThrow(
				() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.USER_NOT_FOUND,
						"User not found"
				)
		);

		user.setDeletedAt(Instant.now());
		userRepository.save(user);
	}

	@Override
	public Set<User> getAll() {
		return new HashSet<>(userRepository.findAll());
	}
}
