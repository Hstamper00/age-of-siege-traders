package com.stamperl.ageoftraders.quest;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

import java.util.ArrayList;
import java.util.List;

public class PlayerQuestData {
	private final List<QuestOffer> offers = new ArrayList<>();
	private QuestOffer activeQuest;
	private int rerollCounter;

	public List<QuestOffer> offers() {
		return offers;
	}

	public QuestOffer activeQuest() {
		return activeQuest;
	}

	public void setActiveQuest(QuestOffer activeQuest) {
		this.activeQuest = activeQuest;
	}

	public int nextRerollCounter() {
		return rerollCounter++;
	}

	public NbtCompound writeNbt() {
		NbtCompound nbt = new NbtCompound();
		NbtList offersList = new NbtList();
		for (QuestOffer offer : offers) {
			offersList.add(offer.writeNbt());
		}
		nbt.put("offers", offersList);
		if (activeQuest != null) {
			nbt.put("activeQuest", activeQuest.writeNbt());
		}
		nbt.putInt("rerollCounter", rerollCounter);
		return nbt;
	}

	public static PlayerQuestData fromNbt(NbtCompound nbt) {
		PlayerQuestData data = new PlayerQuestData();
		NbtList offersList = nbt.getList("offers", NbtCompound.COMPOUND_TYPE);
		for (int i = 0; i < offersList.size(); i++) {
			QuestOffer offer = QuestOffer.fromNbt(offersList.getCompound(i));
			if (offer != null) {
				data.offers.add(offer);
			}
		}
		if (nbt.contains("activeQuest", NbtCompound.COMPOUND_TYPE)) {
			data.activeQuest = QuestOffer.fromNbt(nbt.getCompound("activeQuest"));
		}
		data.rerollCounter = nbt.getInt("rerollCounter");
		return data;
	}
}
