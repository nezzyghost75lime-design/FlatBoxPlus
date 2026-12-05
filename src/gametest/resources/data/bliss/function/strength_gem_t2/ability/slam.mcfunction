function bliss:cooldown
effect give @e[distance=..5] blindness 3 0 true
effect give @e[distance=..5] slowness 1 255 true
effect give @e[distance=..5] wither 3 0 true
effect clear @s
effect give @s night_vision infinite 0 true
effect give @s strength infinite 1 true
function bliss:strength_gem_t2/ability/extras/slam_ground_smash
playsound minecraft:entity.generic.explode player @a ~ ~ ~ 1 0.6
playsound minecraft:block.anvil.land player @a ~ ~ ~ 1 0.5
playsound minecraft:entity.iron_golem.attack player @a ~ ~ ~ 1 0.7
particle minecraft:explosion_emitter ~ ~ ~
particle minecraft:dust_plume ~ ~0.1 ~ 1.5 0.1 1.5 0.05 30 force