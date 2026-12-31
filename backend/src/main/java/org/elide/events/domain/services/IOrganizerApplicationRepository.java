package org.elide.events.domain.services;

import java.util.List;
import java.util.Optional;

import org.elide.events.domain.organizer.OrganizerApplication;
import org.elide.events.domain.organizer.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IOrganizerApplicationRepository extends IEntityRepository<OrganizerApplication> {
	List<OrganizerApplication> findByUserIdOrderByApplicationIdDesc(Integer userId);

	List<OrganizerApplication> findByStatusOrderByApplicationId(ApplicationStatus status);
}
