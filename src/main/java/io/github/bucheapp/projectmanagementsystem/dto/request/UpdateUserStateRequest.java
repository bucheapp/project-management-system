package io.github.bucheapp.projectmanagementsystem.dto.request;

import io.github.bucheapp.projectmanagementsystem.models.UserState;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdateUserStateRequest {
	private UserState state;
}
