scoreboard players set #next delay.tmp 2147483647
data modify storage delay:data work set from storage delay:data queue
data modify storage delay:data queue set value []
function delay:loop
data remove storage delay:data work
