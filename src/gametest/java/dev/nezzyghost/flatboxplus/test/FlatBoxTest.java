package dev.nezzyghost.flatboxplus.test;

import dev.nezzyghost.flatboxplus.BoxRenderer;
import dev.nezzyghost.flatboxplus.Config;
import dev.nezzyghost.flatboxplus.ConfigScreen;
import dev.nezzyghost.flatboxplus.Targeting;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.pig.Pig;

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
			context.runOnClient(client -> {
				for (Entity entity : client.level.entitiesForRendering()) {
					if (entity instanceof Pig) {
						client.player.lookAt(EntityAnchorArgument.Anchor.EYES, entity.getBoundingBox().getCenter());
					}
				}
			});
			context.waitTicks(20);
			context.takeScreenshot("boxes");
			context.runOnClient(client -> {
				if (Targeting.target() == null) {
					throw new AssertionError("Nothing targeted while looking at the pig");
				}
				System.out.println("FLATBOX boxes drawn: " + BoxRenderer.lastCount());
				if (BoxRenderer.lastCount() < 2) {
					throw new AssertionError("Expected boxes on the pig and the cow");
				}
				Config.get().targetOnly = true;
			});
			context.waitTicks(20);
			context.takeScreenshot("target-only");
			context.runOnClient(client -> {
				System.out.println("FLATBOX boxes in target-only: " + BoxRenderer.lastCount());
				if (BoxRenderer.lastCount() != 1) {
					throw new AssertionError("Target-only mode should leave exactly one box");
				}
			});
			// The pig is a bit more than 3 blocks from the eyes.
			context.runOnClient(client -> Config.get().range = 3);
			context.waitTicks(5);
			context.runOnClient(client -> {
				if (BoxRenderer.lastCount() != 0) {
					throw new AssertionError("Range 3 should not reach the pig");
				}
				Config.get().range = 5;
			});
			context.waitTicks(5);
			context.runOnClient(client -> {
				if (BoxRenderer.lastCount() != 1) {
					throw new AssertionError("Range 5 should reach the pig");
				}
				System.out.println("FLATBOX range checks passed");
			});
			context.runOnClient(client -> client.setScreen(new ConfigScreen(null)));
			context.waitTicks(10);
			context.takeScreenshot("menu");
			context.runOnClient(client -> client.setScreen(null));
		}
	}
}
