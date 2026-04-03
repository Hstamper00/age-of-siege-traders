package com.stamperl.ageoftraders.screen;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

import java.util.List;

public final class TradersUiTheme {
	public static final int SCRIM = 0x90070A0E;
	public static final int FRAME = 0xFF12181D;
	public static final int FRAME_BORDER = 0xC02A333B;
	public static final int PANEL = 0xFF1A2229;
	public static final int PANEL_HEADER = 0xFF202930;
	public static final int PANEL_BORDER = 0xA033404B;
	public static final int CARD = 0x66222D37;
	public static final int CARD_BORDER = 0xFF31414F;
	public static final int INVENTORY = 0xAA182028;
	public static final int SLOT_FILL = 0xAA10161D;
	public static final int SLOT_BORDER = 0xFF42515F;
	public static final int TEXT_PRIMARY = 0xFFEAEFF3;
	public static final int TEXT_SECONDARY = 0xFF99A6B1;
	public static final int TEXT_MUTED = 0xFF76818A;
	public static final int TEXT_WARM = 0xFFD6C49E;
	public static final int TEXT_ACCENT = 0xFF7FD0D8;
	public static final int TEXT_SUCCESS = 0xFF8FD08F;
	public static final int TEXT_WARNING = 0xFFE49A6B;

	private TradersUiTheme() {
	}

	public static void drawFrame(DrawContext context, int x, int y, int width, int height) {
		context.fill(x, y, x + width, y + height, FRAME);
		context.drawBorder(x, y, width, height, FRAME_BORDER);
	}

	public static void drawPanel(DrawContext context, int x, int y, int width, int height) {
		context.fill(x, y, x + width, y + height, PANEL);
		context.drawBorder(x, y, width, height, PANEL_BORDER);
	}

	public static void drawPanelHeader(DrawContext context, int x, int y, int width, int height) {
		context.fill(x, y, x + width, y + height, PANEL_HEADER);
		context.drawBorder(x, y, width, height, PANEL_BORDER);
	}

	public static void drawCard(DrawContext context, int x, int y, int width, int height) {
		context.fill(x, y, x + width, y + height, CARD);
		context.drawBorder(x, y, width, height, CARD_BORDER);
	}

	public static void drawInventoryTray(DrawContext context, int x, int y, int width, int height) {
		context.fill(x, y, x + width, y + height, INVENTORY);
		context.drawBorder(x, y, width, height, PANEL_BORDER);
	}

	public static void drawSlotBox(DrawContext context, int x, int y) {
		context.fill(x, y, x + 18, y + 18, SLOT_FILL);
		context.drawBorder(x, y, 18, 18, SLOT_BORDER);
	}

	public static void drawInventoryGrid(DrawContext context, int x, int y) {
		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				drawSlotBox(context, x + column * 18, y + row * 18);
			}
		}
		int hotbarY = y + 58;
		for (int column = 0; column < 9; column++) {
			drawSlotBox(context, x + column * 18, hotbarY);
		}
	}

	public static int drawWrappedText(DrawContext context, TextRenderer textRenderer, Text text, int x, int y, int width, int color) {
		List<OrderedText> lines = textRenderer.wrapLines(text, Math.max(24, width));
		int lineY = y;
		for (OrderedText line : lines) {
			context.drawText(textRenderer, line, x, lineY, color, false);
			lineY += 10;
		}
		return lineY;
	}
}
