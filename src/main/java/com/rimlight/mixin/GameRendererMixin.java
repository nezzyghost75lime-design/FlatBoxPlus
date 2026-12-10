package com.rimlight.mixin;

import com.rimlight.RimPost;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gl.ShaderLoader;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Final;
import net.minecraft.util.Identifier;
import net.minecraft.client.util.Pool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Set;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Shadow
	@Final
	private Pool pool;

	@Shadow
	@Final
	private MinecraftClient client;

	/**
	 * Vanilla wipes the depth buffer right after the world is drawn (so your hand never clips into walls).
	 * We run the rim light on the world just before that, while the real depth is still there.
	 */
	@Inject(
		method = "renderWorld",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/WorldRenderer;render(Lnet/minecraft/client/util/ObjectAllocator;Lnet/minecraft/client/render/RenderTickCounter;ZLnet/minecraft/client/render/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V",
			shift = At.Shift.AFTER
		)
	)
	private void rimlight$worldPass(RenderTickCounter tickCounter, CallbackInfo ci) {
		PostEffectProcessor p = RimPost.getWorld(this.client);
		if (p != null) {
			p.render(this.client.getFramebuffer(), this.pool);
		}
	}

	/**
	 * Vanilla runs the "post processor" after the world and before the HUD.
	 * When it is asked for our id, we hand it our own effect instead of looking one up.
	 */
	@Redirect(
		method = "render(Lnet/minecraft/client/render/RenderTickCounter;Z)V",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gl/ShaderLoader;loadPostEffect(Lnet/minecraft/util/Identifier;Ljava/util/Set;)Lnet/minecraft/client/gl/PostEffectProcessor;"
		)
	)
	private PostEffectProcessor rimlight$loadPostEffect(ShaderLoader loader, Identifier id, Set<Identifier> targets) {
		if (RimPost.ID.equals(id)) {
			return RimPost.get(MinecraftClient.getInstance());
		}
		return loader.loadPostEffect(id, targets);
	}
}
