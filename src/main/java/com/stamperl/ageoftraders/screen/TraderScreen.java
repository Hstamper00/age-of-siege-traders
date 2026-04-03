package com.stamperl.ageoftraders.screen;

import com.stamperl.ageoftraders.economy.TraderCategory;
import com.stamperl.ageoftraders.economy.TreasuryMilestones;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

public class TraderScreen extends ScaledTradersHandledScreen<TraderScreenHandler> {
	private static final Text SELL_HINT = Text.literal("Place loot in the slot, then confirm the sale.");
	private static final int LEFT_COLUMN_X = 28;
	private static final int LEFT_COLUMN_WIDTH = 322;
	private static final int RIGHT_COLUMN_X = 366;
	private static final int RIGHT_COLUMN_WIDTH = 326;
	private static final int BUY_ROW_Y = 100;
	private static final int BUY_ROW_HEIGHT = 28;
	private static final int NAV_Y = 246;
	private static final int NAV_WIDTH = 146;
	private static final int SELL_ROW_Y = 102;
	private static final int SELL_ROW_HEIGHT = 24;
	private static final int SELL_RATES_WIDTH = 250;
	private static final int SELL_DESK_X = 288;
	private static final int SELL_DESK_WIDTH = 160;
	private static final int SELL_TREASURY_X = 464;
	private static final int SELL_TREASURY_WIDTH = 190;
	private ButtonWidget previousButton;
	private ButtonWidget nextButton;

	public TraderScreen(TraderScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title, TradersUiLayout.PANEL_WIDTH, TradersUiLayout.PANEL_HEIGHT);
	}

	@Override
	protected void init() {
		super.init();
		this.previousButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Previous"), button -> clickDisplaySlot(5))
			.dimensions(this.x + LEFT_COLUMN_X, this.y + NAV_Y, NAV_WIDTH, 24)
			.build());
		this.nextButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Next"), button -> clickDisplaySlot(6))
			.dimensions(this.x + LEFT_COLUMN_X + LEFT_COLUMN_WIDTH - NAV_WIDTH, this.y + NAV_Y, NAV_WIDTH, 24)
			.build());
		refreshPaginationControls();
	}

	@Override
	protected void layoutSlots(TradersUiLayout.Rect frame) {
		refreshPaginationControls();
	}

	@Override
	protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
		int x = this.x;
		int y = this.y;
		context.fill(0, 0, this.width, this.height, TradersUiTheme.SCRIM);
		TradersUiTheme.drawFrame(context, x, y, backgroundWidth, backgroundHeight);
		TradersUiTheme.drawPanelHeader(context, x + TradersUiLayout.HEADER_X, y + TradersUiLayout.HEADER_Y, backgroundWidth - 24, TradersUiLayout.HEADER_HEIGHT);
		TradersUiTheme.drawPanel(context, x + TradersUiLayout.CONTENT_X, y + TradersUiLayout.CONTENT_Y, backgroundWidth - 24, TradersUiLayout.CONTENT_HEIGHT);
		TradersUiTheme.drawInventoryTray(context, x + TradersUiLayout.INVENTORY_X, y + TradersUiLayout.INVENTORY_Y, backgroundWidth - 24, TradersUiLayout.INVENTORY_HEIGHT);
		TradersUiTheme.drawInventoryGrid(context, x + TradersUiLayout.INVENTORY_GRID_X, y + TradersUiLayout.INVENTORY_GRID_Y);
	}

	@Override
	protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
		context.drawText(this.textRenderer, this.title, 24, 24, TradersUiTheme.TEXT_PRIMARY, false);
		context.drawText(this.textRenderer, Text.literal(modeLabel()), 24, 38, TradersUiTheme.TEXT_SECONDARY, false);

		if (handler.getMode() == TraderScreenMode.BUY) {
			drawBuyForeground(context);
		} else if (handler.getMode() == TraderScreenMode.SELL) {
			drawSellForeground(context);
		} else {
			drawBankForeground(context);
		}

		context.drawText(this.textRenderer, this.playerInventoryTitle, (backgroundWidth - this.textRenderer.getWidth(this.playerInventoryTitle)) / 2, TradersUiLayout.INVENTORY_LABEL_Y, TradersUiTheme.TEXT_MUTED, false);
	}

	private void drawBuyForeground(DrawContext context) {
		drawSectionHeader(context, LEFT_COLUMN_X, 78, "Available Stock", categoryPurpose());
		for (int i = 0; i < 5; i++) {
			drawOfferRow(context, LEFT_COLUMN_X, BUY_ROW_Y + i * BUY_ROW_HEIGHT, LEFT_COLUMN_WIDTH, BUY_ROW_HEIGHT - 2, i, false);
		}

		drawSectionHeader(context, RIGHT_COLUMN_X, 78, "Treasury", "Shared treasury powers guild stock.");
		TradersUiTheme.drawCard(context, RIGHT_COLUMN_X, 100, RIGHT_COLUMN_WIDTH, 122);
		drawKeyValueLine(context, "Current", handler.getCurrentBankBalance() + " coins", RIGHT_COLUMN_X + 14, 114, RIGHT_COLUMN_WIDTH - 28, TradersUiTheme.TEXT_PRIMARY);
		drawKeyValueLine(context, "Unlocked", stockTierLabel(), RIGHT_COLUMN_X + 14, 136, RIGHT_COLUMN_WIDTH - 28, TradersUiTheme.TEXT_SECONDARY);
		drawKeyValueLine(context, "Showing", viewedTierLabel(), RIGHT_COLUMN_X + 14, 156, RIGHT_COLUMN_WIDTH - 28, TradersUiTheme.TEXT_SECONDARY);
		drawKeyValueLine(context, "Discount", handler.getCurrentDiscountPercent() + "%", RIGHT_COLUMN_X + 14, 176, RIGHT_COLUMN_WIDTH - 28, TradersUiTheme.TEXT_ACCENT);
		drawWrappedValue(context, nextUnlockLabel(), RIGHT_COLUMN_X + 14, 196, RIGHT_COLUMN_WIDTH - 28, TradersUiTheme.TEXT_MUTED);
	}

	private void drawSellForeground(DrawContext context) {
		drawSectionHeader(context, LEFT_COLUMN_X, 78, "Exchange Rates", "Sell field loot into the treasury.");
		for (int i = 0; i < 5; i++) {
			drawOfferRow(context, LEFT_COLUMN_X, SELL_ROW_Y + i * SELL_ROW_HEIGHT, SELL_RATES_WIDTH, SELL_ROW_HEIGHT - 2, i, true);
		}
		drawWrappedValue(context, SELL_HINT.getString(), LEFT_COLUMN_X, 228, SELL_RATES_WIDTH, TradersUiTheme.TEXT_MUTED);

		drawSectionHeader(context, SELL_DESK_X, 78, "Sale Desk", "One item in, one treasury payout out.");
		TradersUiTheme.drawCard(context, SELL_DESK_X, 100, SELL_DESK_WIDTH, 122);
		TradersUiTheme.drawSlotBox(context, 304, 136);
		TradersUiTheme.drawSlotBox(context, 384, 136);
		context.drawText(this.textRenderer, Text.literal("Sell Item"), 300, 120, TradersUiTheme.TEXT_MUTED, false);
		context.drawText(this.textRenderer, Text.literal("Confirm Sale"), 376, 120, TradersUiTheme.TEXT_MUTED, false);
		drawWrappedValue(context, handler.getSellPreview() > 0 ? "You will receive " + handler.getSellPreview() + " coins" : sellStatusText(), SELL_DESK_X + 14, 190, SELL_DESK_WIDTH - 28, handler.getSellPreview() > 0 ? TradersUiTheme.TEXT_ACCENT : TradersUiTheme.TEXT_MUTED);

		drawSectionHeader(context, SELL_TREASURY_X, 78, "Shared Treasury", "All sales credit the same settlement bank.");
		TradersUiTheme.drawCard(context, SELL_TREASURY_X, 100, SELL_TREASURY_WIDTH, 122);
		TradersUiTheme.drawSlotBox(context, 531, 136);
		drawKeyValueLine(context, "Current", handler.getCurrentBankBalance() + " coins", SELL_TREASURY_X + 14, 120, SELL_TREASURY_WIDTH - 28, TradersUiTheme.TEXT_PRIMARY);
		drawKeyValueLine(context, "After Sale", handler.getCurrentBankBalance() + Math.max(0, handler.getSellPreview()) + " coins", SELL_TREASURY_X + 14, 156, SELL_TREASURY_WIDTH - 28, TradersUiTheme.TEXT_SUCCESS);
	}

	private void drawBankForeground(DrawContext context) {
		drawSectionHeader(context, 64, 84, "Shared Treasury", "This is the war chest used across traders and sieges.");
		TradersUiTheme.drawCard(context, 64, 108, 592, 112);
		context.drawText(this.textRenderer, Text.literal(handler.getCurrentBankBalance() + " coins saved"), 82, 128, TradersUiTheme.TEXT_PRIMARY, false);
		context.drawText(this.textRenderer, Text.literal(stockTierLabel()), 82, 150, TradersUiTheme.TEXT_SECONDARY, false);
		drawWrappedValue(context, "Growth here unlocks better trader stock and future guild perks.", 82, 174, 430, TradersUiTheme.TEXT_MUTED);
		TradersUiTheme.drawSlotBox(context, 351, 146);
	}

	private void drawSectionHeader(DrawContext context, int x, int y, String title, String subtitle) {
		context.drawText(this.textRenderer, Text.literal(title), x, y, TradersUiTheme.TEXT_WARM, false);
		drawWrappedValue(context, subtitle, x, y + 12, 320, TradersUiTheme.TEXT_MUTED);
	}

	private void drawOfferRow(DrawContext context, int x, int y, int width, int height, int slotIndex, boolean compact) {
		ItemStack stack = slotStack(slotIndex);
		TradersUiTheme.drawCard(context, x, y, width, height);
		TradersUiTheme.drawSlotBox(context, x + 6, y + ((height - 18) / 2));
		if (stack.isEmpty()) {
			context.drawText(this.textRenderer, Text.literal("No listing"), x + 32, y + ((height - 8) / 2), TradersUiTheme.TEXT_MUTED, false);
			return;
		}
		NbtCompound nbt = stack.getNbt();
		String title = readMeta(nbt, "TraderUiTitle", stack.getName().getString());
		String subtitle = readMeta(nbt, "TraderUiSubtitle", "");
		String meta = readMeta(nbt, "TraderUiPrice", readMeta(nbt, "TraderUiMeta", ""));
		boolean locked = nbt != null && nbt.getBoolean("TraderUiLocked");
		boolean affordable = nbt != null && nbt.getBoolean("TraderUiAffordable");

		int left = x + 32;
		int right = x + width - 10;
		int metaWidth = Math.min(this.textRenderer.getWidth(meta), compact ? 96 : 112);
		int metaX = meta.isBlank() ? right : right - metaWidth;
		int contentWidth = Math.max(40, metaX - left - (meta.isBlank() ? 0 : 10));
		int titleColor = locked ? TradersUiTheme.TEXT_MUTED : (affordable ? TradersUiTheme.TEXT_PRIMARY : TradersUiTheme.TEXT_WARNING);

		if (compact) {
			String compactTitle = TradersUiLayout.trim(this.textRenderer, title, Math.max(30, contentWidth));
			String compactMeta = TradersUiLayout.trim(this.textRenderer, meta.isBlank() ? subtitle : meta, Math.max(30, width - 130));
			context.drawText(this.textRenderer, Text.literal(compactTitle), left, y + 8, titleColor, false);
			if (!compactMeta.isBlank()) {
				int compactMetaWidth = this.textRenderer.getWidth(compactMeta);
				context.drawText(this.textRenderer, Text.literal(compactMeta), right - compactMetaWidth, y + 8, locked ? TradersUiTheme.TEXT_MUTED : TradersUiTheme.TEXT_ACCENT, false);
			}
			return;
		}

		String trimmedTitle = TradersUiLayout.trim(this.textRenderer, title, contentWidth);
		String trimmedSubtitle = TradersUiLayout.trim(this.textRenderer, subtitle, contentWidth);
		context.drawText(this.textRenderer, Text.literal(trimmedTitle), left, y + 4, titleColor, false);
		if (!trimmedSubtitle.isBlank()) {
			context.drawText(this.textRenderer, Text.literal(trimmedSubtitle), left, y + 15, locked ? TradersUiTheme.TEXT_MUTED : TradersUiTheme.TEXT_SECONDARY, false);
		}
		if (!meta.isBlank()) {
			String trimmedMeta = TradersUiLayout.trim(this.textRenderer, meta, Math.min(metaWidth, width / 3));
			int trimmedMetaWidth = this.textRenderer.getWidth(trimmedMeta);
			context.drawText(this.textRenderer, Text.literal(trimmedMeta), right - trimmedMetaWidth, y + 9, locked ? TradersUiTheme.TEXT_MUTED : TradersUiTheme.TEXT_ACCENT, false);
		}
	}

	private void drawKeyValueLine(DrawContext context, String label, String value, int x, int y, int width, int valueColor) {
		int labelWidth = Math.min(this.textRenderer.getWidth(label + ":"), Math.max(60, width / 3));
		context.drawText(this.textRenderer, Text.literal(label), x, y, TradersUiTheme.TEXT_MUTED, false);
		String trimmedValue = TradersUiLayout.trim(this.textRenderer, value, width - labelWidth - 12);
		context.drawText(this.textRenderer, Text.literal(trimmedValue), x + labelWidth + 12, y, valueColor, false);
	}

	private void drawWrappedValue(DrawContext context, String text, int x, int y, int width, int color) {
		TradersUiTheme.drawWrappedText(context, this.textRenderer, Text.literal(text), x, y, width, color);
	}

	private void refreshPaginationControls() {
		if (previousButton == null || nextButton == null) {
			return;
		}
		boolean buyMode = handler.getMode() == TraderScreenMode.BUY;
		previousButton.visible = buyMode;
		nextButton.visible = buyMode;
		previousButton.active = buyMode && handler.hasPreviousPage();
		nextButton.active = buyMode && handler.hasNextPage();
		previousButton.setPosition(this.x + LEFT_COLUMN_X, this.y + NAV_Y);
		nextButton.setPosition(this.x + LEFT_COLUMN_X + LEFT_COLUMN_WIDTH - NAV_WIDTH, this.y + NAV_Y);
	}

	private void clickDisplaySlot(int slotIndex) {
		if (this.client == null || this.client.interactionManager == null || this.client.player == null) {
			return;
		}
		this.client.interactionManager.clickSlot(this.handler.syncId, slotIndex, 0, SlotActionType.PICKUP, this.client.player);
	}

	private ItemStack slotStack(int slotIndex) {
		if (slotIndex < 0 || slotIndex >= this.handler.slots.size()) {
			return ItemStack.EMPTY;
		}
		return this.handler.slots.get(slotIndex).getStack();
	}

	private String categoryPurpose() {
		if (handler.getCategory() == null) {
			return "Guild services and stock.";
		}
		return switch (handler.getCategory()) {
			case WEAPONS -> "Weapons for field troops";
			case ARMOR -> "Armor for guards and field kits";
			case SUPPLIES -> "Food and camp supplies";
			case ENCHANTMENTS -> "Rare battle augments and charms";
			case FORTIFICATIONS -> "Fortifications and building stock";
			case CARAVAN -> "Rotating caravan wares";
		};
	}

	private String modeLabel() {
		return switch (handler.getMode()) {
			case BUY -> "Trade Hall";
			case SELL -> "Sell Counter";
			case BANK -> "Guild Treasury";
		};
	}

	private String stockTierLabel() {
		if (handler.getMode() == TraderScreenMode.BUY && handler.getCategory() == TraderCategory.CARAVAN) {
			return "Rare Caravan";
		}
		return TreasuryMilestones.nameForTier(handler.getUnlockedStockTier());
	}

	private String viewedTierLabel() {
		if (handler.getMode() == TraderScreenMode.BUY && handler.getCategory() == TraderCategory.CARAVAN) {
			return "Caravan Wares";
		}
		return TreasuryMilestones.nameForTier(handler.getViewedStockTier());
	}

	private String nextUnlockLabel() {
		return handler.getNextUnlockThreshold() < 0
			? "All stock unlocked for this age"
			: "Next unlock at " + handler.getNextUnlockThreshold() + " coins";
	}

	private String sellStatusText() {
		return switch (handler.getSellState()) {
			case 1 -> "Ready to sell";
			case 2 -> "That item cannot be sold";
			default -> "Insert an item to preview value";
		};
	}

	private static String readMeta(NbtCompound nbt, String key, String fallback) {
		return nbt != null && nbt.contains(key) ? nbt.getString(key) : fallback;
	}
}
