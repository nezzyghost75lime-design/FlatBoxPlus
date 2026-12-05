# function delay:h {time:1,cmd:"function ns:name"}   (time in hours)
$scoreboard players set #a_t delay.tmp $(time)
scoreboard players operation #a_t delay.tmp *= #72000 delay.const
$data modify storage delay:tmp cmd set value "$(cmd)"
function delay:add
