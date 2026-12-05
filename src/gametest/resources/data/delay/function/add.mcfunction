# Internal: queues the command. Runs as whoever called delay:s/t/m/h.
execute if score #a_t delay.tmp matches ..-1 run scoreboard players set #a_t delay.tmp 0
execute store result score #a_due delay.tmp run time query gametime
scoreboard players operation #a_due delay.tmp += #a_t delay.tmp

# remember who called it (entities get a permanent id, server/command blocks use 0)
scoreboard players set #a_id delay.tmp 0
execute if entity @s unless score @s delay.id matches 1.. run function delay:assign_id
execute if entity @s run scoreboard players operation #a_id delay.tmp = @s delay.id

data modify storage delay:tmp entry set value {}
data modify storage delay:tmp entry.cmd set from storage delay:tmp cmd
execute store result storage delay:tmp entry.due int 1 run scoreboard players get #a_due delay.tmp
execute store result storage delay:tmp entry.id int 1 run scoreboard players get #a_id delay.tmp
data modify storage delay:data queue append from storage delay:tmp entry
execute if score #a_due delay.tmp < #next delay.tmp run scoreboard players operation #next delay.tmp = #a_due delay.tmp
