package org.elide.events.domain.services;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.elide.events.domain.event.EventStatus;
import org.elide.events.domain.identity.UserAccount;
import org.elide.events.domain.identity.UserRole;
import org.elide.events.domain.subscription.OrganizerSubscription;
import org.elide.events.domain.subscription.SubscriptionPayment;
import org.elide.events.domain.subscription.SubscriptionPlan;
import org.elide.events.domain.subscription.SubscriptionStatus;
import org.elide.events.infrastructure.ITransactionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service("SubscriptionService")
public class SubscriptionServiceImpl implements ISubscriptionService {
	private static final int PERIOD_DAYS = 30;

	@Autowired private ISubscriptionPlanRepository plans;
	@Autowired private IOrganizerSubscriptionRepository subscriptions;
	@Autowired private ISubscriptionPaymentRepository payments;
	@Autowired private IEventRepository events;
	@Autowired private IUserAccountRepository users;
	@Autowired private INotificationService notificationService;
	@Autowired private ITransactionManager transactionManager;
	@Autowired private Clock clock;
	@Value("${payment.simulator:false}") private boolean simulator;

	@Override
	public void initPlans() {
		transactionManager.runInTransaction(() -> {
			if (plans.findByName("FREE_TRIAL") == null)
				plans.add(new SubscriptionPlan("FREE_TRIAL", BigDecimal.ZERO));
			if (plans.findByName("MONTHLY") == null)
				plans.add(new SubscriptionPlan("MONTHLY", new BigDecimal("99.00")));
		});
	}

	@Override
	public Map<String, Object> view(Integer organizerId) {
		return transactionManager.inTransaction(() -> {
			OrganizerSubscription subscription = current(organizerId);
			SubscriptionStatus status = statusOf(organizerId, subscription);
			SubscriptionPlan monthly = plans.findByName("MONTHLY");
			Map<String, Object> view = new LinkedHashMap<>();
			view.put("status", status);
			view.put("price", monthly.getPrice());
			view.put("currency", monthly.getCurrency());
			view.put("canPublish", allows(status));
			view.put("periodEnd", subscription == null ? null : subscription.getCurrentPeriodEnd());
			view.put("cancelAtPeriodEnd", subscription != null && subscription.isCancelAtPeriodEnd());
			view.put("daysOverdue", daysOverdue(subscription));
			view.put("simulator", simulator);
			view.put("payments", payments.findByOrganizerIdOrderByPaymentIdDesc(organizerId));
			return view;
		});
	}

	@Override
	public void checkCanPublish(Integer organizerId) {
		if (!allows(statusOf(organizerId, current(organizerId))))
			throw new BusinessRuleViolationException(
					"Your free event is used. Activate the monthly subscription to publish more events.");
	}

	@Override
	public void pay(Integer organizerId) {
		if (!simulator)
			throw new BusinessRuleViolationException("Online payment is not available yet");
		transactionManager.runInTransaction(() -> {
			users.getByIdForUpdate(organizerId); // one payment at a time
			OrganizerSubscription subscription = subscriptions.findByOrganizerId(organizerId);
			if (subscription == null)
				subscription = subscriptions.add(new OrganizerSubscription(organizerId));
			SubscriptionPlan monthly = plans.findByName("MONTHLY");
			LocalDateTime now = LocalDateTime.now(clock);
			LocalDateTime start = subscription.pay(now, PERIOD_DAYS);
			payments.add(new SubscriptionPayment(organizerId, monthly.getPrice(), monthly.getCurrency(), now, start,
					subscription.getCurrentPeriodEnd()));
			notificationService.send(organizerId, "Subscription active until "
					+ subscription.getCurrentPeriodEnd().toLocalDate() + ".", "/organizer/subscription", null);
		});
	}

	@Override
	public void setCancelAtPeriodEnd(Integer organizerId, boolean cancel) {
		transactionManager.runInTransaction(() -> {
			OrganizerSubscription subscription = current(organizerId);
			if (subscription == null || subscription.getStatus() != SubscriptionStatus.ACTIVE)
				throw new BusinessRuleViolationException("There is no active subscription");
			subscription.setCancelAtPeriodEnd(cancel);
		});
	}

	@Override
	public List<Map<String, Object>> overview() {
		return transactionManager.inTransaction(() -> {
			List<Map<String, Object>> rows = new ArrayList<>();
			for (UserAccount user : users.findByRole(UserRole.ORGANIZER)) {
				OrganizerSubscription subscription = current(user.getUserId());
				Map<String, Object> row = new LinkedHashMap<>();
				row.put("organizerId", user.getUserId());
				row.put("name", user.getFirstName() + " " + user.getLastName());
				row.put("email", user.getEmail());
				row.put("status", statusOf(user.getUserId(), subscription));
				row.put("lastPaymentAt", subscription == null ? null : subscription.getLastPaymentAt());
				row.put("periodEnd", subscription == null ? null : subscription.getCurrentPeriodEnd());
				row.put("daysOverdue", daysOverdue(subscription));
				row.put("paid", payments.findByOrganizerIdOrderByPaymentIdDesc(user.getUserId()).stream()
						.map(SubscriptionPayment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
				rows.add(row);
			}
			return rows;
		});
	}

	@Override
	public void changeMonthlyPrice(BigDecimal price) {
		if (price == null || price.signum() <= 0 || price.compareTo(new BigDecimal("100000")) > 0)
			throw new BusinessRuleViolationException("The price must be between 0.01 and 100000");
		transactionManager.runInTransaction(() -> plans.findByName("MONTHLY").setPrice(price));
	}

	@Override
	public void simulateOverdue(Integer organizerId, int days) {
		if (!simulator)
			throw new BusinessRuleViolationException("Available only with the demo payment");
		transactionManager.runInTransaction(() -> {
			OrganizerSubscription subscription = subscriptions.findByOrganizerId(organizerId);
			if (subscription == null)
				throw new BusinessRuleViolationException("This organizer never paid a subscription");
			subscription.setCurrentPeriodEnd(LocalDateTime.now(clock).minusDays(Math.max(days, 1)));
			current(organizerId);
		});
	}

	@Override
	public void refreshAll() {
		transactionManager.runInTransaction(
				() -> subscriptions.findAll().forEach(s -> current(s.getOrganizerId())));
	}

	/* the stored subscription with its status brought up to date; a change is announced once */
	private OrganizerSubscription current(Integer organizerId) {
		OrganizerSubscription subscription = subscriptions.findByOrganizerId(organizerId);
		if (subscription == null || subscription.getCurrentPeriodEnd() == null)
			return subscription;
		SubscriptionStatus status = subscription.statusAt(LocalDateTime.now(clock));
		if (status != subscription.getStatus()) {
			subscription.setStatus(status);
			if (status != SubscriptionStatus.ACTIVE)
				notificationService.send(organizerId, "Subscription status: " + status.name().replace('_', ' ')
						+ (status == SubscriptionStatus.SUSPENDED ? ". You cannot publish until you pay." : "."),
						"/organizer/subscription", null);
			if (status == SubscriptionStatus.SUSPENDED)
				notificationService.notifyAdministrators("Subscription suspended for non-payment: organizer " + organizerId,
						"/admin");
		}
		return subscription;
	}

	private SubscriptionStatus statusOf(Integer organizerId, OrganizerSubscription subscription) {
		if (subscription != null && subscription.getStatus() != null)
			return subscription.getStatus();
		boolean trialUsed = events.countByOrganizerIdAndStatusNot(organizerId, EventStatus.DRAFT) > 0;
		return trialUsed ? SubscriptionStatus.EXPIRED : SubscriptionStatus.TRIAL;
	}

	private static boolean allows(SubscriptionStatus status) {
		return status == SubscriptionStatus.TRIAL || status == SubscriptionStatus.ACTIVE
				|| status == SubscriptionStatus.PAST_DUE || status == SubscriptionStatus.GRACE_PERIOD;
	}

	private long daysOverdue(OrganizerSubscription subscription) {
		if (subscription == null || subscription.getCurrentPeriodEnd() == null
				|| subscription.getStatus() == SubscriptionStatus.CANCELLED)
			return 0;
		return Math.max(0, Duration.between(subscription.getCurrentPeriodEnd(), LocalDateTime.now(clock)).toDays());
	}
}
