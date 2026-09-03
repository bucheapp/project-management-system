package io.github.bucheapp.projectmanagementsystem.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import io.github.bucheapp.projectmanagementsystem.models.Permission;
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
		
		Permission updateUserPermission = new Permission("UPDATE_USER");
		Permission deleteUserPermission = new Permission("DELETE_USER");
		
		Permission updateUserStatePermission = new Permission("UPDATE_USERSTATE");
		
		Permission grantUserPermission = new Permission("GRANT_USER");
		Permission revokeUserPermission = new Permission("REVOKE_USER");
		
		permissionRepository.save(updateUserPermission);
		permissionRepository.save(deleteUserPermission);
		permissionRepository.save(updateUserStatePermission);
		permissionRepository.save(grantUserPermission);
		permissionRepository.save(revokeUserPermission);
		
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
		
		ProjectPermission createTaskProjectPermission = new ProjectPermission("CREATE_TASK");
		ProjectPermission editTaskProjectPermission = new ProjectPermission("EDIT_TASK");
		ProjectPermission deleteTaskProjectPermission = new ProjectPermission("DELETE_TASK");
		
		ProjectPermission grantMemberProjectPermission = new ProjectPermission("GRANT_MEMBER");
		ProjectPermission revokeMemberProjectPermission = new ProjectPermission("REVOKE_MEMBER");
		
		ProjectPermission kickMemberProjectPermission = new ProjectPermission("KICK_MEMBER");
		ProjectPermission banMemberProjectPermission = new ProjectPermission("KICK_MEMBER");
		
		ProjectPermission viewDocumentMemberProjectPermission = new ProjectPermission("VIEW_DOCUMENT");
		
		projectPermissionRepository.save(editProjectPermission);
		projectPermissionRepository.save(deleteProjectPermission);
		
		projectPermissionRepository.save(createTaskProjectPermission);
		projectPermissionRepository.save(editTaskProjectPermission);
		projectPermissionRepository.save(deleteTaskProjectPermission);
		
		projectPermissionRepository.save(grantMemberProjectPermission);
		projectPermissionRepository.save(revokeMemberProjectPermission);
		
		projectPermissionRepository.save(kickMemberProjectPermission);
		projectPermissionRepository.save(banMemberProjectPermission);
		
		projectPermissionRepository.save(viewDocumentMemberProjectPermission);
		
		//ProjectRole
		ProjectRole superAdminProjectRole = new ProjectRole("SUPER_ADMIN");
		ProjectRole adminProjectRole = new ProjectRole("ADMIN");
		ProjectRole userProjectRole = new ProjectRole("USER");
		
		projectRoleRepository.save(superAdminProjectRole);
		projectRoleRepository.save(adminProjectRole);
		projectRoleRepository.save(userProjectRole);
	}
}
