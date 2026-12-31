package org.elide.events.application.rest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import org.elide.events.domain.services.ISubscriptionService;
import org.elide.events.security.AccessGuard;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/* The organizer's own subscription, and the administrator's view of all of them. */
@RestController
@RequestMapping("/rest")
public class SubscriptionRESTService {
	private static Logger logger = Logger.getLogger(SubscriptionRESTService.class.getName());

	@Autowired private ISubscriptionService subscriptions;
	@Autowired private AccessGuard guard;

	@GetMapping("/organizer/subscription")
	public Map<String, Object> mine() {
		return subscriptions.view(guard.current().getId());
	}

	@PostMapping("/organizer/subscription/pay")
	public void pay() {
		logger.info(">>> Start Procesing: pay subscription (demo)");
		subscriptions.pay(guard.current().getId());
	}

	@PostMapping("/organizer/subscription/cancel")
	public void cancel(@RequestParam("value") boolean value) {
		subscriptions.setCancelAtPeriodEnd(guard.current().getId(), value);
	}

	@GetMapping("/admin/subscriptions")
	public List<Map<String, Object>> overview() {
		return subscriptions.overview();
	}

	@PutMapping("/admin/subscriptions/price")
	public void price(@RequestParam("value") BigDecimal value) {
		subscriptions.changeMonthlyPrice(value);
	}

	@PostMapping("/admin/subscriptions/{organizerId}/overdue")
	public void overdue(@PathVariable("organizerId") Integer organizerId, @RequestParam("days") int days) {
		subscriptions.simulateOverdue(organizerId, days);
	}
}
