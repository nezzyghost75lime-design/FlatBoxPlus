function bliss:strength_gem_t2/refresh
execute if entity @s[tag=bliss_cooldown] run tellraw @s {"text":"Your gem is on cooldown!","color":"red"}
execute if entity @s[tag=bliss_cooldown] run playsound minecraft:block.enchantment_table.use player @s ~ ~ ~ 0.3 1
execute unless entity @s[tag=bliss_cooldown] run function bliss:strength_gem_t2/right_click_handler