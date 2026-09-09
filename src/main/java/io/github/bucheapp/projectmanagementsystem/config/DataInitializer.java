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

	DataInitializer(
			PermissionRepository permissionRepository,
			RoleRepository roleRepository,
			ProjectRoleRepository projectRoleRepository,
			ProjectPermissionRepository projectPermissionRepository) {

		this.permissionRepository = permissionRepository;
		this.roleRepository = roleRepository;
		this.projectRoleRepository = projectRoleRepository;
		this.projectPermissionRepository = projectPermissionRepository;
	}

	@Override
	public void run(String... args) throws Exception {

		// Permission
		
		Permission createUserPermission =
				createPermissionIfNotExists("CREATE_USER");

		Permission updateUserPermission =
				createPermissionIfNotExists("UPDATE_USER");

		Permission deleteUserPermission =
				createPermissionIfNotExists("DELETE_USER");

		Permission updateUserStatePermission =
				createPermissionIfNotExists("UPDATE_USERSTATE");

		Permission grantPermission =
				createPermissionIfNotExists("GRANT_PERMISSION");

		Permission revokePermission =
				createPermissionIfNotExists("REVOKE_PERMISSION");


		// Role

		Role superAdminRole =
				createRoleIfNotExists("SUPER_ADMIN");
		
		superAdminRole.getPermissions().add(createUserPermission);
		superAdminRole.getPermissions().add(updateUserPermission);
		superAdminRole.getPermissions().add(deleteUserPermission);
		superAdminRole.getPermissions().add(updateUserStatePermission);
		superAdminRole.getPermissions().add(grantPermission);
		superAdminRole.getPermissions().add(revokePermission);


		Role adminRole =
				createRoleIfNotExists("ADMIN");
		
		adminRole.getPermissions().add(createUserPermission);
		adminRole.getPermissions().add(deleteUserPermission);
		adminRole.getPermissions().add(updateUserStatePermission);
		adminRole.getPermissions().add(grantPermission);
		adminRole.getPermissions().add(revokePermission);

		Role userRole =
				createRoleIfNotExists("USER");

		roleRepository.save(superAdminRole);
		roleRepository.save(adminRole);
		roleRepository.save(userRole);


		// ProjectPermission

		ProjectPermission editProjectPermission =
				createProjectPermissionIfNotExists("EDIT");

		ProjectPermission deleteProjectPermission =
				createProjectPermissionIfNotExists("DELETE");


		ProjectPermission viewProjectCommentProjectPermission =
				createProjectPermissionIfNotExists("VIEW_PROJECT_COMMENT");

		ProjectPermission createProjectCommentProjectPermission =
				createProjectPermissionIfNotExists("CREATE_PROJECT_COMMENT");

		ProjectPermission editProjectCommentProjectPermission =
				createProjectPermissionIfNotExists("EDIT_PROJECT_COMMENT");

		ProjectPermission deleteProjectCommentProjectPermission =
				createProjectPermissionIfNotExists("DELETE_PROJECT_COMMENT");


		ProjectPermission createTaskProjectPermission =
				createProjectPermissionIfNotExists("CREATE_TASK");

		ProjectPermission editTaskProjectPermission =
				createProjectPermissionIfNotExists("EDIT_TASK");
		
		ProjectPermission editTaskProgressProjectPermission =
				createProjectPermissionIfNotExists("EDIT_TASK_PROGRESS");

		ProjectPermission deleteTaskProjectPermission =
				createProjectPermissionIfNotExists("DELETE_TASK");


		ProjectPermission viewTaskCommentProjectPermission =
				createProjectPermissionIfNotExists("VIEW_TASK_COMMENT");

		ProjectPermission createTaskCommentProjectPermission =
				createProjectPermissionIfNotExists("CREATE_TASK_COMMENT");

		ProjectPermission editTaskCommentProjectPermission =
				createProjectPermissionIfNotExists("EDIT_TASK_COMMENT");

		ProjectPermission deleteTaskCommentProjectPermission =
				createProjectPermissionIfNotExists("DELETE_TASK_COMMENT");


		ProjectPermission createEventProjectPermission =
				createProjectPermissionIfNotExists("CREATE_EVENT");

		ProjectPermission editEventProjectPermission =
				createProjectPermissionIfNotExists("EDIT_EVENT");

		ProjectPermission deleteEventProjectPermission =
				createProjectPermissionIfNotExists("DELETE_EVENT");


		ProjectPermission viewEventCommentProjectPermission =
				createProjectPermissionIfNotExists("VIEW_EVENT_COMMENT");

		ProjectPermission createEventCommentProjectPermission =
				createProjectPermissionIfNotExists("CREATE_EVENT_COMMENT");

		ProjectPermission editEventCommentProjectPermission =
				createProjectPermissionIfNotExists("EDIT_EVENT_COMMENT");

		ProjectPermission deleteEventCommentProjectPermission =
				createProjectPermissionIfNotExists("DELETE_EVENT_COMMENT");


		ProjectPermission createAnnouncementProjectPermission =
				createProjectPermissionIfNotExists("CREATE_ANNOUNCEMENT");

		ProjectPermission editAnnouncementProjectPermission =
				createProjectPermissionIfNotExists("EDIT_ANNOUNCEMENT");

		ProjectPermission deleteAnnouncementProjectPermission =
				createProjectPermissionIfNotExists("DELETE_ANNOUNCEMENT");


		ProjectPermission viewAnnouncementCommentProjectPermission =
				createProjectPermissionIfNotExists("VIEW_ANNOUNCEMENT_COMMENT");

		ProjectPermission createAnnouncementCommentProjectPermission =
				createProjectPermissionIfNotExists("CREATE_ANNOUNCEMENT_COMMENT");

		ProjectPermission editAnnouncementCommentProjectPermission =
				createProjectPermissionIfNotExists("EDIT_ANNOUNCEMENT_COMMENT");

		ProjectPermission deleteAnnouncementCommentProjectPermission =
				createProjectPermissionIfNotExists("DELETE_ANNOUNCEMENT_COMMENT");


		ProjectPermission viewDocumentCommentProjectPermission =
				createProjectPermissionIfNotExists("VIEW_DOCUMENT_COMMENT");

		ProjectPermission createDocumentCommentProjectPermission =
				createProjectPermissionIfNotExists("CREATE_DOCUMENT_COMMENT");

		ProjectPermission editDocumentCommentProjectPermission =
				createProjectPermissionIfNotExists("EDIT_DOCUMENT_COMMENT");

		ProjectPermission deleteDocumentCommentProjectPermission =
				createProjectPermissionIfNotExists("DELETE_DOCUMENT_COMMENT");


		ProjectPermission viewMemberCommentProjectPermission =
				createProjectPermissionIfNotExists("VIEW_MEMBER_COMMENT");

		ProjectPermission createMemberCommentProjectPermission =
				createProjectPermissionIfNotExists("CREATE_MEMBER_COMMENT");

		ProjectPermission editMemberCommentProjectPermission =
				createProjectPermissionIfNotExists("EDIT_MEMBER_COMMENT");

		ProjectPermission deleteMemberCommentProjectPermission =
				createProjectPermissionIfNotExists("DELETE_MEMBER_COMMENT");


		ProjectPermission grantPermissionProjectPermission =
				createProjectPermissionIfNotExists("GRANT_PERMISSION");

		ProjectPermission revokePermissionProjectPermission =
				createProjectPermissionIfNotExists("REVOKE_PERMISSION");


		ProjectPermission kickMemberProjectPermission =
				createProjectPermissionIfNotExists("KICK_MEMBER");

		ProjectPermission banMemberProjectPermission =
				createProjectPermissionIfNotExists("BAN_MEMBER");


		ProjectPermission viewDocumentProjectPermission =
				createProjectPermissionIfNotExists("VIEW_DOCUMENT");

		ProjectPermission createDocumentProjectPermission =
				createProjectPermissionIfNotExists("CREATE_DOCUMENT");

		ProjectPermission deleteDocumentProjectPermission =
				createProjectPermissionIfNotExists("DELETE_DOCUMENT");
		
		
		ProjectPermission memberApprovalProjectPermission =
				createProjectPermissionIfNotExists("MEMBER_APPROVAL");

		// ProjectRole

		ProjectRole superAdminProjectRole =
				createProjectRoleIfNotExists("SUPER_ADMIN");

		
		superAdminProjectRole.getProjectPermissions().add(editProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteProjectPermission);

		
		superAdminProjectRole.getProjectPermissions().add(viewProjectCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(createProjectCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editProjectCommentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteProjectCommentProjectPermission);

		
		superAdminProjectRole.getProjectPermissions().add(createTaskProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(editTaskProgressProjectPermission);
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
		superAdminProjectRole.getProjectPermissions().add(createDocumentProjectPermission);
		superAdminProjectRole.getProjectPermissions().add(deleteDocumentProjectPermission);
		
		superAdminProjectRole.getProjectPermissions().add(memberApprovalProjectPermission);


		ProjectRole adminProjectRole =
				createProjectRoleIfNotExists("ADMIN");


		adminProjectRole.getProjectPermissions().add(viewProjectCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(createProjectCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(editProjectCommentProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteProjectCommentProjectPermission);


		adminProjectRole.getProjectPermissions().add(createTaskProjectPermission);
		adminProjectRole.getProjectPermissions().add(editTaskProjectPermission);
		adminProjectRole.getProjectPermissions().add(editTaskProgressProjectPermission);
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
		adminProjectRole.getProjectPermissions().add(createDocumentProjectPermission);
		adminProjectRole.getProjectPermissions().add(deleteDocumentProjectPermission);
		
		adminProjectRole.getProjectPermissions().add(memberApprovalProjectPermission);

		ProjectRole userProjectRole =
				createProjectRoleIfNotExists("USER");


		userProjectRole.getProjectPermissions().add(createProjectCommentProjectPermission);
		userProjectRole.getProjectPermissions().add(editProjectCommentProjectPermission);
		userProjectRole.getProjectPermissions().add(deleteProjectCommentProjectPermission);


		projectRoleRepository.save(superAdminProjectRole);
		projectRoleRepository.save(adminProjectRole);
		projectRoleRepository.save(userProjectRole);
	}


	private Permission createPermissionIfNotExists(String name) {

		return permissionRepository.findByName(name)
				.orElseGet(() -> permissionRepository.save(
						new Permission(name)));
	}


	private Role createRoleIfNotExists(String name) {

		return roleRepository.findByName(name)
				.orElseGet(() -> roleRepository.save(
						new Role(name)));
	}


	private ProjectPermission createProjectPermissionIfNotExists(String name) {

		return projectPermissionRepository.findByName(name)
				.orElseGet(() -> projectPermissionRepository.save(
						new ProjectPermission(name)));
	}


	private ProjectRole createProjectRoleIfNotExists(String name) {

		return projectRoleRepository.findByName(name)
				.orElseGet(() -> projectRoleRepository.save(
						new ProjectRole(name)));
	}
}


