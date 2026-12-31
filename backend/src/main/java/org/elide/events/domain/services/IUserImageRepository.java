package org.elide.events.domain.services;

import java.util.Optional;

import org.elide.events.domain.participant.UserImage;

public interface IUserImageRepository extends IEntityRepository<UserImage> {
	Optional<UserImage> findByUserId(Integer userId);
}
