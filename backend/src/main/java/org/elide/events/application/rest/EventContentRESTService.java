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
import org.elide.events.domain.event.Event;
import org.elide.events.domain.event.EventCategory;
import org.elide.events.domain.event.EventImage;
import org.elide.events.domain.event.EventStatus;
import org.elide.events.domain.services.IEventImageRepository;
import org.elide.events.domain.services.IEventRepository;
import org.elide.events.infrastructure.ITransactionManager;

/* Category, description and presentation picture of an event. */
@RestController
@RequestMapping("/rest/data/events")
public class EventContentRESTService {
	@Autowired private IEventRepository events;
	@Autowired private IEventImageRepository images;
	@Autowired private ITransactionManager transactionManager;
	@Autowired private AccessGuard guard;

	public static class DetailsRequest {
		@NotNull public EventCategory category;
		@Size(max = 4000) public String about;
	}

	@PutMapping("/{id}/details")
	public void details(@PathVariable("id") Integer id, @Valid @RequestBody DetailsRequest body) {
		guard.requireEventOwner(id);
		transactionManager.runInTransaction(() -> {
			Event event = events.getByIdOrNull(id);
			event.setCategory(body.category);
			event.setAbout(body.about == null ? null : body.about.trim());
		});
	}

	@PostMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public void upload(@PathVariable("id") Integer id, @RequestParam("file") MultipartFile file) {
		guard.requireEventOwner(id);
		Uploads.Upload upload = Uploads.read(file, 2_000_000, false);
		transactionManager.runInTransaction(() -> {
			EventImage image = images.findByEventId(id).orElseGet(EventImage::new);
			image.setEventId(id);
			image.setContentType(upload.contentType);
			image.setData(upload.data);
			images.add(image);
		});
	}

	@GetMapping("/{id}/image")
	public ResponseEntity<byte[]> image(@PathVariable("id") Integer id) {
		Event event = events.getByIdOrNull(id);
		if (event == null || (event.getStatus() == EventStatus.DRAFT && !guard.ownsOrAdmin(event.getOrganizerId())))
			return ResponseEntity.notFound().build();
		return images.findByEventId(id)
				.map(i -> ResponseEntity.ok().contentType(MediaType.parseMediaType(i.getContentType())).body(i.getData()))
				.orElseGet(() -> ResponseEntity.noContent().build());
	}
}
