package com.stamperl.ageoftraders.screen;

import com.stamperl.ageoftraders.TheAgeOfTradersMod;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class QuestScreen extends HandledScreen<QuestScreenHandler> {
	private static final Identifier TEXTURE = new Identifier(TheAgeOfTradersMod.MOD_ID, "textures/gui/trader.png");

	public QuestScreen(QuestScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title);
		this.backgroundWidth = 256;
		this.backgroundHeight = 240;
		this.playerInventoryTitleY = 126;
	}

	@Override
	protected void init() {
		super.init();
		titleX = 20;
		titleY = 12;
	}

	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		int x = (width - backgroundWidth) / 2;
		int y = (height - backgroundHeight) / 2;
		context.drawTexture(TEXTURE, x, y, 0, 0, backgroundWidth, backgroundHeight, backgroundWidth, backgroundHeight);
		context.fill(x + 18, y + 18, x + 238, y + 54, 0xFFE4C58D);
		context.fill(x + 20, y + 20, x + 236, y + 52, 0xFFF0D9AA);
		context.fill(x + 20, y + 50, x + 236, y + 52, 0xFFD2B379);
		context.fill(x + 20, y + 70, x + 236, y + 120, 0xFFF3E6C4);
		context.fill(x + 20, y + 122, x + 236, y + 132, 0xFFE2C791);
	}

	@Override
	protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
		context.drawText(textRenderer, title, titleX, titleY, 0x4B3115, false);
		context.drawText(textRenderer, Text.literal("Pick one contract from Snik."), 20, 52, 0x7A5D31, false);
		context.drawText(textRenderer, Text.literal("Offers: " + handler.getVisibleOffers()), 158, 52, 0x7A5D31, false);
		context.drawText(textRenderer, Text.literal("Reward"), 28, 78, 0x6F5329, false);
		context.drawText(textRenderer, Text.literal(handler.getQuestReward() + " coins"), 28, 92, 0x4B3115, false);
		context.drawText(textRenderer, Text.literal("Progress"), 28, 106, 0x6F5329, false);
		context.drawText(textRenderer, Text.literal(handler.getQuestProgress() + " / " + handler.getQuestTarget()), 28, 118, 0x4B3115, false);
		context.drawText(textRenderer, Text.literal("Active Quest"), 144, 78, 0x6F5329, false);
		context.drawText(textRenderer, Text.literal("Claim"), 198, 106, 0x6F5329, false);
		super.drawForeground(context, mouseX, mouseY);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		renderBackground(context);
		super.render(context, mouseX, mouseY, delta);
		drawMouseoverTooltip(context, mouseX, mouseY);
	}
}
