-- Sliding window with a sorted set: every request is an element, the score is its time (milliseconds).
-- KEYS[1] = the key; ARGV[1] = window length (ms); ARGV[2] = maximum number of requests; ARGV[3] = a unique id of this request.
-- Returns { allowed (1 or 0), the number of requests counted in the window, the ms to wait if blocked }.
-- The whole script runs as a single command on Redis, so no request can slip in between.
local key = KEYS[1]
local window = tonumber(ARGV[1])
local limit = tonumber(ARGV[2])
local id = ARGV[3]

-- Take the time from Redis itself, so several application instances with skewed clocks still share one reference.
local t = redis.call('TIME')
local now = t[1] * 1000 + math.floor(t[2] / 1000)

-- Drop the requests that have slid out of the window.
redis.call('ZREMRANGEBYSCORE', key, 0, now - window)
local count = redis.call('ZCARD', key)

if count < limit then
  redis.call('ZADD', key, now, id)
  redis.call('PEXPIRE', key, window)   -- the key disappears by itself when nobody calls any more
  return {1, count + 1, 0}
end

-- Blocked: how long until the oldest request in the window slides out?
local oldest = redis.call('ZRANGE', key, 0, 0, 'WITHSCORES')
local waitMs = tonumber(oldest[2]) + window - now
return {0, count, waitMs}
