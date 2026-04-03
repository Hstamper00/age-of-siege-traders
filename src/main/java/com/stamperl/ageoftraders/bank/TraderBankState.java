package com.stamperl.ageoftraders.bank;

import com.stamperl.ageoftraders.economy.AgeOfSiegeAccess;
import com.stamperl.ageoftraders.item.CoinTier;
import net.minecraft.server.MinecraftServer;

import java.util.Map;

public final class TraderBankState {
	private final MinecraftServer server;

	private TraderBankState(MinecraftServer server) {
		this.server = server;
	}

	public static TraderBankState get(MinecraftServer server) {
		return new TraderBankState(server);
	}

	public long getBalance() {
		return AgeOfSiegeAccess.getTreasuryBalance(server);
	}

	public Map<CoinTier, Long> getDepositedCoins() {
		return AgeOfSiegeAccess.getDepositedCoins(server);
	}

	public void depositCoins(CoinTier tier, int count) {
		AgeOfSiegeAccess.depositCoin(server, tier, count);
	}

	public void credit(long amount) {
		AgeOfSiegeAccess.creditTreasury(server, amount);
	}

	public boolean spend(long amount) {
		return AgeOfSiegeAccess.spendTreasury(server, amount);
	}

	public void setBalance(long balance) {
		AgeOfSiegeAccess.setTreasuryBalance(server, balance);
	}
}
