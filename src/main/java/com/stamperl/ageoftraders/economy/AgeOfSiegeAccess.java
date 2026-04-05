package com.stamperl.ageoftraders.economy;

import com.stamperl.ageoftraders.item.CoinTier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.lang.reflect.Method;

public final class AgeOfSiegeAccess {
	private static final String API_KEY = "ages_of_siege:integration_api";
	private static final String BRIDGE_KEY = "ages_of_siege:integration_bridge";
	private static final int MIN_BRIDGE_VERSION = 1;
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
		return resolveApi().getAgeSnapshot(server);
	}

	public static long getTreasuryBalance(MinecraftServer server) {
		return resolveApi().getTreasuryBalance(server);
	}

	public static Map<CoinTier, Long> getDepositedCoins(MinecraftServer server) {
		return resolveApi().getDepositedCoins(server);
	}

	public static void depositCoin(MinecraftServer server, CoinTier tier, int count) {
		resolveApi().depositCoin(server, tier, count);
	}

	public static void creditTreasury(MinecraftServer server, long amount) {
		resolveApi().creditTreasury(server, amount);
	}

	public static boolean spendTreasury(MinecraftServer server, long amount) {
		return resolveApi().spendTreasury(server, amount);
	}

	public static void setTreasuryBalance(MinecraftServer server, long amount) {
		resolveApi().setTreasuryBalance(server, amount);
	}

	public static void setTrackedBank(MinecraftServer server, BlockPos pos, String dimensionId, int protectionCap) {
		resolveApi().setTrackedBank(server, pos, dimensionId, protectionCap);
	}

	public static void clearTrackedBank(MinecraftServer server, BlockPos pos, String dimensionId) {
		resolveApi().clearTrackedBank(server, pos, dimensionId);
	}

	public static boolean tryTrackBank(MinecraftServer server, BlockPos pos, String dimensionId, int protectionCap) {
		return resolveApi().tryTrackBank(server, pos, dimensionId, protectionCap);
	}

	private static SiegeApi resolveApi() {
		Object bridge = FabricLoader.getInstance().getObjectShare().get(BRIDGE_KEY);
		if (bridge != null) {
			TypedBridgeApi typedBridge = TypedBridgeApi.tryCreate(bridge);
			if (typedBridge != null) {
				return typedBridge;
			}
		}
		return LegacyApi.INSTANCE;
	}

	@SuppressWarnings("unchecked")
	private static <T> T getApiEntry(String key) {
		Object api = FabricLoader.getInstance().getObjectShare().get(API_KEY);
		if (!(api instanceof Map<?, ?> apiMap)) {
			return null;
		}
		return (T) apiMap.get(key);
	}

	private interface SiegeApi {
		TraderAgeSnapshot getAgeSnapshot(MinecraftServer server);

		long getTreasuryBalance(MinecraftServer server);

		Map<CoinTier, Long> getDepositedCoins(MinecraftServer server);

		void depositCoin(MinecraftServer server, CoinTier tier, int count);

		void creditTreasury(MinecraftServer server, long amount);

		boolean spendTreasury(MinecraftServer server, long amount);

		void setTreasuryBalance(MinecraftServer server, long amount);

		void setTrackedBank(MinecraftServer server, BlockPos pos, String dimensionId, int protectionCap);

		void clearTrackedBank(MinecraftServer server, BlockPos pos, String dimensionId);

		boolean tryTrackBank(MinecraftServer server, BlockPos pos, String dimensionId, int protectionCap);
	}

	private enum LegacyApi implements SiegeApi {
		INSTANCE;

		@Override
		public TraderAgeSnapshot getAgeSnapshot(MinecraftServer server) {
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

		@Override
		public long getTreasuryBalance(MinecraftServer server) {
			return treasurySnapshot(server).getLong("balance");
		}

		@Override
		public Map<CoinTier, Long> getDepositedCoins(MinecraftServer server) {
			EnumMap<CoinTier, Long> deposits = new EnumMap<>(CoinTier.class);
			NbtCompound snapshot = treasurySnapshot(server).getCompound("coins");
			for (CoinTier tier : CoinTier.values()) {
				deposits.put(tier, snapshot.getLong(tier.getSerializedName()));
			}
			return Map.copyOf(deposits);
		}

		@Override
		public void depositCoin(MinecraftServer server, CoinTier tier, int count) {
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

		@Override
		public void creditTreasury(MinecraftServer server, long amount) {
			BiConsumer<MinecraftServer, Long> consumer = getApiEntry(CREDIT_TREASURY_KEY);
			if (consumer != null) {
				consumer.accept(server, amount);
			}
		}

		@Override
		public boolean spendTreasury(MinecraftServer server, long amount) {
			BiFunction<MinecraftServer, Long, Boolean> consumer = getApiEntry(SPEND_TREASURY_KEY);
			return consumer != null && Boolean.TRUE.equals(consumer.apply(server, amount));
		}

		@Override
		public void setTreasuryBalance(MinecraftServer server, long amount) {
			BiConsumer<MinecraftServer, Long> consumer = getApiEntry(SET_TREASURY_KEY);
			if (consumer != null) {
				consumer.accept(server, amount);
			}
		}

		@Override
		public void setTrackedBank(MinecraftServer server, BlockPos pos, String dimensionId, int protectionCap) {
			BiConsumer<MinecraftServer, NbtCompound> consumer = getApiEntry(SET_BANK_POSITION_KEY);
			if (consumer == null || pos == null) {
				return;
			}
			NbtCompound request = bankRequest(pos, dimensionId, protectionCap);
			consumer.accept(server, request);
		}

		@Override
		public void clearTrackedBank(MinecraftServer server, BlockPos pos, String dimensionId) {
			BiConsumer<MinecraftServer, NbtCompound> consumer = getApiEntry(CLEAR_BANK_POSITION_KEY);
			if (consumer == null || pos == null) {
				return;
			}
			NbtCompound request = bankRequest(pos, dimensionId, 0);
			consumer.accept(server, request);
		}

		@Override
		public boolean tryTrackBank(MinecraftServer server, BlockPos pos, String dimensionId, int protectionCap) {
			BiFunction<MinecraftServer, NbtCompound, Boolean> consumer = getApiEntry(TRY_TRACK_BANK_KEY);
			if (consumer == null || pos == null) {
				return false;
			}
			NbtCompound request = bankRequest(pos, dimensionId, protectionCap);
			return Boolean.TRUE.equals(consumer.apply(server, request));
		}

		private static NbtCompound treasurySnapshot(MinecraftServer server) {
			Function<MinecraftServer, NbtCompound> provider = getApiEntry(TREASURY_SNAPSHOT_KEY);
			return provider == null ? new NbtCompound() : provider.apply(server);
		}

		private static NbtCompound bankRequest(BlockPos pos, String dimensionId, int protectionCap) {
			NbtCompound request = new NbtCompound();
			request.putInt("x", pos.getX());
			request.putInt("y", pos.getY());
			request.putInt("z", pos.getZ());
			request.putString("dimension", normalizeDimensionId(dimensionId));
			request.putInt("protectionCap", protectionCap);
			return request;
		}
	}

	private static final class TypedBridgeApi implements SiegeApi {
		private final Object bridge;
		private final Method getAgeSnapshotMethod;
		private final Method getTreasurySnapshotMethod;
		private final Method depositCoinMethod;
		private final Method creditTreasuryMethod;
		private final Method spendTreasuryMethod;
		private final Method setTreasuryBalanceMethod;
		private final Method setTrackedBankMethod;
		private final Method clearTrackedBankMethod;
		private final Method tryTrackBankMethod;

		private TypedBridgeApi(
			Object bridge,
			Method getAgeSnapshotMethod,
			Method getTreasurySnapshotMethod,
			Method depositCoinMethod,
			Method creditTreasuryMethod,
			Method spendTreasuryMethod,
			Method setTreasuryBalanceMethod,
			Method setTrackedBankMethod,
			Method clearTrackedBankMethod,
			Method tryTrackBankMethod
		) {
			this.bridge = bridge;
			this.getAgeSnapshotMethod = getAgeSnapshotMethod;
			this.getTreasurySnapshotMethod = getTreasurySnapshotMethod;
			this.depositCoinMethod = depositCoinMethod;
			this.creditTreasuryMethod = creditTreasuryMethod;
			this.spendTreasuryMethod = spendTreasuryMethod;
			this.setTreasuryBalanceMethod = setTreasuryBalanceMethod;
			this.setTrackedBankMethod = setTrackedBankMethod;
			this.clearTrackedBankMethod = clearTrackedBankMethod;
			this.tryTrackBankMethod = tryTrackBankMethod;
		}

		static TypedBridgeApi tryCreate(Object bridge) {
			try {
				Method versionMethod = bridge.getClass().getMethod("apiVersion");
				Object version = versionMethod.invoke(bridge);
				if (!(version instanceof Number number) || number.intValue() < MIN_BRIDGE_VERSION) {
					return null;
				}
				return new TypedBridgeApi(
					bridge,
					bridge.getClass().getMethod("getAgeSnapshot", MinecraftServer.class),
					bridge.getClass().getMethod("getTreasurySnapshot", MinecraftServer.class),
					bridge.getClass().getMethod("depositCoin", MinecraftServer.class, String.class, int.class, int.class),
					bridge.getClass().getMethod("creditTreasury", MinecraftServer.class, long.class),
					bridge.getClass().getMethod("spendTreasury", MinecraftServer.class, long.class),
					bridge.getClass().getMethod("setTreasuryBalance", MinecraftServer.class, long.class),
					bridge.getClass().getMethod("setTrackedBank", MinecraftServer.class, BlockPos.class, String.class, int.class),
					bridge.getClass().getMethod("clearTrackedBank", MinecraftServer.class, BlockPos.class, String.class),
					bridge.getClass().getMethod("tryTrackBank", MinecraftServer.class, BlockPos.class, String.class, int.class)
				);
			} catch (ReflectiveOperationException | RuntimeException ignored) {
				return null;
			}
		}

		@Override
		public TraderAgeSnapshot getAgeSnapshot(MinecraftServer server) {
			Object snapshot = invoke(getAgeSnapshotMethod, server);
			if (snapshot == null) {
				return TraderAgeSnapshot.DEFAULT;
			}
			return new TraderAgeSnapshot(
				readInt(snapshot, "ageLevel"),
				readString(snapshot, "ageName"),
				readInt(snapshot, "completedSieges")
			);
		}

		@Override
		public long getTreasuryBalance(MinecraftServer server) {
			Object snapshot = invoke(getTreasurySnapshotMethod, server);
			return snapshot == null ? 0L : readLong(snapshot, "balance");
		}

		@Override
		public Map<CoinTier, Long> getDepositedCoins(MinecraftServer server) {
			Object snapshot = invoke(getTreasurySnapshotMethod, server);
			Map<String, Long> rawDeposits = readLongMap(snapshot, "depositedCoins");
			EnumMap<CoinTier, Long> deposits = new EnumMap<>(CoinTier.class);
			for (CoinTier tier : CoinTier.values()) {
				deposits.put(tier, rawDeposits.getOrDefault(tier.getSerializedName(), 0L));
			}
			return Map.copyOf(deposits);
		}

		@Override
		public void depositCoin(MinecraftServer server, CoinTier tier, int count) {
			if (count <= 0) {
				return;
			}
			invoke(depositCoinMethod, server, tier.getSerializedName(), tier.getValue(), count);
		}

		@Override
		public void creditTreasury(MinecraftServer server, long amount) {
			invoke(creditTreasuryMethod, server, amount);
		}

		@Override
		public boolean spendTreasury(MinecraftServer server, long amount) {
			Object result = invoke(spendTreasuryMethod, server, amount);
			return Boolean.TRUE.equals(result);
		}

		@Override
		public void setTreasuryBalance(MinecraftServer server, long amount) {
			invoke(setTreasuryBalanceMethod, server, amount);
		}

		@Override
		public void setTrackedBank(MinecraftServer server, BlockPos pos, String dimensionId, int protectionCap) {
			if (pos == null) {
				return;
			}
			invoke(setTrackedBankMethod, server, pos, normalizeDimensionId(dimensionId), protectionCap);
		}

		@Override
		public void clearTrackedBank(MinecraftServer server, BlockPos pos, String dimensionId) {
			if (pos == null) {
				return;
			}
			invoke(clearTrackedBankMethod, server, pos, normalizeDimensionId(dimensionId));
		}

		@Override
		public boolean tryTrackBank(MinecraftServer server, BlockPos pos, String dimensionId, int protectionCap) {
			if (pos == null) {
				return false;
			}
			Object result = invoke(tryTrackBankMethod, server, pos, normalizeDimensionId(dimensionId), protectionCap);
			return Boolean.TRUE.equals(result);
		}

		private Object invoke(Method method, Object... args) {
			try {
				return method.invoke(bridge, args);
			} catch (ReflectiveOperationException e) {
				return null;
			}
		}

		private static int readInt(Object source, String accessor) {
			Object value = readValue(source, accessor);
			return value instanceof Number number ? number.intValue() : 0;
		}

		private static long readLong(Object source, String accessor) {
			Object value = readValue(source, accessor);
			return value instanceof Number number ? number.longValue() : 0L;
		}

		private static String readString(Object source, String accessor) {
			Object value = readValue(source, accessor);
			return value instanceof String string ? string : "";
		}

		@SuppressWarnings("unchecked")
		private static Map<String, Long> readLongMap(Object source, String accessor) {
			Object value = readValue(source, accessor);
			if (!(value instanceof Map<?, ?> rawMap)) {
				return Map.of();
			}
			Map<String, Long> converted = new HashMap<>();
			for (Map.Entry<?, ?> entry : rawMap.entrySet()) {
				if (entry.getKey() instanceof String key && entry.getValue() instanceof Number number) {
					converted.put(key, number.longValue());
				}
			}
			return Map.copyOf(converted);
		}

		private static Object readValue(Object source, String accessor) {
			if (source == null) {
				return null;
			}
			try {
				return source.getClass().getMethod(accessor).invoke(source);
			} catch (ReflectiveOperationException e) {
				return null;
			}
		}
	}

	private static String normalizeDimensionId(String dimensionId) {
		return Objects.requireNonNullElse(dimensionId == null || dimensionId.isBlank() ? null : dimensionId, "minecraft:overworld");
	}
}
