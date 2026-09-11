package io.github.bucheapp.projectmanagementsystem.dto.response;

import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ErrorResponse {
	private int status;
	private String code;
	
	public ErrorResponse(int status, ErrorCode code) {
		this.status = status;
		this.code = code.toString();
	}
	
	public ErrorResponse(int status, String code) {
		this.status = status;
		this.code = code;
	}
}
