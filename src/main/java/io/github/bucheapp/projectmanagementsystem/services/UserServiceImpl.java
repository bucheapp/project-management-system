package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateUserRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateUserStateRequest;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;

@Service
public class UserServiceImpl implements UserService {
	final UserRepository userRepository;

	UserServiceImpl(UserRepository userRepository) {
		this.userRepository = userRepository;
	}
	
	@Override
	public User get(long userId) {
		return userRepository.findById(userId).orElseThrow();
	}

	@Override
	public User get(String userDisplayId) {
		return userRepository.findByDisplayId(userDisplayId)
				.orElseThrow();
	}

	@Override
	public List<User> getAll() {
		return userRepository.findAll();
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
		User user = userRepository.findByDisplayId(userDisplayId).orElseThrow();
		user.setDeletedAt(Instant.now());
		
		userRepository.save(user);
	}
}
