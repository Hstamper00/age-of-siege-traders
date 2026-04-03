package com.stamperl.ageoftraders.progression;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;

public class GuildProgressState extends PersistentState {
	private static final String STATE_KEY = "the_age_of_traders_guild_progress";

	private int reputation;
	private int completedContracts;
	private long tradedCoinValue;

	public static GuildProgressState get(MinecraftServer server) {
		ServerWorld overworld = server.getOverworld();
		PersistentStateManager manager = overworld.getPersistentStateManager();
		return manager.getOrCreate(GuildProgressState::fromNbt, GuildProgressState::new, STATE_KEY);
	}

	private static GuildProgressState fromNbt(NbtCompound nbt) {
		GuildProgressState state = new GuildProgressState();
		state.reputation = nbt.getInt("reputation");
		state.completedContracts = nbt.getInt("completedContracts");
		state.tradedCoinValue = nbt.getLong("tradedCoinValue");
		return state;
	}

	public int getReputation() {
		return reputation;
	}

	public int getCompletedContracts() {
		return completedContracts;
	}

	public long getTradedCoinValue() {
		return tradedCoinValue;
	}

	public void addQuestReputation(int amount) {
		if (amount <= 0) {
			return;
		}
		reputation += amount;
		completedContracts++;
		markDirty();
	}

	public void addTradeReputation(int coinValue) {
		if (coinValue <= 0) {
			return;
		}
		tradedCoinValue += coinValue;
		reputation += Math.max(1, Math.min(4, coinValue / 10));
		markDirty();
	}

	public int getExtraQuestSlots(long bankBalance) {
		int extra = 0;
		if (bankBalance >= 75 && reputation >= 10) {
			extra++;
		}
		if (bankBalance >= 150 && reputation >= 25) {
			extra++;
		}
		return extra;
	}

	public boolean isRareCaravanUnlocked(long bankBalance) {
		return bankBalance >= 300 && reputation >= 40;
	}

	public int getTraderDiscountPercent(long bankBalance) {
		if (isRareCaravanUnlocked(bankBalance)) {
			return 15;
		}
		if (bankBalance >= 150 && reputation >= 25) {
			return 10;
		}
		if (bankBalance >= 75 && reputation >= 10) {
			return 5;
		}
		return 0;
	}

	public String getReputationTitle() {
		if (reputation >= 45) {
			return "Guild Favored";
		}
		if (reputation >= 25) {
			return "Trusted Trader";
		}
		if (reputation >= 10) {
			return "Known Supplier";
		}
		return "Unknown Outsider";
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt) {
		nbt.putInt("reputation", reputation);
		nbt.putInt("completedContracts", completedContracts);
		nbt.putLong("tradedCoinValue", tradedCoinValue);
		return nbt;
	}
}
