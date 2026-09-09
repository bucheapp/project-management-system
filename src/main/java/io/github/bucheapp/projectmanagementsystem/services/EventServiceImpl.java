package io.github.bucheapp.projectmanagementsystem.services;

import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import io.github.bucheapp.projectmanagementsystem.dto.request.EventRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.SearchEventRequest;
import io.github.bucheapp.projectmanagementsystem.dto.request.UpdateEventRequest;
import io.github.bucheapp.projectmanagementsystem.exception.ApiException;
import io.github.bucheapp.projectmanagementsystem.models.ErrorCode;
import io.github.bucheapp.projectmanagementsystem.models.Event;
import io.github.bucheapp.projectmanagementsystem.models.EventProgress;
import io.github.bucheapp.projectmanagementsystem.models.Member;
import io.github.bucheapp.projectmanagementsystem.models.MemberState;
import io.github.bucheapp.projectmanagementsystem.models.Project;
import io.github.bucheapp.projectmanagementsystem.models.ProjectPermission;
import io.github.bucheapp.projectmanagementsystem.models.User;
import io.github.bucheapp.projectmanagementsystem.repositories.EventRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.MemberRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectPermissionRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.ProjectRepository;
import io.github.bucheapp.projectmanagementsystem.repositories.UserRepository;

@Service
public class EventServiceImpl implements EventService {
	final EventRepository eventRepository;
	final ProjectRepository projectRepository;
	final UserRepository userRepository;
	final MemberRepository memberRepository;
	final ProjectPermissionRepository projectPermissionRepository;

	public EventServiceImpl(
			EventRepository eventRepository,
			ProjectRepository projectRepository,
			UserRepository userRepository,
			MemberRepository memberRepository,
			ProjectPermissionRepository projectPermissionRepository
			) {
		this.eventRepository = eventRepository;
		this.projectRepository = projectRepository;
		this.userRepository = userRepository;
		this.memberRepository = memberRepository;
		this.projectPermissionRepository = projectPermissionRepository;
	}

	@Override
	public Event get(
			long userId,
			String projectDisplayId,
			String eventDisplayId
			) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_NOT_FOUND,
								"Project not found"
						)
				);

		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
						)
				);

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

		return eventRepository
				.findByDisplayIdAndDeletedAtIsNull(eventDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.EVENT_NOT_FOUND,
								"Event not found"
						)
				);
	}

	@Override
	public Set<Event> getAll(
			long userId,
			String projectDisplayId,
			SearchEventRequest searchEventRequest
			) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_NOT_FOUND,
								"Project not found"
						)
				);

		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
						)
				);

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

		YearMonth yearMonth = YearMonth.of(
				searchEventRequest.getYear(),
				searchEventRequest.getMonth()
		);

		Instant from = yearMonth
				.atDay(1)
				.atStartOfDay(ZoneOffset.UTC)
				.toInstant();

		Instant to = yearMonth
				.plusMonths(1)
				.atDay(1)
				.atStartOfDay(ZoneOffset.UTC)
				.toInstant();

		return eventRepository
				.findByProjectAndStartDateGreaterThanEqualAndStartDateLessThanAndDeletedAtIsNull(
						project,
						from,
						to
				);
	}

	@Override
	public Event create(
			long userId,
			String projectDisplayId,
			EventRequest eventRequest
			) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_NOT_FOUND,
								"Project not found"
						)
				);

		if (project.getArchivedAt() != null) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.PROJECT_ARCHIVED,
					"Project is archived"
			);
		}

		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
						)
				);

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

		ProjectPermission createEventProjectPermission =
				projectPermissionRepository
						.findByName("CREATE_EVENT")
						.orElseThrow(
								() -> new ApiException(
										HttpStatus.NOT_FOUND,
										ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
										"Project permission not found"
								)
						);

		if (!nowMember.getAllProjectPermissions()
				.contains(createEventProjectPermission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		Event event = new Event();
		event.setDisplayId(UUID.randomUUID().toString());
		event.setTitle(eventRequest.getTitle());
		event.setContent(eventRequest.getContent());
		event.setCreator(nowMember);
		event.setType(eventRequest.getType());
		event.setPriority(eventRequest.getPriority());
		event.setProgress(EventProgress.STARTED);
		event.setStartDate(eventRequest.getStartDate());
		event.setEndDate(eventRequest.getEndDate());
		event.setProject(project);
		event.setCreatedAt(Instant.now());

		eventRepository.save(event);

		return event;
	}

	@Override
	public void update(
			long userId,
			String projectDisplayId,
			String eventDisplayId,
			UpdateEventRequest updateEventRequest
			) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_NOT_FOUND,
								"Project not found"
						)
				);

		if (project.getArchivedAt() != null) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.PROJECT_ARCHIVED,
					"Project is archived"
			);
		}

		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
						)
				);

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

		ProjectPermission editEventProjectPermission =
				projectPermissionRepository
						.findByName("EDIT_EVENT")
						.orElseThrow(
								() -> new ApiException(
										HttpStatus.NOT_FOUND,
										ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
										"Project permission not found"
								)
						);

		if (!nowMember.getAllProjectPermissions()
				.contains(editEventProjectPermission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		Event event = eventRepository
				.findByDisplayIdAndDeletedAtIsNull(eventDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.EVENT_NOT_FOUND,
								"Event not found"
						)
				);

		if (updateEventRequest.getTitle() != null) {
			event.setTitle(updateEventRequest.getTitle());
		}

		if (updateEventRequest.getContent() != null) {
			event.setContent(updateEventRequest.getContent());
		}

		if (updateEventRequest.getType() != null) {
			event.setType(updateEventRequest.getType());
		}

		if (updateEventRequest.getPriority() != null) {
			event.setPriority(updateEventRequest.getPriority());
		}

		if (updateEventRequest.getStartDate() != null) {
			event.setStartDate(updateEventRequest.getStartDate());
		}

		if (updateEventRequest.getEndDate() != null) {
			event.setEndDate(updateEventRequest.getEndDate());
		}

		eventRepository.save(event);
	}

	@Override
	public void delete(
			long userId,
			String projectDisplayId,
			String eventDisplayId
			) {
		Project project = projectRepository
				.findByDisplayIdAndDeletedAtIsNull(projectDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.PROJECT_NOT_FOUND,
								"Project not found"
						)
				);

		if (project.getArchivedAt() != null) {
			throw new ApiException(
					HttpStatus.CONFLICT,
					ErrorCode.PROJECT_ARCHIVED,
					"Project is archived"
			);
		}

		User user = userRepository
				.findById(userId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.USER_NOT_FOUND,
								"User not found"
						)
				);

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

		ProjectPermission deleteEventProjectPermission =
				projectPermissionRepository
						.findByName("DELETE_EVENT")
						.orElseThrow(
								() -> new ApiException(
										HttpStatus.NOT_FOUND,
										ErrorCode.PROJECT_PERMISSION_NOT_FOUND,
										"Project permission not found"
								)
						);

		if (!nowMember.getAllProjectPermissions()
				.contains(deleteEventProjectPermission)) {
			throw new ApiException(
					HttpStatus.FORBIDDEN,
					ErrorCode.PROJECT_PERMISSION_DENIED,
					"You do not have permission to perform this action on this project."
			);
		}

		Event event = eventRepository
				.findByDisplayIdAndDeletedAtIsNull(eventDisplayId)
				.orElseThrow(
						() -> new ApiException(
								HttpStatus.NOT_FOUND,
								ErrorCode.EVENT_NOT_FOUND,
								"Event not found"
						)
				);

		event.setDeletedAt(Instant.now());

		eventRepository.save(event);
	}
}
