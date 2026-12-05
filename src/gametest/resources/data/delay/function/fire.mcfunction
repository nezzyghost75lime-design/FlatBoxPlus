# id 0 = was started by the server/a command block
$execute if score #0 delay.const matches $(id) run $(cmd)
# otherwise run as the original entity, at its current position (skipped if it is gone/offline)
$execute as @e[scores={delay.id=$(id)}] at @s run $(cmd)
