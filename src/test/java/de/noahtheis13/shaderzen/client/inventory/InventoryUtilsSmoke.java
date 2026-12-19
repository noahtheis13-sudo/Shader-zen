package de.noahtheis13.shaderzen.client.inventory;

import net.minecraft.SharedConstants;
import net.minecraft.core.HolderTagTestAccess;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class InventoryUtilsSmoke {
	private InventoryUtilsSmoke() {
	}

	public static void main(String[] args) {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		BuiltInRegistries.ITEM.listElements().forEach(holder -> holder.bindComponents(DataComponentMap.EMPTY));
		HolderTagTestAccess.bindTag(Items.WOODEN_AXE.builtInRegistryHolder(), ItemTags.AXES);
		HolderTagTestAccess.bindTag(Items.NETHERITE_AXE.builtInRegistryHolder(), ItemTags.AXES);
		restoresReplacementStack();
		restoresConsumedStackAsEmpty();
		findsAxesWithinSlotLimits();
		findsBestGap();
		System.out.println("Inventory smoke test passed.");
	}

	private static void restoresReplacementStack() {
		Inventory inventory = new Inventory(null, new EntityEquipment());
		inventory.setItem(0, new ItemStack(Items.APPLE, 2));
		inventory.setItem(1, new ItemStack(Items.STONE));
		InventoryUtils.Swap swap = InventoryUtils.swap(inventory, 0, 1);
		ItemStack remainder = new ItemStack(Items.APPLE, 1);
		inventory.setItem(1, remainder);
		swap.restore(inventory);
		require(inventory.getItem(0) == remainder, "Preserve replacement stack identity");
		require(inventory.getItem(0).getCount() == 1, "Preserve consumed stack count");
		require(inventory.getItem(1).is(Items.STONE), "Restore original target stack");
	}

	private static void restoresConsumedStackAsEmpty() {
		Inventory inventory = new Inventory(null, new EntityEquipment());
		inventory.setItem(0, new ItemStack(Items.TOTEM_OF_UNDYING));
		inventory.setItem(1, new ItemStack(Items.STONE));
		InventoryUtils.Swap swap = InventoryUtils.swap(inventory, 0, 1);
		inventory.setItem(1, ItemStack.EMPTY);
		swap.restore(inventory);
		require(inventory.getItem(0).isEmpty(), "Do not recreate consumed totem");
		require(inventory.getItem(1).is(Items.STONE), "Restore original offhand stack");
	}

	private static void findsAxesWithinSlotLimits() {
		Inventory inventory = new Inventory(null, new EntityEquipment());
		inventory.setItem(1, new ItemStack(Items.DIAMOND_PICKAXE));
		inventory.setItem(8, new ItemStack(Items.WOODEN_AXE));
		inventory.setItem(9, new ItemStack(Items.NETHERITE_AXE));
		require(InventoryUtils.findAxe(inventory, true) == 8, "Find hotbar axe through item tag");
		require(InventoryUtils.findAxe(inventory, false) == 8, "Find first main inventory axe");
		inventory.setItem(8, ItemStack.EMPTY);
		require(InventoryUtils.findAxe(inventory, true) == -1, "Exclude main inventory from hotbar search");
		require(InventoryUtils.findAxe(inventory, false) == 9, "Include main inventory in full search");
	}

	private static void findsBestGap() {
		Inventory inventory = new Inventory(null, new EntityEquipment());
		inventory.setItem(2, new ItemStack(Items.GOLDEN_APPLE));
		inventory.setItem(7, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE));
		inventory.setItem(9, new ItemStack(Items.GOLDEN_APPLE));
		require(InventoryUtils.findBestGap(inventory) == 7, "Prefer enchanted golden apples");
		inventory.setItem(7, ItemStack.EMPTY);
		require(InventoryUtils.findBestGap(inventory) == 2, "Fall back to first normal golden apple");
		inventory.setItem(2, ItemStack.EMPTY);
		inventory.setItem(9, ItemStack.EMPTY);
		inventory.setItem(36, new ItemStack(Items.GOLDEN_APPLE));
		require(InventoryUtils.findBestGap(inventory) == -1, "Exclude equipment slots and unrelated items");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
