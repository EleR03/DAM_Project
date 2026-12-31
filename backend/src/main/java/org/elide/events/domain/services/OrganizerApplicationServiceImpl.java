package org.elide.events.domain.services;

import java.time.LocalDateTime;

import org.elide.events.domain.identity.AccountStatus;
import org.elide.events.domain.identity.UserAccount;
import org.elide.events.domain.identity.UserRole;
import org.elide.events.domain.organizer.ApplicationStatus;
import org.elide.events.domain.organizer.OrganizerApplication;
import org.elide.events.infrastructure.ITransactionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("OrganizerApplicationService")
public class OrganizerApplicationServiceImpl implements IOrganizerApplicationService {
	@Autowired private IOrganizerApplicationRepository applications;
	@Autowired private IUserAccountRepository users;
	@Autowired private IAuditService audit;
	@Autowired private INotificationService notificationService;
	@Autowired private ITransactionManager transactionManager;

	@Override
	public void submit(Integer userId, OrganizerApplication application) {
		transactionManager.runInTransaction(() -> {
			UserAccount user = users.getByIdForUpdate(userId);
			if (user.getRole() == UserRole.ADMINISTRATOR)
				throw new BusinessRuleViolationException("An administrator cannot apply");
			if (applications.findByUserIdOrderByApplicationIdDesc(userId).stream()
					.anyMatch(a -> a.getStatus() != ApplicationStatus.REJECTED))
				throw new BusinessRuleViolationException("You already have a pending or approved request");
			application.setUserId(userId);
			application.setStatus(ApplicationStatus.PENDING);
			application.setSubmittedAt(LocalDateTime.now());
			applications.add(application);
			notificationService.send(userId, "Your organizer request was received and is waiting for review.", "/profile", null);
			notificationService.notifyAdministrators(
					"New organizer request from " + user.getFirstName() + " " + user.getLastName() + " (" + application.getLegalName() + ")", "/admin");
		});
	}

	@Override
	public void approve(Integer adminId, Integer applicationId) {
		transactionManager.runInTransaction(() -> {
			OrganizerApplication application = pending(applicationId);
			UserAccount user = users.getByIdForUpdate(application.getUserId());
			if (!user.mayLogIn())
				throw new BusinessRuleViolationException("The account is not active");
			user.setRole(UserRole.ORGANIZER);
			user.setStatus(AccountStatus.ACTIVE);
			review(application, adminId, ApplicationStatus.APPROVED);
			audit.record(adminId, "APPLICATION_APPROVED", "userId=" + user.getUserId());
			notificationService.send(user.getUserId(), "Your organizer request was APPROVED. You can now create events.", "/profile", null);
		});
	}

	@Override
	public void reject(Integer adminId, Integer applicationId, String reason) {
		transactionManager.runInTransaction(() -> {
			OrganizerApplication application = pending(applicationId);
			application.setRejectionReason(reason);
			review(application, adminId, ApplicationStatus.REJECTED);
			audit.record(adminId, "APPLICATION_REJECTED", "userId=" + application.getUserId() + " " + reason);
			notificationService.send(application.getUserId(), "Your organizer request was REJECTED. Reason: " + reason, "/profile", null);
		});
	}

	private OrganizerApplication pending(Integer applicationId) {
		OrganizerApplication application = applications.getByIdOrNull(applicationId);
		if (application == null || application.getStatus() != ApplicationStatus.PENDING)
			throw new BusinessRuleViolationException("No pending request: " + applicationId);
		return application;
	}

	private void review(OrganizerApplication application, Integer adminId, ApplicationStatus status) {
		application.setStatus(status);
		application.setReviewedBy(adminId);
		application.setReviewedAt(LocalDateTime.now());
	}
}
