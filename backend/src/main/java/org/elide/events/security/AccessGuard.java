package org.elide.events.security;

import org.elide.events.domain.event.Event;
import org.elide.events.domain.identity.UserRole;
import org.elide.events.domain.sales.Order;
import org.elide.events.domain.sales.SeatHold;
import org.elide.events.domain.services.IEventRepository;
import org.elide.events.domain.services.IOrderRepository;
import org.elide.events.domain.services.ISeatHoldRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Ownership rules (CNF07): a role is not enough, the resource must belong to the caller (or the caller is admin). */
@Component
public class AccessGuard {
	@Autowired private IEventRepository events;
	@Autowired private IOrderRepository orders;
	@Autowired private ISeatHoldRepository holds;

	/** Current principal or null for anonymous requests. */
	public AuthUser current() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth != null && auth.getPrincipal() instanceof AuthUser ? (AuthUser) auth.getPrincipal() : null;
	}

	public boolean ownsOrAdmin(Integer ownerId) {
		AuthUser user = current();
		return user != null && (user.getRole() == UserRole.ADMINISTRATOR || user.getId().equals(ownerId));
	}

	public void requireEventOwner(Integer eventId) {
		Event event = events.getByIdOrNull(eventId);
		require(event == null ? null : event.getOrganizerId());
	}

	public void requireOrderOwner(Integer orderId) {
		Order order = orders.getByIdOrNull(orderId);
		require(order == null ? null : order.getUserId());
	}

	public void requireHoldOwner(Integer holdId) {
		SeatHold hold = holds.getByIdOrNull(holdId);
		require(hold == null ? null : hold.getUserId());
	}

	/** A missing resource and a foreign one give the same answer, so ids cannot be probed. */
	private void require(Integer ownerId) {
		if (ownerId == null || !ownsOrAdmin(ownerId))
			throw new ApiException(HttpStatus.FORBIDDEN, "Access denied");
	}
}
