package io.github.bucheapp.projectmanagementsystem.services;

import java.util.Set;

import io.github.bucheapp.projectmanagementsystem.dto.request.GrantProjectPermissionRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.RevokeProjectPermissionRequest;

public interface ProjectPermissionService {
	public Set<String> getMeAll(long userId,String projectDisplayId);
	public Set<String> getMemberAll(long userId,String memberDisplayId,String projectDisplayId);
	public void grant(long userId,String memberDisplayId, String projectDisplayId,GrantProjectPermissionRequest grantProjectPermissionRequest);
	public void revoke(long userId,String memberDisplayId, String projectDisplayId,RevokeProjectPermissionRequest revokeProjectPermissionRequest);
}
