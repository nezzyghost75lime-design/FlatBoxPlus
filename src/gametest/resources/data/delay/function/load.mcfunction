scoreboard objectives add delay.tmp dummy
scoreboard objectives add delay.const dummy
scoreboard objectives add delay.id dummy
scoreboard players set #0 delay.const 0
scoreboard players set #20 delay.const 20
scoreboard players set #60 delay.const 60
scoreboard players set #1200 delay.const 1200
scoreboard players set #72000 delay.const 72000
execute unless data storage delay:data queue run data modify storage delay:data queue set value []
execute unless data storage delay:data queue[0] run scoreboard players set #next delay.tmp 2147483647
execute unless score #nextid delay.tmp matches 1.. run scoreboard players set #nextid delay.tmp 1
