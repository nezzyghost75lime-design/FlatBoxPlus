function bliss:strength_gem_t2/refresh
execute if entity @s[tag=bliss_cooldown] run tellraw @s {"text":"Your gem is on cooldown!","color":"red"}
execute unless entity @s[tag=bliss_cooldown] run function bliss:strength_gem_t2/left_click_handler