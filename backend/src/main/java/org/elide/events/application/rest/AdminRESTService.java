package org.elide.events.application.rest;

import java.util.List;
import java.util.Map;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import org.elide.events.security.AccessGuard;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.stream.Collectors;

import org.elide.events.domain.admin.AuditLog;
import org.elide.events.domain.event.EventStatView;
import org.elide.events.domain.event.EventStatus;
import org.elide.events.domain.event.SeatStatus;
import org.elide.events.domain.identity.AccountStatus;
import org.elide.events.domain.identity.UserAccount;
import org.elide.events.domain.identity.UserRole;
import org.elide.events.domain.organizer.ApplicationStatus;
import org.elide.events.domain.organizer.OrganizerApplication;
import org.springframework.data.domain.PageRequest;
import org.elide.events.domain.services.BusinessRuleViolationException;
import org.elide.events.domain.services.IAuditLogRepository;
import org.elide.events.domain.services.IAuditService;
import org.elide.events.domain.services.IAuthTokenRepository;
import org.elide.events.domain.services.IEventRepository;
import org.elide.events.domain.services.IOrganizerApplicationRepository;
import org.elide.events.domain.services.IOrganizerApplicationService;
import org.elide.events.domain.services.IUserAccountRepository;
import org.elide.events.infrastructure.ITransactionManager;

/* Administration (each path has its permission in SecurityConfig). */
@RestController
@RequestMapping("/rest/admin")
public class AdminRESTService {
	@Autowired private IUserAccountRepository users;
	@Autowired private IEventRepository events;
	@Autowired private IOrganizerApplicationRepository applications;
	@Autowired private IOrganizerApplicationService applicationService;
	@Autowired private IAuthTokenRepository tokens;
	@Autowired private IAuditLogRepository auditRepository;
	@Autowired private IAuditService audit;
	@Autowired private ITransactionManager transactionManager;
	@Autowired private AccessGuard guard;
	@Autowired private org.elide.events.domain.services.INotificationService notificationService;
	@Autowired private org.elide.events.domain.services.IHallRepository halls;

	@GetMapping("/dashboard")
	public Map<String, Object> dashboard() {
		Map<String, Object> kpi = new LinkedHashMap<>();
		List<EventStatView> stats = events.findStats(true, 0, SeatStatus.SOLD);
		kpi.put("participants", users.findByRole(UserRole.PARTICIPANT).size());
		kpi.put("organizers", users.findByRole(UserRole.ORGANIZER).size());
		kpi.put("pendingRequests", applications.findByStatusOrderByApplicationId(ApplicationStatus.PENDING).size());
		kpi.put("activeUsers", users.findAll().stream().filter(u -> u.getStatus() == AccountStatus.ACTIVE).count());
		kpi.put("suspendedUsers", users.findAll().stream().filter(u -> u.getStatus() == AccountStatus.SUSPENDED).count());
		kpi.put("publishedEvents", stats.stream().filter(e -> e.status == EventStatus.PUBLISHED).count());
		kpi.put("events", stats.size());
		kpi.put("ticketsSold", stats.stream().mapToLong(e -> e.sold).sum());
		kpi.put("revenue", stats.stream().map(e -> e.revenue == null ? BigDecimal.ZERO : e.revenue)
				.reduce(BigDecimal.ZERO, BigDecimal::add));
		return kpi;
	}

	@GetMapping("/users")
	public List<Map<String, Object>> users(@RequestParam(name = "text", defaultValue = "") String text,
			@RequestParam(name = "role", required = false) UserRole role,
			@RequestParam(name = "status", required = false) AccountStatus status) {
		String needle = text.trim().toLowerCase(Locale.ROOT);
		return users.findAll().stream()
				.filter(u -> (u.getEmail() + " " + u.getFirstName() + " " + u.getLastName()).toLowerCase(Locale.ROOT).contains(needle))
				.filter(u -> role == null || u.getRole() == role)
				.filter(u -> status == null ? u.getStatus() != AccountStatus.DELETED : u.getStatus() == status)
				.sorted(java.util.Comparator.comparing((UserAccount u) -> (u.getLastName() + u.getFirstName()).toLowerCase(Locale.ROOT)))
				.limit(200)
				.map(u -> {
					Map<String, Object> view = new LinkedHashMap<>();
					view.put("id", u.getUserId());
					view.put("email", u.getEmail());
					view.put("firstName", u.getFirstName());
					view.put("lastName", u.getLastName());
					view.put("role", u.getRole());
					view.put("status", u.getStatus());
					view.put("suspensionReason", u.getSuspensionReason());
					return view;
				}).collect(Collectors.toList());
	}

	@PutMapping("/users/{id}/status")
	public void status(@PathVariable("id") Integer id, @RequestParam("value") AccountStatus value,
			@RequestParam(name = "reason", defaultValue = "") String reason) {
		if (value == AccountStatus.SUSPENDED && (reason.isBlank() || reason.length() > 300))
			throw new BusinessRuleViolationException("A suspension reason of at most 300 characters is required");
		transactionManager.runInTransaction(() -> {
			UserAccount user = users.getByIdForUpdate(id);
			boolean suspend = value == AccountStatus.SUSPENDED && user != null && user.mayLogIn();
			boolean reactivate = value == AccountStatus.ACTIVE && user != null && user.getStatus() == AccountStatus.SUSPENDED;
			if (user == null || user.getRole() == UserRole.ADMINISTRATOR || !(suspend || reactivate))
				throw new BusinessRuleViolationException("This status change is not allowed");
			user.setStatus(value);
			user.setSuspensionReason(suspend ? reason.trim() : null);
			audit.record(guard.current().getId(), "USER_" + value, "userId=" + id + (suspend ? " reason: " + reason.trim() : ""));
		});
		if (value == AccountStatus.ACTIVE) // the only allowed change to ACTIVE is a reactivation
			notificationService.send(id, "Your account was reactivated by the administrator.", "/profile", null);
		if (value == AccountStatus.SUSPENDED)
			tokens.revokeAllOfUser(id, Instant.now());
	}

	@GetMapping("/applications")
	public List<Map<String, Object>> pending() {
		return applications.findByStatusOrderByApplicationId(ApplicationStatus.PENDING).stream().map(a -> {
			Map<String, Object> view = view(a);
			view.put("email", users.getByIdOrNull(a.getUserId()).getEmail());
			return view;
		}).collect(Collectors.toList());
	}

	@GetMapping("/applications/{id}/document")
	public ResponseEntity<byte[]> document(@PathVariable("id") Integer id) {
		OrganizerApplication a = applications.getByIdOrNull(id);
		if (a == null)
			return ResponseEntity.notFound().build();
		return ResponseEntity.ok().contentType(MediaType.parseMediaType(a.getDocumentType()))
				.header("Content-Disposition", "attachment; filename=" + a.getDocumentName()).body(a.getDocumentData());
	}

	@PostMapping("/applications/{id}/approve")
	public void approve(@PathVariable("id") Integer id) {
		applicationService.approve(guard.current().getId(), id);
	}

	@PostMapping("/applications/{id}/reject")
	public void reject(@PathVariable("id") Integer id, @RequestParam("reason") String reason) {
		if (reason.isBlank() || reason.length() > 200)
			throw new BusinessRuleViolationException("A reason of at most 200 characters is required");
		applicationService.reject(guard.current().getId(), id, reason.trim());
	}

	@GetMapping("/audit")
	public List<AuditLog> auditLog() {
		return auditRepository.findByOrderByAuditIdDesc(PageRequest.of(0, 100)).getContent();
	}

	@GetMapping("/halls")
	public List<Map<String, Object>> halls() {
		return halls.findAll().stream().filter(h -> !h.isRemoved()).map(h -> {
			Map<String, Object> view = new LinkedHashMap<>();
			view.put("hallId", h.getHallId());
			view.put("name", h.getName());
			view.put("venueName", h.getVenue().getName());
			view.put("city", h.getVenue().getCity());
			view.put("capacity", h.getCapacity());
			return view;
		}).collect(Collectors.toList());
	}

	/** Refused while published shows are still to come in the hall. */
	@DeleteMapping("/halls/{id}")
	public void deleteHall(@PathVariable("id") Integer id) {
		transactionManager.runInTransaction(() -> {
			org.elide.events.domain.venue.Hall hall = halls.getByIdOrNull(id);
			if (hall == null || hall.isRemoved())
				throw new BusinessRuleViolationException("Hall not found: " + id);
			if (events.countUpcomingInHall(id, EventStatus.PUBLISHED, java.time.LocalDateTime.now()) > 0)
				throw new BusinessRuleViolationException("Cancel the upcoming shows of this hall first");
			hall.setRemoved(true);
			audit.record(guard.current().getId(), "HALL_DELETED", hall.getVenue().getName() + " / " + hall.getName());
		});
	}

	/* no document bytes */
	static Map<String, Object> view(OrganizerApplication a) {
		Map<String, Object> view = new LinkedHashMap<>();
		view.put("applicationId", a.getApplicationId());
		view.put("legalName", a.getLegalName());
		view.put("registrationNumber", a.getRegistrationNumber());
		view.put("taxNumber", a.getTaxNumber());
		view.put("city", a.getCity());
		view.put("address", a.getAddress());
		view.put("phone", a.getPhone());
		view.put("website", a.getWebsite());
		view.put("documentName", a.getDocumentName());
		view.put("status", a.getStatus());
		view.put("rejectionReason", a.getRejectionReason());
		return view;
	}
}
