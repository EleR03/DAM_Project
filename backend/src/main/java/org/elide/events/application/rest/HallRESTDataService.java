package org.elide.events.application.rest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

import org.elide.events.domain.services.IEventEntityFactory;
import org.elide.events.domain.services.IHallRepository;
import org.elide.events.domain.services.IVenueRepository;
import org.elide.events.domain.venue.Hall;
import org.elide.events.domain.venue.HallModel;
import org.elide.events.domain.venue.Venue;
import org.elide.events.infrastructure.ITransactionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/* REST.API for halls (permission EVENT_CREATE); a hall is created from a ready-made model. */
@RestController
@RequestMapping("/rest/data/halls")
public class HallRESTDataService {
	private static Logger logger = Logger.getLogger(HallRESTDataService.class.getName());

	@Autowired private IHallRepository hallRepository;
	@Autowired private IVenueRepository venueRepository;
	@Autowired private ITransactionManager transactionManager;
	@Autowired @Qualifier("EventEntityFactoryBase") private IEventEntityFactory factory;

	public static class HallRequest {
		@NotBlank @Size(max = 120) public String venueName;
		@NotBlank @Size(max = 80) public String city;
		@NotBlank @Size(max = 80) public String hallName;
		@NotNull public HallModel model;
		@Size(max = 200) public String address;
		@javax.validation.constraints.DecimalMin("-90") @javax.validation.constraints.DecimalMax("90") public Double latitude;
		@javax.validation.constraints.DecimalMin("-180") @javax.validation.constraints.DecimalMax("180") public Double longitude;
	}

	@GetMapping
	public List<Map<String, Object>> toCollection() {
		List<Map<String, Object>> halls = new ArrayList<>();
		for (Hall hall : hallRepository.findAll())
			if (!hall.isRemoved())
				halls.add(view(hall));
		return halls;
	}

	@GetMapping("/models")
	public List<Map<String, Object>> models() {
		List<Map<String, Object>> models = new ArrayList<>();
		for (HallModel m : HallModel.values())
			models.add(Map.of("name", m.name(), "rows", m.getRows(), "seatsPerRow", m.getSeatsPerRow(),
					"vipRows", m.getVipRows(), "aisles", m.getAisles()));
		return models;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Map<String, Object> addIntoCollection(@Valid @RequestBody HallRequest body) {
		logger.info(">>> Start Procesing: create hall " + body.hallName + " / " + body.model);
		return transactionManager.inTransaction(() -> {
			Venue venue = venueRepository.findFirstByNameAndCity(body.venueName.trim(), body.city.trim());
			if (venue == null)
				venue = factory.buildVenue(body.venueName.trim(), body.city.trim());
			if (body.address != null && !body.address.isBlank())
				venue.setAddress(body.address.trim());
			if (body.latitude != null && body.longitude != null) {
				venue.setLatitude(body.latitude);
				venue.setLongitude(body.longitude);
			}
			return view(hallRepository.add(factory.buildHallFromModel(venue, body.hallName.trim(), body.model)));
		});
	}

	private Map<String, Object> view(Hall hall) {
		Map<String, Object> view = new LinkedHashMap<>();
		view.put("hallId", hall.getHallId());
		view.put("name", hall.getName());
		view.put("venueName", hall.getVenue().getName());
		view.put("city", hall.getVenue().getCity());
		view.put("capacity", hall.getCapacity());
		view.put("model", hall.getModel());
		return view;
	}
}
