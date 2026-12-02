local key = KEYS[1]
local quantity = ARGV[1]

local stock = redis.call('GET', key)
if not stock then
    return 0
end

if stock == '' then
    redis.call('DEL', key)
    return 0
end

return redis.call('INCRBY', key, quantity)
