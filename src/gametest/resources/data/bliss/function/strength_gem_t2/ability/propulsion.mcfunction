function bliss:cooldown
execute at @s anchored eyes positioned ^ ^ ^5 run function bliss:strength_gem_t2/ability/extras/propulsion_ring
effect clear @s
effect give @s night_vision infinite 0 true
effect give @s speed 3 1