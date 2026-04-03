package com.stamperl.ageoftraders.quest;

import com.stamperl.ageoftraders.bank.TraderBankState;
import com.stamperl.ageoftraders.progression.GuildProgressState;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;

public final class QuestHooks {
	private QuestHooks() {
	}

	public static void register() {
		ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, entity, killedEntity) -> {
			if (entity instanceof ServerPlayerEntity player) {
				QuestManager.recordKill(player, killedEntity);
			}
		});
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				QuestManager.refreshProgress(player);
				long bankBalance = TraderBankState.get(server).getBalance();
				if (GuildProgressState.get(server).isRareCaravanUnlocked(bankBalance)) {
					player.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 220, 0, true, false, true));
					player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 220, 0, true, false, true));
					player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 220, 0, true, false, true));
				}
			}
		});
	}
}
