package dev.nezzyghost.flatboxplus;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.IntConsumer;

/** The in-game settings menu, with a live preview. Nothing is kept until Done is pressed. */
public class ConfigScreen extends Screen {
	private static final int ROW = 22;
	private static final int PANEL_WIDTH = 104;

	private final Screen parent;
	private Config draft = Config.get().copy();
	private Button fadeButton;
	private int left;
	private int top;

	public ConfigScreen(Screen parent) {
		super(Component.literal("FlatBox+ Settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		left = width / 2 - 155;
		int second = left + 101;
		top = Math.max(18, (height - 9 * ROW) / 2 + 8);

		toggle(left, row(0), 99, "Mod", () -> draft.enabled, () -> draft.enabled = !draft.enabled);
		toggle(second, row(0), 99, "Target-only", () -> draft.targetOnly, () -> draft.targetOnly = !draft.targetOnly);
		toggle(left, row(1), 99, "Players", () -> draft.players, () -> draft.players = !draft.players);
		toggle(second, row(1), 99, "Mobs", () -> draft.mobs, () -> draft.mobs = !draft.mobs);
		slider(left, row(2), "Thickness", "", 1, 10, draft.thickness, v -> draft.thickness = v);
		slider(second, row(2), "Range", "", 3, 64, draft.range, v -> draft.range = v);
		slider(left, row(3), "Lines", "%", 10, 100, draft.lineOpacity, v -> draft.lineOpacity = v);
		slider(second, row(3), "Fill", "%", 5, 80, draft.fillOpacity, v -> draft.fillOpacity = v);
		toggle(left, row(4), 99, "Soft fill", () -> draft.fill, () -> draft.fill = !draft.fill);
		toggle(second, row(4), 99, "Corners", () -> draft.corners, () -> draft.corners = !draft.corners);
		fadeButton = toggle(left, row(5), 200, "Smooth fade (target mode)", () -> draft.fade, () -> draft.fade = !draft.fade);
		fadeButton.active = draft.targetOnly;

		colorRow(row(6), draft.normalColor, v -> draft.normalColor = v);
		colorRow(row(7), draft.targetColor, v -> draft.targetColor = v);

		button(left, row(8), 101, "Reset", () -> {
			draft = new Config();
			rebuildWidgets();
		});
		button(left + 104, row(8), 101, "Cancel", this::onClose);
		button(left + 208, row(8), 102, "Done", () -> {
			draft.apply();
			onClose();
		});
	}

	private int row(int index) {
		return top + index * ROW;
	}

	private Button button(int x, int y, int w, String text, Runnable action) {
		return addRenderableWidget(Button.builder(Component.literal(text), b -> action.run()).bounds(x, y, w, 20).build());
	}

	private Button toggle(int x, int y, int w, String name, BooleanSupplier value, Runnable flip) {
		return addRenderableWidget(Button.builder(label(name, value.getAsBoolean()), button -> {
			flip.run();
			button.setMessage(label(name, value.getAsBoolean()));
			if (fadeButton != null) {
				fadeButton.active = draft.targetOnly;
			}
		}).bounds(x, y, w, 20).build());
	}

	private static Component label(String name, boolean on) {
		return Component.literal(name + ": " + (on ? "ON" : "OFF"));
	}

	private void slider(int x, int y, String name, String unit, int min, int max, int current, IntConsumer setter) {
		addRenderableWidget(new IntSlider(x, y, name, unit, min, max, current, setter));
	}

	/** A hex colour field followed by preset buttons. */
	private void colorRow(int y, int initial, IntConsumer setter) {
		EditBox box = new EditBox(font, left + 42, y, 56, 20, Component.literal("Hex colour"));
		box.setMaxLength(6);
		box.setValue(String.format("%06X", initial));
		box.setResponder(text -> {
			if (text.matches("[0-9a-fA-F]{6}")) {
				setter.accept(Integer.parseInt(text, 16));
			}
		});
		addRenderableWidget(box);

		String[] names = {"R", "G", "B", "Y", "W"};
		String[] hex = {"FF0000", "00FF00", "0080FF", "FFFF00", "FFFFFF"};
		for (int i = 0; i < names.length; i++) {
			String value = hex[i];
			button(left + 100 + i * 20, y, 20, names[i], () -> box.setValue(value));
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		graphics.drawCenteredString(font, title, width / 2, top - 13, 0xFFFFFFFF);
		graphics.drawString(font, "Normal", left, row(6) + 6, 0xFFFFFFFF);
		graphics.drawString(font, "Target", left, row(7) + 6, 0xFFFFFFFF);
		renderPreview(graphics, left + 206, row(0), PANEL_WIDTH, 8 * ROW - 2);
	}

	/** Two sample figures showing how the current (unsaved) settings look. */
	private void renderPreview(GuiGraphics graphics, int x, int y, int w, int h) {
		graphics.fill(x, y, x + w, y + h, 0xE0202830);
		graphics.drawCenteredString(font, "Preview", x + w / 2, y + 5, 0xFFFFFFFF);

		// With fade on, the targeted sample is "looked at" and "looked away from" in turn.
		float visibility = 1.0F;
		if (draft.targetOnly && draft.fade) {
			long time = System.currentTimeMillis() % 2000;
			float fadeMillis = BoxRenderer.FADE_SECONDS * 1000;
			visibility = time < 1200 ? Math.min(1, time / fadeMillis) : Math.max(0, 1 - (time - 1200) / fadeMillis);
		}
		sample(graphics, x + 28, y + 40, draft.targetOnly ? -1 : draft.normalColor, 1.0F);
		sample(graphics, x + 76, y + 40, draft.targetColor, visibility);
		graphics.drawCenteredString(font, "Other", x + 28, y + 132, 0xFFB0B0B0);
		graphics.drawCenteredString(font, "Target", x + 76, y + 132, 0xFFB0B0B0);
		if (!draft.enabled) {
			graphics.drawCenteredString(font, "Mod is OFF", x + w / 2, y + 150, 0xFFFF8080);
		}
	}

	/** A plain mannequin, with a box around it unless rgb is negative. */
	private void sample(GuiGraphics graphics, int centre, int y, int rgb, float visibility) {
		int body = 0xFF8A929C;
		graphics.fill(centre - 8, y + 4, centre + 8, y + 20, body);
		graphics.fill(centre - 8, y + 21, centre + 8, y + 50, body);
		graphics.fill(centre - 14, y + 21, centre - 9, y + 49, body);
		graphics.fill(centre + 9, y + 21, centre + 14, y + 49, body);
		graphics.fill(centre - 8, y + 51, centre - 1, y + 82, body);
		graphics.fill(centre + 1, y + 51, centre + 8, y + 82, body);
		if (rgb < 0 || !draft.enabled || visibility <= 0) {
			return;
		}
		int x0 = centre - 15;
		int x1 = centre + 15;
		int y0 = y;
		int y1 = y + 86;
		if (draft.fill) {
			graphics.fill(x0, y0, x1, y1, Config.argb(rgb, draft.fillOpacity * visibility));
		}
		int color = Config.argb(rgb, draft.lineOpacity * visibility);
		// World lines are measured in screen pixels, the menu in scaled GUI pixels.
		int t = Math.max(1, Math.round(draft.thickness / (float) minecraft.getWindow().getGuiScale()));
		int cx = draft.corners ? (int) Math.round((x1 - x0) * BoxRenderer.CORNER_WIDTH) : (x1 - x0 + 1) / 2;
		int cy = draft.corners ? (int) Math.round((y1 - y0) * BoxRenderer.CORNER_HEIGHT) : (y1 - y0 + 1) / 2;
		for (int[] horizontal : new int[][] {{x0, y0}, {x0, y1 - t}}) {
			graphics.fill(x0, horizontal[1], x0 + cx, horizontal[1] + t, color);
			graphics.fill(x1 - cx, horizontal[1], x1, horizontal[1] + t, color);
		}
		for (int edge : new int[] {x0, x1 - t}) {
			graphics.fill(edge, y0 + t, edge + t, Math.min(y0 + cy, y1 - t), color);
			graphics.fill(edge, Math.max(y1 - cy, y0 + t), edge + t, y1 - t, color);
		}
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}

	private static final class IntSlider extends AbstractSliderButton {
		private final String name;
		private final String unit;
		private final int min;
		private final int max;
		private final IntConsumer setter;

		IntSlider(int x, int y, String name, String unit, int min, int max, int current, IntConsumer setter) {
			super(x, y, 99, 20, Component.empty(), (double) (current - min) / (max - min));
			this.name = name;
			this.unit = unit;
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
			setMessage(Component.literal(name + ": " + current() + unit));
		}

		@Override
		protected void applyValue() {
			setter.accept(current());
		}
	}
}
