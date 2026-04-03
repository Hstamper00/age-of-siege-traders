package com.stamperl.ageoftraders.quest;

import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class QuestTextFormatter {
	private QuestTextFormatter() {
	}

	public static String questTypeLabel(QuestOffer offer) {
		return switch (offer.definition().type()) {
			case KILL_ENTITY -> "Hunt";
			case KILL_SIEGE -> "Siege";
			case COLLECT_ITEM -> "Delivery";
		};
	}

	public static String objectiveText(QuestOffer offer) {
		return switch (offer.definition().type()) {
			case KILL_ENTITY -> "Defeat " + offer.targetCount() + " " + pluralize(targetDisplayName(offer), offer.targetCount());
			case KILL_SIEGE -> siegeObjectiveText(offer);
			case COLLECT_ITEM -> "Deliver " + offer.targetCount() + " " + pluralize(targetDisplayName(offer), offer.targetCount());
		};
	}

	public static String rowSummary(QuestOffer offer) {
		return objectiveText(offer) + " - " + offer.rewardCoins() + " coins";
	}

	public static String targetDisplayName(QuestOffer offer) {
		return targetDisplayName(offer.definition().targetId());
	}

	public static String targetDisplayName(String targetId) {
		if (targetId == null || targetId.isBlank()) {
			return "Target";
		}
		return switch (targetId) {
			case "ages_of_siege:siege_ram" -> "Siege Ram";
			case "ages_of_siege:siege_raider" -> "Siege Raider";
			case "ages_of_siege:elite" -> "Elite Warhost Unit";
			default -> registryDisplayName(targetId);
		};
	}

	private static String siegeObjectiveText(QuestOffer offer) {
		String targetName = targetDisplayName(offer);
		if ("Siege Ram".equals(targetName)) {
			return "Destroy " + offer.targetCount() + " " + pluralize(targetName, offer.targetCount());
		}
		return "Defeat " + offer.targetCount() + " " + pluralize(targetName, offer.targetCount());
	}

	private static String registryDisplayName(String targetId) {
		Identifier id = Identifier.tryParse(targetId);
		if (id == null) {
			return humanizeId(targetId);
		}
		if (Registries.ITEM.containsId(id)) {
			Item item = Registries.ITEM.get(id);
			return item.getName().getString();
		}
		if (Registries.ENTITY_TYPE.containsId(id)) {
			EntityType<?> entityType = Registries.ENTITY_TYPE.get(id);
			return entityType.getName().getString();
		}
		return humanizeId(id.getPath());
	}

	private static String pluralize(String base, int count) {
		if (count == 1 || base == null || base.isBlank()) {
			return base;
		}
		if (base.endsWith("s") || base.endsWith("x") || base.endsWith("z") || base.endsWith("ch") || base.endsWith("sh")) {
			return base + "es";
		}
		if (base.endsWith("y") && base.length() > 1) {
			char beforeY = Character.toLowerCase(base.charAt(base.length() - 2));
			if ("aeiou".indexOf(beforeY) < 0) {
				return base.substring(0, base.length() - 1) + "ies";
			}
		}
		return base + "s";
	}

	private static String humanizeId(String raw) {
		String[] parts = raw.replace(':', '_').split("_");
		StringBuilder builder = new StringBuilder();
		for (String part : parts) {
			if (part.isBlank()) {
				continue;
			}
			if (!builder.isEmpty()) {
				builder.append(' ');
			}
			builder.append(Character.toUpperCase(part.charAt(0)));
			if (part.length() > 1) {
				builder.append(part.substring(1));
			}
		}
		return builder.isEmpty() ? "Target" : builder.toString();
	}
}
