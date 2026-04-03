package com.stamperl.ageoftraders.item;

import com.stamperl.ageoftraders.TheAgeOfTradersMod;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class QuestJournalItem extends Item {
	public static final Identifier OPEN_JOURNAL_PACKET = new Identifier(TheAgeOfTradersMod.MOD_ID, "open_quest_journal");

	public QuestJournalItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (world.isClient()) {
			return TypedActionResult.success(stack);
		}
		if (!(user instanceof ServerPlayerEntity serverPlayer)) {
			return TypedActionResult.fail(stack);
		}
		PacketByteBuf buf = PacketByteBufs.create();
		buf.writeItemStack(stack.copy());
		ServerPlayNetworking.send(serverPlayer, OPEN_JOURNAL_PACKET, buf);
		user.incrementStat(Stats.USED.getOrCreateStat(this));
		return TypedActionResult.success(stack);
	}
}
