tag @s remove bliss_regive
function bliss:strength_gem_t2/perks/clear
# Put the gem back in the main hand if it is free, otherwise anywhere in the inventory.
execute unless items entity @s weapon.mainhand * run return run function bliss:strength_gem_t2/perks/hold
function bliss:strength_gem_t2/perks/give
