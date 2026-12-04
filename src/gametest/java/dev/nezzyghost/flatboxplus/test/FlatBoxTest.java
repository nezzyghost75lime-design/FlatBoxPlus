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
import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.gui.ModsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("UnstableApiUsage")
public class FlatBoxTest implements FabricClientGameTest {
	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("Failed: " + what);
		}
	}

	private static void lookAtPig(Minecraft client) {
		for (Entity entity : client.level.entitiesForRendering()) {
			if (entity instanceof Pig) {
				client.player.lookAt(EntityAnchorArgument.Anchor.EYES, entity.getBoundingBox().getCenter());
			}
		}
	}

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

			// Width follows the angle: a 0.6 hitbox seen face-on and corner-on from far away.
			AABB hitbox = new AABB(-0.3, 0, -0.3, 0.3, 1.8, 0.3);
			double[] face = BoxRenderer.edges(hitbox, new Vec3(0, 1.6, -100));
			double[] corner = BoxRenderer.edges(hitbox, new Vec3(-100, 1.6, -100));
			check(Math.abs(face[1] - face[0] - 0.6) < 0.01, "face-on width " + (face[1] - face[0]));
			check(Math.abs(corner[1] - corner[0] - 0.8485) < 0.01, "corner-on width " + (corner[1] - corner[0]));

			// Fill, corners and fade, seen from a diagonal.
			world.getServer().runCommand("execute at @p run tp @e[type=pig,limit=1] ~3 ~ ~3 0 0");
			context.waitTicks(20);
			context.runOnClient(client -> {
				Config config = Config.get();
				config.range = 10;
				config.fill = true;
				config.corners = true;
				config.fade = true;
				config.targetOnly = true;
				lookAtPig(client);
			});
			context.waitTicks(20);
			context.takeScreenshot("fill-corners-diagonal");
			context.runOnClient(client -> check(BoxRenderer.lastCount() == 1, "faded in box"));
			context.runOnClient(client -> client.player.setXRot(-80));
			context.waitTicks(30);
			context.runOnClient(client -> check(BoxRenderer.lastCount() == 0, "box faded out"));
			context.runOnClient(client -> {
				lookAtPig(client);
				Config.get().corners = false;
				Config.get().targetOnly = false;
			});
			context.waitTicks(20);
			context.takeScreenshot("fill-diagonal");

			context.runOnClient(client -> client.setScreen(new ConfigScreen(null)));
			context.waitTicks(10);
			context.takeScreenshot("menu-fill");
			// Reset then Cancel must leave the saved settings alone; Reset then Done restores defaults.
			context.clickScreenButton("Reset");
			context.waitTicks(5);
			context.takeScreenshot("menu-reset");
			context.clickScreenButton("Cancel");
			context.runOnClient(client -> check(Config.get().fill, "cancel keeps settings"));
			context.runOnClient(client -> client.setScreen(new ConfigScreen(null)));
			context.clickScreenButton("Reset");
			context.clickScreenButton("Done");
			context.runOnClient(client -> check(!Config.get().fill && Config.get().range == 32, "reset and done"));

			context.runOnClient(client -> {
				Screen screen = ModMenu.getConfigScreen("flatboxplus", null);
				check(screen instanceof ConfigScreen, "Mod Menu config button");
				client.setScreen(new ModsScreen(null));
			});
			context.waitTicks(20);
			context.takeScreenshot("modmenu");
			context.runOnClient(client -> client.setScreen(null));
			System.out.println("FLATBOX 1.2 checks passed");
		}
	}
}
