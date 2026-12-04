package dev.nezzyghost.flatboxplus.test;

import dev.nezzyghost.flatboxplus.Config;
import dev.nezzyghost.flatboxplus.ConfigScreen;
import dev.nezzyghost.flatboxplus.Targeting;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

@SuppressWarnings("UnstableApiUsage")
public class FlatBoxTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getClientWorld().waitForChunksRender();
			world.getServer().runCommand("time set noon");
			world.getServer().runCommand("execute as @p at @s run tp @s ~ ~ ~ 0 10");
			world.getServer().runCommand("execute at @p run summon minecraft:pig ~ ~ ~4 {NoAI:1b}");
			world.getServer().runCommand("execute at @p run summon minecraft:cow ~2.5 ~ ~5 {NoAI:1b}");
			context.waitTicks(40);
			world.getServer().runCommand("execute as @p at @s run tp @s ~ ~ ~ facing entity @e[type=pig,limit=1] feet");
			context.waitTicks(20);
			context.takeScreenshot("boxes");
			context.runOnClient(client -> {
				if (Targeting.target() == null) {
					throw new AssertionError("Nothing targeted while looking at the pig");
				}
				Config.get().targetOnly = true;
			});
			context.waitTicks(20);
			context.takeScreenshot("target-only");
			context.runOnClient(client -> client.setScreen(new ConfigScreen(null)));
			context.waitTicks(10);
			context.takeScreenshot("menu");
			context.runOnClient(client -> client.setScreen(null));
		}
	}
}
