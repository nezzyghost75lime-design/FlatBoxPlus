package com.cinematiclook;

import com.cinematiclook.mixin.ShaderLoaderAccessor;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.PostEffectPipeline;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.util.Identifier;

import java.util.Locale;

/** Builds the full-screen effect from the current settings. */
public final class CinematicPost {
	public static final Identifier ID = Identifier.of("cinematiclook", "main");
	public static final int BLUR_LEVELS = 6;

	private static PostEffectProcessor processor;
	private static PostEffectProcessor worldProcessor;
	private static int builtVersion = -1;
	private static int builtLevel = -1;
	private static float builtFar = -1;

	/** How much the blur is on right now, 0 to BLUR_LEVELS (set from the client tick). */
	public static volatile int blurLevel = 0;
	/** Used by the tests to force a blur level, -1 = off. */
	public static volatile int forcedBlurLevel = -1;

	public static volatile String lastError = null;
	public static volatile int buildCount = 0;
	public static volatile int frames = 0;

	private CinematicPost() {
	}

	private static int level() {
		return forcedBlurLevel >= 0 ? forcedBlurLevel : blurLevel;
	}

	/** The part that runs on the world before the hand is drawn (blur and rim light need the real depth). */
	public static PostEffectProcessor getWorld(MinecraftClient mc) {
		CinematicConfig c = CinematicConfig.get();
		if (!c.enabled || (!c.rim && !(c.motionBlur && level() > 0))) {
			return null;
		}
		get(mc);
		return worldProcessor;
	}

	public static PostEffectProcessor get(MinecraftClient mc) {
		float far = mc.gameRenderer.getFarPlaneDistance();
		if (builtVersion != CinematicConfig.version || builtLevel != level() || Math.abs(builtFar - far) > 0.5f) {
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
		if (worldProcessor != null) {
			worldProcessor.close();
			worldProcessor = null;
		}
		builtVersion = CinematicConfig.version;
		builtLevel = level();
		builtFar = far;
		lastError = null;
		try {
			processor = parse(mc, buildJson(CinematicConfig.get(), builtLevel, far, 2));
			worldProcessor = parse(mc, buildJson(CinematicConfig.get(), builtLevel, far, 1));
			buildCount++;
		} catch (Exception e) {
			lastError = e.toString();
			CinematicLookClient.LOGGER.error("Could not build the cinematic effect", e);
		}
	}

	private static PostEffectProcessor parse(MinecraftClient mc, String text) throws Exception {
		JsonElement json = JsonParser.parseString(text);
		PostEffectPipeline pipeline = PostEffectPipeline.CODEC.parse(JsonOps.INSTANCE, json).result()
			.orElseThrow(() -> new IllegalStateException("Could not read the effect definition"));
		return PostEffectProcessor.parseEffect(
			pipeline,
			mc.getTextureManager(),
			DefaultFramebufferSet.MAIN_ONLY,
			ID,
			((ShaderLoaderAccessor) mc.getShaderLoader()).cinematiclook$getProjectionMatrix()
		);
	}

	private static String f(double v) {
		return String.format(Locale.ROOT, "%.4f", v);
	}

	private static String rgb(int c, double w) {
		return "[" + f(((c >> 16) & 255) / 255.0) + "," + f(((c >> 8) & 255) / 255.0) + "," + f((c & 255) / 255.0) + "," + f(w) + "]";
	}

	/** mode 1 = world (before the hand: blur, rim light), mode 2 = everything else, after the hand. */
	static String buildJson(CinematicConfig c, int level, float far, int mode) {
		ColorTheme.Pair col = c.colours();
		boolean themeOn = c.theme != ColorTheme.OFF;
		double blurAmount = mode == 1 && c.motionBlur ? (level / (double) BLUR_LEVELS) * (c.blurStrength / 100.0) : 0.0;
		String a = "[" + f(c.bloom / 100.0) + "," + f(c.bloomThreshold / 100.0) + "," + f(Math.max(1, c.bloomRadius)) + "," + f(c.fireGlow / 100.0) + "]";
		String b = "[" + f(mode == 2 && c.spiderVerse ? c.spiderStrength / 100.0 : 0.0) + "," + f(c.saturation / 100.0) + "," + f(c.contrast / 100.0) + "," + f(mode == 2 && themeOn ? c.themeStrength / 100.0 : 0.0) + "]";
		String cc = rgb(col.shadow(), blurAmount);
		String d = rgb(col.highlight(), Math.max(1, c.blurStartDistance));
		String e = "[" + f(far) + ",0.05,18.0," + mode + ".0]";
		String ff = "[" + f(c.rim ? c.rimStrength / 100.0 : 0.0) + "," + f(Math.max(1, c.rimRange)) + "," + f(Math.max(1, c.rimThickness)) + ",0.0]";
		return """
			{
			  "targets": { "swap": {} },
			  "passes": [
			    {
			      "vertex_shader": "minecraft:core/screenquad",
			      "fragment_shader": "cinematiclook:post/cinematic",
			      "inputs": [
			        { "sampler_name": "In", "target": "minecraft:main", "bilinear": true },
			        { "sampler_name": "Depth", "target": "minecraft:main", "use_depth_buffer": true }
			      ],
			      "output": "swap",
			      "uniforms": {
			        "CinematicConfig": [
			          { "name": "A", "type": "vec4", "value": %s },
			          { "name": "B", "type": "vec4", "value": %s },
			          { "name": "C", "type": "vec4", "value": %s },
			          { "name": "D", "type": "vec4", "value": %s },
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
			""".formatted(a, b, cc, d, e, ff);
	}
}
