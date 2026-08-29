package io.github.bucheapp.projectmanagementsystem.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import io.github.bucheapp.projectmanagementsystem.models.ProjectPermission;
import io.github.bucheapp.projectmanagementsystem.models.ProjectRole;
import io.github.bucheapp.projectmanagementsystem.models.Role;
import io.github.bucheapp.projectmanagementsystem.repositories.PermissionRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectPermissionRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRoleRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.RoleRepository;

@Component
public class DataInitializer implements CommandLineRunner {
	final PermissionRepository permissionRepository;
	
	final RoleRepository roleRepository;
	
	final ProjectPermissionRepository projectPermissionRepository;
	
	final ProjectRoleRepository projectRoleRepository;

	DataInitializer(PermissionRepository permissionRepository, RoleRepository roleRepository, ProjectRoleRepository projectRoleRepository, ProjectPermissionRepository projectPermissionRepository) {
		this.permissionRepository = permissionRepository;
		this.roleRepository = roleRepository;
		this.projectRoleRepository = projectRoleRepository;
		this.projectPermissionRepository = projectPermissionRepository;
	}
	
	@Override
	public void run(String... args) throws Exception {
		//Permission
		
		//Role
		Role superAdminRole = new Role("SUPER_ADMIN");
		Role adminRole = new Role("ADMIN");
		Role userRole = new Role("USER");
		
		roleRepository.save(superAdminRole);
		roleRepository.save(adminRole);
		roleRepository.save(userRole);
		
		//ProjectPermission
		ProjectPermission editProjectPermission = new ProjectPermission("EDIT");
		ProjectPermission deleteProjectPermission = new ProjectPermission("DELETE");
		
		projectPermissionRepository.save(editProjectPermission);
		projectPermissionRepository.save(deleteProjectPermission);
		
		//ProjectRole
		ProjectRole superAdminProjectRole = new ProjectRole("SUPER_ADMIN");
		ProjectRole adminProjectRole = new ProjectRole("ADMIN");
		ProjectRole userProjectRole = new ProjectRole("USER");
		
		projectRoleRepository.save(superAdminProjectRole);
		projectRoleRepository.save(adminProjectRole);
		projectRoleRepository.save(userProjectRole);
	}
}
