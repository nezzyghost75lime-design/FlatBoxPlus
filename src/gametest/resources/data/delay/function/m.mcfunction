# function delay:m {time:2,cmd:"function ns:name"}   (time in minutes)
$scoreboard players set #a_t delay.tmp $(time)
scoreboard players operation #a_t delay.tmp *= #1200 delay.const
$data modify storage delay:tmp cmd set value "$(cmd)"
function delay:add
