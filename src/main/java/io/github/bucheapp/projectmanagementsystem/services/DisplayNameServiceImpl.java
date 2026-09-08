package io.github.bucheapp.projectmanagementsystem.services;

import java.security.SecureRandom;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;

@Service
public class DisplayNameServiceImpl implements DisplayNameService {
	private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
	private static final SecureRandom RANDOM = new SecureRandom();
	
	final UserRepository userRepository;
	
	public DisplayNameServiceImpl(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	private String generateRandomLetters(int length) {
		StringBuilder result = new StringBuilder(length);

		for (int i = 0; i < length; i++) {
			result.append(LETTERS.charAt(RANDOM.nextInt(LETTERS.length())));
		}

		return result.toString();
	}

	public String generate(String name) {
		for (int count = 0; count < 10; count++) {
			String letters = generateRandomLetters(5);
			int number = RANDOM.nextInt(1000);

			String displayName = "%s-%s%03d".formatted(name, letters, number);

			if (userRepository.findByDisplayId(displayName).isEmpty()) {
				return displayName;
			}
		}
		throw new ApiException(
				HttpStatus.INTERNAL_SERVER_ERROR,
				ErrorCode.DISPLAY_NAME_GENERATION_FAILED,
				"Failed to generate a display name."
			);

	}
}
