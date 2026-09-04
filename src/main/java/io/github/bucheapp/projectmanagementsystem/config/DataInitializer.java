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
		
		Permission grantPermission = new Permission("GRANT_PERMISSION");
		Permission revokePermission = new Permission("REVOKE_PERMISSION");
		
		permissionRepository.save(updateUserPermission);
		permissionRepository.save(deleteUserPermission);
		permissionRepository.save(updateUserStatePermission);
		permissionRepository.save(grantPermission);
		permissionRepository.save(revokePermission);
		
		//Role
		Role superAdminRole = new Role("SUPER_ADMIN");
		superAdminRole.getPermissions().add(updateUserPermission);
		superAdminRole.getPermissions().add(deleteUserPermission);
		superAdminRole.getPermissions().add(updateUserStatePermission);
		superAdminRole.getPermissions().add(grantPermission);
		superAdminRole.getPermissions().add(revokePermission);
		
		Role adminRole = new Role("ADMIN");
		adminRole.getPermissions().add(deleteUserPermission);
		adminRole.getPermissions().add(updateUserStatePermission);
		adminRole.getPermissions().add(grantPermission);
		adminRole.getPermissions().add(revokePermission);
		
		Role userRole = new Role("USER");
		
		roleRepository.save(superAdminRole);
		roleRepository.save(adminRole);
		roleRepository.save(userRole);
		
		// ProjectPermission
		ProjectPermission editProjectPermission = new ProjectPermission("EDIT");
		ProjectPermission deleteProjectPermission = new ProjectPermission("DELETE");

		ProjectPermission createTaskProjectPermission = new ProjectPermission("CREATE_TASK");
		ProjectPermission editTaskProjectPermission = new ProjectPermission("EDIT_TASK");
		ProjectPermission deleteTaskProjectPermission = new ProjectPermission("DELETE_TASK");

		ProjectPermission createEventProjectPermission = new ProjectPermission("CREATE_EVENT");
		ProjectPermission editEventProjectPermission = new ProjectPermission("EDIT_EVENT");
		ProjectPermission deleteEventProjectPermission = new ProjectPermission("DELETE_EVENT");

		ProjectPermission createAnnouncementProjectPermission = new ProjectPermission("CREATE_ANNOUNCEMENT");
		ProjectPermission editAnnouncementProjectPermission = new ProjectPermission("EDIT_ANNOUNCEMENT");
		ProjectPermission deleteAnnouncementProjectPermission = new ProjectPermission("DELETE_ANNOUNCEMENT");

		ProjectPermission grantPermissionProjectPermission = new ProjectPermission("GRANT_PERMISSION");
		ProjectPermission revokePermissionProjectPermission = new ProjectPermission("REVOKE_PERMISSION");

		ProjectPermission kickMemberProjectPermission = new ProjectPermission("KICK_MEMBER");
		ProjectPermission banMemberProjectPermission = new ProjectPermission("BAN_MEMBER");

		ProjectPermission viewDocumentMemberProjectPermission = new ProjectPermission("VIEW_DOCUMENT");
		ProjectPermission editDocumentMemberProjectPermission = new ProjectPermission("EDIT_DOCUMENT");
		ProjectPermission deleteDocumentMemberProjectPermission = new ProjectPermission("DELETE_DOCUMENT");

		projectPermissionRepository.save(editProjectPermission);
		projectPermissionRepository.save(deleteProjectPermission);

		projectPermissionRepository.save(createTaskProjectPermission);
		projectPermissionRepository.save(editTaskProjectPermission);
		projectPermissionRepository.save(deleteTaskProjectPermission);

		projectPermissionRepository.save(createEventProjectPermission);
		projectPermissionRepository.save(editEventProjectPermission);
		projectPermissionRepository.save(deleteEventProjectPermission);

		projectPermissionRepository.save(createAnnouncementProjectPermission);
		projectPermissionRepository.save(editAnnouncementProjectPermission);
		projectPermissionRepository.save(deleteAnnouncementProjectPermission);

		projectPermissionRepository.save(grantPermissionProjectPermission);
		projectPermissionRepository.save(revokePermissionProjectPermission);

		projectPermissionRepository.save(kickMemberProjectPermission);
		projectPermissionRepository.save(banMemberProjectPermission);

		projectPermissionRepository.save(viewDocumentMemberProjectPermission);
		projectPermissionRepository.save(editDocumentMemberProjectPermission);
		projectPermissionRepository.save(deleteDocumentMemberProjectPermission);

		// ProjectRole
		ProjectRole superAdminProjectRole = new ProjectRole("SUPER_ADMIN");
		superAdminProjectRole.getProjectPermissions().add(editProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteProjectPermission);

		superAdminProjectRole.getProjectPermissions().add(createTaskProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editTaskProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteTaskProjectPermission);

		superAdminProjectRole.getProjectPermissions().add(createEventProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editEventProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteEventProjectPermission);

		superAdminProjectRole.getProjectPermissions().add(createAnnouncementProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editAnnouncementProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteAnnouncementProjectPermission);

		superAdminProjectRole.getProjectPermissions().add(grantPermissionProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(revokePermissionProjectPermission);

		superAdminProjectRole.getProjectPermissions().add(kickMemberProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(banMemberProjectPermission);

		superAdminProjectRole.getProjectPermissions().add(viewDocumentMemberProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editDocumentMemberProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteDocumentMemberProjectPermission);

		ProjectRole adminProjectRole = new ProjectRole("ADMIN");
		adminProjectRole.getProjectPermissions().add(createTaskProjectPermission);
		adminProjectRole.getProjectPermissions().add(editTaskProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteTaskProjectPermission);

		adminProjectRole.getProjectPermissions().add(createEventProjectPermission);
		adminProjectRole.getProjectPermissions().add(editEventProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteEventProjectPermission);

		adminProjectRole.getProjectPermissions().add(createAnnouncementProjectPermission);
		adminProjectRole.getProjectPermissions().add(editAnnouncementProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteAnnouncementProjectPermission);

		adminProjectRole.getProjectPermissions().add(grantPermissionProjectPermission);
		adminProjectRole.getProjectPermissions().add(revokePermissionProjectPermission);

		adminProjectRole.getProjectPermissions().add(kickMemberProjectPermission);
		adminProjectRole.getProjectPermissions().add(banMemberProjectPermission);

		adminProjectRole.getProjectPermissions().add(viewDocumentMemberProjectPermission);
		adminProjectRole.getProjectPermissions().add(editDocumentMemberProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteDocumentMemberProjectPermission);

		ProjectRole userProjectRole = new ProjectRole("USER");

		projectRoleRepository.save(superAdminProjectRole);
		projectRoleRepository.save(adminProjectRole);
		projectRoleRepository.save(userProjectRole);
	}
}
