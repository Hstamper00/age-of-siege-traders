package com.stamperl.ageoftraders.screen;

import com.stamperl.ageoftraders.bank.TraderBankState;
import com.stamperl.ageoftraders.economy.AgeOfSiegeAccess;
import com.stamperl.ageoftraders.economy.ItemValueService;
import com.stamperl.ageoftraders.economy.TraderAgeSnapshot;
import com.stamperl.ageoftraders.economy.TraderCategory;
import com.stamperl.ageoftraders.economy.TraderOffer;
import com.stamperl.ageoftraders.economy.TraderOfferRegistry;
import com.stamperl.ageoftraders.economy.TreasuryMilestones;
import com.stamperl.ageoftraders.item.ModItems;
import com.stamperl.ageoftraders.progression.GuildProgressState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

public class TraderScreenHandler extends ScreenHandler {
	private static final int DISPLAY_SIZE = 10;
	private static final int BUY_DISPLAY_SIZE = 5;
	private static final int SELL_INPUT_INDEX = 7;
	private static final int PREVIOUS_INDEX = 5;
	private static final int NEXT_INDEX = 6;
	private static final int SELL_ACTION_INDEX = 8;
	private static final int BANK_INDEX = 9;

	private final TraderCategory category;
	private final TraderScreenMode mode;
	private final SimpleInventory displayInventory = new SimpleInventory(DISPLAY_SIZE);
	private final PropertyDelegate properties = new ArrayPropertyDelegate(6);
	private int page;

	public TraderScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
		this(syncId, playerInventory, buf.readEnumConstant(TraderScreenMode.class), buf.readBoolean() ? buf.readEnumConstant(TraderCategory.class) : null);
	}

	public TraderScreenHandler(int syncId, PlayerInventory playerInventory, TraderCategory category, BlockPos pos, ScreenHandlerContext context) {
		this(syncId, playerInventory, TraderScreenMode.BUY, category);
	}

	public TraderScreenHandler(int syncId, PlayerInventory playerInventory, TraderScreenMode mode, TraderCategory category) {
		super(ModScreenHandlers.TRADER, syncId);
		this.mode = mode;
		this.category = category;
		addProperties(properties);

		if (mode == TraderScreenMode.BUY) {
			addSlot(new DisplaySlot(displayInventory, 0, 32, 22));
			addSlot(new DisplaySlot(displayInventory, 1, 50, 22));
			addSlot(new DisplaySlot(displayInventory, 2, 68, 22));
			addSlot(new DisplaySlot(displayInventory, 3, 86, 22));
			addSlot(new DisplaySlot(displayInventory, 4, 104, 22));
			addSlot(new DisplaySlot(displayInventory, PREVIOUS_INDEX, 158, 22));
			addSlot(new DisplaySlot(displayInventory, NEXT_INDEX, 176, 22));
			for (int i = 7; i < DISPLAY_SIZE; i++) {
				addSlot(new HiddenDisplaySlot(displayInventory, i));
			}
		} else {
			addSlot(new DisplaySlot(displayInventory, 0, 34, 28));
			addSlot(new DisplaySlot(displayInventory, 1, 56, 28));
			addSlot(new DisplaySlot(displayInventory, 2, 78, 28));
			addSlot(new DisplaySlot(displayInventory, 3, 100, 28));
			addSlot(new DisplaySlot(displayInventory, 4, 122, 28));
			addSlot(new DisplaySlot(displayInventory, 5, 170, 28));
			addSlot(new DisplaySlot(displayInventory, 6, 192, 28));
			addSlot(new SellInputSlot(displayInventory, SELL_INPUT_INDEX, 56, 78, mode == TraderScreenMode.SELL));
			addSlot(new DisplaySlot(displayInventory, SELL_ACTION_INDEX, 100, 78));
			addSlot(new DisplaySlot(displayInventory, BANK_INDEX, 170, 78));
		}

		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				addSlot(new Slot(playerInventory, column + row * 9 + 9, 38 + column * 18, 138 + row * 18));
			}
		}
		for (int column = 0; column < 9; column++) {
			addSlot(new Slot(playerInventory, column, 38 + column * 18, 196));
		}

		refreshDisplay(playerInventory.player);
	}

	public TraderCategory getCategory() {
		return category;
	}

	public TraderScreenMode getMode() {
		return mode;
	}

	public long getCurrentBankBalance() {
		long low = properties.get(0) & 0xffffffffL;
		long high = properties.get(1) & 0xffffffffL;
		return (high << 32) | low;
	}

	public int getUnlockedStockTier() {
		return properties.get(2);
	}

	public long getNextUnlockThreshold() {
		return properties.get(3);
	}

	public int getViewedStockTier() {
		return properties.get(4);
	}

	public int getCurrentDiscountPercent() {
		return properties.get(5);
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		return true;
	}

	@Override
	public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player) {
		if (slotIndex >= 0 && slotIndex < DISPLAY_SIZE && slotIndex != SELL_INPUT_INDEX) {
			if (mode == TraderScreenMode.BUY) {
				if (slotIndex == PREVIOUS_INDEX) {
					if (page > 0) {
						page--;
						refreshDisplay(player);
					}
					return;
				}
				if (slotIndex == NEXT_INDEX) {
					page++;
					refreshDisplay(player);
					return;
				}
				buyOffer(slotIndex, player);
				return;
			}
			if (mode == TraderScreenMode.SELL && slotIndex == SELL_ACTION_INDEX) {
				sellInput(player);
				return;
			}
			return;
		}
		super.onSlotClick(slotIndex, button, actionType, player);
		refreshDisplay(player);
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int slotIndex) {
		Slot slot = slots.get(slotIndex);
		if (!slot.hasStack()) {
			return ItemStack.EMPTY;
		}

		ItemStack original = slot.getStack();
		ItemStack copy = original.copy();
		if (slotIndex < DISPLAY_SIZE) {
			if (slotIndex != SELL_INPUT_INDEX || mode != TraderScreenMode.SELL || !insertItem(original, DISPLAY_SIZE, slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else if (mode == TraderScreenMode.SELL && !insertItem(original, SELL_INPUT_INDEX, SELL_INPUT_INDEX + 1, false)) {
			return ItemStack.EMPTY;
		} else if (mode != TraderScreenMode.SELL) {
			return ItemStack.EMPTY;
		}

		if (original.isEmpty()) {
			slot.setStack(ItemStack.EMPTY);
		} else {
			slot.markDirty();
		}
		refreshDisplay(player);
		return copy;
	}

	private void buyOffer(int visibleIndex, PlayerEntity player) {
		if (player.getServer() == null || category == null) {
			return;
		}
		TraderAgeSnapshot age = AgeOfSiegeAccess.getAgeSnapshot(player.getServer());
		long balance = TraderBankState.get(player.getServer()).getBalance();
		List<OfferView> offers = currentOfferViews(age, balance);
		if (visibleIndex >= offers.size()) {
			return;
		}

		OfferView selected = offers.get(visibleIndex);
		if (selected.locked()) {
			long nextUnlock = TraderOfferRegistry.nextUnlockFor(category, age, balance);
			player.sendMessage(Text.literal(nextUnlock < 0
				? "That stock is still locked by the current age."
				: "Locked until the treasury reaches " + nextUnlock + " coins.")
				.formatted(Formatting.YELLOW), true);
			return;
		}

		TraderOffer offer = selected.offer();
		TraderBankState bank = TraderBankState.get(player.getServer());
		int discountedPrice = discountedPrice(offer.price(), GuildProgressState.get(player.getServer()).getTraderDiscountPercent(balance));
		if (!bank.spend(discountedPrice)) {
			player.sendMessage(Text.literal("Not enough coins in the shared bank.").formatted(Formatting.RED), true);
			player.playSound(SoundEvents.BLOCK_CHAIN_BREAK, 0.5F, 0.8F);
			refreshDisplay(player);
			return;
		}

		ItemStack bought = offer.createStack();
		if (!player.getInventory().insertStack(bought)) {
			player.dropItem(bought, false);
		}
		player.playSound(SoundEvents.ENTITY_VILLAGER_TRADE, 0.8F, 1.0F);
		player.sendMessage(Text.literal("Bought " + bought.getName().getString() + " for " + discountedPrice + " coins.")
			.formatted(Formatting.GOLD), true);
		refreshDisplay(player);
	}

	private void sellInput(PlayerEntity player) {
		if (player.getServer() == null) {
			return;
		}
		ItemStack sellStack = displayInventory.getStack(SELL_INPUT_INDEX);
		if (sellStack.isEmpty()) {
			player.sendMessage(Text.literal("Place an item in the sell slot first.").formatted(Formatting.YELLOW), true);
			return;
		}

		TraderAgeSnapshot age = AgeOfSiegeAccess.getAgeSnapshot(player.getServer());
		int payout = ItemValueService.getSellValue(sellStack, age);
		if (payout <= 0) {
			player.sendMessage(Text.literal("That item is too cheap or unsuitable for trader coin.").formatted(Formatting.RED), true);
			return;
		}

		TraderBankState bank = TraderBankState.get(player.getServer());
		bank.credit(payout);
		GuildProgressState.get(player.getServer()).addTradeReputation(payout);
		displayInventory.setStack(SELL_INPUT_INDEX, ItemStack.EMPTY);
		player.playSound(SoundEvents.ENTITY_VILLAGER_YES, 0.8F, 1.0F);
		player.sendMessage(Text.literal("Sold goods for " + payout + " coins. Shared bank: " + bank.getBalance() + ".")
			.formatted(Formatting.GREEN), true);
		refreshDisplay(player);
	}

	private void refreshDisplay(PlayerEntity player) {
		if (player.getServer() == null) {
			return;
		}
		TraderAgeSnapshot age = AgeOfSiegeAccess.getAgeSnapshot(player.getServer());
		TraderBankState bank = TraderBankState.get(player.getServer());
		GuildProgressState progress = GuildProgressState.get(player.getServer());
		long balance = bank.getBalance();
		properties.set(0, (int) (balance & 0xffffffffL));
		properties.set(1, (int) ((balance >>> 32) & 0xffffffffL));
		properties.set(2, TreasuryMilestones.unlockedTier(age, balance));
		long nextUnlock = category == null ? -1L : TraderOfferRegistry.nextUnlockFor(category, age, balance);
		properties.set(3, nextUnlock < 0L ? -1 : (int) Math.min(Integer.MAX_VALUE, nextUnlock));
		List<List<OfferView>> buyPages = mode == TraderScreenMode.BUY ? buildBuyPages(age, balance) : List.of();
		properties.set(4, buyPages.isEmpty() ? 0 : buyPages.get(Math.min(page, buyPages.size() - 1)).get(0).offer().treasuryTier());
		properties.set(5, progress.getTraderDiscountPercent(balance));
		ItemStack sellInput = displayInventory.getStack(SELL_INPUT_INDEX);
		int sellPreview = ItemValueService.getSellValue(sellInput, age);
		if (mode == TraderScreenMode.BUY) {
			List<OfferView> offers = currentOfferViews(age, balance);
			for (int i = 0; i < DISPLAY_SIZE; i++) {
				displayInventory.setStack(i, ItemStack.EMPTY);
				if (i < offers.size()) {
					OfferView offerView = offers.get(i);
					TraderOffer offer = offerView.offer();
					ItemStack displayStack = offer.createStack();
					int discountedPrice = discountedPrice(offer.price(), properties.get(5));
					if (offerView.locked()) {
						displayStack.setCustomName(Text.literal("Locked: " + displayStack.getName().getString() + " - " + discountedPrice + "c"));
					} else {
						displayStack.setCustomName(Text.literal(displayStack.getName().getString() + " - " + discountedPrice + "c"));
					}
					displayInventory.setStack(i, displayStack);
				}
			}
			List<List<OfferView>> allPages = buildBuyPages(age, balance);
			if (page > 0) {
				displayInventory.setStack(PREVIOUS_INDEX, named(Items.ARROW, "Previous"));
			}
			if (page + 1 < allPages.size()) {
				displayInventory.setStack(NEXT_INDEX, named(Items.ARROW, "Next"));
			}
			if (page >= allPages.size() && page > 0) {
				page--;
				refreshDisplay(player);
				return;
			}
		} else if (mode == TraderScreenMode.SELL) {
			displayInventory.setStack(0, named(ModItems.COPPER_COIN, "Copper Coin = 1"));
			displayInventory.setStack(1, named(ModItems.IRON_COIN, "Iron Coin = 2"));
			displayInventory.setStack(2, named(ModItems.GOLD_COIN, "Gold Coin = 5"));
			displayInventory.setStack(3, named(ModItems.DIAMOND_COIN, "Diamond Coin = 10"));
			displayInventory.setStack(4, named(ModItems.NETHERITE_COIN, "Netherite Coin = 25"));
			displayInventory.setStack(PREVIOUS_INDEX, ItemStack.EMPTY);
			displayInventory.setStack(NEXT_INDEX, ItemStack.EMPTY);
			displayInventory.setStack(SELL_ACTION_INDEX, named(Items.EMERALD, sellInput.isEmpty() ? "Sell Goods" : "Sell Goods - " + sellPreview + "c"));
			displayInventory.setStack(BANK_INDEX, named(Items.GOLD_NUGGET, sellInput.isEmpty() ? "Bank " + bank.getBalance() + "c" : "Bank " + bank.getBalance() + "c | Sell " + sellPreview + "c"));
		} else {
			for (int i = 0; i < DISPLAY_SIZE; i++) {
				displayInventory.setStack(i, ItemStack.EMPTY);
			}
		}
		sendContentUpdates();
	}

	private List<OfferView> currentOfferViews(TraderAgeSnapshot age, long balance) {
		List<List<OfferView>> pages = buildBuyPages(age, balance);
		if (pages.isEmpty()) {
			return List.of();
		}
		if (page >= pages.size()) {
			page = Math.max(0, pages.size() - 1);
		}
		return pages.get(page);
	}

	private List<OfferView> allOfferViews(TraderAgeSnapshot age, long balance) {
		int unlockedTier = TreasuryMilestones.unlockedTier(age, balance);
		return TraderOfferRegistry.previewOffersFor(category, age, balance).stream()
			.map(offer -> new OfferView(offer, offer.treasuryTier() > unlockedTier))
			.toList();
	}

	private List<List<OfferView>> buildBuyPages(TraderAgeSnapshot age, long balance) {
		if (category == null) {
			return List.of();
		}
		List<OfferView> preview = allOfferViews(age, balance);
		List<List<OfferView>> pages = new ArrayList<>();
		int maxTier = preview.stream().mapToInt(view -> view.offer().treasuryTier()).max().orElse(-1);
		for (int tier = 0; tier <= maxTier; tier++) {
			int currentTier = tier;
			List<OfferView> tierOffers = preview.stream()
				.filter(view -> view.offer().treasuryTier() == currentTier)
				.toList();
			for (int i = 0; i < tierOffers.size(); i += BUY_DISPLAY_SIZE) {
				pages.add(new ArrayList<>(tierOffers.subList(i, Math.min(i + BUY_DISPLAY_SIZE, tierOffers.size()))));
			}
		}
		return pages;
	}

	private static ItemStack named(net.minecraft.item.Item item, String name) {
		ItemStack stack = new ItemStack(item);
		stack.setCustomName(Text.literal(name));
		return stack;
	}

	private static int discountedPrice(int basePrice, int discountPercent) {
		int discounted = Math.round(basePrice * (100 - discountPercent) / 100.0F);
		return Math.max(1, discounted);
	}

	private static class DisplaySlot extends Slot {
		private DisplaySlot(Inventory inventory, int index, int x, int y) {
			super(inventory, index, x, y);
		}

		@Override
		public boolean canInsert(ItemStack stack) {
			return false;
		}

		@Override
		public boolean canTakeItems(PlayerEntity playerEntity) {
			return false;
		}
	}

	private static final class HiddenDisplaySlot extends DisplaySlot {
		private HiddenDisplaySlot(Inventory inventory, int index) {
			super(inventory, index, -1000, -1000);
		}
	}

	private static final class SellInputSlot extends Slot {
		private final boolean enabled;

		private SellInputSlot(Inventory inventory, int index, int x, int y, boolean enabled) {
			super(inventory, index, x, y);
			this.enabled = enabled;
		}

		@Override
		public boolean canInsert(ItemStack stack) {
			return enabled;
		}
	}

	private record OfferView(TraderOffer offer, boolean locked) {
	}
}
