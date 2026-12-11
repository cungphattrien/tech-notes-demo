package com.moc.ratelimit;

/** A way of limiting the rate: asks "may this request pass?" for a key (API key or the caller's address). */
public interface RateLimiter {

    /**
     * @param allowed  true if the request may pass
     * @param used     the number of requests counted in the current window (including this one if it may pass)
     * @param waitMs  if blocked: the milliseconds to wait before trying again (0 if allowed or unknown)
     */
    record Decision(boolean allowed, long used, long waitMs) {}

    Decision tryAcquire(String key);
}
