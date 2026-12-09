package dev.nezzyghost.flatboxplus.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

/** Holds the gem and takes screenshots. */
@SuppressWarnings("UnstableApiUsage")
public class FlatBoxTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getClientWorld().waitForChunksRender();
			world.getServer().runCommand("gamemode survival @a");
			world.getServer().runCommand("time set 6000");
			world.getServer().runCommand("clear @a");
			world.getServer().runCommand("execute as @a run function bliss:strength_gem_t2/perks/give");
			context.waitTicks(30);
			context.takeScreenshot("gem-first-person");
			context.runOnClient(client -> client.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
			context.waitTicks(10);
			context.takeScreenshot("gem-third-person");
			System.out.println("GEM done");
		}
	}
}
