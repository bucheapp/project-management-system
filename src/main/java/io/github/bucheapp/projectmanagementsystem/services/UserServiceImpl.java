package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateUserRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateUserStateRequest;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.models.UserState;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;

@Service
public class UserServiceImpl implements UserService {
	final UserRepository userRepository;

	public UserServiceImpl(UserRepository userRepository) {
		this.userRepository = userRepository;
	}
	
	@Override
	public User get(long userId) {
		return userRepository.findById(userId).orElseThrow();
	}

	@Override
	public User get(String userDisplayId) {
		return userRepository.findByDisplayIdAndUserStateAndDeletedAtIsNull(userDisplayId,UserState.ACTIVE)
				.orElseThrow();
	}

	@Override
	public void update(long userId,UpdateUserRequest updateUserRequest) {
		User user = userRepository.findById(userId).orElseThrow();
		
		if(updateUserRequest.getName() != null) {
			user.setName(updateUserRequest.getName());
		}
		
		if(updateUserRequest.getIconFile() != null) {
			//TODO : アイコン更新処理
		}
		
		userRepository.save(user);
	}
	
	@Override
	public void update(String userDisplayId, UpdateUserRequest updateUserRequest) {
		User user = userRepository.findByDisplayIdAndUserStateAndDeletedAtIsNull(userDisplayId,UserState.ACTIVE).orElseThrow();
		
		if(updateUserRequest.getName() != null) {
			user.setName(updateUserRequest.getName());
		}
		
		if(updateUserRequest.getIconFile() != null) {
			//TODO : アイコン更新処理
		}
		
		userRepository.save(user);
	}
	
	@Override
	public void updateState(String userDisplayId, UpdateUserStateRequest updateUserStateRequest) {
		User user = userRepository.findByDisplayId(userDisplayId).orElseThrow();
		user.setState(updateUserStateRequest.getState());
		userRepository.save(user);
	}

	@Override
	public void delete(long userId) {		
		User user = userRepository.findById(userId).orElseThrow();
		user.setDeletedAt(Instant.now());
		
		userRepository.save(user);
	}
	
	@Override
	public void delete(String userDisplayId) {
		User user = userRepository.findByDisplayIdAndUserStateAndDeletedAtIsNull(userDisplayId,UserState.ACTIVE).orElseThrow();
		user.setDeletedAt(Instant.now());
		
		userRepository.save(user);
	}

	@Override
	public Set<User> getAll() {
		return new HashSet<>(userRepository.findAll());
	}
}
