package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.DeleteDocumentRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.DocumentRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.SearchRequest;
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import io.github.bucheapp.projectmanagementsystem.models.Document;
import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.MemberState;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.ProjectPermission;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.DocumentRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.MemberRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectPermissionRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;

@Service
public class DocumentServiceImpl implements DocumentService {
	final ProjectRepository projectRepository;
	final DocumentRepository documentRepository;
	final UserRepository userRepository;
	final MemberRepository memberRepository;
	final ProjectPermissionRepository projectPermissionRepository;
	final FileService fileService;
	
	public DocumentServiceImpl(
			ProjectRepository projectRepository,
			DocumentRepository documentRepository,
			UserRepository userRepository,
			MemberRepository memberRepository,
			ProjectPermissionRepository projectPermissionRepository,
			FileService fileService
			) {
		this.projectRepository = projectRepository;
		this.documentRepository = documentRepository;
		this.userRepository = userRepository;
		this.memberRepository = memberRepository;
		this.projectPermissionRepository = projectPermissionRepository;
		this.fileService = fileService;
	}
	
	@Override
	public Page<Document> getAll(long userId,String projectDisplayId,SearchRequest searchRequest) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.PROJECT_NOT_FOUND,
						"Project not found"
						));
		
		Pageable pageable = PageRequest.of(
				searchRequest.getPage(),
				searchRequest.getSize(),
				Sort.by(
					searchRequest.getDirection(),
					searchRequest.getSortBy()
				)
			);
		
		Page<Document> documents = documentRepository.findByProjectAndDeletedAtIsNull(project,pageable);
		
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.USER_NOT_FOUND,
						"User not found"
						));
		
		Member nowMember = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user, project).orElseThrow(
				() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.MEMBER_NOT_FOUND,
						"Member not found"
				)
				);
		
		if(nowMember.getState() == MemberState.BANNED) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}
		
		if(nowMember.getState() == MemberState.PENDING) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_PENDING,
					"Member approval is pending"
			);
		}
		
		if(nowMember.getState() != MemberState.JOINING) {
			nowMember.setState(MemberState.JOINING);
		} else {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_ALREADY_EXISTS,
					"Member already exists"
			);
		}
		
		ProjectPermission viewDocumentProjectPermission = projectPermissionRepository.findByName("VIEW_DOCUMENT")
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
						"Project permission not found"
						));
		
		if(!nowMember.getAllProjectPermissions().contains(viewDocumentProjectPermission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
					);
		}
		
		return documents;
	}

	@Override
	public Document create(long userId, String projectDisplayId,DocumentRequest documentRequest) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.PROJECT_NOT_FOUND,
						"Project not found"
						));
		
		if(project.getArchivedAt() != null) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.PROJECT_ARCHIVED,
					"Project is archived"
					);
		}
		
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.USER_NOT_FOUND,
						"User not found"
						));
		
		Member nowMember = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user, project).orElseThrow(
				() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.MEMBER_NOT_FOUND,
						"Member not found"
				)
				);
		
		if(nowMember.getState() == MemberState.BANNED) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}
		
		if(nowMember.getState() == MemberState.PENDING) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_PENDING,
					"Member approval is pending"
			);
		}
		
		if(nowMember.getState() != MemberState.JOINING) {
			nowMember.setState(MemberState.JOINING);
		} else {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_ALREADY_EXISTS,
					"Member already exists"
			);
		}
		
		ProjectPermission createDocumentProjectPermission = projectPermissionRepository.findByName("CREATE_DOCUMENT")
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
						"Project permission not found"
						));
		
		if(!nowMember.getAllProjectPermissions().contains(createDocumentProjectPermission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
					);
		}
		
		String url = fileService.uploadDocument(documentRequest.getDocumentFile());
		
		Document document = new Document();
		document.setCreatedAt(Instant.now());
		document.setProject(project);
		document.setCreator(nowMember);
		document.setUrl(url);
		document.setFilename(documentRequest.getDocumentFile().getOriginalFilename());
		
		return documentRepository.save(document);
	}

	@Override
	public void delete(long userId, String projectDisplayId,DeleteDocumentRequest deleteDocumentRequest) {
		Project project = projectRepository.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.PROJECT_NOT_FOUND,
						"Project not found"
						));
		
		if(project.getArchivedAt() != null) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.PROJECT_ARCHIVED,
					"Project is archived"
					);
		}
		
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.USER_NOT_FOUND,
						"User not found"
						));
		
		Member nowMember = memberRepository.findByUserAndProjectAndDeletedAtIsNull(user, project).orElseThrow(
				() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.MEMBER_NOT_FOUND,
						"Member not found"
				)
				);
		
		if(nowMember.getState() == MemberState.BANNED) {
			throw new ApiException(
					HttpStatus.NOT_FOUND,
					ErrorCode.MEMBER_NOT_FOUND,
					"Member not found"
			);
		}
		
		if(nowMember.getState() == MemberState.PENDING) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_PENDING,
					"Member approval is pending"
			);
		}
		
		if(nowMember.getState() != MemberState.JOINING) {
			nowMember.setState(MemberState.JOINING);
		} else {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.MEMBER_ALREADY_EXISTS,
					"Member already exists"
			);
		}
		
		ProjectPermission deleteDocumentProjectPermission = projectPermissionRepository.findByName("DELETE_DOCUMENT")
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
						"Project permission not found"
						));
		
		if(!nowMember.getAllProjectPermissions().contains(deleteDocumentProjectPermission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
					);
		}
		
		Document document = documentRepository.findByUrlAndDeletedAtIsNull(deleteDocumentRequest.getUrl())
				.orElseThrow(() -> new ApiException(
						HttpStatus.NOT_FOUND,
						ErrorCode.DOCUMENT_NOT_FOUND,
						"Document not found"
						));
		
		document.setDeletedAt(Instant.now());
		
		documentRepository.save(document);
	}
}
