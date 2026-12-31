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
import java.time.Duration;
import java.util.stream.Collectors;

import org.elide.events.domain.event.EventCardView;
import org.elide.events.domain.event.EventCategory;
import org.elide.events.domain.participant.CategorySubscription;
import org.elide.events.domain.participant.Notification;
import org.elide.events.domain.participant.UserImage;
import org.elide.events.domain.organizer.OrganizerApplication;
import org.elide.events.domain.sales.OrderView;
import org.elide.events.security.ApiException;
import org.elide.events.security.RateLimiter;
import org.elide.events.domain.services.IEventViewRepository;
import org.elide.events.domain.services.IFavoriteRepository;
import org.elide.events.domain.services.IOrderRepository;
import org.elide.events.domain.services.IOrganizerApplicationRepository;
import org.elide.events.domain.services.IOrganizerApplicationService;
import org.elide.events.domain.services.IProfileService;

/* The signed-in person: profile, history, favorites, orders, organizer request. */
@RestController
@RequestMapping("/rest/me")
public class ProfileRESTService {
	@Autowired private IProfileService profile;
	@Autowired private IOrganizerApplicationService applicationService;
	@Autowired private IOrganizerApplicationRepository applications;
	@Autowired private IEventViewRepository views;
	@Autowired private IFavoriteRepository favorites;
	@Autowired private IOrderRepository orders;
	@Autowired private RateLimiter limiter;
	@Autowired private AccessGuard guard;
	@Autowired private org.elide.events.domain.services.INotificationService notificationService;
	@Autowired private org.elide.events.domain.services.INotificationRepository notifications;
	@Autowired private org.elide.events.domain.services.ICategorySubscriptionRepository subscriptions;
	@Autowired private org.elide.events.domain.services.IUserImageRepository pictures;
	@Autowired private org.elide.events.infrastructure.ITransactionManager transactionManager;

	public static class ProfileRequest {
		@NotBlank @Size(max = 80) public String firstName;
		@NotBlank @Size(max = 80) public String lastName;
		@Size(max = 30) public String phone;
	}

	public static class PasswordRequest {
		@NotBlank @Size(max = 128) public String currentPassword;
		@Size(max = 128) public String newPassword;
	}

	@PutMapping
	public void update(@Valid @RequestBody ProfileRequest body) {
		profile.updateProfile(me(), body.firstName, body.lastName, body.phone);
	}

	@PutMapping("/password")
	public void password(@Valid @RequestBody PasswordRequest body) {
		limiter.acquire("password:" + me(), 5, Duration.ofMinutes(15));
		profile.changePassword(me(), body.currentPassword, body.newPassword);
	}

	@PostMapping("/delete")
	public void delete(@Valid @RequestBody PasswordRequest body) {
		limiter.acquire("password:" + me(), 5, Duration.ofMinutes(15));
		profile.deleteAccount(me(), body.currentPassword);
	}

	@GetMapping("/history")
	public List<EventCardView> history() {
		return views.findHistory(me());
	}

	@PostMapping("/history/{eventId}")
	public void viewed(@PathVariable("eventId") Integer eventId) {
		profile.recordView(me(), eventId);
	}

	@GetMapping("/favorites")
	public List<EventCardView> favorites() {
		return favorites.findCards(me());
	}

	@PutMapping("/favorites/{eventId}")
	public void favorite(@PathVariable("eventId") Integer eventId, @RequestParam("value") boolean value) {
		profile.setFavorite(me(), eventId, value);
	}

	@GetMapping("/orders")
	public List<OrderView> orders() {
		return orders.findViewsOfUser(me());
	}

	@GetMapping("/organizer-request")
	public List<Map<String, Object>> requests() {
		return applications.findByUserIdOrderByApplicationIdDesc(me()).stream().map(AdminRESTService::view)
				.collect(Collectors.toList());
	}

	@PostMapping(value = "/organizer-request", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public void apply(@RequestParam("legalName") String legalName,
			@RequestParam("registrationNumber") String registrationNumber, @RequestParam("taxNumber") String taxNumber,
			@RequestParam("city") String city, @RequestParam("address") String address, @RequestParam("phone") String phone,
			@RequestParam(name = "website", defaultValue = "") String website, @RequestParam("document") MultipartFile document) {
		Uploads.Upload upload = Uploads.read(document, 4_000_000, true);
		OrganizerApplication application = new OrganizerApplication();
		application.setLegalName(required(legalName));
		application.setRegistrationNumber(required(registrationNumber));
		application.setTaxNumber(required(taxNumber));
		application.setCity(required(city));
		application.setAddress(required(address));
		application.setPhone(required(phone));
		application.setWebsite(website.length() > 200 ? website.substring(0, 200) : website.trim());
		application.setDocumentName("document." + upload.contentType.substring(upload.contentType.indexOf('/') + 1));
		application.setDocumentType(upload.contentType);
		application.setDocumentData(upload.data);
		applicationService.submit(me(), application);
	}

	@GetMapping("/subscriptions")
	public List<EventCategory> subscriptions() {
		return subscriptions.findByUserId(me()).stream().map(CategorySubscription::getCategory).collect(Collectors.toList());
	}

	@PutMapping("/subscriptions")
	public void subscribe(@RequestBody List<EventCategory> categories) {
		notificationService.subscribe(me(), categories);
	}

	@GetMapping("/notifications")
	public List<Notification> notifications() {
		return notifications.findByUserIdOrderByNotificationIdDesc(me()).stream().limit(30).collect(Collectors.toList());
	}

	@PostMapping("/notifications/read")
	public void readAll() {
		notificationService.markAllRead(me());
	}

	@GetMapping("/avatar")
	public ResponseEntity<byte[]> avatar() {
		return pictures.findByUserId(me())
				.map(p -> ResponseEntity.ok().contentType(MediaType.parseMediaType(p.getContentType())).body(p.getData()))
				.orElseGet(() -> ResponseEntity.noContent().build());
	}

	@PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public void uploadAvatar(@RequestParam("file") MultipartFile file) {
		Uploads.Upload upload = Uploads.read(file, 2_000_000, false);
		Integer userId = me();
		transactionManager.runInTransaction(() -> {
			UserImage picture = pictures.findByUserId(userId).orElseGet(UserImage::new);
			picture.setUserId(userId);
			picture.setContentType(upload.contentType);
			picture.setData(upload.data);
			pictures.add(picture);
		});
	}

	@DeleteMapping("/avatar")
	public void deleteAvatar() {
		pictures.findByUserId(me()).ifPresent(p -> pictures.delete(p));
	}

	private Integer me() {
		return guard.current().getId();
	}

	private static String required(String value) {
		if (value.isBlank() || value.length() > 200)
			throw new ApiException(HttpStatus.BAD_REQUEST, "All company fields are required (at most 200 characters)");
		return value.trim();
	}
}
