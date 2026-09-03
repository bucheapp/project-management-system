package io.github.bucheapp.projectmanagementsystem.dto.request;

import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RevokeProjectPermissionRequest {
	Set<String> projectPermissions;
}
