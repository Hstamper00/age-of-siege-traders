package com.stamperl.ageoftraders.quest;

public record QuestDefinition(
	String id,
	QuestType type,
	String title,
	String description,
	String targetId,
	int baseCount,
	int rewardCoins,
	int minAge,
	int weight
) {
}
