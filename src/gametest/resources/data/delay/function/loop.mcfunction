execute unless data storage delay:data work[0] run return 0
data modify storage delay:data cur set from storage delay:data work[0]
data remove storage delay:data work[0]
execute store result score #l_due delay.tmp run data get storage delay:data cur.due
execute if score #l_due delay.tmp <= #l_now delay.tmp run function delay:fire with storage delay:data cur
execute if score #l_due delay.tmp > #l_now delay.tmp run function delay:requeue
function delay:loop
