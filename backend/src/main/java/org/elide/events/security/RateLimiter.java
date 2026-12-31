package org.elide.events.security;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/** Sliding-window limiter (CNF06). In memory: enough for ONE instance; use Redis when scaling out. */
@Component
public class RateLimiter {
	private final Map<String, Deque<Instant>> hits = new ConcurrentHashMap<>();

	/** Counts the attempt atomically and rejects it with 429 if the window is already full. */
	public void acquire(String key, int limit, Duration window) {
		Instant now = Instant.now();
		if (hits.size() > 10_000) // bounded memory: drop keys idle for more than the longest window
			hits.values().removeIf(q -> {
				synchronized (q) {
					return q.isEmpty() || q.peekLast().isBefore(now.minus(Duration.ofHours(1)));
				}
			});
		boolean[] allowed = { false };
		hits.compute(key, (k, old) -> {
			Deque<Instant> queue = old == null ? new ArrayDeque<>() : old;
			synchronized (queue) {
				while (!queue.isEmpty() && queue.peekFirst().isBefore(now.minus(window)))
					queue.pollFirst();
				if (queue.size() < limit) {
					queue.addLast(now);
					allowed[0] = true;
				}
			}
			return queue;
		});
		if (!allowed[0])
			throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many attempts. Try again later.");
	}

	public void reset(String key) {
		hits.remove(key);
	}
}
