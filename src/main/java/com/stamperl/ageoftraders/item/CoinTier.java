package com.stamperl.ageoftraders.item;

public enum CoinTier {
	COPPER("copper_coin", "Copper Coin", 1),
	IRON("iron_coin", "Iron Coin", 2),
	GOLD("gold_coin", "Gold Coin", 5),
	DIAMOND("diamond_coin", "Diamond Coin", 10),
	NETHERITE("netherite_coin", "Netherite Coin", 25);

	private final String path;
	private final String displayName;
	private final int value;

	CoinTier(String path, String displayName, int value) {
		this.path = path;
		this.displayName = displayName;
		this.value = value;
	}

	public String getPath() {
		return path;
	}

	public String getDisplayName() {
		return displayName;
	}

	public int getValue() {
		return value;
	}

	public String getSerializedName() {
		return path.replace("_coin", "");
	}
}
