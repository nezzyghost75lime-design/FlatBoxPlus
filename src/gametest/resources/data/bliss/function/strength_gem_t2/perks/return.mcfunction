tag @s remove bliss_return_gem
# With keepInventory on, the player still has it, so do not give a second one.
execute if items entity @s container.* *[minecraft:custom_data~{bliss:"strength_gem_t2"}] run return 0
execute if items entity @s weapon.offhand *[minecraft:custom_data~{bliss:"strength_gem_t2"}] run return 0
function bliss:strength_gem_t2/perks/give
