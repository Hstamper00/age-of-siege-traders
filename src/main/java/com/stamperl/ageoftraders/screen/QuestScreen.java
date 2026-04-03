package com.stamperl.ageoftraders.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

public class QuestScreen extends ScaledTradersHandledScreen<QuestScreenHandler> {
	private static final int LEFT_COLUMN_X = 28;
	private static final int LEFT_COLUMN_WIDTH = 344;
	private static final int RIGHT_COLUMN_X = 390;
	private static final int RIGHT_COLUMN_WIDTH = 266;
	private static final int ROW_Y = 100;
	private static final int VISIBLE_ROW_COUNT = 3;
	private static final int ROW_STEP = 28;
	private static final int ROW_HEIGHT = 26;
	private static final int LIST_HEIGHT = VISIBLE_ROW_COUNT * ROW_STEP - 2;
	private static final int PREVIEW_CARD_Y = 188;
	private static final int PREVIEW_CARD_HEIGHT = 86;
	private static final int ACTIVE_CARD_HEIGHT = 156;
	private static final int ACTIVE_CARD_Y = 100;
	private static final int ACTIVE_BUTTON_Y = ACTIVE_CARD_Y + ACTIVE_CARD_HEIGHT - 28;
	private static final int ACTIVE_BUTTON_WIDTH = 112;
	private static final int ACTIVE_BUTTON_GAP = 12;
	private ButtonWidget claimButton;
	private ButtonWidget cancelButton;
	private ButtonWidget takeContractButton;
	private int hoveredOfferIndex = -1;
	private int selectedOfferIndex = -1;
	private int scrollOffset = 0;

	public QuestScreen(QuestScreenHandler handler, PlayerInventory inventory, Text title) {
		super(handler, inventory, title, TradersUiLayout.PANEL_WIDTH, TradersUiLayout.PANEL_HEIGHT);
	}

	@Override
	protected void init() {
		super.init();
		this.claimButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Claim"), button -> clickQuestAction(6))
			.dimensions(this.x + RIGHT_COLUMN_X + 16, this.y + ACTIVE_BUTTON_Y, ACTIVE_BUTTON_WIDTH, 20)
			.build());
		this.cancelButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Cancel Contract"), button -> clickQuestAction(7))
			.dimensions(this.x + RIGHT_COLUMN_X + 16 + ACTIVE_BUTTON_WIDTH + ACTIVE_BUTTON_GAP, this.y + ACTIVE_BUTTON_Y, ACTIVE_BUTTON_WIDTH, 20)
			.build());
		this.takeContractButton = this.addDrawableChild(ButtonWidget.builder(Text.literal("Take Contract"), button -> clickQuestAction(resolveSelectedOfferIndex()))
			.dimensions(this.x + LEFT_COLUMN_X + LEFT_COLUMN_WIDTH - 128, this.y + PREVIEW_CARD_Y + PREVIEW_CARD_HEIGHT - 24, 116, 20)
			.build());
		refreshButtons();
	}

	@Override
	protected void layoutSlots(TradersUiLayout.Rect frame) {
		refreshButtons();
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
		hoveredOfferIndex = hoveredOfferIndex(mouseX, mouseY);
		selectedOfferIndex = resolveSelectedOfferIndex();
		scrollOffset = clampScrollOffset(scrollOffset);
		context.drawText(this.textRenderer, this.title, 24, 24, TradersUiTheme.TEXT_PRIMARY, false);
		context.drawText(this.textRenderer, Text.literal("Contracts and field orders"), 24, 38, TradersUiTheme.TEXT_SECONDARY, false);

		drawSectionHeader(context, LEFT_COLUMN_X, 78, "Available Contracts", "Choose one contract from Snik.");
		drawContractList(context);
		drawAvailablePreviewPanel(context);

		drawSectionHeader(context, RIGHT_COLUMN_X, 78, "Active Contract", "Current field objective and payout.");
		drawActiveContractPanel(context);

		context.drawText(this.textRenderer, this.playerInventoryTitle, (backgroundWidth - this.textRenderer.getWidth(this.playerInventoryTitle)) / 2, TradersUiLayout.INVENTORY_LABEL_Y, TradersUiTheme.TEXT_MUTED, false);
	}

	private void drawSectionHeader(DrawContext context, int x, int y, String title, String subtitle) {
		context.drawText(this.textRenderer, Text.literal(title), x, y, TradersUiTheme.TEXT_WARM, false);
		TradersUiTheme.drawWrappedText(context, this.textRenderer, Text.literal(subtitle), x, y + 12, 320, TradersUiTheme.TEXT_MUTED);
	}

	private void drawContractRow(DrawContext context, int x, int y, int width, int height, int slotIndex) {
		ItemStack stack = slotStack(slotIndex);
		drawSelectableRow(context, x, y, width, height, slotIndex, !stack.isEmpty());
		NbtCompound nbt = stack.getNbt();
		String title = readMeta(nbt, "TraderUiTitle", stack.getName().getString());
		String subtitle = readMeta(nbt, "TraderUiSubtitle", "");
		int left = x + 12;
		int subtitleWidth = width - 24;

		context.drawText(this.textRenderer, Text.literal(TradersUiLayout.trim(this.textRenderer, title, width - 24)), left, y + 5, TradersUiTheme.TEXT_PRIMARY, false);
		context.drawText(this.textRenderer, Text.literal(TradersUiLayout.trim(this.textRenderer, subtitle, subtitleWidth)), left, y + 15, TradersUiTheme.TEXT_SECONDARY, false);
	}

	private void drawContractList(DrawContext context) {
		int offerCount = offerCount();
		if (offerCount <= 0) {
			TradersUiTheme.drawCard(context, LEFT_COLUMN_X, ROW_Y, LEFT_COLUMN_WIDTH, LIST_HEIGHT);
			context.drawText(this.textRenderer, Text.literal("No contracts available"), LEFT_COLUMN_X + 12, ROW_Y + 12, TradersUiTheme.TEXT_MUTED, false);
			return;
		}
		int visibleCount = Math.min(VISIBLE_ROW_COUNT, offerCount - scrollOffset);
		for (int visibleIndex = 0; visibleIndex < visibleCount; visibleIndex++) {
			int offerIndex = scrollOffset + visibleIndex;
			drawContractRow(context, LEFT_COLUMN_X, ROW_Y + visibleIndex * ROW_STEP, LEFT_COLUMN_WIDTH, ROW_HEIGHT, offerIndex);
		}
		if (offerCount > VISIBLE_ROW_COUNT) {
			drawScrollBar(context, offerCount);
		}
	}

	private void drawScrollBar(DrawContext context, int offerCount) {
		int trackX = LEFT_COLUMN_X + LEFT_COLUMN_WIDTH - 4;
		int trackY = ROW_Y;
		int trackHeight = LIST_HEIGHT;
		context.fill(trackX, trackY, trackX + 2, trackY + trackHeight, TradersUiTheme.PANEL_BORDER);
		int maxScroll = Math.max(1, offerCount - VISIBLE_ROW_COUNT);
		int thumbHeight = Math.max(18, trackHeight * VISIBLE_ROW_COUNT / offerCount);
		int thumbTravel = Math.max(0, trackHeight - thumbHeight);
		int thumbY = trackY + (thumbTravel * scrollOffset) / maxScroll;
		context.fill(trackX - 1, thumbY, trackX + 3, thumbY + thumbHeight, TradersUiTheme.TEXT_ACCENT);
	}

	private void drawAvailablePreviewPanel(DrawContext context) {
		ItemStack previewStack = previewStack();
		TradersUiTheme.drawCard(context, LEFT_COLUMN_X, PREVIEW_CARD_Y, LEFT_COLUMN_WIDTH, PREVIEW_CARD_HEIGHT);
		if (previewStack.isEmpty()) {
			context.drawText(this.textRenderer, Text.literal("No contracts available"), LEFT_COLUMN_X + 12, PREVIEW_CARD_Y + 12, TradersUiTheme.TEXT_MUTED, false);
			context.drawText(this.textRenderer, Text.literal("Return later for fresh work orders."), LEFT_COLUMN_X + 12, PREVIEW_CARD_Y + 24, TradersUiTheme.TEXT_SECONDARY, false);
			return;
		}
		NbtCompound nbt = previewStack.getNbt();
		String title = readMeta(nbt, "TraderUiTitle", previewStack.getName().getString());
		String type = readMeta(nbt, "TraderUiType", "");
		String reward = readMeta(nbt, "TraderUiReward", "");
		String description = readMeta(nbt, "TraderUiDescription", "");
		String objective = readMeta(nbt, "TraderUiObjective", "");
		int contentLeft = LEFT_COLUMN_X + 12;
		int contentWidth = LEFT_COLUMN_WIDTH - 24;
		int detailWidth = Math.max(80, contentWidth - this.textRenderer.getWidth(reward) - 12);
		String takeMessage = handler.hasActiveQuest()
			? "Finish or cancel your active contract first."
			: (selectedOfferIndex >= 0 ? "Selected contract ready to take." : "Select a contract from the list above.");
		int takeMessageColor = handler.hasActiveQuest() ? TradersUiTheme.TEXT_WARNING : TradersUiTheme.TEXT_MUTED;

		context.drawText(this.textRenderer, Text.literal(TradersUiLayout.trim(this.textRenderer, title, contentWidth)), contentLeft, PREVIEW_CARD_Y + 6, TradersUiTheme.TEXT_PRIMARY, false);
		context.drawText(this.textRenderer, Text.literal(TradersUiLayout.trim(this.textRenderer, type, detailWidth)), contentLeft, PREVIEW_CARD_Y + 17, TradersUiTheme.TEXT_WARM, false);
		context.drawText(this.textRenderer, Text.literal(TradersUiLayout.trim(this.textRenderer, reward, 84)), LEFT_COLUMN_X + LEFT_COLUMN_WIDTH - 12 - this.textRenderer.getWidth(TradersUiLayout.trim(this.textRenderer, reward, 84)), PREVIEW_CARD_Y + 17, TradersUiTheme.TEXT_ACCENT, false);
		context.drawText(this.textRenderer, Text.literal(TradersUiLayout.trim(this.textRenderer, description, contentWidth)), contentLeft, PREVIEW_CARD_Y + 28, TradersUiTheme.TEXT_SECONDARY, false);
		context.drawText(this.textRenderer, Text.literal(TradersUiLayout.trim(this.textRenderer, objective, contentWidth)), contentLeft, PREVIEW_CARD_Y + 39, TradersUiTheme.TEXT_ACCENT, false);
		context.drawText(this.textRenderer, Text.literal(TradersUiLayout.trim(this.textRenderer, takeMessage, contentWidth - 128)), contentLeft, PREVIEW_CARD_Y + 59, takeMessageColor, false);
	}

	private void drawActiveContractPanel(DrawContext context) {
		ItemStack activeStack = slotStack(5);
		boolean hasActiveQuest = handler.hasActiveQuest();
		NbtCompound activeNbt = activeStack.getNbt();
		String title = hasActiveQuest ? readMeta(activeNbt, "TraderUiTitle", activeStack.getName().getString()) : "No Active Contract";
		String objective = hasActiveQuest ? readMeta(activeNbt, "TraderUiObjective", "") : "Choose a contract from the left board.";
		String description = hasActiveQuest ? readMeta(activeNbt, "TraderUiDescription", "") : "No contract selected.";
		String progress = hasActiveQuest ? handler.getQuestProgress() + " / " + handler.getQuestTarget() : "-";
		String status = !hasActiveQuest ? "No active contract" : (handler.isClaimReady() ? "Ready to claim" : "Contract active");
		int statusColor = !hasActiveQuest ? TradersUiTheme.TEXT_MUTED : (handler.isClaimReady() ? TradersUiTheme.TEXT_SUCCESS : TradersUiTheme.TEXT_WARNING);
		int cardBottom = ACTIVE_CARD_Y + ACTIVE_CARD_HEIGHT;
		int contentLeft = RIGHT_COLUMN_X + 12;
		int contentWidth = RIGHT_COLUMN_WIDTH - 24;

		TradersUiTheme.drawCard(context, RIGHT_COLUMN_X, ACTIVE_CARD_Y, RIGHT_COLUMN_WIDTH, ACTIVE_CARD_HEIGHT);
		context.drawText(this.textRenderer, Text.literal(TradersUiLayout.trim(this.textRenderer, title, contentWidth)), contentLeft, ACTIVE_CARD_Y + 12, TradersUiTheme.TEXT_PRIMARY, false);
		int detailY = TradersUiTheme.drawWrappedText(context, this.textRenderer, Text.literal(description), contentLeft, ACTIVE_CARD_Y + 28, contentWidth, TradersUiTheme.TEXT_SECONDARY);
		detailY += 10;
		drawKeyValueLine(context, "Objective", objective, contentLeft, detailY, contentWidth, TradersUiTheme.TEXT_ACCENT);
		drawKeyValueLine(context, "Progress", progress, contentLeft, detailY + 16, contentWidth, TradersUiTheme.TEXT_PRIMARY);
		drawKeyValueLine(context, "Reward", handler.getQuestReward() + " coins", contentLeft, detailY + 32, contentWidth, TradersUiTheme.TEXT_PRIMARY);
		context.drawText(this.textRenderer, Text.literal(status), contentLeft, cardBottom - 44, statusColor, false);
	}

	private void drawKeyValueLine(DrawContext context, String label, String value, int x, int y, int width, int valueColor) {
		int labelWidth = Math.min(this.textRenderer.getWidth(label + ":"), Math.max(60, width / 3));
		context.drawText(this.textRenderer, Text.literal(label), x, y, TradersUiTheme.TEXT_MUTED, false);
		String trimmed = TradersUiLayout.trim(this.textRenderer, value, width - labelWidth - 12);
		context.drawText(this.textRenderer, Text.literal(trimmed), x + labelWidth + 12, y, valueColor, false);
	}

	private ItemStack slotStack(int slotIndex) {
		if (slotIndex < 0 || slotIndex >= this.handler.slots.size()) {
			return ItemStack.EMPTY;
		}
		return this.handler.slots.get(slotIndex).getStack();
	}

	private int hoveredOfferIndex(int mouseX, int mouseY) {
		int visibleCount = Math.min(VISIBLE_ROW_COUNT, Math.max(0, offerCount() - scrollOffset));
		for (int i = 0; i < visibleCount; i++) {
			int rowTop = ROW_Y + i * ROW_STEP;
			int rowBottom = rowTop + ROW_HEIGHT;
			if (mouseX >= LEFT_COLUMN_X && mouseX <= LEFT_COLUMN_X + LEFT_COLUMN_WIDTH && mouseY >= rowTop && mouseY <= rowBottom) {
				return scrollOffset + i;
			}
		}
		return -1;
	}

	private ItemStack previewStack() {
		if (selectedOfferIndex >= 0) {
			ItemStack selected = slotStack(selectedOfferIndex);
			if (!selected.isEmpty()) {
				return selected;
			}
		}
		for (int i = 0; i < 5; i++) {
			ItemStack stack = slotStack(i);
			if (!stack.isEmpty()) {
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	private void refreshButtons() {
		if (claimButton == null || cancelButton == null || takeContractButton == null) {
			return;
		}
		selectedOfferIndex = resolveSelectedOfferIndex();
		scrollOffset = clampScrollOffset(scrollOffset);
		claimButton.setPosition(this.x + RIGHT_COLUMN_X + 16, this.y + ACTIVE_BUTTON_Y);
		cancelButton.setPosition(this.x + RIGHT_COLUMN_X + 16 + ACTIVE_BUTTON_WIDTH + ACTIVE_BUTTON_GAP, this.y + ACTIVE_BUTTON_Y);
		takeContractButton.setPosition(this.x + LEFT_COLUMN_X + LEFT_COLUMN_WIDTH - 128, this.y + PREVIEW_CARD_Y + PREVIEW_CARD_HEIGHT - 24);
		boolean hasActiveQuest = handler.hasActiveQuest();
		claimButton.visible = true;
		cancelButton.visible = true;
		takeContractButton.visible = true;
		claimButton.active = hasActiveQuest && handler.isClaimReady();
		cancelButton.active = hasActiveQuest;
		takeContractButton.active = !hasActiveQuest && selectedOfferIndex >= 0;
	}

	private void clickQuestAction(int slotIndex) {
		if (this.client == null || this.client.interactionManager == null || this.client.player == null) {
			return;
		}
		this.client.interactionManager.clickSlot(this.handler.syncId, slotIndex, 0, SlotActionType.PICKUP, this.client.player);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		int rowIndex = offerIndexAt((int) mouseX, (int) mouseY);
		if (rowIndex >= 0 && !slotStack(rowIndex).isEmpty()) {
			selectedOfferIndex = rowIndex;
			refreshButtons();
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	private void drawSelectableRow(DrawContext context, int x, int y, int width, int height, int slotIndex, boolean interactive) {
		int fill = TradersUiTheme.CARD;
		int border = TradersUiTheme.CARD_BORDER;
		if (!interactive) {
			fill = 0x33202A33;
			border = TradersUiTheme.PANEL_BORDER;
		} else if (slotIndex == selectedOfferIndex) {
			fill = 0xAA263542;
			border = TradersUiTheme.TEXT_ACCENT;
		} else if (slotIndex == hoveredOfferIndex) {
			fill = 0x88303C48;
			border = 0xFF4B6272;
		}
		context.fill(x, y, x + width, y + height, fill);
		context.drawBorder(x, y, width, height, border);
	}

	private int resolveSelectedOfferIndex() {
		int offerCount = offerCount();
		if (selectedOfferIndex >= 0 && selectedOfferIndex < offerCount && !slotStack(selectedOfferIndex).isEmpty()) {
			return selectedOfferIndex;
		}
		for (int i = 0; i < offerCount; i++) {
			if (!slotStack(i).isEmpty()) {
				return i;
			}
		}
		return -1;
	}

	private static String readMeta(NbtCompound nbt, String key, String fallback) {
		return nbt != null && nbt.contains(key) ? nbt.getString(key) : fallback;
	}

	private int offerIndexAt(int mouseX, int mouseY) {
		int visibleCount = Math.min(VISIBLE_ROW_COUNT, Math.max(0, offerCount() - scrollOffset));
		for (int i = 0; i < visibleCount; i++) {
			int rowTop = this.y + ROW_Y + i * ROW_STEP;
			int rowBottom = rowTop + ROW_HEIGHT;
			int rowLeft = this.x + LEFT_COLUMN_X;
			int rowRight = rowLeft + LEFT_COLUMN_WIDTH;
			if (mouseX >= rowLeft && mouseX <= rowRight && mouseY >= rowTop && mouseY <= rowBottom) {
				return scrollOffset + i;
			}
		}
		return -1;
	}

	private int offerCount() {
		return Math.min(5, Math.max(0, handler.getVisibleOffers()));
	}

	private int maxScrollOffset() {
		return Math.max(0, offerCount() - VISIBLE_ROW_COUNT);
	}

	private int clampScrollOffset(int value) {
		return Math.max(0, Math.min(value, maxScrollOffset()));
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
		if (offerCount() <= VISIBLE_ROW_COUNT) {
			return super.mouseScrolled(mouseX, mouseY, amount);
		}
		boolean insideList = mouseX >= this.x + LEFT_COLUMN_X
			&& mouseX <= this.x + LEFT_COLUMN_X + LEFT_COLUMN_WIDTH
			&& mouseY >= this.y + ROW_Y
			&& mouseY <= this.y + ROW_Y + LIST_HEIGHT;
		if (insideList && amount != 0) {
			scrollOffset = clampScrollOffset(scrollOffset - (amount > 0 ? 1 : -1));
			hoveredOfferIndex = -1;
			refreshButtons();
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, amount);
	}
}
