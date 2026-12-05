data modify storage delay:data queue append from storage delay:data cur
execute if score #l_due delay.tmp < #next delay.tmp run scoreboard players operation #next delay.tmp = #l_due delay.tmp
