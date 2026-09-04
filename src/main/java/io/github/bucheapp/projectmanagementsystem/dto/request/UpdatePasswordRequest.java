package io.github.bucheapp.projectmanagementsystem.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdatePasswordRequest {
	public String previusPassword;
	public String newPassword;
}
