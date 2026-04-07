local stock = redis.call('get', KEYS[1])
if not stock then
    return 3
end

local quantity = tonumber(ARGV[2])
local purchase_limit = tonumber(ARGV[3])
local purchased = tonumber(redis.call('hget', KEYS[2], ARGV[1]) or '0')

if purchased + quantity > purchase_limit then
    return 2
end

if tonumber(stock) < quantity then
    return 1
end

redis.call('decrby', KEYS[1], quantity)
redis.call('hincrby', KEYS[2], ARGV[1], quantity)
return 0
