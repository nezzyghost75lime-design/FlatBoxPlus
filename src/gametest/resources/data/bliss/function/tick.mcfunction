execute as @e[type=player,tag=bliss_regive] run function bliss:strength_gem_t2/perks/restore
# Keep the gem through death (1.21.11 has no keep-on-death item component).
# The gem has Curse of Vanishing, so it never drops. It is handed back after respawning.
tag @a[scores={bliss.death=1..},tag=bliss_has_gem] add bliss_return_gem
scoreboard players reset @a[scores={bliss.death=1..}] bliss.death
# @e only matches living players.
execute as @e[type=player,tag=bliss_return_gem] run function bliss:strength_gem_t2/perks/return
# Remember who is carrying the gem.
tag @e[type=player] remove bliss_has_gem
execute as @e[type=player] if items entity @s container.* *[minecraft:custom_data~{bliss:"strength_gem_t2"}] run tag @s add bliss_has_gem
execute as @e[type=player] if items entity @s weapon.offhand *[minecraft:custom_data~{bliss:"strength_gem_t2"}] run tag @s add bliss_has_gem
execute as @e[type=player] if items entity @s player.cursor *[minecraft:custom_data~{bliss:"strength_gem_t2"}] run tag @s add bliss_has_gem
