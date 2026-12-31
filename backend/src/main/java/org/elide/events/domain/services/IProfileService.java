package org.elide.events.domain.services;


public interface IProfileService {
	void updateProfile(Integer userId, String firstName, String lastName, String phone);

	void changePassword(Integer userId, String currentPassword, String newPassword);

	/** Soft delete: personal data is anonymized, sessions end; sales records stay for accounting. */
	void deleteAccount(Integer userId, String password);

	void recordView(Integer userId, Integer eventId);

	/** Returns true if the event is a favorite after the call. */
	boolean setFavorite(Integer userId, Integer eventId, boolean favorite);
}
