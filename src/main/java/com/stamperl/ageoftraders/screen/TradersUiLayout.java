package com.stamperl.ageoftraders.screen;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class TradersUiLayout {
	public static final int PANEL_WIDTH = 720;
	public static final int PANEL_HEIGHT = 410;
	public static final int HEADER_X = 12;
	public static final int HEADER_Y = 12;
	public static final int HEADER_HEIGHT = 42;
	public static final int CONTENT_X = 12;
	public static final int CONTENT_Y = 64;
	public static final int CONTENT_HEIGHT = 210;
	public static final int INVENTORY_X = 12;
	public static final int INVENTORY_Y = 286;
	public static final int INVENTORY_HEIGHT = 112;
	public static final int INVENTORY_GRID_X = (PANEL_WIDTH - 162) / 2;
	public static final int INVENTORY_GRID_Y = 304;
	public static final int HOTBAR_Y = 362;
	public static final int INVENTORY_LABEL_Y = 292;
	public static final int INNER_WIDTH = PANEL_WIDTH - 24;

	private TradersUiLayout() {
	}

	public static Rect centeredPanel(Screen screen) {
		return new Rect((screen.width - PANEL_WIDTH) / 2, (screen.height - PANEL_HEIGHT) / 2, PANEL_WIDTH, PANEL_HEIGHT);
	}

	public static String trim(TextRenderer textRenderer, String text, int maxWidth) {
		if (text == null || text.isBlank()) {
			return "";
		}
		return textRenderer.trimToWidth(Text.literal(text), Math.max(4, maxWidth)).getString();
	}

	public static int wrappedTextHeight(TextRenderer textRenderer, Text text, int width) {
		return textRenderer.wrapLines(text, Math.max(20, width)).size() * 10;
	}

	public record Rect(int x, int y, int width, int height) {
		public int right() {
			return x + width;
		}

		public int bottom() {
			return y + height;
		}
	}
}
