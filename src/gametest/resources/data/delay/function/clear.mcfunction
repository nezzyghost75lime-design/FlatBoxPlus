# function delay:clear  -> cancels every pending delay
data modify storage delay:data queue set value []
scoreboard players set #next delay.tmp 2147483647
