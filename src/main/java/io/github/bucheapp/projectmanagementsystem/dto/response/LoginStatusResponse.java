package io.github.bucheapp.projectmanagementsystem.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LoginStatusResponse {
	boolean loggedIn;
	
	public LoginStatusResponse(boolean loggedIn) {
		this.loggedIn = loggedIn;
	}
}
