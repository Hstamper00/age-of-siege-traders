package com.stamperl.ageoftraders.economy;

import com.stamperl.ageoftraders.item.CoinTier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

public final class AgeOfSiegeAccess {
	private static final String API_KEY = "ages_of_siege:integration_api";
	private static final String AGE_SNAPSHOT_KEY = "age_snapshot";
	private static final String TREASURY_SNAPSHOT_KEY = "treasury_snapshot";
	private static final String DEPOSIT_COIN_KEY = "deposit_coin";
	private static final String CREDIT_TREASURY_KEY = "credit_treasury";
	private static final String SPEND_TREASURY_KEY = "spend_treasury";
	private static final String SET_TREASURY_KEY = "set_treasury";
	private static final String SET_BANK_POSITION_KEY = "set_bank_position";
	private static final String CLEAR_BANK_POSITION_KEY = "clear_bank_position";
	private static final String TRY_TRACK_BANK_KEY = "try_track_bank";

	private AgeOfSiegeAccess() {
	}

	public static TraderAgeSnapshot getAgeSnapshot(MinecraftServer server) {
		Function<MinecraftServer, NbtCompound> provider = getApiEntry(AGE_SNAPSHOT_KEY);
		if (provider == null) {
			return TraderAgeSnapshot.DEFAULT;
		}
		NbtCompound snapshot = provider.apply(server);
		if (snapshot == null) {
			return TraderAgeSnapshot.DEFAULT;
		}
		return new TraderAgeSnapshot(
			snapshot.getInt("ageLevel"),
			snapshot.getString("ageName"),
			snapshot.getInt("completedSieges")
		);
	}

	public static long getTreasuryBalance(MinecraftServer server) {
		return treasurySnapshot(server).getLong("balance");
	}

	public static Map<CoinTier, Long> getDepositedCoins(MinecraftServer server) {
		EnumMap<CoinTier, Long> deposits = new EnumMap<>(CoinTier.class);
		NbtCompound snapshot = treasurySnapshot(server).getCompound("coins");
		for (CoinTier tier : CoinTier.values()) {
			deposits.put(tier, snapshot.getLong(tier.getSerializedName()));
		}
		return Map.copyOf(deposits);
	}

	public static void depositCoin(MinecraftServer server, CoinTier tier, int count) {
		BiConsumer<MinecraftServer, NbtCompound> consumer = getApiEntry(DEPOSIT_COIN_KEY);
		if (consumer == null || count <= 0) {
			return;
		}
		NbtCompound request = new NbtCompound();
		request.putString("coinKey", tier.getSerializedName());
		request.putInt("coinValue", tier.getValue());
		request.putInt("count", count);
		consumer.accept(server, request);
	}

	public static void creditTreasury(MinecraftServer server, long amount) {
		BiConsumer<MinecraftServer, Long> consumer = getApiEntry(CREDIT_TREASURY_KEY);
		if (consumer != null) {
			consumer.accept(server, amount);
		}
	}

	public static boolean spendTreasury(MinecraftServer server, long amount) {
		BiFunction<MinecraftServer, Long, Boolean> consumer = getApiEntry(SPEND_TREASURY_KEY);
		return consumer != null && Boolean.TRUE.equals(consumer.apply(server, amount));
	}

	public static void setTreasuryBalance(MinecraftServer server, long amount) {
		BiConsumer<MinecraftServer, Long> consumer = getApiEntry(SET_TREASURY_KEY);
		if (consumer != null) {
			consumer.accept(server, amount);
		}
	}

	public static void setTrackedBank(MinecraftServer server, BlockPos pos, String dimensionId, int protectionCap) {
		BiConsumer<MinecraftServer, NbtCompound> consumer = getApiEntry(SET_BANK_POSITION_KEY);
		if (consumer == null || pos == null) {
			return;
		}
		NbtCompound request = new NbtCompound();
		request.putInt("x", pos.getX());
		request.putInt("y", pos.getY());
		request.putInt("z", pos.getZ());
		request.putString("dimension", dimensionId == null ? "minecraft:overworld" : dimensionId);
		request.putInt("protectionCap", protectionCap);
		consumer.accept(server, request);
	}

	public static void clearTrackedBank(MinecraftServer server, BlockPos pos, String dimensionId) {
		BiConsumer<MinecraftServer, NbtCompound> consumer = getApiEntry(CLEAR_BANK_POSITION_KEY);
		if (consumer == null || pos == null) {
			return;
		}
		NbtCompound request = new NbtCompound();
		request.putInt("x", pos.getX());
		request.putInt("y", pos.getY());
		request.putInt("z", pos.getZ());
		request.putString("dimension", dimensionId == null ? "minecraft:overworld" : dimensionId);
		consumer.accept(server, request);
	}

	public static boolean tryTrackBank(MinecraftServer server, BlockPos pos, String dimensionId, int protectionCap) {
		BiFunction<MinecraftServer, NbtCompound, Boolean> consumer = getApiEntry(TRY_TRACK_BANK_KEY);
		if (consumer == null || pos == null) {
			return false;
		}
		NbtCompound request = new NbtCompound();
		request.putInt("x", pos.getX());
		request.putInt("y", pos.getY());
		request.putInt("z", pos.getZ());
		request.putString("dimension", dimensionId == null ? "minecraft:overworld" : dimensionId);
		request.putInt("protectionCap", protectionCap);
		return Boolean.TRUE.equals(consumer.apply(server, request));
	}

	private static NbtCompound treasurySnapshot(MinecraftServer server) {
		Function<MinecraftServer, NbtCompound> provider = getApiEntry(TREASURY_SNAPSHOT_KEY);
		return provider == null ? new NbtCompound() : provider.apply(server);
	}

	@SuppressWarnings("unchecked")
	private static <T> T getApiEntry(String key) {
		Object api = FabricLoader.getInstance().getObjectShare().get(API_KEY);
		if (!(api instanceof Map<?, ?> apiMap)) {
			return null;
		}
		return (T) apiMap.get(key);
	}
}
