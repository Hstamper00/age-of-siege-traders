package com.stamperl.ageoftraders.quest;

import net.minecraft.nbt.NbtCompound;

public class QuestOffer {
	private final QuestDefinition definition;
	private final int targetCount;
	private final int rewardCoins;
	private int progress;

	public QuestOffer(QuestDefinition definition, int targetCount, int rewardCoins) {
		this.definition = definition;
		this.targetCount = targetCount;
		this.rewardCoins = rewardCoins;
	}

	public QuestDefinition definition() {
		return definition;
	}

	public int targetCount() {
		return targetCount;
	}

	public int rewardCoins() {
		return rewardCoins;
	}

	public int progress() {
		return progress;
	}

	public void setProgress(int progress) {
		this.progress = Math.max(0, Math.min(progress, targetCount));
	}

	public void incrementProgress(int amount) {
		setProgress(progress + amount);
	}

	public boolean isComplete() {
		return progress >= targetCount;
	}

	public NbtCompound writeNbt() {
		NbtCompound nbt = new NbtCompound();
		nbt.putString("definition", definition.id());
		nbt.putInt("targetCount", targetCount);
		nbt.putInt("rewardCoins", rewardCoins);
		nbt.putInt("progress", progress);
		return nbt;
	}

	public static QuestOffer fromNbt(NbtCompound nbt) {
		QuestDefinition definition = QuestRegistry.byId(nbt.getString("definition"));
		if (definition == null) {
			return null;
		}
		QuestOffer offer = new QuestOffer(definition, nbt.getInt("targetCount"), nbt.getInt("rewardCoins"));
		offer.setProgress(nbt.getInt("progress"));
		return offer;
	}
}
