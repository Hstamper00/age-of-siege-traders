package com.stamperl.ageoftraders.economy;

public record TraderAgeSnapshot(int level, String name, int completedSieges) {
	public static final TraderAgeSnapshot DEFAULT = new TraderAgeSnapshot(0, "Homestead", 0);
}
