package de.noahtheis13.shaderzen.client.xray;

import java.util.Collection;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;

public final class XrayState {
	private static volatile boolean enabled;
	private static volatile Set<String> visibleBlockIds = Set.of();

	private XrayState() {
	}

	public static void configure(boolean enabled, Collection<String> blockIds) {
		visibleBlockIds = Set.copyOf(blockIds);
		XrayState.enabled = enabled;
	}

	public static boolean shouldHide(BlockState state) {
		if (!enabled) {
			return false;
		}
		Identifier blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
		return blockId != null && !visibleBlockIds.contains(blockId.toString());
	}
}
