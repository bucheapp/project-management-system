package io.github.bucheapp.projectmanagementsystem.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ErrorResponse {
	private int status;
	private String code;
	
	public ErrorResponse(int status, String code) {
		this.status = status;
		this.code = code;
	}
}
