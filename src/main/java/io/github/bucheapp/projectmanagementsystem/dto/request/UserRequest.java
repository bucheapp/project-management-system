package io.github.bucheapp.projectmanagementsystem.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserRequest {
	private String name;
	private String displayId;
	private String iconUrl;
}
