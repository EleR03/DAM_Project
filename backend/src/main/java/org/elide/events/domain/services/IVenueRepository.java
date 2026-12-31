package org.elide.events.domain.services;

import org.elide.events.domain.venue.Venue;

public interface IVenueRepository extends IEntityRepository<Venue> {
	Venue findFirstByNameAndCity(String name, String city);
}
