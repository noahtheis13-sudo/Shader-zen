package de.noahtheis13.shaderzen.client.inventory;

import java.util.function.Predicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class InventoryUtils {
	private InventoryUtils() {
	}

	public static int findItem(Player player, Predicate<ItemStack> predicate, int slotLimit) {
		Inventory inventory = player.getInventory();
		int limit = Math.min(slotLimit, inventory.getContainerSize());
		for (int slot = 0; slot < limit; slot++) {
			if (predicate.test(inventory.getItem(slot))) {
				return slot;
			}
		}
		return -1;
	}

	public static int findAxe(Player player, boolean hotbarOnly) {
		return findAxe(player.getInventory(), hotbarOnly);
	}

	static int findAxe(Inventory inventory, boolean hotbarOnly) {
		int limit = Math.min(hotbarOnly ? Inventory.getSelectionSize() : 36, inventory.getContainerSize());
		for (int slot = 0; slot < limit; slot++) {
			if (inventory.getItem(slot).is(ItemTags.AXES)) {
				return slot;
			}
		}
		return -1;
	}

	public static int findBestGap(Player player) {
		return findBestGap(player.getInventory());
	}

	static int findBestGap(Inventory inventory) {
		int bestSlot = -1;
		int bestScore = -1;
		for (int slot = 0; slot < Math.min(36, inventory.getContainerSize()); slot++) {
			ItemStack stack = inventory.getItem(slot);
			int score = stack.is(Items.ENCHANTED_GOLDEN_APPLE) ? 2 : stack.is(Items.GOLDEN_APPLE) ? 1 : 0;
			if (score == 0) {
				continue;
			}
			if (score > bestScore) {
				bestScore = score;
				bestSlot = slot;
			}
		}
		return bestSlot;
	}

	public static int findMace(Player player, boolean breachOnly, boolean hotbarOnly) {
		Inventory inventory = player.getInventory();
		int limit = Math.min(hotbarOnly ? Inventory.getSelectionSize() : 36, inventory.getContainerSize());
		int bestSlot = -1;
		int bestScore = -1;
		for (int slot = 0; slot < limit; slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (!stack.is(Items.MACE)) {
				continue;
			}
			int breach = enchantmentLevel(stack, Enchantments.BREACH);
			if (breachOnly && breach == 0) {
				continue;
			}
			int score = breach * 100 + enchantmentLevel(stack, Enchantments.DENSITY) * 10;
			if (score > bestScore) {
				bestScore = score;
				bestSlot = slot;
			}
		}
		return bestSlot;
	}

	public static Swap swap(Player player, int sourceSlot, int targetSlot) {
		return swap(player.getInventory(), sourceSlot, targetSlot);
	}

	static Swap swap(Inventory inventory, int sourceSlot, int targetSlot) {
		if (sourceSlot == targetSlot) {
			return null;
		}
		ItemStack source = inventory.getItem(sourceSlot);
		ItemStack target = inventory.getItem(targetSlot);
		inventory.setItem(targetSlot, source);
		inventory.setItem(sourceSlot, target);
		inventory.setChanged();
		return new Swap(sourceSlot, targetSlot);
	}

	public static void sync(ServerPlayer player) {
		player.getInventory().setChanged();
		player.containerMenu.broadcastFullState();
	}

	private static int enchantmentLevel(ItemStack stack, net.minecraft.resources.ResourceKey<Enchantment> key) {
		ItemEnchantments enchantments = stack.get(DataComponents.ENCHANTMENTS);
		if (enchantments == null) {
			return 0;
		}
		for (Holder<Enchantment> holder : enchantments.keySet()) {
			if (holder.unwrapKey().filter(key::equals).isPresent()) {
				return enchantments.getLevel(holder);
			}
		}
		return 0;
	}

	public record Swap(int sourceSlot, int targetSlot) {
		public void restore(Player player) {
			restore(player.getInventory());
		}

		void restore(Inventory inventory) {
			ItemStack source = inventory.getItem(sourceSlot);
			ItemStack target = inventory.getItem(targetSlot);
			inventory.setItem(sourceSlot, target);
			inventory.setItem(targetSlot, source);
			inventory.setChanged();
		}
	}
}
