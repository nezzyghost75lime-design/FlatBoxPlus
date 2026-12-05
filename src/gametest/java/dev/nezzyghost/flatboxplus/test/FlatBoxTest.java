package dev.nezzyghost.flatboxplus.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;

/** Uses the gem like a player would and prints what happens. */
@SuppressWarnings("UnstableApiUsage")
public class FlatBoxTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getClientWorld().waitForChunksRender();
			world.getServer().runCommand("gamemode survival @a");
			world.getServer().runCommand("difficulty peaceful");
			context.waitTicks(20);
			reset(context, world);
			state(context, world, "after give");

			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(10);
			state(context, world, "RIGHT CLICK");

			reset(context, world);
			context.getInput().holdKey(options -> options.keyShift);
			context.waitTicks(10);
			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(10);
			state(context, world, "SNEAK RIGHT CLICK");
			context.getInput().releaseKey(options -> options.keyShift);

			reset(context, world);
			context.getInput().pressKey(options -> options.keyAttack);
			context.waitTicks(10);
			state(context, world, "LEFT CLICK");

			reset(context, world);
			context.getInput().holdKey(options -> options.keyShift);
			context.waitTicks(10);
			context.getInput().pressKey(options -> options.keyAttack);
			context.waitTicks(10);
			state(context, world, "SNEAK LEFT CLICK");
			context.getInput().releaseKey(options -> options.keyShift);

			// Gem held in the fourth hotbar slot, used again after the real 10 second cooldown.
			reset(context, world);
			world.getServer().runCommand("clear @a");
			world.getServer().runCommand("execute as @a run function bliss:strength_gem_t2/perks/hold");
			context.getInput().pressKey(options -> options.keyHotbarSlots[3]);
			context.waitTicks(5);
			world.getServer().runCommand("clear @a");
			world.getServer().runCommand("execute as @a run function bliss:strength_gem_t2/perks/hold");
			context.waitTicks(10);
			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(10);
			state(context, world, "SLOT 4 FIRST USE");
			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(10);
			state(context, world, "SLOT 4 DURING COOLDOWN");
			context.waitTicks(220);
			state(context, world, "SLOT 4 COOLDOWN OVER");
			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(10);
			state(context, world, "SLOT 4 SECOND USE");

			reset(context, world);
			world.getServer().runCommand("kill @a");
			context.waitTicks(40);
			context.runOnClient(client -> client.player.respawn());
			context.waitTicks(40);
			state(context, world, "DEATH AND RESPAWN");

			world.getServer().runCommand("gamerule keep_inventory true");
			world.getServer().runCommand("kill @a");
			context.waitTicks(40);
			context.runOnClient(client -> client.player.respawn());
			context.waitTicks(40);
			state(context, world, "DEATH WITH KEEP INVENTORY");
		}
	}

	private static void reset(ClientGameTestContext context, TestSingleplayerContext world) {
		context.runOnClient(client -> client.setScreen(null));
		world.getServer().runCommand("clear @a");
		world.getServer().runCommand("effect clear @a");
		world.getServer().runCommand("tag @a remove bliss_cooldown");
		world.getServer().runCommand("function delay:clear");
		world.getServer().runCommand("execute as @a at @s run tp @s ~20 -60 ~ 0 0");
		context.waitTicks(30);
		world.getServer().runCommand("execute as @a run function bliss:strength_gem_t2/perks/give");
		context.waitTicks(30);
	}

	private static void state(ClientGameTestContext context, TestSingleplayerContext world, String label) {
		world.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().get(0);
			System.out.println("PACK " + label + " | gems=" + player.getInventory().countItem(Items.AMETHYST_SHARD)
					+ " inHand=" + player.getMainHandItem().is(Items.AMETHYST_SHARD)
					+ " tags=" + player.getTags()
					+ " effects=" + player.getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName() + ":" + e.getAmplifier()).toList());
		});
		context.takeScreenshot(label.toLowerCase().replace(' ', '-'));
	}
}
