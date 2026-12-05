# function delay:s {time:5,cmd:"function ns:name"}   (time in seconds)
$scoreboard players set #a_t delay.tmp $(time)
scoreboard players operation #a_t delay.tmp *= #20 delay.const
$data modify storage delay:tmp cmd set value "$(cmd)"
function delay:add
