package io.github.bucheapp.projectmanagementsystem.dto.request;

import java.util.Set;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RevokeProjectPermissionRequest {
	Set<String> projectPermissions;
}
