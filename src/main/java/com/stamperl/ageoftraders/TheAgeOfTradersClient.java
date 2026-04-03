package com.stamperl.ageoftraders;

import com.stamperl.ageoftraders.entity.ModEntities;
import com.stamperl.ageoftraders.item.QuestJournalItem;
import com.stamperl.ageoftraders.entity.TraderNpcRenderer;
import com.stamperl.ageoftraders.screen.BankScreen;
import com.stamperl.ageoftraders.screen.ModScreenHandlers;
import com.stamperl.ageoftraders.screen.QuestJournalScreen;
import com.stamperl.ageoftraders.screen.QuestScreen;
import com.stamperl.ageoftraders.screen.TraderScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

public class TheAgeOfTradersClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		HandledScreens.register(ModScreenHandlers.BANK, BankScreen::new);
		HandledScreens.register(ModScreenHandlers.TRADER, TraderScreen::new);
		HandledScreens.register(ModScreenHandlers.QUEST, QuestScreen::new);
		ClientPlayNetworking.registerGlobalReceiver(QuestJournalItem.OPEN_JOURNAL_PACKET, (client, handler, buf, responseSender) -> {
			var journal = buf.readItemStack();
			client.execute(() -> {
				MinecraftClient minecraftClient = MinecraftClient.getInstance();
				minecraftClient.setScreen(new QuestJournalScreen(journal));
			});
		});
		EntityRendererRegistry.register(ModEntities.TRADER_NPC, TraderNpcRenderer::new);
	}
}
