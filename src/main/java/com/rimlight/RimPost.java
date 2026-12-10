package com.rimlight;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.rimlight.mixin.ShaderLoaderAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectPipeline;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.util.Identifier;

import java.util.Locale;

/** Builds the rim light effect from the current settings. */
public final class RimPost {
	public static final Identifier ID = Identifier.of("rimlight", "main");

	private static PostEffectProcessor processor;
	private static int builtVersion = -1;
	private static float builtFar = -1;

	public static volatile String lastError = null;
	public static volatile int buildCount = 0;
	public static volatile int frames = 0;

	private RimPost() {
	}

	/** Runs on the world before vanilla clears the depth (for blocks, mobs and players). */
	public static PostEffectProcessor getWorld(MinecraftClient mc) {
		if (!RimConfig.get().enabled) {
			return null;
		}
		return get(mc);
	}

	/** Runs after the hand is drawn, so your held item shines too. */
	public static PostEffectProcessor get(MinecraftClient mc) {
		float far = mc.gameRenderer.getFarPlaneDistance();
		if (builtVersion != RimConfig.version || Math.abs(builtFar - far) > 0.5f) {
			rebuild(mc, far);
		}
		if (processor != null) {
			frames++;
		}
		return processor;
	}

	private static void rebuild(MinecraftClient mc, float far) {
		if (processor != null) {
			processor.close();
			processor = null;
		}
		builtVersion = RimConfig.version;
		builtFar = far;
		lastError = null;
		try {
			JsonElement json = JsonParser.parseString(buildJson(RimConfig.get(), far));
			PostEffectPipeline pipeline = PostEffectPipeline.CODEC.parse(JsonOps.INSTANCE, json).result()
				.orElseThrow(() -> new IllegalStateException("Could not read the effect definition"));
			processor = PostEffectProcessor.parseEffect(
				pipeline,
				mc.getTextureManager(),
				DefaultFramebufferSet.MAIN_ONLY,
				ID,
				((ShaderLoaderAccessor) mc.getShaderLoader()).rimlight$getProjectionMatrix()
			);
			buildCount++;
		} catch (Exception e) {
			lastError = e.toString();
			RimLightClient.LOGGER.error("Could not build the rim light effect", e);
		}
	}

	private static String f(double v) {
		return String.format(Locale.ROOT, "%.4f", v);
	}

	static String buildJson(RimConfig c, float far) {
		String e = "[" + f(far) + ",0.05,0.0,0.0]";
		String ff = "[" + f(c.strength / 100.0) + "," + f(Math.max(1, c.range)) + "," + f(Math.max(1, c.thickness)) + ",0.0]";
		return """
			{
			  "targets": { "swap": {} },
			  "passes": [
			    {
			      "vertex_shader": "minecraft:core/screenquad",
			      "fragment_shader": "rimlight:post/rim",
			      "inputs": [
			        { "sampler_name": "In", "target": "minecraft:main", "bilinear": true },
			        { "sampler_name": "Depth", "target": "minecraft:main", "use_depth_buffer": true }
			      ],
			      "output": "swap",
			      "uniforms": {
			        "RimConfig": [
			          { "name": "E", "type": "vec4", "value": %s },
			          { "name": "F", "type": "vec4", "value": %s }
			        ]
			      }
			    },
			    {
			      "vertex_shader": "minecraft:core/screenquad",
			      "fragment_shader": "minecraft:post/blit",
			      "inputs": [ { "sampler_name": "In", "target": "swap" } ],
			      "output": "minecraft:main",
			      "uniforms": {
			        "BlitConfig": [ { "name": "ColorModulate", "type": "vec4", "value": [1.0, 1.0, 1.0, 1.0] } ]
			      }
			    }
			  ]
			}
			""".formatted(e, ff);
	}
}
