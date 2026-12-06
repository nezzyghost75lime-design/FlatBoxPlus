package com.entityattackindicator.test;

import com.entityattackindicator.AimMath;
import com.entityattackindicator.ConfigScreenBuilder;
import com.entityattackindicator.EaiConfig;
import com.entityattackindicator.IndicatorAnchor;
import com.entityattackindicator.IndicatorHud;
import com.entityattackindicator.IndicatorPreset;
import com.entityattackindicator.IndicatorShape;
import com.terraformersmc.modmenu.ModMenu;
import com.terraformersmc.modmenu.gui.ModsScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screen.Screen;

@SuppressWarnings("UnstableApiUsage")
public class EaiTest implements FabricClientGameTest {
	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("Failed: " + what);
		}
	}

	private static String hex(int rgb) {
		return String.format("%06X", rgb & 0xFFFFFF);
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getClientWorld().waitForChunksRender();
			world.getServer().runCommand("time set noon");
			world.getServer().runCommand("execute as @p at @s run tp @s ~ ~ ~ 0 0");
			// A zombie 6 blocks in front of me that looks right at me.
			world.getServer().runCommand("execute at @p run summon minecraft:zombie ~ ~ ~6 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
			context.runOnClient(client -> {
				EaiConfig c = EaiConfig.get();
				c.targetMobs = true;
				c.smoothFade = false;
				c.shape = IndicatorShape.CROSSHAIR_RING;
				c.anchor = IndicatorAnchor.ABOVE_HEAD;
				c.size = 14;
			});
			context.waitTicks(40);

			// 1) Zombie looks at me: green.
			world.getServer().runCommand("execute as @e[type=zombie] at @s run tp @s ~ ~ ~ facing entity @p eyes");
			context.waitTicks(10);
			context.takeScreenshot("green-aimed-at-me");
			context.runOnClient(client -> {
				System.out.println("EAI DEBUG " + IndicatorHud.lastDebug);
				System.out.println("EAI facing me: count=" + IndicatorHud.lastCount + " color=" + hex(IndicatorHud.lastColor));
				check(IndicatorHud.lastCount == 1, "one indicator drawn, got " + IndicatorHud.lastCount);
				check(IndicatorHud.lastColor == EaiConfig.get().greenColor, "green when aimed at me");
			});

			// 2) Zombie looks far away: red.
			world.getServer().runCommand("execute as @e[type=zombie] at @s run tp @s ~ ~ ~ 90 0");
			context.waitTicks(10);
			context.takeScreenshot("red-looking-away");
			context.runOnClient(client -> {
				System.out.println("EAI looking away: color=" + hex(IndicatorHud.lastColor));
				check(IndicatorHud.lastColor == EaiConfig.get().redColor, "red when looking away");
			});

			// 3) Smooth fade: a slight miss is between yellow and red, green still snaps on instantly.
			context.runOnClient(client -> EaiConfig.get().smoothFade = true);
			world.getServer().runCommand("execute as @e[type=zombie] at @s run tp @s ~ ~ ~ 168 0");
			context.waitTicks(10);
			context.takeScreenshot("fade-near-miss");
			context.runOnClient(client -> {
				EaiConfig c = EaiConfig.get();
				int col = IndicatorHud.lastColor;
				System.out.println("EAI near miss (fade): color=" + hex(col));
				check(col != c.redColor && col != c.greenColor && col != -1, "fade colour is a mix, got " + hex(col));
			});
			world.getServer().runCommand("execute as @e[type=zombie] at @s run tp @s ~ ~ ~ facing entity @p eyes");
			context.waitTicks(5);
			context.runOnClient(client -> check(IndicatorHud.lastColor == EaiConfig.get().greenColor, "fade mode still snaps to green"));

			// Pure maths, no game needed.
			EaiConfig cfg = new EaiConfig();
			cfg.smoothFade = false;
			check(AimMath.pickColor(cfg, true, 0) == cfg.greenColor, "pickColor green");
			check(AimMath.pickColor(cfg, false, 0.4) == cfg.yellowColor, "pickColor yellow");
			check(AimMath.pickColor(cfg, false, 1.0) == cfg.orangeColor, "pickColor orange");
			check(AimMath.pickColor(cfg, false, 2.0) == cfg.redColor, "pickColor red");

			// 4) Every shape, drawn on the zombie.
			context.runOnClient(client -> EaiConfig.get().smoothFade = false);
			world.getServer().runCommand("execute as @e[type=zombie] at @s run tp @s ~ ~ ~ facing entity @p eyes");
			for (IndicatorShape shape : IndicatorShape.values()) {
				context.runOnClient(client -> {
					EaiConfig c = EaiConfig.get();
					c.shape = shape;
					c.anchor = IndicatorAnchor.TORSO;
					c.size = 16;
					c.thickness = 3;
				});
				context.waitTicks(3);
				context.takeScreenshot("shape-" + shape.name().toLowerCase());
				context.runOnClient(client -> check(IndicatorHud.lastCount == 1, "shape " + shape + " drawn"));
			}

			// 5) Positions and presets.
			for (IndicatorAnchor anchor : IndicatorAnchor.values()) {
				context.runOnClient(client -> {
					EaiConfig c = EaiConfig.get();
					c.shape = IndicatorShape.HOLLOW_DIAMOND;
					c.anchor = anchor;
				});
				context.waitTicks(3);
				context.takeScreenshot("anchor-" + anchor.name().toLowerCase());
				context.runOnClient(client -> check(IndicatorHud.lastCount == 1, "anchor " + anchor + " drawn"));
			}
			for (IndicatorPreset preset : IndicatorPreset.values()) {
				context.runOnClient(client -> {
					EaiConfig c = EaiConfig.get();
					int red = c.redColor;
					int opacity = c.opacity;
					preset.apply(c);
					check(c.redColor == red && c.opacity == opacity, "preset keeps colours and opacity");
				});
				context.waitTicks(3);
				context.takeScreenshot("preset-" + preset.name().toLowerCase());
				context.runOnClient(client -> check(IndicatorHud.lastCount == 1, "preset " + preset + " drawn"));
			}

			// 6) Behind a wall the indicator hides (only when I can see them).
			context.runOnClient(client -> EaiConfig.get().onlyWhenVisible = true);
			world.getServer().runCommand("execute at @p run fill ~-2 ~ ~3 ~2 ~4 ~3 minecraft:stone");
			context.waitTicks(10);
			context.takeScreenshot("behind-wall");
			context.runOnClient(client -> check(IndicatorHud.lastCount == 0, "hidden behind a wall, count " + IndicatorHud.lastCount));
			world.getServer().runCommand("execute at @p run fill ~-2 ~ ~3 ~2 ~4 ~3 minecraft:air");
			context.waitTicks(10);
			context.runOnClient(client -> check(IndicatorHud.lastCount == 1, "visible again"));

			// 7) Disabled, mobs off, max distance.
			context.runOnClient(client -> EaiConfig.get().targetMobs = false);
			context.waitTicks(3);
			context.runOnClient(client -> check(IndicatorHud.lastCount == 0, "mobs off"));
			context.runOnClient(client -> {
				EaiConfig.get().targetMobs = true;
				EaiConfig.get().maxDistance = 4.0;
			});
			context.waitTicks(3);
			context.runOnClient(client -> check(IndicatorHud.lastCount == 0, "beyond max distance"));
			context.runOnClient(client -> EaiConfig.get().maxDistance = 48.0);

			// 8) Config screen and Mod Menu.
			context.runOnClient(client -> client.setScreen(ConfigScreenBuilder.build(null)));
			context.waitTicks(10);
			context.takeScreenshot("config-screen");
			context.runOnClient(client -> client.setScreen(null));
			context.runOnClient(client -> {
				Screen screen = ModMenu.getConfigScreen("entityattackindicator", null);
				check(screen != null, "Mod Menu config button");
				client.setScreen(new ModsScreen(null));
			});
			context.waitTicks(20);
			context.takeScreenshot("modmenu");
			context.runOnClient(client -> client.setScreen(null));
			System.out.println("EAI checks passed");
		}
	}
}
