package io.github.bucheapp.projectmanagementsystem.services;

import java.io.File;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class SecretKeyServiceImpl implements SecretKeyService {
	private static final String FILE_NAME = "secret_key.json";
	private static final int KEY_SIZE = 32;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Override
	public String getOrCreate() throws IOException {
		File file = new File(FILE_NAME);

		if(file.exists()) {
			JsonNode json = objectMapper.readTree(file);
			return json.get("secretKey").asText();
		}

		byte[] key = new byte[KEY_SIZE];
		new SecureRandom().nextBytes(key);
		String secretKey = Base64.getEncoder().encodeToString(key);

		objectMapper.writeValue(file,Map.of("secretKey",secretKey));

		return secretKey;
	}
}
