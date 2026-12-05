function bliss:cooldown
effect give @s minecraft:night_vision infinite 0 true
effect give @s minecraft:strength 5 2 true
effect give @s minecraft:speed 3 0 true
function delay:s {time:5,cmd:"function bliss:strength_gem_t2/after_effect/chad_strength"}
playsound minecraft:entity.ravager.roar player @a ~ ~ ~ 1 1
playsound minecraft:block.beacon.activate player @a ~ ~ ~ 1 1.2
playsound minecraft:entity.generic.explode player @a ~ ~ ~ 0.5 0.5
particle minecraft:flame ~ ~0.2 ~ 0.4 0.1 0.4 0.08 25 force
particle minecraft:crit ~ ~1 ~ 0.5 0.8 0.5 0.3 20 force
particle minecraft:angry_villager ~ ~2 ~ 0.3 0.2 0.3 0 4 force