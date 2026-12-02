local key = KEYS[1]
local quantity = tonumber(ARGV[1])

if not quantity or quantity <= 0 or quantity % 1 ~= 0 then
    return 0
end

local stock = tonumber(redis.call('GET', key))
if not stock or quantity >= stock then
    return 0
end

redis.call('DECRBY', key, quantity)
return 1
