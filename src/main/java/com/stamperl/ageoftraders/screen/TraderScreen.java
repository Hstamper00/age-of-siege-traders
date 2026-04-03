package com.stamperl.ageoftraders.screen;

import com.stamperl.ageoftraders.TheAgeOfTradersMod;
import com.stamperl.ageoftraders.economy.TraderCategory;
import com.stamperl.ageoftraders.economy.TreasuryMilestones;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class TraderScreen extends HandledScreen<TraderScreenHandler> {
	private static final Identifier TEXTURE = new Identifier(TheAgeOfTradersMod.MOD_ID, "textures/gui/trader.png");
	private static final Text SELL_HINT = Text.literal("Place loot in the sell slot, then click the seal.");

	public TraderScreen(TraderScreenHandler handler, PlayerInventory inventory, Text title) {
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
		if (handler.getMode() == TraderScreenMode.BUY) {
			context.fill(x + 18, y + 18, x + 238, y + 54, 0xFFE4C58D);
			context.fill(x + 20, y + 20, x + 236, y + 52, 0xFFF0D9AA);
			context.fill(x + 20, y + 50, x + 236, y + 52, 0xFFD2B379);
		}
		if (handler.getMode() == TraderScreenMode.BANK) {
			context.fill(x + 18, y + 24, x + 238, y + 118, 0xFFE9D4A5);
			context.fill(x + 20, y + 26, x + 236, y + 116, 0xFFF3E6C4);
		}
	}

	@Override
	protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
		context.drawText(textRenderer, title, titleX, titleY, 0x4B3115, false);
		if (handler.getMode() == TraderScreenMode.BUY) {
			context.fill(18, 72, 238, 118, 0xFFE9D4A5);
			context.fill(20, 74, 236, 116, 0xFFF3E6C4);
			Text treasury = Text.literal("Treasury");
			Text amount = Text.literal(handler.getCurrentBankBalance() + " coins");
			Text tier = handler.getCategory() == TraderCategory.CARAVAN
				? Text.literal("Stock Tier: Rare Caravan")
				: Text.literal("Stock Tier: " + TreasuryMilestones.nameForTier(handler.getUnlockedStockTier()));
			Text pageTier = handler.getCategory() == TraderCategory.CARAVAN
				? Text.literal("Viewing: Caravan Wares")
				: Text.literal("Viewing: " + TreasuryMilestones.nameForTier(handler.getViewedStockTier()));
			Text discount = Text.literal("Guild Discount: " + handler.getCurrentDiscountPercent() + "%");
			Text next = handler.getNextUnlockThreshold() < 0
				? Text.literal("All stock unlocked for this age")
				: Text.literal("Next unlock at " + handler.getNextUnlockThreshold() + " coins");
			int treasuryX = (backgroundWidth - textRenderer.getWidth(treasury)) / 2;
			int amountX = (backgroundWidth - textRenderer.getWidth(amount)) / 2;
			int tierX = (backgroundWidth - textRenderer.getWidth(tier)) / 2;
			int pageTierX = (backgroundWidth - textRenderer.getWidth(pageTier)) / 2;
			int discountX = (backgroundWidth - textRenderer.getWidth(discount)) / 2;
			int nextX = (backgroundWidth - textRenderer.getWidth(next)) / 2;
			context.drawText(textRenderer, treasury, treasuryX, 80, 0x6F5329, false);
			context.drawText(textRenderer, amount, amountX, 92, 0x4B3115, false);
			context.drawText(textRenderer, tier, tierX, 104, 0x6F5329, false);
			context.drawText(textRenderer, pageTier, pageTierX, 114, 0x6F5329, false);
			context.drawText(textRenderer, discount, discountX, 124, 0x6F5329, false);
			context.drawText(textRenderer, next, nextX, 134, 0x7A5D31, false);
		} else if (handler.getMode() == TraderScreenMode.SELL) {
			context.drawText(textRenderer, Text.literal("Coin Values"), 20, 38, 0x6F5329, false);
			context.drawText(textRenderer, Text.literal("Sell Slot"), 20, 68, 0x6F5329, false);
			context.drawText(textRenderer, SELL_HINT, 20, 102, 0x7A5D31, false);
		} else {
			Text heading = Text.literal("Shared Treasury");
			String amountString = handler.getCurrentBankBalance() + " coins saved";
			Text amount = Text.literal(amountString);
			int headingX = (backgroundWidth - textRenderer.getWidth(heading)) / 2;
			int amountX = (backgroundWidth - textRenderer.getWidth(amount)) / 2;
			context.drawText(textRenderer, heading, headingX, 48, 0x6F5329, false);
			context.drawText(textRenderer, amount, amountX, 72, 0x4B3115, false);
		}
		super.drawForeground(context, mouseX, mouseY);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		renderBackground(context);
		super.render(context, mouseX, mouseY, delta);
		drawMouseoverTooltip(context, mouseX, mouseY);
	}
}
