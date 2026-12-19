package de.noahtheis13.shaderzen.client.inventory;

import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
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
		restoresReplacementStack();
		restoresConsumedStackAsEmpty();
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

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
