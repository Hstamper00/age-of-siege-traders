package com.stamperl.ageoftraders.world;

import com.stamperl.ageoftraders.TheAgeOfTradersMod;
import com.stamperl.ageoftraders.bank.TraderBankState;
import com.stamperl.ageoftraders.block.ModBlocks;
import com.stamperl.ageoftraders.entity.ModEntities;
import com.stamperl.ageoftraders.entity.TraderNpcEntity;
import com.stamperl.ageoftraders.entity.TraderNpcRole;
import com.stamperl.ageoftraders.progression.GuildProgressState;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.registry.Registries;
import net.minecraft.state.property.Property;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.village.VillagerData;
import net.minecraft.village.VillagerProfession;
import net.minecraft.village.VillagerType;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.passive.VillagerEntity;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

public final class TraderCampBuilder {
	private static final String BANKER_NAME = "Snik Waxgrundle";
	private static final String SHOP_NAME = "Orsik Ironforge";
	private static final String CARAVAN_NAME = "Marrek Highroad";
	private static final Path SOURCE_WORLD = Path.of("C:\\Users\\harry\\Documents\\New project 2\\builds\\Medieval Market Tutorial");
	private static final Path CARAVAN_SOURCE_WORLD = Path.of("C:\\Users\\harry\\Documents\\New project 2\\Caravan\\practise");
	private static final BlockPos SOURCE_CENTER = new BlockPos(251, 70, 222);
	private static final BlockPos SOURCE_MIN = new BlockPos(215, 62, 188);
	private static final BlockPos SOURCE_MAX = new BlockPos(266, 75, 237);
	private static final BlockPos CARAVAN_SOURCE_ANCHOR = new BlockPos(-24, 4, -17);
	private static final BlockPos CARAVAN_SOURCE_MIN = new BlockPos(-96, 3, -96);
	private static final BlockPos CARAVAN_SOURCE_MAX = new BlockPos(64, 32, 64);
	private static final int FEATURE_RADIUS = 96;
	private static final BlockPos WAYSTONE_OFFSET = new BlockPos(0, 0, 0);
	private static final BlockPos WEAPON_OFFSET = new BlockPos(-8, 0, 7);
	private static final BlockPos ARMOR_OFFSET = new BlockPos(-7, 0, -9);
	private static final BlockPos SUPPLIES_OFFSET = new BlockPos(9, 0, -7);
	private static final BlockPos ENCHANTMENT_OFFSET = new BlockPos(8, 0, 8);
	private static final BlockPos SHOP_OFFSET = new BlockPos(0, 1, -2);
	private static final BlockPos BANKER_OFFSET = new BlockPos(0, 1, 2);
	private static final BlockPos FORTIFICATION_OFFSET = new BlockPos(-10, 0, 0);
	private static final BlockPos CARAVAN_OFFSET = new BlockPos(0, 1, 16);

	private TraderCampBuilder() {
	}

	public static void build(ServerWorld world, BlockPos center) {
		if (Files.exists(SOURCE_WORLD.resolve("region"))) {
			try {
				pasteSourceMarket(world, center);
				drainMarketWater(world, center);
				placeTraderBlocks(world, center);
				return;
			} catch (Exception exception) {
				TheAgeOfTradersMod.LOGGER.error("Failed to build trader camp from source market", exception);
			}
		}
		buildFallback(world, center);
	}

	public static void spawnRareCaravan(ServerWorld world, BlockPos center) {
		clearNearbyFeatures(world, center);
		BlockPos marker = resolveCaravanMarker(world, center);
		placeRareCaravan(world, center, marker);
		spawnNpc(world, marker, TraderNpcRole.CARAVAN, CARAVAN_NAME, center);
	}

	private static void pasteSourceMarket(ServerWorld world, BlockPos targetCenter) throws Exception {
		WorldAccess access = new WorldAccess(SOURCE_WORLD.resolve("region"));
		BlockPos offset = targetCenter.subtract(SOURCE_CENTER);

		for (int x = SOURCE_MIN.getX(); x <= SOURCE_MAX.getX(); x++) {
			for (int z = SOURCE_MIN.getZ(); z <= SOURCE_MAX.getZ(); z++) {
				for (int y = SOURCE_MIN.getY(); y <= SOURCE_MAX.getY(); y++) {
					BlockState state = access.getBlockState(x, y, z);
					if (state == null || state.isAir()) {
						continue;
					}
					BlockPos target = new BlockPos(x, y, z).add(offset);
					world.setBlockState(target, state, Block.NOTIFY_LISTENERS);
				}
			}
		}
	}

	private static void drainMarketWater(ServerWorld world, BlockPos targetCenter) {
		BlockPos offset = targetCenter.subtract(SOURCE_CENTER);
		BlockPos min = SOURCE_MIN.add(offset);
		BlockPos max = SOURCE_MAX.add(offset);

		for (BlockPos pos : BlockPos.iterate(min, max)) {
			BlockState state = world.getBlockState(pos);
			if (!state.getFluidState().isEmpty()) {
				BlockState replacement = pos.getY() <= targetCenter.getY()
					? Blocks.MOSSY_STONE_BRICKS.getDefaultState()
					: Blocks.AIR.getDefaultState();
				world.setBlockState(pos, replacement, Block.NOTIFY_LISTENERS);
			}
		}
	}

	private static void placeTraderBlocks(ServerWorld world, BlockPos center) {
		BlockPos bankerPos = center.add(BANKER_OFFSET);
		BlockPos shopPos = center.add(SHOP_OFFSET);
		clearNearbyFeatures(world, center);
		placeFeatureBlock(world, center.add(WAYSTONE_OFFSET), ModBlocks.WAYSTONE.getDefaultState());
		placeFeatureBlock(world, center.add(WEAPON_OFFSET), ModBlocks.WEAPON_TRADER.getDefaultState());
		placeFeatureBlock(world, center.add(ARMOR_OFFSET), ModBlocks.ARMOR_TRADER.getDefaultState());
		placeFeatureBlock(world, center.add(SUPPLIES_OFFSET), ModBlocks.SUPPLIES_TRADER.getDefaultState());
		placeFeatureBlock(world, center.add(ENCHANTMENT_OFFSET), ModBlocks.ENCHANTMENT_TRADER.getDefaultState());
		placeFeatureBlock(world, center.add(FORTIFICATION_OFFSET), ModBlocks.FORTIFICATION_TRADER.getDefaultState());
		boolean rareCaravanReady = applyCampProgression(world, center);
		spawnNpc(world, bankerPos, TraderNpcRole.BANKER, BANKER_NAME, shopPos);
		spawnNpc(world, shopPos, TraderNpcRole.SHOP, SHOP_NAME, center);
		if (rareCaravanReady) {
			BlockPos marker = resolveCaravanMarker(world, center);
			placeRareCaravan(world, center, marker);
			spawnNpc(world, marker, TraderNpcRole.CARAVAN, CARAVAN_NAME, center);
		}
	}

	private static void buildFallback(ServerWorld world, BlockPos center) {
		for (int x = -8; x <= 8; x++) {
			for (int z = -8; z <= 8; z++) {
				world.setBlockState(center.add(x, -1, z), Blocks.COARSE_DIRT.getDefaultState(), Block.NOTIFY_LISTENERS);
			}
		}
		placeTraderBlocks(world, center);
	}

	private static void clearNearbyFeatures(ServerWorld world, BlockPos center) {
		world.getEntitiesByClass(TraderNpcEntity.class, new Box(center).expand(FEATURE_RADIUS), entity -> true)
			.forEach(TraderNpcEntity::discard);
		world.getEntitiesByClass(VillagerEntity.class, new Box(center).expand(FEATURE_RADIUS), villager ->
			villager.hasCustomName()
				&& (BANKER_NAME.equals(villager.getName().getString())
				|| SHOP_NAME.equals(villager.getName().getString())
				|| CARAVAN_NAME.equals(villager.getName().getString())))
			.forEach(VillagerEntity::discard);

		for (BlockPos pos : BlockPos.iterate(center.add(-FEATURE_RADIUS, -8, -FEATURE_RADIUS), center.add(FEATURE_RADIUS, 8, FEATURE_RADIUS))) {
			BlockState state = world.getBlockState(pos);
			if (isTraderFeature(state)) {
				world.removeBlockEntity(pos);
				world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
			}
		}
	}

	private static void spawnNpc(ServerWorld world, BlockPos pos, TraderNpcRole role, String name, BlockPos lookTarget) {
		try {
			TraderNpcEntity npc = ModEntities.TRADER_NPC.create(world);
			if (npc == null) {
				throw new IllegalStateException("Could not create trader NPC entity");
			}
			clearNpcSpace(world, pos);
			float yaw = yawTowards(pos, lookTarget);
			npc.refreshPositionAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
			npc.setRole(role);
			npc.setCustomName(Text.literal(name));
			npc.setCustomNameVisible(true);
			npc.setAiDisabled(true);
			npc.setPersistent();
			npc.setInvulnerable(true);
			npc.setSilent(true);
			if (!world.spawnEntity(npc)) {
				throw new IllegalStateException("World rejected trader NPC spawn for " + name);
			}
		} catch (Exception exception) {
			TheAgeOfTradersMod.LOGGER.error("Failed to spawn trader NPC {}", name, exception);
			spawnFallbackVillager(world, pos, name, lookTarget);
		}
	}

	private static void spawnFallbackVillager(ServerWorld world, BlockPos pos, String name, BlockPos lookTarget) {
		VillagerEntity villager = EntityType.VILLAGER.create(world);
		if (villager == null) {
			return;
		}
		clearNpcSpace(world, pos);
		float yaw = yawTowards(pos, lookTarget);
		villager.refreshPositionAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
		villager.setVillagerData(new VillagerData(VillagerType.PLAINS, VillagerProfession.NONE, 1));
		villager.setCustomName(Text.literal(name));
		villager.setCustomNameVisible(true);
		villager.setAiDisabled(true);
		villager.setPersistent();
		villager.setInvulnerable(true);
		villager.setSilent(true);
		world.spawnEntity(villager);
	}

	private static void placeFeatureBlock(ServerWorld world, BlockPos pos, BlockState state) {
		clearStandingSpace(world, pos);
		world.setBlockState(pos, state, Block.NOTIFY_LISTENERS);
	}

	private static boolean isTraderFeature(BlockState state) {
		Block block = state.getBlock();
		return block == ModBlocks.BANK
			|| block == ModBlocks.WAYSTONE
			|| block == ModBlocks.WEAPON_TRADER
			|| block == ModBlocks.ARMOR_TRADER
			|| block == ModBlocks.SUPPLIES_TRADER
			|| block == ModBlocks.ENCHANTMENT_TRADER
			|| block == ModBlocks.FORTIFICATION_TRADER;
	}

	private static boolean applyCampProgression(ServerWorld world, BlockPos center) {
		long bankBalance = TraderBankState.get(world.getServer()).getBalance();
		GuildProgressState progress = GuildProgressState.get(world.getServer());
		int tier = currentCampTier(bankBalance, progress);

		upgradeCenterDais(world, center, tier);
		if (tier >= 1) {
			addStorehouseDetails(world, center);
		}
		if (tier >= 2) {
			addQuartermasterDetails(world, center);
		}
		if (tier >= 3) {
			addWarChestDetails(world, center);
		}
		if (tier >= 4) {
			placeRareCaravan(world, center, resolveCaravanMarker(world, center));
		}
		return tier >= 4;
	}

	private static int currentCampTier(long bankBalance, GuildProgressState progress) {
		if (progress.isRareCaravanUnlocked(bankBalance)) {
			return 4;
		}
		if (bankBalance >= 150 && progress.getReputation() >= 25) {
			return 3;
		}
		if (bankBalance >= 75 && progress.getReputation() >= 10) {
			return 2;
		}
		if (bankBalance >= 25) {
			return 1;
		}
		return 0;
	}

	private static void upgradeCenterDais(ServerWorld world, BlockPos center, int tier) {
		BlockState ring = tier >= 3 ? Blocks.POLISHED_ANDESITE.getDefaultState() : Blocks.MOSSY_STONE_BRICKS.getDefaultState();
		BlockState corner = tier >= 2 ? Blocks.CHISELED_STONE_BRICKS.getDefaultState() : Blocks.STONE_BRICKS.getDefaultState();
		for (int x = -1; x <= 1; x++) {
			for (int z = -1; z <= 1; z++) {
				BlockPos pos = center.add(x, 0, z);
				if (x == 0 && z == 0) {
					continue;
				}
				world.setBlockState(pos, (Math.abs(x) + Math.abs(z) == 2) ? corner : ring, Block.NOTIFY_LISTENERS);
			}
		}
	}

	private static void addStorehouseDetails(ServerWorld world, BlockPos center) {
		placeDecorBlock(world, center.add(-11, 0, 7), Blocks.BARREL.getDefaultState());
		placeDecorBlock(world, center.add(-11, 1, 7), Blocks.BARREL.getDefaultState());
		placeDecorBlock(world, center.add(11, 0, -7), Blocks.BARREL.getDefaultState());
		placeDecorBlock(world, center.add(11, 0, -6), Blocks.HAY_BLOCK.getDefaultState());
		placeDecorBlock(world, center.add(9, 0, -10), Blocks.OAK_LOG.getDefaultState());
		placeDecorBlock(world, center.add(10, 0, -10), Blocks.SPRUCE_LOG.getDefaultState());
		placeDecorBlock(world, center.add(11, 0, -10), Blocks.CHEST.getDefaultState());
		placeDecorBlock(world, center.add(-9, 0, 10), Blocks.BOOKSHELF.getDefaultState());
		placeDecorBlock(world, center.add(-8, 0, 10), Blocks.BOOKSHELF.getDefaultState());
		placeDecorBlock(world, center.add(-10, 0, 10), Blocks.CANDLE.getDefaultState());
	}

	private static void addQuartermasterDetails(ServerWorld world, BlockPos center) {
		placeDecorBlock(world, center.add(-10, 0, -9), Blocks.SMITHING_TABLE.getDefaultState());
		placeDecorBlock(world, center.add(-9, 0, -9), Blocks.ANVIL.getDefaultState());
		placeDecorBlock(world, center.add(-8, 0, -9), Blocks.GRINDSTONE.getDefaultState());
		placeDecorBlock(world, center.add(10, 0, 9), Blocks.LECTERN.getDefaultState());
		placeDecorBlock(world, center.add(11, 0, 9), Blocks.ENCHANTING_TABLE.getDefaultState());
		placeDecorBlock(world, center.add(9, 0, 9), Blocks.BOOKSHELF.getDefaultState());
		placeDecorBlock(world, center.add(0, 0, -5), Blocks.LANTERN.getDefaultState());
		placeDecorBlock(world, center.add(0, 0, 5), Blocks.LANTERN.getDefaultState());
	}

	private static void addWarChestDetails(ServerWorld world, BlockPos center) {
		placeDecorBlock(world, center.add(-3, 0, -12), litCampfire());
		placeDecorBlock(world, center.add(3, 0, -12), litCampfire());
		placeDecorBlock(world, center.add(-3, 0, 12), litCampfire());
		placeDecorBlock(world, center.add(3, 0, 12), litCampfire());
		placeDecorBlock(world, center.add(-12, 0, 0), Blocks.IRON_BARS.getDefaultState());
		placeDecorBlock(world, center.add(12, 0, 0), Blocks.IRON_BARS.getDefaultState());
		placeDecorBlock(world, center.add(-12, 1, 0), Blocks.CHAIN.getDefaultState());
		placeDecorBlock(world, center.add(12, 1, 0), Blocks.CHAIN.getDefaultState());
		placeDecorBlock(world, center.add(-5, 0, 0), Blocks.IRON_BLOCK.getDefaultState());
		placeDecorBlock(world, center.add(5, 0, 0), Blocks.IRON_BLOCK.getDefaultState());
	}

	private static void addRareCaravanPavilion(ServerWorld world, BlockPos center) {
		BlockPos pavilion = center.add(0, 0, 14);
		for (int x = -2; x <= 2; x++) {
			for (int z = -1; z <= 1; z++) {
				placeDecorBlock(world, pavilion.add(x, 0, z), Blocks.SMOOTH_SANDSTONE.getDefaultState());
			}
		}
		for (BlockPos pole : List.of(
			pavilion.add(-2, 1, -1),
			pavilion.add(2, 1, -1),
			pavilion.add(-2, 1, 1),
			pavilion.add(2, 1, 1)
		)) {
			placeDecorBlock(world, pole, Blocks.DARK_OAK_FENCE.getDefaultState());
			placeDecorBlock(world, pole.up(), Blocks.RED_WOOL.getDefaultState());
		}
		for (int x = -1; x <= 1; x++) {
			for (int z = -1; z <= 1; z++) {
				placeDecorBlock(world, pavilion.add(x, 2, z), Blocks.RED_WOOL.getDefaultState());
			}
		}
		placeDecorBlock(world, pavilion.add(0, 0, 0), Blocks.ENDER_CHEST.getDefaultState());
		placeDecorBlock(world, pavilion.add(-1, 0, 0), Blocks.CHEST.getDefaultState());
		placeDecorBlock(world, pavilion.add(1, 0, 0), Blocks.CHEST.getDefaultState());
		placeDecorBlock(world, pavilion.add(0, 0, -1), Blocks.GOLD_BLOCK.getDefaultState());
		placeDecorBlock(world, pavilion.add(0, 0, 1), Blocks.LANTERN.getDefaultState());
	}

	private static void placeRareCaravan(ServerWorld world, BlockPos center, BlockPos marker) {
		if (Files.exists(CARAVAN_SOURCE_WORLD.resolve("region"))) {
			try {
				pasteCaravanDesign(world, marker);
				return;
			} catch (Exception exception) {
				TheAgeOfTradersMod.LOGGER.error("Failed to paste caravan source design", exception);
			}
		}
		addRareCaravanPavilion(world, center);
	}

	private static void pasteCaravanDesign(ServerWorld world, BlockPos targetMarker) throws Exception {
		ModernWorldAccess access = new ModernWorldAccess(CARAVAN_SOURCE_WORLD.resolve("region"));
		BlockPos offset = targetMarker.subtract(CARAVAN_SOURCE_ANCHOR);
		for (int x = CARAVAN_SOURCE_MIN.getX(); x <= CARAVAN_SOURCE_MAX.getX(); x++) {
			for (int z = CARAVAN_SOURCE_MIN.getZ(); z <= CARAVAN_SOURCE_MAX.getZ(); z++) {
				for (int y = CARAVAN_SOURCE_MIN.getY(); y <= CARAVAN_SOURCE_MAX.getY(); y++) {
					BlockState state = access.getBlockState(x, y, z);
					if (state == null || state.isAir() || shouldSkipCaravanState(state)) {
						continue;
					}
					world.setBlockState(new BlockPos(x, y, z).add(offset), state, Block.NOTIFY_LISTENERS);
				}
			}
		}
	}

	private static boolean shouldSkipCaravanState(BlockState state) {
		Block block = state.getBlock();
		return block == Blocks.GRASS_BLOCK
			|| block == Blocks.DIRT
			|| block == Blocks.STONE
			|| block == Blocks.BEDROCK
			|| block == Blocks.TALL_GRASS
			|| block == Blocks.GRASS
			|| block == Blocks.WATER;
	}

	private static BlockState litCampfire() {
		return Blocks.CAMPFIRE.getDefaultState().with(CampfireBlock.LIT, true);
	}

	private static void placeDecorBlock(ServerWorld world, BlockPos pos, BlockState state) {
		BlockState existing = world.getBlockState(pos);
		if (existing.isAir() || existing.getBlock() == Blocks.GRASS || existing.getBlock() == Blocks.TALL_GRASS || existing.getBlock() == Blocks.WATER) {
			world.setBlockState(pos, state, Block.NOTIFY_LISTENERS);
		}
	}

	private static BlockPos resolveCaravanMarker(ServerWorld world, BlockPos center) {
		return world.getEntitiesByClass(ArmorStandEntity.class, new Box(center).expand(FEATURE_RADIUS), stand -> true).stream()
			.min((left, right) -> Double.compare(
				left.squaredDistanceTo(center.getX(), center.getY(), center.getZ()),
				right.squaredDistanceTo(center.getX(), center.getY(), center.getZ())
			))
			.map(ArmorStandEntity::getBlockPos)
			.orElse(center.add(CARAVAN_OFFSET));
	}

	private static final class ModernWorldAccess {
		private final Path regionDir;
		private final Map<Long, ModernChunkData> cache = new HashMap<>();

		private ModernWorldAccess(Path regionDir) {
			this.regionDir = regionDir;
		}

		private BlockState getBlockState(int x, int y, int z) throws Exception {
			int chunkX = Math.floorDiv(x, 16);
			int chunkZ = Math.floorDiv(z, 16);
			ModernChunkData chunk = loadChunk(chunkX, chunkZ);
			if (chunk == null) {
				return Blocks.AIR.getDefaultState();
			}
			return chunk.getBlockState(Math.floorMod(x, 16), y, Math.floorMod(z, 16));
		}

		private ModernChunkData loadChunk(int chunkX, int chunkZ) throws Exception {
			long key = (((long) chunkX) << 32) ^ (chunkZ & 0xffffffffL);
			if (cache.containsKey(key)) {
				return cache.get(key);
			}
			Path regionFile = regionDir.resolve("r." + Math.floorDiv(chunkX, 32) + "." + Math.floorDiv(chunkZ, 32) + ".mca");
			if (!Files.exists(regionFile)) {
				cache.put(key, null);
				return null;
			}
			byte[] bytes = Files.readAllBytes(regionFile);
			int localX = Math.floorMod(chunkX, 32);
			int localZ = Math.floorMod(chunkZ, 32);
			int headerIndex = 4 * (localX + localZ * 32);
			int offset = ((bytes[headerIndex] & 0xff) << 16) | ((bytes[headerIndex + 1] & 0xff) << 8) | (bytes[headerIndex + 2] & 0xff);
			int sectors = bytes[headerIndex + 3] & 0xff;
			if (offset == 0 || sectors == 0) {
				cache.put(key, null);
				return null;
			}
			int start = offset * 4096;
			int length = ByteBuffer.wrap(bytes, start, 4).order(ByteOrder.BIG_ENDIAN).getInt();
			int compression = bytes[start + 4] & 0xff;
			byte[] payload = new byte[length - 1];
			System.arraycopy(bytes, start + 5, payload, 0, payload.length);
			InputStream raw = switch (compression) {
				case 1 -> new GZIPInputStream(new ByteArrayInputStream(payload));
				case 2 -> new InflaterInputStream(new ByteArrayInputStream(payload));
				case 3 -> new ByteArrayInputStream(payload);
				default -> throw new IOException("Unsupported chunk compression " + compression);
			};
			try (DataInputStream data = new DataInputStream(raw)) {
				net.minecraft.nbt.NbtCompound root = net.minecraft.nbt.NbtIo.read(data);
				net.minecraft.nbt.NbtCompound level = root.contains("Level", net.minecraft.nbt.NbtElement.COMPOUND_TYPE) ? root.getCompound("Level") : root;
				ModernChunkData chunk = ModernChunkData.fromNbt(level);
				cache.put(key, chunk);
				return chunk;
			}
		}
	}

	private static final class ModernChunkData {
		private final List<ModernSection> sections;

		private ModernChunkData(List<ModernSection> sections) {
			this.sections = sections;
		}

		private static ModernChunkData fromNbt(net.minecraft.nbt.NbtCompound chunk) {
			net.minecraft.nbt.NbtList sectionsList = chunk.getList("sections", net.minecraft.nbt.NbtElement.COMPOUND_TYPE);
			if (sectionsList.isEmpty()) {
				sectionsList = chunk.getList("Sections", net.minecraft.nbt.NbtElement.COMPOUND_TYPE);
			}
			List<ModernSection> sections = new ArrayList<>();
			for (int i = 0; i < sectionsList.size(); i++) {
				net.minecraft.nbt.NbtCompound section = sectionsList.getCompound(i);
				if (!section.contains("Y", net.minecraft.nbt.NbtElement.NUMBER_TYPE)) {
					continue;
				}
				if (!section.contains("block_states", net.minecraft.nbt.NbtElement.COMPOUND_TYPE)) {
					continue;
				}
				sections.add(ModernSection.fromNbt(section));
			}
			return new ModernChunkData(sections);
		}

		private BlockState getBlockState(int localX, int y, int localZ) {
			int sectionY = Math.floorDiv(y, 16);
			for (ModernSection section : sections) {
				if (section.y == sectionY) {
					return section.getBlockState(localX, Math.floorMod(y, 16), localZ);
				}
			}
			return Blocks.AIR.getDefaultState();
		}
	}

	private static final class ModernSection {
		private final int y;
		private final List<BlockState> palette;
		private final long[] data;
		private final int bitsPerBlock;

		private ModernSection(int y, List<BlockState> palette, long[] data, int bitsPerBlock) {
			this.y = y;
			this.palette = palette;
			this.data = data;
			this.bitsPerBlock = bitsPerBlock;
		}

		private static ModernSection fromNbt(net.minecraft.nbt.NbtCompound section) {
			int y = section.getByte("Y");
			net.minecraft.nbt.NbtCompound blockStates = section.getCompound("block_states");
			net.minecraft.nbt.NbtList paletteList = blockStates.getList("palette", net.minecraft.nbt.NbtElement.COMPOUND_TYPE);
			List<BlockState> palette = new ArrayList<>(paletteList.size());
			for (int i = 0; i < paletteList.size(); i++) {
				palette.add(readPaletteState(paletteList.getCompound(i)));
			}
			long[] data = blockStates.contains("data", net.minecraft.nbt.NbtElement.LONG_ARRAY_TYPE)
				? blockStates.getLongArray("data")
				: new long[0];
			int bits = Math.max(4, 32 - Integer.numberOfLeadingZeros(Math.max(1, palette.size() - 1)));
			return new ModernSection(y, palette, data, bits);
		}

		private BlockState getBlockState(int x, int y, int z) {
			int index = (y * 16 + z) * 16 + x;
			if (palette.isEmpty()) {
				return Blocks.AIR.getDefaultState();
			}
			if (palette.size() == 1 || data.length == 0) {
				return palette.get(0);
			}
			long packedIndex = (long) index * bitsPerBlock;
			int startLong = (int) (packedIndex >>> 6);
			int startOffset = (int) (packedIndex & 63L);
			long value = data[startLong] >>> startOffset;
			int endBits = startOffset + bitsPerBlock;
			if (endBits > 64 && startLong + 1 < data.length) {
				value |= data[startLong + 1] << (64 - startOffset);
			}
			int paletteIndex = (int) (value & ((1L << bitsPerBlock) - 1L));
			if (paletteIndex < 0 || paletteIndex >= palette.size()) {
				return Blocks.AIR.getDefaultState();
			}
			return palette.get(paletteIndex);
		}

		private static BlockState readPaletteState(net.minecraft.nbt.NbtCompound paletteEntry) {
			Identifier id = new Identifier(paletteEntry.getString("Name"));
			Block block = Registries.BLOCK.get(id);
			BlockState state = block.getDefaultState();
			if (paletteEntry.contains("Properties", net.minecraft.nbt.NbtElement.COMPOUND_TYPE)) {
				net.minecraft.nbt.NbtCompound properties = paletteEntry.getCompound("Properties");
				for (String key : properties.getKeys()) {
					state = withProperty(state, key, properties.getString(key));
				}
			}
			return state;
		}

		private static <T extends Comparable<T>> BlockState withProperty(BlockState state, String key, String value) {
			Property<?> property = state.getBlock().getStateManager().getProperty(key);
			if (property == null) {
				return state;
			}
			return setParsedProperty(state, property, value);
		}

		@SuppressWarnings({"unchecked", "rawtypes"})
		private static <T extends Comparable<T>> BlockState setParsedProperty(BlockState state, Property property, String value) {
			return (BlockState) property.parse(value).map(parsed -> state.with(property, (Comparable) parsed)).orElse(state);
		}
	}

	private static void clearStandingSpace(ServerWorld world, BlockPos pos) {
		world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
		world.setBlockState(pos.up(), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
	}

	private static void clearNpcSpace(ServerWorld world, BlockPos pos) {
		world.setBlockState(pos.up(), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
		world.setBlockState(pos.up(2), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
	}

	private static float yawTowards(BlockPos from, BlockPos to) {
		double dx = to.getX() + 0.5D - (from.getX() + 0.5D);
		double dz = to.getZ() + 0.5D - (from.getZ() + 0.5D);
		return (float) (MathHelper.wrapDegrees((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0D)));
	}

	private static final class WorldAccess {
		private final Path regionDir;
		private final Map<Long, ChunkData> cache = new HashMap<>();

		private WorldAccess(Path regionDir) {
			this.regionDir = regionDir;
		}

		private BlockState getBlockState(int x, int y, int z) throws Exception {
			if (y < 0 || y > 255) {
				return Blocks.AIR.getDefaultState();
			}
			int chunkX = Math.floorDiv(x, 16);
			int chunkZ = Math.floorDiv(z, 16);
			ChunkData chunk = loadChunk(chunkX, chunkZ);
			if (chunk == null) {
				return Blocks.AIR.getDefaultState();
			}
			return chunk.getBlockState(Math.floorMod(x, 16), y, Math.floorMod(z, 16));
		}

		private ChunkData loadChunk(int chunkX, int chunkZ) throws Exception {
			long key = (((long) chunkX) << 32) ^ (chunkZ & 0xffffffffL);
			if (cache.containsKey(key)) {
				return cache.get(key);
			}
			Path regionFile = regionDir.resolve("r." + Math.floorDiv(chunkX, 32) + "." + Math.floorDiv(chunkZ, 32) + ".mca");
			if (!Files.exists(regionFile)) {
				cache.put(key, null);
				return null;
			}

			byte[] bytes = Files.readAllBytes(regionFile);
			int localX = Math.floorMod(chunkX, 32);
			int localZ = Math.floorMod(chunkZ, 32);
			int headerIndex = 4 * (localX + localZ * 32);
			int offset = ((bytes[headerIndex] & 0xff) << 16) | ((bytes[headerIndex + 1] & 0xff) << 8) | (bytes[headerIndex + 2] & 0xff);
			int sectors = bytes[headerIndex + 3] & 0xff;
			if (offset == 0 || sectors == 0) {
				cache.put(key, null);
				return null;
			}

			int start = offset * 4096;
			int length = ByteBuffer.wrap(bytes, start, 4).order(ByteOrder.BIG_ENDIAN).getInt();
			int compression = bytes[start + 4] & 0xff;
			byte[] payload = new byte[length - 1];
			System.arraycopy(bytes, start + 5, payload, 0, payload.length);
			InputStream raw = switch (compression) {
				case 1 -> new GZIPInputStream(new ByteArrayInputStream(payload));
				case 2 -> new InflaterInputStream(new ByteArrayInputStream(payload));
				case 3 -> new ByteArrayInputStream(payload);
				default -> throw new IOException("Unsupported chunk compression " + compression);
			};

			try (DataInputStream data = new DataInputStream(raw)) {
				NbtTag root = NbtIo.readNamed(data);
				ChunkData chunk = ChunkData.fromNbt((NbtCompound) root.value());
				cache.put(key, chunk);
				return chunk;
			}
		}
	}

	private static final class ChunkData {
		private final List<Section> sections;

		private ChunkData(List<Section> sections) {
			this.sections = sections;
		}

		private static ChunkData fromNbt(NbtCompound root) {
			NbtCompound level = root.get("Level") instanceof NbtCompound compound ? compound : root;
			NbtList sectionsList = (NbtList) level.get("Sections");
			List<Section> sections = new ArrayList<>();
			if (sectionsList != null) {
				for (Object value : sectionsList.values) {
					NbtCompound section = (NbtCompound) value;
					if (!(section.get("Y") instanceof Number yNumber)) {
						continue;
					}
					byte[] blocks = section.get("Blocks") instanceof byte[] arr ? arr : null;
					byte[] data = section.get("Data") instanceof byte[] arr ? arr : null;
					if (blocks != null && data != null) {
						sections.add(new Section(yNumber.intValue(), blocks, data));
					}
				}
			}
			return new ChunkData(sections);
		}

		private BlockState getBlockState(int localX, int y, int localZ) {
			int sectionY = Math.floorDiv(y, 16);
			for (Section section : sections) {
				if (section.y == sectionY) {
					return section.getBlockState(localX, Math.floorMod(y, 16), localZ);
				}
			}
			return Blocks.AIR.getDefaultState();
		}
	}

	private static final class Section {
		private final int y;
		private final byte[] blocks;
		private final byte[] data;

		private Section(int y, byte[] blocks, byte[] data) {
			this.y = y;
			this.blocks = blocks;
			this.data = data;
		}

		private BlockState getBlockState(int x, int y, int z) {
			int index = (y * 16 + z) * 16 + x;
			int id = blocks[index] & 0xff;
			int meta = readNibble(data, index);
			return LegacyStateMapper.map(id, meta);
		}

		private static int readNibble(byte[] data, int index) {
			int value = data[index >> 1] & 0xff;
			return (index & 1) == 0 ? (value & 0x0f) : ((value >> 4) & 0x0f);
		}
	}

	private static final class LegacyStateMapper {
		private static BlockState map(int id, int meta) {
			return switch (id) {
				case 0 -> Blocks.AIR.getDefaultState();
				case 1 -> meta == 1 || meta == 3 || meta == 5 ? Blocks.STONE_BRICKS.getDefaultState() : Blocks.STONE.getDefaultState();
				case 2 -> Blocks.GRASS_BLOCK.getDefaultState();
				case 3 -> Blocks.DIRT.getDefaultState();
				case 4 -> Blocks.COBBLESTONE.getDefaultState();
				case 5 -> plank(meta).getDefaultState();
				case 9 -> Blocks.WATER.getDefaultState();
				case 12 -> Blocks.SAND.getDefaultState();
				case 13 -> Blocks.GRAVEL.getDefaultState();
				case 15 -> Blocks.IRON_ORE.getDefaultState();
				case 16 -> Blocks.COAL_ORE.getDefaultState();
				case 17 -> log(meta).getDefaultState();
				case 20 -> Blocks.GLASS.getDefaultState();
				case 24 -> Blocks.SANDSTONE.getDefaultState();
				case 31 -> Blocks.GRASS.getDefaultState();
				case 38 -> Blocks.DANDELION.getDefaultState();
				case 43, 44 -> Blocks.SMOOTH_STONE_SLAB.getDefaultState();
				case 45 -> Blocks.BRICKS.getDefaultState();
				case 47 -> Blocks.BOOKSHELF.getDefaultState();
				case 48 -> Blocks.MOSSY_COBBLESTONE.getDefaultState();
				case 50 -> Blocks.TORCH.getDefaultState();
				case 53 -> Blocks.OAK_STAIRS.getDefaultState();
				case 54 -> Blocks.CHEST.getDefaultState();
				case 58 -> Blocks.CRAFTING_TABLE.getDefaultState();
				case 61, 62 -> Blocks.FURNACE.getDefaultState();
				case 64 -> Blocks.OAK_DOOR.getDefaultState();
				case 65 -> Blocks.LADDER.getDefaultState();
				case 67 -> Blocks.COBBLESTONE_STAIRS.getDefaultState();
				case 82 -> Blocks.CLAY.getDefaultState();
				case 85 -> Blocks.OAK_FENCE.getDefaultState();
				case 89 -> Blocks.GLOWSTONE.getDefaultState();
				case 92 -> Blocks.CAKE.getDefaultState();
				case 96 -> Blocks.OAK_TRAPDOOR.getDefaultState();
				case 98 -> switch (meta) {
					case 1 -> Blocks.MOSSY_STONE_BRICKS.getDefaultState();
					case 2 -> Blocks.CRACKED_STONE_BRICKS.getDefaultState();
					case 3 -> Blocks.CHISELED_STONE_BRICKS.getDefaultState();
					default -> Blocks.STONE_BRICKS.getDefaultState();
				};
				case 102 -> Blocks.GLASS_PANE.getDefaultState();
				case 109 -> Blocks.STONE_BRICK_STAIRS.getDefaultState();
				case 125 -> plank(meta).getDefaultState();
				case 126 -> slab(meta).getDefaultState();
				case 134 -> Blocks.SPRUCE_STAIRS.getDefaultState();
				case 135 -> Blocks.BIRCH_STAIRS.getDefaultState();
				case 136 -> Blocks.JUNGLE_STAIRS.getDefaultState();
				case 139 -> Blocks.COBBLESTONE_WALL.getDefaultState();
				case 140 -> Blocks.FLOWER_POT.getDefaultState();
				case 145 -> Blocks.ANVIL.getDefaultState();
				case 154 -> Blocks.HOPPER.getDefaultState();
				case 156 -> Blocks.QUARTZ_STAIRS.getDefaultState();
				case 162 -> meta == 1 ? Blocks.DARK_OAK_LOG.getDefaultState() : Blocks.ACACIA_LOG.getDefaultState();
				case 170 -> Blocks.HAY_BLOCK.getDefaultState();
				case 171 -> Blocks.WHITE_CARPET.getDefaultState();
				case 175 -> Blocks.SUNFLOWER.getDefaultState();
				case 183 -> Blocks.SPRUCE_FENCE_GATE.getDefaultState();
				case 188 -> Blocks.SPRUCE_FENCE.getDefaultState();
				default -> Blocks.AIR.getDefaultState();
			};
		}

		private static Block plank(int meta) {
			return switch (meta & 7) {
				case 1 -> Blocks.SPRUCE_PLANKS;
				case 2 -> Blocks.BIRCH_PLANKS;
				case 3 -> Blocks.JUNGLE_PLANKS;
				case 4 -> Blocks.ACACIA_PLANKS;
				case 5 -> Blocks.DARK_OAK_PLANKS;
				default -> Blocks.OAK_PLANKS;
			};
		}

		private static Block slab(int meta) {
			return switch (meta & 7) {
				case 1 -> Blocks.SPRUCE_SLAB;
				case 2 -> Blocks.BIRCH_SLAB;
				case 3 -> Blocks.JUNGLE_SLAB;
				case 4 -> Blocks.ACACIA_SLAB;
				case 5 -> Blocks.DARK_OAK_SLAB;
				default -> Blocks.OAK_SLAB;
			};
		}

		private static Block log(int meta) {
			return switch (meta & 3) {
				case 1 -> Blocks.SPRUCE_LOG;
				case 2 -> Blocks.BIRCH_LOG;
				case 3 -> Blocks.JUNGLE_LOG;
				default -> Blocks.OAK_LOG;
			};
		}
	}

	private record NbtTag(byte type, Object value) {
	}

	private static final class NbtCompound extends HashMap<String, Object> {
	}

	private static final class NbtList {
		private final byte type;
		private final List<Object> values;

		private NbtList(byte type, List<Object> values) {
			this.type = type;
			this.values = values;
		}
	}

	private static final class NbtIo {
		private static NbtTag readNamed(DataInputStream input) throws IOException {
			byte type = input.readByte();
			readUtf(input);
			return new NbtTag(type, readPayload(input, type));
		}

		private static Object readPayload(DataInputStream input, byte type) throws IOException {
			return switch (type) {
				case 1 -> input.readByte();
				case 2 -> input.readShort();
				case 3 -> input.readInt();
				case 4 -> input.readLong();
				case 5 -> input.readFloat();
				case 6 -> input.readDouble();
				case 7 -> {
					int length = input.readInt();
					yield input.readNBytes(length);
				}
				case 8 -> readUtf(input);
				case 9 -> readList(input);
				case 10 -> readCompound(input);
				case 11 -> {
					int length = input.readInt();
					int[] value = new int[length];
					for (int i = 0; i < length; i++) {
						value[i] = input.readInt();
					}
					yield value;
				}
				case 12 -> {
					int length = input.readInt();
					long[] value = new long[length];
					for (int i = 0; i < length; i++) {
						value[i] = input.readLong();
					}
					yield value;
				}
				default -> throw new IOException("Unsupported tag " + type);
			};
		}

		private static NbtCompound readCompound(DataInputStream input) throws IOException {
			NbtCompound compound = new NbtCompound();
			while (true) {
				byte type = input.readByte();
				if (type == 0) {
					return compound;
				}
				String name = readUtf(input);
				compound.put(name, readPayload(input, type));
			}
		}

		private static NbtList readList(DataInputStream input) throws IOException {
			byte childType = input.readByte();
			int size = input.readInt();
			List<Object> values = new ArrayList<>(size);
			for (int i = 0; i < size; i++) {
				values.add(readPayload(input, childType));
			}
			return new NbtList(childType, values);
		}

		private static String readUtf(DataInputStream input) throws IOException {
			int length = input.readUnsignedShort();
			byte[] bytes = input.readNBytes(length);
			return new String(bytes, StandardCharsets.UTF_8);
		}
	}
}
