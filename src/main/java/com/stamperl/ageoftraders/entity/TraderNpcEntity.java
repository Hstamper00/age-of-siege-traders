package com.stamperl.ageoftraders.entity;

import com.stamperl.ageoftraders.bank.TraderBankState;
import com.stamperl.ageoftraders.economy.TraderCategory;
import com.stamperl.ageoftraders.progression.GuildProgressState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import net.minecraft.particle.ParticleTypes;

public class TraderNpcEntity extends PathAwareEntity {
	private static final String BANKER_NAME = "Snik Waxgrundle";
	private static final String SHOP_NAME = "Orsik Ironforge";
	private static final String CARAVAN_NAME = "Marrek Highroad";
	private static final TrackedData<Integer> ROLE = DataTracker.registerData(TraderNpcEntity.class, TrackedDataHandlerRegistry.INTEGER);

	public TraderNpcEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
		this.setPersistent();
		this.setAiDisabled(true);
	}

	public static DefaultAttributeContainer.Builder createAttributes() {
		return LivingEntity.createLivingAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0D)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0D)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0D);
	}

	@Override
	protected void initGoals() {
	}

	@Override
	protected void initDataTracker() {
		super.initDataTracker();
		this.dataTracker.startTracking(ROLE, TraderNpcRole.BANKER.ordinal());
	}

	public TraderNpcRole getRole() {
		int value = this.dataTracker.get(ROLE);
		if (value == TraderNpcRole.SHOP.ordinal()) {
			return TraderNpcRole.SHOP;
		}
		if (value == TraderNpcRole.CARAVAN.ordinal()) {
			return TraderNpcRole.CARAVAN;
		}
		return TraderNpcRole.BANKER;
	}

	public void setRole(TraderNpcRole role) {
		this.dataTracker.set(ROLE, role.ordinal());
	}

	@Override
	public void tickMovement() {
		super.tickMovement();
		this.setVelocity(0.0D, this.getVelocity().y, 0.0D);
		this.bodyYaw = this.getYaw();
		this.headYaw = this.getYaw();
		this.prevBodyYaw = this.bodyYaw;
		this.prevHeadYaw = this.headYaw;
		if (!this.getWorld().isClient() && this.age % 220 == 0 && this.random.nextFloat() < 0.35F) {
			ServerWorld world = (ServerWorld) this.getWorld();
			long bankBalance = TraderBankState.get(world.getServer()).getBalance();
			GuildProgressState progress = GuildProgressState.get(world.getServer());
			world.spawnParticles(
				ambientParticle(progress, bankBalance),
				this.getX(),
				this.getBodyY(0.8D),
				this.getZ(),
				3,
				0.2D,
				0.2D,
				0.2D,
				0.01D
			);
			this.playSound(getRole() == TraderNpcRole.BANKER ? SoundEvents.ENTITY_VILLAGER_AMBIENT : SoundEvents.ENTITY_VILLAGER_CELEBRATE, 0.35F, getRole() == TraderNpcRole.BANKER ? 0.7F : 0.9F);
		}
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (this.getWorld().isClient()) {
			return ActionResult.SUCCESS;
		}
		if (player instanceof ServerPlayerEntity serverPlayer) {
			speakTo(serverPlayer);
			if (getRole() == TraderNpcRole.BANKER) {
				serverPlayer.openHandledScreen(new BankerScreenFactory(Text.literal(BANKER_NAME)));
				return ActionResult.CONSUME;
			}
			if (getRole() == TraderNpcRole.CARAVAN) {
				serverPlayer.openHandledScreen(new CategoryTraderScreenFactory(TraderCategory.CARAVAN, Text.literal(CARAVAN_NAME)));
				return ActionResult.CONSUME;
			}
			serverPlayer.openHandledScreen(new ShopScreenFactory(Text.literal(SHOP_NAME)));
		}
		return ActionResult.CONSUME;
	}

	private void speakTo(ServerPlayerEntity player) {
		GuildProgressState progress = GuildProgressState.get(player.getServer());
		long bankBalance = TraderBankState.get(player.getServer()).getBalance();
		String line;
		if (getRole() == TraderNpcRole.BANKER) {
			line = switch (this.random.nextInt(4)) {
				case 0 -> "Snik grins. \"Treasury stands at " + bankBalance + " coins. Keep it growing.\"";
				case 1 -> "Snik rubs his hands. \"Reputation: " + progress.getReputationTitle() + ". That's profitable.\"";
				case 2 -> progress.isRareCaravanUnlocked(bankBalance)
					? "Snik whispers. \"The rare caravans are listening now.\""
					: "Snik mutters. \"Build the bank and I'll bring finer caravans.\"";
				default -> progress.getTraderDiscountPercent(bankBalance) > 0
					? "Snik taps the ledger. \"Your standing earns guild discounts now.\""
					: "Snik nods at the ledger. \"More contracts means more influence.\"";
			};
		} else if (getRole() == TraderNpcRole.CARAVAN) {
			line = switch (this.random.nextInt(4)) {
				case 0 -> "Marrek smiles. \"The high roads finally favor your guild.\"";
				case 1 -> "Marrek says, \"Rare wares for proven hands. Spend boldly.\"";
				case 2 -> "Marrek taps a sealed crate. \"These goods never reach poor camps.\"";
				default -> "Marrek says, \"High Market buyers earn the strongest steel.\"";
			};
		} else {
			line = switch (this.random.nextInt(4)) {
				case 0 -> "Orsik says, \"Bring me good spoils and I'll raise your standing.\"";
				case 1 -> "Orsik checks your hands. \"The guild calls you " + progress.getReputationTitle() + ".\"";
				case 2 -> progress.isRareCaravanUnlocked(bankBalance)
					? "Orsik grunts. \"High Market stock is open. Spend it wisely.\""
					: "Orsik grunts. \"Better stock comes once the treasury can support it.\"";
				default -> progress.getTraderDiscountPercent(bankBalance) > 0
					? "Orsik says, \"You've earned better rates. Don't waste them.\""
					: "Orsik says, \"Sell smart. The guild remembers reliable suppliers.\"";
			};
		}
		player.sendMessage(Text.literal(line), true);
	}

	private net.minecraft.particle.ParticleEffect ambientParticle(GuildProgressState progress, long bankBalance) {
		if (progress.isRareCaravanUnlocked(bankBalance)) {
			return getRole() == TraderNpcRole.BANKER ? ParticleTypes.TOTEM_OF_UNDYING : ParticleTypes.END_ROD;
		}
		if (progress.getReputation() >= 25) {
			return getRole() == TraderNpcRole.BANKER ? ParticleTypes.WAX_ON : ParticleTypes.CRIT;
		}
		return getRole() == TraderNpcRole.BANKER ? ParticleTypes.WAX_ON : ParticleTypes.HAPPY_VILLAGER;
	}

	@Override
	public boolean cannotDespawn() {
		return true;
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putString("TraderRole", getRole().name());
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		if (nbt.contains("TraderRole")) {
			try {
				setRole(TraderNpcRole.valueOf(nbt.getString("TraderRole")));
			} catch (IllegalArgumentException ignored) {
				setRole(TraderNpcRole.BANKER);
			}
		}
	}
}
