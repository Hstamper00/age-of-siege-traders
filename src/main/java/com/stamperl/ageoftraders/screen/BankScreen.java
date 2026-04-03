package com.stamperl.ageoftraders.screen;

import com.stamperl.ageoftraders.item.CoinTier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

public class BankScreen extends ScaledTradersHandledScreen<BankScreenHandler> {
	private static final int LEFT_COLUMN_X = 28;
	private static final int LEFT_COLUMN_WIDTH = 300;
	private static final int RIGHT_COLUMN_X = 348;
	private static final int RIGHT_COLUMN_WIDTH = 344;
	private static final int CARD_Y = 98;
	private static final int CARD_HEIGHT = 142;
	private static final int DEPOSIT_ROW_Y = 132;
	private static final int BUTTON_Y = 204;
	private static final int BUTTON_WIDTH = 148;
	private ButtonWidget depositButton;
	private ButtonWidget depositAllButton;

	public BankScreen(BankScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title, TradersUiLayout.PANEL_WIDTH, TradersUiLayout.PANEL_HEIGHT);
	}

	@Override
	protected void init() {
		super.init();
		this.depositButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Deposit"), button -> clickBankAction(3))
			.dimensions(this.x + RIGHT_COLUMN_X + 14, this.y + BUTTON_Y, BUTTON_WIDTH, 20)
			.build());
		this.depositAllButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Deposit All Coins"), button -> clickBankAction(4))
			.dimensions(this.x + RIGHT_COLUMN_X + RIGHT_COLUMN_WIDTH - BUTTON_WIDTH - 14, this.y + BUTTON_Y, BUTTON_WIDTH, 20)
			.build());
	}

	@Override
	protected void layoutSlots(TradersUiLayout.Rect frame) {
		if (depositButton != null) {
			depositButton.setPosition(this.x + RIGHT_COLUMN_X + 14, this.y + BUTTON_Y);
		}
		if (depositAllButton != null) {
			depositAllButton.setPosition(this.x + RIGHT_COLUMN_X + RIGHT_COLUMN_WIDTH - BUTTON_WIDTH - 14, this.y + BUTTON_Y);
		}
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
		context.drawText(this.textRenderer, Text.literal("Shared guild treasury"), 24, 38, TradersUiTheme.TEXT_SECONDARY, false);

		drawSectionHeader(context, LEFT_COLUMN_X, 78, "Treasury", "Stored coins and protected reserve.");
		TradersUiTheme.drawCard(context, LEFT_COLUMN_X, CARD_Y, LEFT_COLUMN_WIDTH, CARD_HEIGHT);
		context.drawText(this.textRenderer, Text.literal(handler.getCurrentBankBalance() + " coins in the bank"), LEFT_COLUMN_X + 14, CARD_Y + 14, TradersUiTheme.TEXT_PRIMARY, false);
		context.drawText(this.textRenderer, Text.literal("Protected reserve: 100 coins"), LEFT_COLUMN_X + 14, CARD_Y + 30, TradersUiTheme.TEXT_WARM, false);
		int lineY = CARD_Y + 54;
		for (CoinTier tier : CoinTier.values()) {
			drawKeyValueLine(context, tier.getDisplayName(), String.valueOf(handler.getDepositedCount(tier)), LEFT_COLUMN_X + 14, lineY, LEFT_COLUMN_WIDTH - 28, TradersUiTheme.TEXT_ACCENT);
			lineY += 18;
		}

		drawSectionHeader(context, RIGHT_COLUMN_X, 78, "Deposit Coins", "Use the bank to move physical coins into the treasury.");
		TradersUiTheme.drawCard(context, RIGHT_COLUMN_X, CARD_Y, RIGHT_COLUMN_WIDTH, CARD_HEIGHT);
		context.drawText(this.textRenderer, Text.literal("Deposit Slots"), RIGHT_COLUMN_X + 14, CARD_Y + 14, TradersUiTheme.TEXT_MUTED, false);
		for (int i = 0; i < 3; i++) {
			TradersUiTheme.drawSlotBox(context, 248 + i * 22, DEPOSIT_ROW_Y);
		}
		TradersUiTheme.drawWrappedText(
			context,
			this.textRenderer,
			Text.literal("Place coin stacks in the slots and click Deposit, or use Deposit All Coins to bank everything you are carrying."),
			RIGHT_COLUMN_X + 14,
			CARD_Y + 58,
			RIGHT_COLUMN_WIDTH - 28,
			TradersUiTheme.TEXT_SECONDARY
		);

		context.drawText(this.textRenderer, this.playerInventoryTitle, (backgroundWidth - this.textRenderer.getWidth(this.playerInventoryTitle)) / 2, TradersUiLayout.INVENTORY_LABEL_Y, TradersUiTheme.TEXT_MUTED, false);
	}

	private void drawSectionHeader(DrawContext context, int x, int y, String title, String subtitle) {
		context.drawText(this.textRenderer, Text.literal(title), x, y, TradersUiTheme.TEXT_WARM, false);
		TradersUiTheme.drawWrappedText(context, this.textRenderer, Text.literal(subtitle), x, y + 12, 320, TradersUiTheme.TEXT_MUTED);
	}

	private void drawKeyValueLine(DrawContext context, String label, String value, int x, int y, int width, int valueColor) {
		int labelWidth = Math.min(this.textRenderer.getWidth(label + ":"), Math.max(60, width / 3));
		context.drawText(this.textRenderer, Text.literal(label), x, y, TradersUiTheme.TEXT_MUTED, false);
		String trimmed = TradersUiLayout.trim(this.textRenderer, value, width - labelWidth - 12);
		context.drawText(this.textRenderer, Text.literal(trimmed), x + labelWidth + 12, y, valueColor, false);
	}

	private void clickBankAction(int slotIndex) {
		if (this.client == null || this.client.interactionManager == null || this.client.player == null) {
			return;
		}
		this.client.interactionManager.clickSlot(this.handler.syncId, slotIndex, 0, SlotActionType.PICKUP, this.client.player);
	}
}
