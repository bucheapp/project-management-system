package io.github.bucheapp.projectmanagementsystem.dto.request;

import io.github.bucheapp.projectmanagementsystem.models.UserState;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserStateRequest {
	private UserState state;
}
