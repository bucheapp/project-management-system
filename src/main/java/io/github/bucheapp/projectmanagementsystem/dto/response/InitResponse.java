package io.github.bucheapp.projectmanagementsystem.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class InitResponse {
	boolean initialized;
	
	public InitResponse(boolean initialized) {
		this.initialized = initialized;
	}
}
