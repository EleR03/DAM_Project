package org.elide.events.application.rest;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import org.elide.events.domain.sales.Order;
import org.elide.events.domain.sales.TicketView;
import org.elide.events.domain.services.IEventTicketingBusinessWorkflowService;
import org.elide.events.domain.services.IOrderRepository;
import org.elide.events.domain.services.ITicketRepository;
import org.elide.events.security.AccessGuard;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/* The buyer's own order and tickets, and the DEMO payment (no card, no money; off unless enabled). */
@RestController
@RequestMapping("/rest")
public class CheckoutRESTService {
	private static Logger logger = Logger.getLogger(CheckoutRESTService.class.getName());

	@Autowired @Qualifier("EventTicketingBusinessWorkflowServiceFacade")
	private IEventTicketingBusinessWorkflowService workflow;
	@Autowired private IOrderRepository orderRepository;
	@Autowired private ITicketRepository ticketRepository;
	@Autowired private AccessGuard guard;
	@Autowired private org.elide.events.domain.services.INotificationService notificationService;
	@Value("${payment.simulator:false}") private boolean simulator;

	@GetMapping("/data/orders/{id}")
	public Map<String, Object> order(@PathVariable("id") Integer id) {
		guard.requireOrderOwner(id);
		Order order = orderRepository.getByIdOrNull(id);
		return Map.of("orderId", id, "status", order.getStatus(), "total", order.getTotal(),
				"currency", order.getCurrency(), "remainingSeconds", Math.max(0, Duration.between(LocalDateTime.now(), order.getExpiresAt()).getSeconds()),
				"simulator", simulator,
				"items", order.getItems().stream().map(i -> Map.of("seatLabel", i.getSeatLabel(),
						"ticketTypeName", i.getTicketTypeName(), "price", i.getUnitPrice())).collect(Collectors.toList()));
	}

	@PostMapping("/service/checkout/simulatePayment")
	public List<Integer> simulatePayment(@RequestParam("orderId") Integer orderId) {
		if (!simulator)
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment is not available");
		guard.requireOrderOwner(orderId);
		logger.info(">>> Start Procesing: simulatePayment /" + orderId);
		workflow.startPayment(orderId);
		List<Integer> tickets = workflow.confirmPayment(orderId);
		notificationService.ticketsSold(orderId);
		return tickets;
	}

	@GetMapping("/data/tickets")
	public Map<String, Object> tickets(@RequestParam(name = "page", defaultValue = "0") int page) {
		Page<TicketView> result = ticketRepository.findViewsOfUser(guard.current().getId(),
				PageRequest.of(Math.max(page, 0), 20));
		return Map.of("items", result.getContent(), "page", result.getNumber(), "totalPages", result.getTotalPages());
	}
}
