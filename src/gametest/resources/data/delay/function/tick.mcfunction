execute store result score #l_now delay.tmp run time query gametime
execute if score #l_now delay.tmp >= #next delay.tmp run function delay:process
