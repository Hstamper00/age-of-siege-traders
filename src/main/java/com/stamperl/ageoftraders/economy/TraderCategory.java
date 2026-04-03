package com.stamperl.ageoftraders.economy;

import net.minecraft.text.Text;

public enum TraderCategory {
	WEAPONS("weapon_trader", "Weapon Trader"),
	ARMOR("armor_trader", "Armor Trader"),
	SUPPLIES("supplies_trader", "Provisioner"),
	ENCHANTMENTS("enchantment_trader", "Enchantment Trader"),
	FORTIFICATIONS("fortification_trader", "Fortification Trader"),
	CARAVAN("rare_caravan", "Rare Caravan");

	private final String path;
	private final String label;

	TraderCategory(String path, String label) {
		this.path = path;
		this.label = label;
	}

	public String getPath() {
		return path;
	}

	public Text getTitle() {
		return Text.literal(label);
	}
}
