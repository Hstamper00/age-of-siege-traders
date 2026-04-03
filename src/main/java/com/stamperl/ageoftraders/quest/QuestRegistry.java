package com.stamperl.ageoftraders.quest;

import java.util.List;

public final class QuestRegistry {
	private static final List<QuestDefinition> DEFINITIONS = List.of(
		new QuestDefinition("zombie_hunt", QuestType.KILL_ENTITY, "Zombie Hunt", "Cull restless dead.", "minecraft:zombie", 6, 6, 0, 4),
		new QuestDefinition("skeleton_hunt", QuestType.KILL_ENTITY, "Skeleton Hunt", "Break a skeleton raiding line.", "minecraft:skeleton", 5, 6, 0, 4),
		new QuestDefinition("spider_hunt", QuestType.KILL_ENTITY, "Spider Hunt", "Clear spiders from the roads.", "minecraft:spider", 5, 6, 0, 3),
		new QuestDefinition("creeper_hunt", QuestType.KILL_ENTITY, "Creeper Hunt", "Keep the walls intact.", "minecraft:creeper", 4, 7, 0, 3),
		new QuestDefinition("wood_stockpile", QuestType.COLLECT_ITEM, "Timber Tithe", "Bring timber for repairs.", "minecraft:oak_log", 24, 5, 0, 3),
		new QuestDefinition("stone_stockpile", QuestType.COLLECT_ITEM, "Stone Levy", "Bring hard stone for masons.", "minecraft:cobblestone", 32, 5, 0, 3),
		new QuestDefinition("leather_stockpile", QuestType.COLLECT_ITEM, "Leather Bundle", "Supply leather to outfitters.", "minecraft:leather", 12, 7, 0, 2),
		new QuestDefinition("wheat_stockpile", QuestType.COLLECT_ITEM, "Granary Run", "Fill the traders' grain stores.", "minecraft:wheat", 24, 6, 0, 3),
		new QuestDefinition("iron_stockpile", QuestType.COLLECT_ITEM, "Iron Delivery", "Bring iron for smithing.", "minecraft:iron_ingot", 16, 9, 1, 3),
		new QuestDefinition("pillager_hunt", QuestType.KILL_ENTITY, "Pillager Patrol", "Thin out enemy skirmishers.", "minecraft:pillager", 5, 10, 1, 4),
		new QuestDefinition("vindicator_hunt", QuestType.KILL_ENTITY, "Vindicator Patrol", "Cut down heavy raiders.", "minecraft:vindicator", 4, 12, 1, 3),
		new QuestDefinition("arrow_stockpile", QuestType.COLLECT_ITEM, "Arrow Bundles", "Bring arrows for the watch.", "minecraft:arrow", 32, 8, 1, 2),
		new QuestDefinition("siege_raider_hunt", QuestType.KILL_SIEGE, "Siege Raiders", "Bring down trained siege raiders.", "ages_of_siege:siege_raider", 6, 14, 2, 4),
		new QuestDefinition("ram_breakers", QuestType.KILL_SIEGE, "Ram Breakers", "Destroy battering rams before they breach.", "ages_of_siege:siege_ram", 2, 20, 2, 3),
		new QuestDefinition("steel_tribute", QuestType.COLLECT_ITEM, "Steel Tribute", "Deliver better war stock.", "minecraft:iron_block", 6, 14, 2, 2),
		new QuestDefinition("diamond_tribute", QuestType.COLLECT_ITEM, "Diamond Tribute", "Bring costly spoils for the guild.", "minecraft:diamond", 10, 18, 3, 2),
		new QuestDefinition("ravager_hunt", QuestType.KILL_ENTITY, "Ravager Hunt", "Bring down monstrous siege beasts.", "minecraft:ravager", 2, 18, 3, 2),
		new QuestDefinition("elite_siege_hunt", QuestType.KILL_SIEGE, "Warhost Hunt", "Break elite siege units in the field.", "ages_of_siege:elite", 8, 22, 3, 3)
	);

	private QuestRegistry() {
	}

	public static List<QuestDefinition> all() {
		return DEFINITIONS;
	}

	public static QuestDefinition byId(String id) {
		for (QuestDefinition definition : DEFINITIONS) {
			if (definition.id().equals(id)) {
				return definition;
			}
		}
		return null;
	}
}
