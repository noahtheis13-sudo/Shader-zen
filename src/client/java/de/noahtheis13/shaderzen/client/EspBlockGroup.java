package de.noahtheis13.shaderzen.client;

import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.DaylightDetectorBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DropperBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.TargetBlock;
import net.minecraft.world.level.block.TripWireBlock;
import net.minecraft.world.level.block.TripWireHookBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;

public enum EspBlockGroup {
	ALL,
	ORES,
	CONTAINERS,
	BUILDING,
	NATURAL,
	REDSTONE;

	private static final List<TagKey<Block>> BUILDING_TAGS = List.of(
			BlockTags.PLANKS,
			BlockTags.STONE_BRICKS,
			BlockTags.SLABS,
			BlockTags.STAIRS,
			BlockTags.WALLS,
			BlockTags.FENCES,
			BlockTags.FENCE_GATES,
			BlockTags.DOORS,
			BlockTags.TRAPDOORS,
			BlockTags.WOOL,
			BlockTags.CONCRETE,
			BlockTags.TERRACOTTA,
			BlockTags.GLAZED_TERRACOTTA
	);
	private static final List<TagKey<Block>> NATURAL_TAGS = List.of(
			BlockTags.LOGS,
			BlockTags.LEAVES,
			BlockTags.DIRT,
			BlockTags.SAND,
			BlockTags.GRASS_BLOCKS,
			BlockTags.MOSS_BLOCKS,
			BlockTags.MUD,
			BlockTags.NYLIUM,
			BlockTags.FLOWERS,
			BlockTags.SAPLINGS,
			BlockTags.CROPS,
			BlockTags.CORALS,
			BlockTags.ICE,
			BlockTags.SNOW,
			BlockTags.BASE_STONE_OVERWORLD,
			BlockTags.BASE_STONE_NETHER
	);
	private static final List<TagKey<Block>> REDSTONE_TAGS = List.of(
			BlockTags.BUTTONS,
			BlockTags.PRESSURE_PLATES,
			BlockTags.RAILS
	);

	public String translationKey() {
		return "menu.shaderzen.esp_block_group." + name().toLowerCase(Locale.ROOT);
	}

	public EspBlockGroup next() {
		EspBlockGroup[] groups = values();
		return groups[(ordinal() + 1) % groups.length];
	}

	public boolean matches(
			boolean ore,
			boolean container,
			boolean building,
			boolean natural,
			boolean redstone
	) {
		return switch (this) {
			case ALL -> true;
			case ORES -> ore;
			case CONTAINERS -> container;
			case BUILDING -> building;
			case NATURAL -> natural;
			case REDSTONE -> redstone;
		};
	}

	public boolean matchesType(BlockState state) {
		return this == CONTAINERS || matches(state, null, null);
	}

	public boolean matches(BlockState state, Level level, BlockPos pos) {
		if (this == ALL) {
			return true;
		}
		if (this == CONTAINERS) {
			return matches(false, level.getBlockEntity(pos) instanceof Container, false, false, false);
		}
		return matches(
				this == ORES && isOre(state),
				false,
				this == BUILDING && isBuilding(state),
				this == NATURAL && isNatural(state),
				this == REDSTONE && isRedstone(state)
		);
	}

	private static boolean isOre(BlockState state) {
		return state.typeHolder().is(BlockTags.ORES) || state.getBlock() == Blocks.ANCIENT_DEBRIS;
	}

	private static boolean isBuilding(BlockState state) {
		return state.isSolidRender() || isAny(state, BUILDING_TAGS);
	}

	private static boolean isNatural(BlockState state) {
		return isAny(state, NATURAL_TAGS);
	}

	private static boolean isRedstone(BlockState state) {
		Block block = state.getBlock();
		return isAny(state, REDSTONE_TAGS)
				|| state.isSignalSource()
				|| block instanceof RedstoneLampBlock
				|| block instanceof RepeaterBlock
				|| block instanceof ComparatorBlock
				|| block instanceof LeverBlock
				|| block instanceof ObserverBlock
				|| block instanceof PistonBaseBlock
				|| block instanceof DispenserBlock
				|| block instanceof DropperBlock
				|| block instanceof HopperBlock
				|| block instanceof NoteBlock
				|| block instanceof DaylightDetectorBlock
				|| block instanceof TargetBlock
				|| block instanceof TripWireHookBlock
				|| block instanceof TripWireBlock;
	}

	private static boolean isAny(BlockState state, List<TagKey<Block>> tags) {
		for (TagKey<Block> tag : tags) {
			if (state.typeHolder().is(tag)) {
				return true;
			}
		}
		return false;
	}

	public static EspBlockGroup fromString(String value) {
		if (value != null) {
			for (EspBlockGroup group : values()) {
				if (group.name().equalsIgnoreCase(value.trim())) {
					return group;
				}
			}
		}
		return ALL;
	}
}
