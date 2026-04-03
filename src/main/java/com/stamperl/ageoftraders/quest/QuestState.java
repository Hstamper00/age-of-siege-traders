package com.stamperl.ageoftraders.quest;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class QuestState extends PersistentState {
	private static final String STATE_KEY = "the_age_of_traders_quests";
	private final Map<UUID, PlayerQuestData> players = new HashMap<>();

	public static QuestState get(MinecraftServer server) {
		ServerWorld overworld = server.getOverworld();
		PersistentStateManager manager = overworld.getPersistentStateManager();
		return manager.getOrCreate(QuestState::fromNbt, QuestState::new, STATE_KEY);
	}

	private static QuestState fromNbt(NbtCompound nbt) {
		QuestState state = new QuestState();
		for (String key : nbt.getKeys()) {
			try {
				UUID uuid = UUID.fromString(key);
				state.players.put(uuid, PlayerQuestData.fromNbt(nbt.getCompound(key)));
			} catch (IllegalArgumentException ignored) {
			}
		}
		return state;
	}

	public PlayerQuestData getOrCreate(UUID playerId) {
		return players.computeIfAbsent(playerId, ignored -> new PlayerQuestData());
	}

	@Override
	public NbtCompound writeNbt(NbtCompound nbt) {
		for (Map.Entry<UUID, PlayerQuestData> entry : players.entrySet()) {
			nbt.put(entry.getKey().toString(), entry.getValue().writeNbt());
		}
		return nbt;
	}
}
