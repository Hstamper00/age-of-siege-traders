package com.stamperl.ageoftraders.economy;

public final class TreasuryMilestones {
	private static final long[] THRESHOLDS = {0L, 25L, 75L, 150L, 300L};
	private static final String[] NAMES = {
		"Camp Stores",
		"Guild Locker",
		"Quartermaster",
		"War Chest",
		"High Market"
	};

	private TreasuryMilestones() {
	}

	public static int unlockedTier(TraderAgeSnapshot age, long balance) {
		int treasuryTier = 0;
		for (int i = 0; i < THRESHOLDS.length; i++) {
			if (balance >= THRESHOLDS[i]) {
				treasuryTier = i;
			}
		}
		int ageTier = Math.min(THRESHOLDS.length - 1, age.level() + 1);
		return Math.min(treasuryTier, ageTier);
	}

	public static long thresholdForTier(int tier) {
		int safeTier = Math.max(0, Math.min(tier, THRESHOLDS.length - 1));
		return THRESHOLDS[safeTier];
	}

	public static String nameForTier(int tier) {
		int safeTier = Math.max(0, Math.min(tier, NAMES.length - 1));
		return NAMES[safeTier];
	}

	public static long nextThreshold(TraderAgeSnapshot age, long balance) {
		int currentTier = unlockedTier(age, balance);
		int nextTier = currentTier + 1;
		if (nextTier >= THRESHOLDS.length || nextTier > age.level() + 1) {
			return -1L;
		}
		return THRESHOLDS[nextTier];
	}
}
