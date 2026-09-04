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

		ProjectPermission viewProjectCommentProjectPermission = new ProjectPermission("VIEW_PROJECT_COMMENT");
		ProjectPermission createProjectCommentProjectPermission = new ProjectPermission("CREATE_PROJECT_COMMENT");
		ProjectPermission editProjectCommentProjectPermission = new ProjectPermission("EDIT_PROJECT_COMMENT");
		ProjectPermission deleteProjectCommentProjectPermission = new ProjectPermission("DELETE_PROJECT_COMMENT");

		ProjectPermission createTaskProjectPermission = new ProjectPermission("CREATE_TASK");
		ProjectPermission editTaskProjectPermission = new ProjectPermission("EDIT_TASK");
		ProjectPermission deleteTaskProjectPermission = new ProjectPermission("DELETE_TASK");

		ProjectPermission viewTaskCommentProjectPermission = new ProjectPermission("VIEW_TASK_COMMENT");
		ProjectPermission createTaskCommentProjectPermission = new ProjectPermission("CREATE_TASK_COMMENT");
		ProjectPermission editTaskCommentProjectPermission = new ProjectPermission("EDIT_TASK_COMMENT");
		ProjectPermission deleteTaskCommentProjectPermission = new ProjectPermission("DELETE_TASK_COMMENT");

		ProjectPermission createEventProjectPermission = new ProjectPermission("CREATE_EVENT");
		ProjectPermission editEventProjectPermission = new ProjectPermission("EDIT_EVENT");
		ProjectPermission deleteEventProjectPermission = new ProjectPermission("DELETE_EVENT");

		ProjectPermission viewEventCommentProjectPermission = new ProjectPermission("VIEW_EVENT_COMMENT");
		ProjectPermission createEventCommentProjectPermission = new ProjectPermission("CREATE_EVENT_COMMENT");
		ProjectPermission editEventCommentProjectPermission = new ProjectPermission("EDIT_EVENT_COMMENT");
		ProjectPermission deleteEventCommentProjectPermission = new ProjectPermission("DELETE_EVENT_COMMENT");

		ProjectPermission createAnnouncementProjectPermission = new ProjectPermission("CREATE_ANNOUNCEMENT");
		ProjectPermission editAnnouncementProjectPermission = new ProjectPermission("EDIT_ANNOUNCEMENT");
		ProjectPermission deleteAnnouncementProjectPermission = new ProjectPermission("DELETE_ANNOUNCEMENT");

		ProjectPermission viewAnnouncementCommentProjectPermission = new ProjectPermission("VIEW_ANNOUNCEMENT_COMMENT");
		ProjectPermission createAnnouncementCommentProjectPermission = new ProjectPermission("CREATE_ANNOUNCEMENT_COMMENT");
		ProjectPermission editAnnouncementCommentProjectPermission = new ProjectPermission("EDIT_ANNOUNCEMENT_COMMENT");
		ProjectPermission deleteAnnouncementCommentProjectPermission = new ProjectPermission("DELETE_ANNOUNCEMENT_COMMENT");

		ProjectPermission viewDocumentCommentProjectPermission = new ProjectPermission("VIEW_DOCUMENT_COMMENT");
		ProjectPermission createDocumentCommentProjectPermission = new ProjectPermission("CREATE_DOCUMENT_COMMENT");
		ProjectPermission editDocumentCommentProjectPermission = new ProjectPermission("EDIT_DOCUMENT_COMMENT");
		ProjectPermission deleteDocumentCommentProjectPermission = new ProjectPermission("DELETE_DOCUMENT_COMMENT");
		
		ProjectPermission viewMemberCommentProjectPermission = new ProjectPermission("VIEW_MEMBER_COMMENT");
		ProjectPermission createMemberCommentProjectPermission = new ProjectPermission("CREATE_MEMBER_COMMENT");
		ProjectPermission editMemberCommentProjectPermission = new ProjectPermission("EDIT_MEMBER_COMMENT");
		ProjectPermission deleteMemberCommentProjectPermission = new ProjectPermission("DELETE_MEMBER_COMMENT");

		ProjectPermission grantPermissionProjectPermission = new ProjectPermission("GRANT_PERMISSION");
		ProjectPermission revokePermissionProjectPermission = new ProjectPermission("REVOKE_PERMISSION");

		ProjectPermission kickMemberProjectPermission = new ProjectPermission("KICK_MEMBER");
		ProjectPermission banMemberProjectPermission = new ProjectPermission("BAN_MEMBER");

		ProjectPermission viewDocumentProjectPermission = new ProjectPermission("VIEW_DOCUMENT");
		ProjectPermission editDocumentProjectPermission = new ProjectPermission("EDIT_DOCUMENT");
		ProjectPermission deleteDocumentProjectPermission = new ProjectPermission("DELETE_DOCUMENT");

		projectPermissionRepository.save(editProjectPermission);
		projectPermissionRepository.save(deleteProjectPermission);

		projectPermissionRepository.save(viewProjectCommentProjectPermission);
		projectPermissionRepository.save(createProjectCommentProjectPermission);
		projectPermissionRepository.save(editProjectCommentProjectPermission);
		projectPermissionRepository.save(deleteProjectCommentProjectPermission);

		projectPermissionRepository.save(createTaskProjectPermission);
		projectPermissionRepository.save(editTaskProjectPermission);
		projectPermissionRepository.save(deleteTaskProjectPermission);
		
		projectPermissionRepository.save(viewTaskCommentProjectPermission);
		projectPermissionRepository.save(createTaskCommentProjectPermission);
		projectPermissionRepository.save(editTaskCommentProjectPermission);
		projectPermissionRepository.save(deleteTaskCommentProjectPermission);

		projectPermissionRepository.save(createEventProjectPermission);
		projectPermissionRepository.save(editEventProjectPermission);
		projectPermissionRepository.save(deleteEventProjectPermission);
		
		projectPermissionRepository.save(viewEventCommentProjectPermission);
		projectPermissionRepository.save(createEventCommentProjectPermission);
		projectPermissionRepository.save(editEventCommentProjectPermission);
		projectPermissionRepository.save(deleteEventCommentProjectPermission);

		projectPermissionRepository.save(createAnnouncementProjectPermission);
		projectPermissionRepository.save(editAnnouncementProjectPermission);
		projectPermissionRepository.save(deleteAnnouncementProjectPermission);
		
		projectPermissionRepository.save(viewAnnouncementCommentProjectPermission);
		projectPermissionRepository.save(createAnnouncementCommentProjectPermission);
		projectPermissionRepository.save(editAnnouncementCommentProjectPermission);
		projectPermissionRepository.save(deleteAnnouncementCommentProjectPermission);
		
		projectPermissionRepository.save(viewDocumentCommentProjectPermission);
		projectPermissionRepository.save(createDocumentCommentProjectPermission);
		projectPermissionRepository.save(editDocumentCommentProjectPermission);
		projectPermissionRepository.save(deleteDocumentCommentProjectPermission);
		
		projectPermissionRepository.save(viewMemberCommentProjectPermission);
		projectPermissionRepository.save(createMemberCommentProjectPermission);
		projectPermissionRepository.save(editMemberCommentProjectPermission);
		projectPermissionRepository.save(deleteMemberCommentProjectPermission);

		projectPermissionRepository.save(grantPermissionProjectPermission);
		projectPermissionRepository.save(revokePermissionProjectPermission);

		projectPermissionRepository.save(kickMemberProjectPermission);
		projectPermissionRepository.save(banMemberProjectPermission);

		projectPermissionRepository.save(viewDocumentProjectPermission);
		projectPermissionRepository.save(editDocumentProjectPermission);
		projectPermissionRepository.save(deleteDocumentProjectPermission);


		// ProjectRole
		ProjectRole superAdminProjectRole = new ProjectRole("SUPER_ADMIN");

		superAdminProjectRole.getProjectPermissions().add(editProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteProjectPermission);
		
		superAdminProjectRole.getProjectPermissions().add(viewProjectCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(createProjectCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editProjectCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteProjectCommentProjectPermission);

		superAdminProjectRole.getProjectPermissions().add(createTaskProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editTaskProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteTaskProjectPermission);
		
		superAdminProjectRole.getProjectPermissions().add(viewTaskCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(createTaskCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editTaskCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteTaskCommentProjectPermission);

		superAdminProjectRole.getProjectPermissions().add(createEventProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editEventProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteEventProjectPermission);
		
		superAdminProjectRole.getProjectPermissions().add(viewEventCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(createEventCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editEventCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteEventCommentProjectPermission);

		superAdminProjectRole.getProjectPermissions().add(createAnnouncementProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editAnnouncementProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteAnnouncementProjectPermission);
		
		superAdminProjectRole.getProjectPermissions().add(viewAnnouncementCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(createAnnouncementCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editAnnouncementCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteAnnouncementCommentProjectPermission);
		
		superAdminProjectRole.getProjectPermissions().add(viewDocumentCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(createDocumentCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editDocumentCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteDocumentCommentProjectPermission);
		
		superAdminProjectRole.getProjectPermissions().add(viewMemberCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(createMemberCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editMemberCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteMemberCommentProjectPermission);

		superAdminProjectRole.getProjectPermissions().add(grantPermissionProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(revokePermissionProjectPermission);

		superAdminProjectRole.getProjectPermissions().add(kickMemberProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(banMemberProjectPermission);

		superAdminProjectRole.getProjectPermissions().add(viewDocumentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editDocumentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteDocumentProjectPermission);


		ProjectRole adminProjectRole = new ProjectRole("ADMIN");
		
		adminProjectRole.getProjectPermissions().add(viewProjectCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(createProjectCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(editProjectCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteProjectCommentProjectPermission);
		
		adminProjectRole.getProjectPermissions().add(createTaskProjectPermission);
		adminProjectRole.getProjectPermissions().add(editTaskProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteTaskProjectPermission);

		adminProjectRole.getProjectPermissions().add(viewTaskCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(createTaskCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(editTaskCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteTaskCommentProjectPermission);

		adminProjectRole.getProjectPermissions().add(createEventProjectPermission);
		adminProjectRole.getProjectPermissions().add(editEventProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteEventProjectPermission);
		
		adminProjectRole.getProjectPermissions().add(viewEventCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(createEventCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(editEventCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteEventCommentProjectPermission);

		adminProjectRole.getProjectPermissions().add(createAnnouncementProjectPermission);
		adminProjectRole.getProjectPermissions().add(editAnnouncementProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteAnnouncementProjectPermission);
		
		adminProjectRole.getProjectPermissions().add(viewAnnouncementCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(createAnnouncementCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(editAnnouncementCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteAnnouncementCommentProjectPermission);
		
		adminProjectRole.getProjectPermissions().add(viewDocumentCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(createDocumentCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(editDocumentCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteDocumentCommentProjectPermission);
		
		adminProjectRole.getProjectPermissions().add(viewMemberCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(createMemberCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(editMemberCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteMemberCommentProjectPermission);

		adminProjectRole.getProjectPermissions().add(grantPermissionProjectPermission);
		adminProjectRole.getProjectPermissions().add(revokePermissionProjectPermission);

		adminProjectRole.getProjectPermissions().add(kickMemberProjectPermission);
		adminProjectRole.getProjectPermissions().add(banMemberProjectPermission);

		adminProjectRole.getProjectPermissions().add(viewDocumentProjectPermission);
		adminProjectRole.getProjectPermissions().add(editDocumentProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteDocumentProjectPermission);

		ProjectRole userProjectRole = new ProjectRole("USER");
		
		userProjectRole.getProjectPermissions().add(createProjectCommentProjectPermission);
		userProjectRole.getProjectPermissions().add(editProjectCommentProjectPermission);
		userProjectRole.getProjectPermissions().add(deleteProjectCommentProjectPermission);

		projectRoleRepository.save(superAdminProjectRole);
		projectRoleRepository.save(adminProjectRole);
		projectRoleRepository.save(userProjectRole);
	}
}
