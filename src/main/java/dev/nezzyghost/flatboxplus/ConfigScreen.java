package dev.nezzyghost.flatboxplus;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;

/** The in-game settings menu. */
public class ConfigScreen extends Screen {
	private final Screen parent;
	private int top;

	public ConfigScreen(Screen parent) {
		super(Component.literal("FlatBox+ Settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		Config config = Config.get();
		int left = width / 2 - 155;
		int right = width / 2 + 5;
		top = Math.max(24, height / 2 - 90);

		toggle(left, top, "FlatBox+", () -> config.enabled, () -> config.enabled = !config.enabled);
		toggle(right, top, "Target-only boxes", () -> config.targetOnly, () -> config.targetOnly = !config.targetOnly);
		toggle(left, top + 24, "Players", () -> config.players, () -> config.players = !config.players);
		toggle(right, top + 24, "Mobs", () -> config.mobs, () -> config.mobs = !config.mobs);

		addRenderableWidget(new IntSlider(left, top + 48, "Thickness", 1, 10, config.thickness, v -> config.thickness = v));
		addRenderableWidget(new IntSlider(right, top + 48, "Range (blocks)", 3, 64, config.range, v -> config.range = v));

		colorBox(left, top + 90, config.normalColor, v -> config.normalColor = v);
		colorBox(right, top + 90, config.targetColor, v -> config.targetColor = v);

		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(width / 2 - 75, top + 146, 150, 20).build());
	}

	private void toggle(int x, int y, String name, BooleanSupplier value, Runnable flip) {
		addRenderableWidget(Button.builder(label(name, value.getAsBoolean()), button -> {
			flip.run();
			button.setMessage(label(name, value.getAsBoolean()));
		}).bounds(x, y, 150, 20).build());
	}

	private static Component label(String name, boolean on) {
		return Component.literal(name + ": " + (on ? "ON" : "OFF"));
	}

	/** A hex colour field plus preset buttons underneath. */
	private void colorBox(int x, int y, int initial, IntConsumer setter) {
		EditBox box = new EditBox(font, x, y, 122, 20, Component.literal("Hex colour"));
		box.setMaxLength(6);
		box.setValue(String.format("%06X", initial));
		box.setResponder(text -> {
			if (text.matches("[0-9a-fA-F]{6}")) {
				setter.accept(Integer.parseInt(text, 16));
			}
		});
		addRenderableWidget(box);

		String[] names = {"Red", "Grn", "Blue", "Yel", "Wht"};
		String[] hex = {"FF0000", "00FF00", "0080FF", "FFFF00", "FFFFFF"};
		for (int i = 0; i < names.length; i++) {
			String value = hex[i];
			addRenderableWidget(Button.builder(Component.literal(names[i]), b -> box.setValue(value))
					.bounds(x + i * 30, y + 24, 30, 20).build());
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		Config config = Config.get();
		graphics.drawCenteredString(font, title, width / 2, top - 16, 0xFFFFFFFF);
		graphics.drawString(font, "Normal colour (hex)", width / 2 - 155, top + 78, 0xFFFFFFFF);
		graphics.drawString(font, "Targeted colour (hex)", width / 2 + 5, top + 78, 0xFFFFFFFF);
		// Colour previews next to the hex fields.
		graphics.fill(width / 2 - 29, top + 90, width / 2 - 9, top + 110, 0xFF000000 | config.normalColor);
		graphics.fill(width / 2 + 131, top + 90, width / 2 + 151, top + 110, 0xFF000000 | config.targetColor);
	}

	@Override
	public void onClose() {
		Config.get().save();
		minecraft.setScreen(parent);
	}

	private static final class IntSlider extends AbstractSliderButton {
		private final String name;
		private final int min;
		private final int max;
		private final IntConsumer setter;

		IntSlider(int x, int y, String name, int min, int max, int current, IntConsumer setter) {
			super(x, y, 150, 20, Component.empty(), (double) (current - min) / (max - min));
			this.name = name;
			this.min = min;
			this.max = max;
			this.setter = setter;
			updateMessage();
		}

		private int current() {
			return min + (int) Math.round(value * (max - min));
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.literal(name + ": " + current()));
		}

		@Override
		protected void applyValue() {
			setter.accept(current());
		}
	}
}
