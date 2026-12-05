# function delay:t {time:20,cmd:"function ns:name"}   (time in ticks)
$scoreboard players set #a_t delay.tmp $(time)
$data modify storage delay:tmp cmd set value "$(cmd)"
function delay:add
