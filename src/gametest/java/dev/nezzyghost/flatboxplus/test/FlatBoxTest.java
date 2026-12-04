package dev.nezzyghost.flatboxplus.test;

import com.mojang.authlib.GameProfile;
import dev.nezzyghost.flatboxplus.BoxRenderer;
import dev.nezzyghost.flatboxplus.Config;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** Stages a sword fight with simulated players and takes screenshots. */
@SuppressWarnings("UnstableApiUsage")
public class FlatBoxTest implements FabricClientGameTest {
	private RemotePlayer enemy;
	private RemotePlayer bystander;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getClientWorld().waitForChunksRender();
			world.getServer().runCommand("time set noon");
			world.getServer().runCommand("gamemode survival @p");
			world.getServer().runCommand("item replace entity @p weapon.mainhand with minecraft:diamond_sword");
			context.waitTicks(20);
			context.runOnClient(client -> {
				enemy = spawn(client, 100001, "Opponent", 0.2, 2.8);
				bystander = spawn(client, 100002, "Teammate", -2.6, 4.5);
				client.player.lookAt(EntityAnchorArgument.Anchor.EYES, enemy.position().add(0, 1.2, 0));
			});
			context.waitTicks(30);
			swing(context);
			shot(context, "fight");
			check(context, 2);
			context.waitTicks(20);
			context.runOnClient(client -> enemy.animateHurt(0));
			swing(context);
			shot(context, "hit");
			context.runOnClient(client -> Config.get().targetOnly = true);
			context.waitTicks(20);
			swing(context);
			shot(context, "target-only");
			check(context, 1);
		}
	}

	private static RemotePlayer spawn(Minecraft client, int id, String name, double side, double ahead) {
		RemotePlayer player = new RemotePlayer(client.level, new GameProfile(UUID.randomUUID(), name));
		player.setId(id);
		Vec3 position = client.player.position().add(side, 0, ahead);
		player.setPos(position.x, position.y, position.z);
		player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
		player.lookAt(EntityAnchorArgument.Anchor.EYES, client.player.getEyePosition());
		player.yBodyRot = player.getYRot();
		player.yBodyRotO = player.getYRot();
		player.yHeadRotO = player.yHeadRot;
		player.setOldPosAndRot();
		client.level.addEntity(player);
		return player;
	}

	private void swing(ClientGameTestContext context) {
		context.runOnClient(client -> {
			client.player.swing(InteractionHand.MAIN_HAND);
			enemy.swing(InteractionHand.MAIN_HAND);
		});
		context.waitTicks(2);
	}

	private static void shot(ClientGameTestContext context, String name) {
		context.takeScreenshot(TestScreenshotOptions.of(name).withSize(1600, 900));
	}

	private static void check(ClientGameTestContext context, int expected) {
		context.runOnClient(client -> System.out.println("FLATBOX boxes: " + BoxRenderer.lastCount() + " expected " + expected));
	}
}
