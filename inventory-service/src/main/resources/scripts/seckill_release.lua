local quantity = tonumber(ARGV[1])
local current = tonumber(redis.call('hget', KEYS[2], ARGV[2]) or '0')

redis.call('incrby', KEYS[1], quantity)

if current <= quantity then
    redis.call('hdel', KEYS[2], ARGV[2])
else
    redis.call('hincrby', KEYS[2], ARGV[2], -quantity)
end

return 0
