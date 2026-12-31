package org.elide.events.application.rest;

import java.util.LinkedHashMap;
import java.util.Map;

import org.elide.events.domain.services.BusinessRuleViolationException;
import org.elide.events.domain.services.DomainValidationException;
import org.elide.events.domain.services.PaymentRejectedException;
import org.elide.events.domain.services.SeatNoLongerAvailableException;
import org.elide.events.domain.services.TicketLimitExceededException;
import org.elide.events.security.ApiException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Domain exceptions of the workflow services -> HTTP status codes (SEAT_NO_LONGER_AVAILABLE = 409). */
@RestControllerAdvice
public class RestExceptionHandler {

	@ExceptionHandler(SeatNoLongerAvailableException.class)
	public ResponseEntity<Map<String, String>> seatNoLongerAvailable(SeatNoLongerAvailableException ex) {
		return body(HttpStatus.CONFLICT, ex);
	}

	@ExceptionHandler(TicketLimitExceededException.class)
	public ResponseEntity<Map<String, String>> ticketLimitExceeded(TicketLimitExceededException ex) {
		return body(HttpStatus.CONFLICT, ex);
	}

	@ExceptionHandler(PaymentRejectedException.class)
	public ResponseEntity<Map<String, String>> paymentRejected(PaymentRejectedException ex) {
		return body(HttpStatus.PAYMENT_REQUIRED, ex);
	}

	@ExceptionHandler(BusinessRuleViolationException.class)
	public ResponseEntity<Map<String, String>> businessRuleViolation(BusinessRuleViolationException ex) {
		return body(HttpStatus.UNPROCESSABLE_ENTITY, ex);
	}

	@ExceptionHandler(DomainValidationException.class)
	public ResponseEntity<Map<String, String>> domainValidation(DomainValidationException ex) {
		return body(HttpStatus.BAD_REQUEST, ex);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Map<String, String>> dataIntegrity(DataIntegrityViolationException ex) {
		return body(HttpStatus.CONFLICT, new RuntimeException("The resource is referenced by other data!"));
	}

	@ExceptionHandler(ApiException.class)
	public ResponseEntity<Map<String, String>> api(ApiException ex) {
		return body(ex.getStatus(), ex);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> invalidRequest(MethodArgumentNotValidException ex) {
		return body(HttpStatus.BAD_REQUEST, new RuntimeException("Invalid request data"));
	}

	@ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
	public ResponseEntity<Map<String, String>> tooLarge(Exception ex) {
		return body(HttpStatus.PAYLOAD_TOO_LARGE, new RuntimeException("The file is too large"));
	}

	private ResponseEntity<Map<String, String>> body(HttpStatus status, Exception ex) {
		Map<String, String> body = new LinkedHashMap<>();
		body.put("status", String.valueOf(status.value()));
		body.put("error", ex.getClass().getSimpleName());
		body.put("message", ex.getMessage());
		return ResponseEntity.status(status).body(body);
	}
}
