package com.stamperl.ageoftraders.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.stamperl.ageoftraders.TheAgeOfTradersMod;
import com.stamperl.ageoftraders.bank.TraderBankState;
import com.stamperl.ageoftraders.economy.AgeOfSiegeAccess;
import com.stamperl.ageoftraders.economy.TraderAgeSnapshot;
import com.stamperl.ageoftraders.economy.TreasuryMilestones;
import com.stamperl.ageoftraders.item.ModItems;
import com.stamperl.ageoftraders.progression.GuildProgressState;
import com.stamperl.ageoftraders.world.TraderCampBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class TraderCommands {
	private TraderCommands() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> register(dispatcher));
	}

	private static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		dispatcher.register(CommandManager.literal("ageoftraders")
			.then(CommandManager.literal("bank")
				.executes(context -> showBank(context.getSource().getPlayerOrThrow())))
			.then(CommandManager.literal("guild")
				.executes(context -> showGuild(context.getSource().getPlayerOrThrow())))
			.then(CommandManager.literal("setbank")
				.requires(source -> source.hasPermissionLevel(2))
				.then(CommandManager.argument("amount", IntegerArgumentType.integer(0))
					.executes(context -> setBank(
						context.getSource().getPlayerOrThrow(),
						IntegerArgumentType.getInteger(context, "amount")
					))))
			.then(CommandManager.literal("givecoins")
				.requires(source -> source.hasPermissionLevel(2))
				.then(CommandManager.argument("count", IntegerArgumentType.integer(1, 64))
					.executes(context -> giveCoins(
						context.getSource().getPlayerOrThrow(),
						IntegerArgumentType.getInteger(context, "count")
					))))
			.then(CommandManager.literal("spawncamp")
				.requires(source -> source.hasPermissionLevel(2))
				.executes(context -> spawnCamp(context.getSource().getPlayerOrThrow())))
			.then(CommandManager.literal("spawncaravan")
				.requires(source -> source.hasPermissionLevel(2))
				.executes(context -> spawnCaravan(context.getSource().getPlayerOrThrow()))));
	}

	private static int showBank(ServerPlayerEntity player) {
		TraderBankState bank = TraderBankState.get(player.getServer());
		TraderAgeSnapshot age = AgeOfSiegeAccess.getAgeSnapshot(player.getServer());
		player.sendMessage(
			Text.literal("Shared bank: " + bank.getBalance() + " coins. Current age: " + age.name() + " (" + age.level() + ").")
				.formatted(Formatting.GOLD),
			false
		);
		return 1;
	}

	private static int setBank(ServerPlayerEntity player, int amount) {
		TraderBankState bank = TraderBankState.get(player.getServer());
		bank.setBalance(amount);
		player.sendMessage(Text.literal("Shared bank set to " + amount + " coins.").formatted(Formatting.GREEN), false);
		return 1;
	}

	private static int showGuild(ServerPlayerEntity player) {
		TraderBankState bank = TraderBankState.get(player.getServer());
		GuildProgressState progress = GuildProgressState.get(player.getServer());
		int questSlots = 3 + progress.getExtraQuestSlots(bank.getBalance());
		int stockTier = TreasuryMilestones.unlockedTier(AgeOfSiegeAccess.getAgeSnapshot(player.getServer()), bank.getBalance());
		player.sendMessage(
			Text.literal("Guild standing: " + progress.getReputationTitle()
				+ " | Reputation " + progress.getReputation()
				+ " | Contracts " + progress.getCompletedContracts()
				+ " | Stock tier " + TreasuryMilestones.nameForTier(stockTier)
				+ " | Quest offers " + questSlots
				+ " | Trade discount " + progress.getTraderDiscountPercent(bank.getBalance()) + "%"
				+ " | Rare caravan " + (progress.isRareCaravanUnlocked(bank.getBalance()) ? "ready" : "locked"))
				.formatted(Formatting.AQUA),
			false
		);
		return 1;
	}

	private static int giveCoins(ServerPlayerEntity player, int count) {
		player.giveItemStack(new ItemStack(ModItems.COPPER_COIN, count));
		player.giveItemStack(new ItemStack(ModItems.IRON_COIN, count));
		player.giveItemStack(new ItemStack(ModItems.GOLD_COIN, count));
		player.giveItemStack(new ItemStack(ModItems.DIAMOND_COIN, count));
		player.giveItemStack(new ItemStack(ModItems.NETHERITE_COIN, count));
		player.sendMessage(
			Text.literal("Given " + count + " of each trader coin tier for testing.")
				.formatted(Formatting.GREEN),
			false
		);
		return 1;
	}

	private static int spawnCamp(ServerPlayerEntity player) {
		ServerWorld world = player.getServerWorld();
		try {
			TraderCampBuilder.build(world, player.getBlockPos());
			player.sendMessage(
				Text.literal("Spawned an abandoned trader fort around you for testing.")
					.formatted(Formatting.GREEN),
				false
			);
		} catch (Exception exception) {
			TheAgeOfTradersMod.LOGGER.error("Failed to run /ageoftraders spawncamp", exception);
			player.sendMessage(
				Text.literal("Trader camp spawn failed: " + exception.getClass().getSimpleName())
					.formatted(Formatting.RED),
				false
			);
		}
		return 1;
	}

	private static int spawnCaravan(ServerPlayerEntity player) {
		ServerWorld world = player.getServerWorld();
		try {
			TraderCampBuilder.spawnRareCaravan(world, player.getBlockPos());
			player.sendMessage(
				Text.literal("Spawned the rare caravan for testing.")
					.formatted(Formatting.LIGHT_PURPLE),
				false
			);
		} catch (Exception exception) {
			TheAgeOfTradersMod.LOGGER.error("Failed to run /ageoftraders spawncaravan", exception);
			player.sendMessage(
				Text.literal("Rare caravan spawn failed: " + exception.getClass().getSimpleName())
					.formatted(Formatting.RED),
				false
			);
		}
		return 1;
	}
}
