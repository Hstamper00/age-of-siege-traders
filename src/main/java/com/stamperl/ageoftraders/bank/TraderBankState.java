package com.stamperl.ageoftraders.bank;

import com.stamperl.ageoftraders.item.CoinTier;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;

import java.util.EnumMap;
import java.util.Map;

public class TraderBankState extends PersistentState {
	private static final String STATE_KEY = "the_age_of_traders_bank";

	private long balance;
	private final EnumMap<CoinTier, Long> depositedCoins = new EnumMap<>(CoinTier.class);

	public TraderBankState() {
		for (CoinTier tier : CoinTier.values()) {
			depositedCoins.put(tier, 0L);
		}
	}

	public static TraderBankState get(MinecraftServer server) {
		ServerWorld overworld = server.getOverworld();
		PersistentStateManager manager = overworld.getPersistentStateManager();
		return manager.getOrCreate(TraderBankState::fromNbt, TraderBankState::new, STATE_KEY);
	}

	private static TraderBankState fromNbt(NbtCompound nbt) {
		TraderBankState state = new TraderBankState();
		state.balance = nbt.getLong("balance");
		for (CoinTier tier : CoinTier.values()) {
			state.depositedCoins.put(tier, nbt.getLong("coins_" + tier.getSerializedName()));
		}
		return state;
	}

	public long getBalance() {
		return balance;
	}

	public Map<CoinTier, Long> getDepositedCoins() {
		return Map.copyOf(depositedCoins);
	}

	public void depositCoins(CoinTier tier, int count) {
		if (count <= 0) {
			return;
		}
		balance += (long) tier.getValue() * count;
		depositedCoins.merge(tier, (long) count, Long::sum);
		markDirty();
	}

	public void credit(long amount) {
		if (amount <= 0) {
			return;
		}
		balance += amount;
		markDirty();
	}

	public boolean spend(long amount) {
		if (amount < 0L || balance < amount) {
			return false;
		}
		balance -= amount;
		markDirty();
		return true;
	}

	public void setBalance(long balance) {
		this.balance = Math.max(0L, balance);
		markDirty();
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt) {
		nbt.putLong("balance", balance);
		for (CoinTier tier : CoinTier.values()) {
			nbt.putLong("coins_" + tier.getSerializedName(), depositedCoins.getOrDefault(tier, 0L));
		}
		return nbt;
	}
}
