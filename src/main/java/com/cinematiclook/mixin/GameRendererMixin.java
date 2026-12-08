package com.cinematiclook.mixin;

import com.cinematiclook.CinematicPost;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gl.ShaderLoader;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Set;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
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
	private PostEffectProcessor cinematiclook$loadPostEffect(ShaderLoader loader, Identifier id, Set<Identifier> targets) {
		if (CinematicPost.ID.equals(id)) {
			return CinematicPost.get(MinecraftClient.getInstance());
		}
		return loader.loadPostEffect(id, targets);
	}
}
