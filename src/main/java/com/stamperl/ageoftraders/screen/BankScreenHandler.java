package com.stamperl.ageoftraders.screen;

import com.stamperl.ageoftraders.bank.TraderBankState;
import com.stamperl.ageoftraders.item.CoinTier;
import com.stamperl.ageoftraders.item.ModItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Map;

public class BankScreenHandler extends ScreenHandler {
	private static final int INVENTORY_X = TradersUiLayout.INVENTORY_GRID_X;
	private static final int INVENTORY_Y = TradersUiLayout.INVENTORY_GRID_Y;
	private static final int HOTBAR_Y = TradersUiLayout.HOTBAR_Y;
	private static final int DEPOSIT_SLOT_COUNT = 3;
	private static final int DEPOSIT_ACTION_INDEX = 3;
	private static final int DEPOSIT_ALL_INDEX = 4;

	private final SimpleInventory depositInventory = new SimpleInventory(5);
	private final PropertyDelegate properties = new ArrayPropertyDelegate(7);

	public BankScreenHandler(int syncId, PlayerInventory playerInventory, PacketByteBuf buf) {
		this(syncId, playerInventory);
	}

	public BankScreenHandler(int syncId, PlayerInventory playerInventory) {
		super(ModScreenHandlers.BANK, syncId);
		addProperties(properties);

		addSlot(new DepositSlot(depositInventory, 0, 248, 132));
		addSlot(new DepositSlot(depositInventory, 1, 270, 132));
		addSlot(new DepositSlot(depositInventory, 2, 292, 132));
		addSlot(new HiddenActionSlot(depositInventory, DEPOSIT_ACTION_INDEX));
		addSlot(new HiddenActionSlot(depositInventory, DEPOSIT_ALL_INDEX));

		for (int row = 0; row < 3; row++) {
			for (int column = 0; column < 9; column++) {
				addSlot(new Slot(playerInventory, column + row * 9 + 9, INVENTORY_X + column * 18, INVENTORY_Y + row * 18));
			}
		}
		for (int column = 0; column < 9; column++) {
			addSlot(new Slot(playerInventory, column, INVENTORY_X + column * 18, HOTBAR_Y));
		}

		refresh(playerInventory.player);
	}

	@Override
	public boolean canUse(PlayerEntity player) {
		return true;
	}

	public long getCurrentBankBalance() {
		long low = properties.get(0) & 0xffffffffL;
		long high = properties.get(1) & 0xffffffffL;
		return (high << 32) | low;
	}

	public int getDepositedCount(CoinTier tier) {
		return properties.get(2 + tier.ordinal());
	}

	@Override
	public void onSlotClick(int slotIndex, int button, SlotActionType actionType, PlayerEntity player) {
		if (player instanceof ServerPlayerEntity serverPlayer && slotIndex >= 0 && slotIndex < 5) {
			if (slotIndex == DEPOSIT_ACTION_INDEX) {
				depositFromSlots(serverPlayer);
				refresh(serverPlayer);
				return;
			}
			if (slotIndex == DEPOSIT_ALL_INDEX) {
				depositAllCoins(serverPlayer);
				refresh(serverPlayer);
				return;
			}
		}
		super.onSlotClick(slotIndex, button, actionType, player);
		refresh(player);
	}

	@Override
	public ItemStack quickMove(PlayerEntity player, int slotIndex) {
		Slot slot = slots.get(slotIndex);
		if (!slot.hasStack()) {
			return ItemStack.EMPTY;
		}

		ItemStack original = slot.getStack();
		ItemStack copy = original.copy();
		if (slotIndex < 5) {
			if (!insertItem(original, 5, slots.size(), true)) {
				return ItemStack.EMPTY;
			}
		} else {
			if (!ModItems.isCoin(original) || !insertItem(original, 0, DEPOSIT_SLOT_COUNT, false)) {
				return ItemStack.EMPTY;
			}
		}

		if (original.isEmpty()) {
			slot.setStack(ItemStack.EMPTY);
		} else {
			slot.markDirty();
		}
		refresh(player);
		return copy;
	}

	private void depositFromSlots(ServerPlayerEntity player) {
		if (player.getServer() == null) {
			return;
		}
		TraderBankState bank = TraderBankState.get(player.getServer());
		long deposited = 0L;
		for (int i = 0; i < DEPOSIT_SLOT_COUNT; i++) {
			ItemStack stack = depositInventory.getStack(i);
			CoinTier tier = ModItems.tierForStack(stack);
			if (tier == null || stack.isEmpty()) {
				continue;
			}
			int count = stack.getCount();
			bank.depositCoins(tier, count);
			deposited += (long) tier.getValue() * count;
			depositInventory.setStack(i, ItemStack.EMPTY);
		}
		if (deposited > 0L) {
			player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.6F, 1.2F);
			player.sendMessage(Text.literal("Deposited " + deposited + " coins into the guild bank.").formatted(Formatting.GOLD), true);
			return;
		}
		player.sendMessage(Text.literal("Place coin stacks in the deposit slots first.").formatted(Formatting.YELLOW), true);
	}

	private void depositAllCoins(ServerPlayerEntity player) {
		if (player.getServer() == null) {
			return;
		}
		TraderBankState bank = TraderBankState.get(player.getServer());
		long deposited = 0L;
		for (int i = 0; i < player.getInventory().size(); i++) {
			ItemStack stack = player.getInventory().getStack(i);
			CoinTier tier = ModItems.tierForStack(stack);
			if (tier == null || stack.isEmpty()) {
				continue;
			}
			int count = stack.getCount();
			bank.depositCoins(tier, count);
			deposited += (long) tier.getValue() * count;
			player.getInventory().setStack(i, ItemStack.EMPTY);
		}
		if (deposited > 0L) {
			player.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 0.4F, 1.3F);
			player.sendMessage(Text.literal("Deposited all carried coins (" + deposited + ") into the guild bank.").formatted(Formatting.GOLD), true);
			return;
		}
		player.sendMessage(Text.literal("You are not carrying any coins to deposit.").formatted(Formatting.YELLOW), true);
	}

	private void refresh(PlayerEntity player) {
		if (!(player instanceof ServerPlayerEntity serverPlayer) || serverPlayer.getServer() == null) {
			return;
		}
		TraderBankState bank = TraderBankState.get(serverPlayer.getServer());
		long balance = bank.getBalance();
		Map<CoinTier, Long> depositedCoins = bank.getDepositedCoins();
		properties.set(0, (int) (balance & 0xffffffffL));
		properties.set(1, (int) ((balance >>> 32) & 0xffffffffL));
		for (CoinTier tier : CoinTier.values()) {
			properties.set(2 + tier.ordinal(), (int) Math.min(Integer.MAX_VALUE, depositedCoins.getOrDefault(tier, 0L)));
		}
		sendContentUpdates();
	}

	private static final class DepositSlot extends Slot {
		private DepositSlot(Inventory inventory, int index, int x, int y) {
			super(inventory, index, x, y);
		}

		@Override
		public boolean canInsert(ItemStack stack) {
			return ModItems.isCoin(stack);
		}
	}

	private static final class HiddenActionSlot extends Slot {
		private HiddenActionSlot(Inventory inventory, int index) {
			super(inventory, index, -1000, -1000);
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
}
