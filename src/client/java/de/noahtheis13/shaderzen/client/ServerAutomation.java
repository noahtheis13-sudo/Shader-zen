package de.noahtheis13.shaderzen.client;

import de.noahtheis13.shaderzen.client.inventory.InventoryUtils;
import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;

public final class ServerAutomation {
	private static final double STUN_SLAM_RANGE = 3.35;
	private static final long AUTOMATION_FLAGS = NativeCheatState.AUTO_CRIT_ENABLED
			| NativeCheatState.AUTO_BREACH_SWAP_ENABLED
			| NativeCheatState.AUTO_MACE_ENABLED
			| NativeCheatState.AUTO_STUN_SLAM_ENABLED
			| NativeCheatState.AUTO_EAT_ENABLED
			| NativeCheatState.AUTO_TOTEM_ENABLED
			| NativeCheatState.HITBOX_SIZE_ENABLED
			| NativeCheatState.AUTO_ATTACK_ENABLED
			| NativeCheatState.AUTO_CRAFT_ENABLED
			| NativeCheatState.AUTO_GAP_ENABLED;

	private final CheatConfig config;
	private int attackProgress;
	private int craftCooldown;
	private int eatCooldown;
	private int gapCooldown;
	private int totemIdleTicks;
	private boolean eating;
	private boolean gapEating;
	private InventoryUtils.Swap gapSwap;
	private InventoryUtils.Swap eatSwap;
	private boolean totemActive;
	private InventoryUtils.Swap totemSwap;
	private Float previousHitboxScale;

	public ServerAutomation(CheatConfig config) {
		this.config = config;
	}

	public static boolean requiresServerTick(long flags) {
		return (flags & AUTOMATION_FLAGS) != 0;
	}

	static boolean canAutomate(boolean alive, boolean spectator) {
		return alive && !spectator;
	}

	public boolean hasPersistentState() {
		return hasActiveFoodAutomation()
				|| totemActive
				|| totemSwap != null
				|| previousHitboxScale != null
				|| attackProgress != 0
				|| craftCooldown != 0
				|| eatCooldown != 0
				|| gapCooldown != 0
				|| totemIdleTicks != 0;
	}

	private boolean hasActiveFoodAutomation() {
		return eating || eatSwap != null || gapEating || gapSwap != null;
	}

	public void tick(ServerPlayer player, long flags) {
		tickHitbox(player, flags);
		if (!canAutomate(player.isAlive(), player.isSpectator())) {
			resetAutomation(player);
			return;
		}
		if ((flags & NativeCheatState.AUTO_ATTACK_ENABLED) != 0) {
			tickAutoAttack(player, flags);
		} else {
			attackProgress = 0;
		}
		if ((flags & NativeCheatState.AUTO_GAP_ENABLED) != 0) {
			tickAutoGap(player);
		} else {
			if (gapEating || gapSwap != null) {
				resetGap(player);
			}
			gapCooldown = 0;
		}
		if ((flags & NativeCheatState.AUTO_EAT_ENABLED) != 0) {
			tickAutoEat(player);
		} else {
			if (eating || eatSwap != null) {
				resetEat(player);
			}
			eatCooldown = 0;
		}
		if ((flags & NativeCheatState.AUTO_TOTEM_ENABLED) != 0) {
			tickAutoTotem(player);
		} else if (totemActive || totemSwap != null) {
			resetTotem(player);
		}
		if ((flags & NativeCheatState.AUTO_CRAFT_ENABLED) != 0) {
			tickAutoCraft(player);
		} else {
			craftCooldown = 0;
		}
	}

	public void reset(ServerPlayer player) {
		resetAutomation(player);
		restoreHitbox(player);
	}

	private void resetAutomation(ServerPlayer player) {
		if (eating || eatSwap != null) {
			resetEat(player);
		}
		if (gapEating || gapSwap != null) {
			resetGap(player);
		}
		if (totemActive || totemSwap != null) {
			resetTotem(player);
		}
		attackProgress = 0;
		craftCooldown = 0;
		eatCooldown = 0;
		gapCooldown = 0;
		totemIdleTicks = 0;
	}

	private void tickAutoAttack(ServerPlayer player, long flags) {
		int projectedProgress = attackProgress + config.autoAttackCps();
		if (projectedProgress < 20) {
			attackProgress = projectedProgress;
			return;
		}
		LivingEntity target = findTarget(player);
		attackProgress = completeAttackProgress(projectedProgress, target != null);
		if (target == null) {
			return;
		}
		performAttack(player, target, flags);
	}

	private LivingEntity findTarget(ServerPlayer player) {
		if (player.isSpectator()) {
			return null;
		}
		double range = config.autoAttackRange();
		AABB searchBox = player.getBoundingBox().inflate(range);
		List<LivingEntity> entities = player.level().getEntities(
				EntityTypeTest.forClass(LivingEntity.class),
				searchBox,
				entity -> entity != player
						&& entity.isAlive()
						&& !entity.isSpectator()
						&& entity.isAttackable()
						&& !player.isAlliedTo(entity)
						&& player.distanceToSqr(entity) <= range * range
						&& player.hasLineOfSight(entity)
						&& player.isWithinAttackRange(player.getMainHandItem(), entity.getBoundingBox(), range)
		);
		return entities.stream().min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
	}

	private void performAttack(ServerPlayer player, LivingEntity target, long flags) {
		if (canStunSlam(player, target, flags)) {
			performStunSlam(player, target, flags);
			return;
		}
		Inventory inventory = player.getInventory();
		int selectedSlot = inventory.getSelectedSlot();
		int maceSlot = -1;
		if ((flags & NativeCheatState.AUTO_BREACH_SWAP_ENABLED) != 0) {
			maceSlot = InventoryUtils.findMace(player, true, false);
		} else if ((flags & NativeCheatState.AUTO_MACE_ENABLED) != 0
				&& (player.fallDistance > 0.2 || player.getDeltaMovement().y() < -0.1)) {
			maceSlot = InventoryUtils.findMace(player, false, false);
		}
		InventoryUtils.Swap swap = maceSlot < 0 ? null : InventoryUtils.swap(player, maceSlot, selectedSlot);
		double previousFallDistance = player.fallDistance;
		boolean previousOnGround = player.onGround();
		boolean previousSprinting = player.isSprinting();
		boolean crit = (flags & NativeCheatState.AUTO_CRIT_ENABLED) != 0;
		if (crit) {
			player.fallDistance = Math.max(1.0, previousFallDistance);
			player.setOnGround(false);
			player.setSprinting(false);
		}
		try {
			attackWithCurrentItem(player, target, config.autoAttackRange());
		} finally {
			if (crit) {
				player.fallDistance = previousFallDistance;
				player.setOnGround(previousOnGround);
				player.setSprinting(previousSprinting);
			}
			if (swap != null) {
				swap.restore(player);
			}
			InventoryUtils.sync(player);
		}
	}

	private boolean canStunSlam(ServerPlayer player, LivingEntity target, long flags) {
		return (flags & NativeCheatState.AUTO_STUN_SLAM_ENABLED) != 0
				&& target.isAlive()
				&& target.isBlocking()
				&& MaceItem.canSmashAttack(player)
				&& player.distanceToSqr(target) <= STUN_SLAM_RANGE * STUN_SLAM_RANGE
				&& player.isWithinAttackRange(player.getMainHandItem(), target.getBoundingBox(), STUN_SLAM_RANGE)
				&& InventoryUtils.findAxe(player, false) >= 0
				&& InventoryUtils.findMace(player, false, false) >= 0;
	}

	private void performStunSlam(ServerPlayer player, LivingEntity target, long flags) {
		double previousFallDistance = player.fallDistance;
		boolean previousOnGround = player.onGround();
		boolean previousSprinting = player.isSprinting();
		boolean crit = (flags & NativeCheatState.AUTO_CRIT_ENABLED) != 0;
		if (crit) {
			player.fallDistance = Math.max(1.0, previousFallDistance);
			player.setOnGround(false);
			player.setSprinting(false);
		}
		InventoryUtils.Swap axeSwap = null;
		InventoryUtils.Swap maceSwap = null;
		try {
			int selectedSlot = player.getInventory().getSelectedSlot();
			int axeSlot = InventoryUtils.findAxe(player, false);
			if (axeSlot < 0) {
				return;
			}
			axeSwap = axeSlot == selectedSlot ? null : InventoryUtils.swap(player, axeSlot, selectedSlot);
			if (!attackWithCurrentItem(player, target, STUN_SLAM_RANGE)) {
				return;
			}
			if (axeSwap != null) {
				axeSwap.restore(player);
				axeSwap = null;
			}
			if (!canAutomate(player.isAlive(), player.isSpectator())
					|| !target.isAlive()
					|| !MaceItem.canSmashAttack(player)) {
				return;
			}
			int maceSlot = InventoryUtils.findMace(player, false, false);
			if (maceSlot < 0) {
				return;
			}
			maceSwap = maceSlot == selectedSlot ? null : InventoryUtils.swap(player, maceSlot, selectedSlot);
			attackWithCurrentItem(player, target, STUN_SLAM_RANGE, false);
		} finally {
			if (maceSwap != null) {
				maceSwap.restore(player);
			}
			if (axeSwap != null) {
				axeSwap.restore(player);
			}
			if (crit) {
				player.fallDistance = previousFallDistance;
				player.setOnGround(previousOnGround);
				player.setSprinting(previousSprinting);
			}
			InventoryUtils.sync(player);
		}
	}

	private boolean attackWithCurrentItem(ServerPlayer player, LivingEntity target, double range) {
		return attackWithCurrentItem(player, target, range, true);
	}

	private boolean attackWithCurrentItem(
			ServerPlayer player,
			LivingEntity target,
			double range,
			boolean requireFullStrength
	) {
		ItemStack weapon = player.getMainHandItem();
		if (player.cannotAttackWithItem(weapon, 5)
				|| weapon.has(DataComponents.PIERCING_WEAPON)
				|| !hasRequiredAttackStrength(player.getAttackStrengthScale(0.5F), requireFullStrength)
				|| !player.isWithinAttackRange(weapon, target.getBoundingBox(), range)) {
			return false;
		}
		player.swing(InteractionHand.MAIN_HAND, weapon.getAttackAnimation(), true);
		player.attack(target);
		return true;
	}

	static boolean hasFullAttackStrength(float attackStrength) {
		return Float.isFinite(attackStrength) && attackStrength > 0.9F;
	}

	static boolean hasRequiredAttackStrength(float attackStrength, boolean requireFullStrength) {
		return !requireFullStrength || hasFullAttackStrength(attackStrength);
	}

	static int completeAttackProgress(int progress, boolean targetAvailable) {
		if (progress < 20) {
			return progress;
		}
		return targetAvailable ? progress - 20 : 20;
	}

	static int craftDelayAfterAttempt(int intervalTicks) {
		return Math.max(0, intervalTicks - 1);
	}

	static boolean hasFoodInteractionConflict(boolean foodAutomationActive, boolean usingItem) {
		return foodAutomationActive || usingItem;
	}

	private void tickAutoGap(ServerPlayer player) {
		if (gapEating) {
			if (player.isUsingItem() && player.getUseItem().has(DataComponents.FOOD)) {
				return;
			}
			resetGap(player);
			gapCooldown = 100;
			return;
		}
		if (gapCooldown > 0) {
			gapCooldown--;
			return;
		}
		if (hasFoodInteractionConflict(eating || eatSwap != null, player.isUsingItem())
				|| player.getHealth() > config.autoGapHealth()) {
			return;
		}
		int gapSlot = InventoryUtils.findBestGap(player);
		if (gapSlot < 0) {
			return;
		}
		int selectedSlot = player.getInventory().getSelectedSlot();
		gapSwap = InventoryUtils.swap(player, gapSlot, selectedSlot);
		InteractionResult result = player.gameMode.useItem(
				player,
				player.level(),
				player.getMainHandItem(),
				InteractionHand.MAIN_HAND
		);
		if (result.consumesAction() && player.isUsingItem()) {
			gapEating = true;
			InventoryUtils.sync(player);
		} else {
			resetGap(player);
			gapCooldown = 20;
		}
	}

	private void resetGap(ServerPlayer player) {
		if (player.isUsingItem() && player.getUseItem().has(DataComponents.FOOD)) {
			player.stopUsingItem();
		}
		if (gapSwap != null) {
			gapSwap.restore(player);
		}
		gapSwap = null;
		gapEating = false;
		InventoryUtils.sync(player);
	}

	private void tickAutoEat(ServerPlayer player) {
		if (eating) {
			if (player.isUsingItem() && player.getUseItem().has(DataComponents.FOOD)) {
				return;
			}
			resetEat(player);
			eatCooldown = 20;
			return;
		}
		if (gapEating || gapSwap != null || gapCooldown > 0) {
			return;
		}
		if (eatCooldown > 0) {
			eatCooldown--;
			return;
		}
		if (player.isUsingItem() || player.getFoodData().getFoodLevel() > config.autoEatFoodLevel()) {
			return;
		}
		int foodSlot = findBestFood(player);
		if (foodSlot < 0) {
			return;
		}
		int selectedSlot = player.getInventory().getSelectedSlot();
		eatSwap = InventoryUtils.swap(player, foodSlot, selectedSlot);
		InteractionResult result = player.gameMode.useItem(
				player,
				player.level(),
				player.getMainHandItem(),
				InteractionHand.MAIN_HAND
		);
		if (result.consumesAction() && player.isUsingItem()) {
			eating = true;
			InventoryUtils.sync(player);
		} else {
			resetEat(player);
			eatCooldown = 20;
		}
	}

	private int findBestFood(ServerPlayer player) {
		Inventory inventory = player.getInventory();
		int bestSlot = -1;
		float bestScore = -1.0F;
		for (int slot = 0; slot < Math.min(36, inventory.getContainerSize()); slot++) {
			ItemStack stack = inventory.getItem(slot);
			FoodProperties food = stack.get(DataComponents.FOOD);
			if (food == null || (!food.canAlwaysEat() && !player.getFoodData().needsFood())) {
				continue;
			}
			float score = food.nutrition() * 100.0F + food.saturation() * 10.0F;
			if (score > bestScore) {
				bestScore = score;
				bestSlot = slot;
			}
		}
		return bestSlot;
	}

	private void resetEat(ServerPlayer player) {
		if (player.isUsingItem() && player.getUseItem().has(DataComponents.FOOD)) {
			player.stopUsingItem();
		}
		if (eatSwap != null) {
			eatSwap.restore(player);
		}
		eatSwap = null;
		eating = false;
		InventoryUtils.sync(player);
	}

	private void tickAutoTotem(ServerPlayer player) {
		ItemStack offhand = player.getOffhandItem();
		if (totemActive) {
			if (!offhand.is(Items.TOTEM_OF_UNDYING)) {
				resetTotem(player);
				return;
			}
			if (player.getHealth() > config.autoTotemHealth() && ++totemIdleTicks >= 40) {
				resetTotem(player);
			} else if (player.getHealth() <= config.autoTotemHealth()) {
				totemIdleTicks = 0;
			}
			return;
		}
		if (player.getHealth() > config.autoTotemHealth() || offhand.is(Items.TOTEM_OF_UNDYING)) {
			return;
		}
		int totemSlot = InventoryUtils.findItem(
				player,
				stack -> stack.is(Items.TOTEM_OF_UNDYING),
				36
		);
		if (totemSlot < 0) {
			return;
		}
		totemSwap = InventoryUtils.swap(player, totemSlot, Inventory.SLOT_OFFHAND);
		totemActive = true;
		totemIdleTicks = 0;
		InventoryUtils.sync(player);
	}

	private void resetTotem(ServerPlayer player) {
		if (totemSwap != null) {
			totemSwap.restore(player);
		}
		totemSwap = null;
		totemActive = false;
		totemIdleTicks = 0;
		InventoryUtils.sync(player);
	}

	private void tickAutoCraft(ServerPlayer player) {
		if (craftCooldown > 0) {
			craftCooldown--;
			return;
		}
		if (hasFoodInteractionConflict(hasActiveFoodAutomation(), player.isUsingItem())) {
			return;
		}
		craftCooldown = craftDelayAfterAttempt(config.autoCraftIntervalTicks());
		MinecraftServer server = player.level().getServer();
		if (server == null
				|| !(player.containerMenu instanceof AbstractCraftingMenu menu)
				|| !player.containerMenu.getCarried().isEmpty()) {
			return;
		}
		ResourceKey<Recipe<?>> recipeKey = ResourceKey.create(
				Registries.RECIPE,
				Identifier.parse(config.autoCraftRecipe())
		);
		Optional<RecipeHolder<?>> recipe = server.getRecipeManager().byKey(recipeKey);
		if (recipe.isEmpty()
				|| !(recipe.get().value() instanceof CraftingRecipe)
				|| !player.getRecipeBook().contains(recipe.get().id())) {
			return;
		}
		menu.handlePlacement(false, false, recipe.get(), player.level(), player.getInventory());
		if (!menu.getResultSlot().getItem().isEmpty()) {
			menu.quickMoveStack(player, 0);
		}
		InventoryUtils.sync(player);
	}

	private void tickHitbox(ServerPlayer player, long flags) {
		AttributeInstance scale = player.getAttribute(Attributes.SCALE);
		if (scale == null) {
			return;
		}
		if ((flags & NativeCheatState.HITBOX_SIZE_ENABLED) != 0) {
			if (previousHitboxScale == null) {
				previousHitboxScale = (float) scale.getBaseValue();
			}
			scale.setBaseValue(config.hitboxScale());
			player.refreshDimensions();
		} else {
			restoreHitbox(player);
		}
	}

	private void restoreHitbox(ServerPlayer player) {
		if (previousHitboxScale == null) {
			return;
		}
		AttributeInstance scale = player.getAttribute(Attributes.SCALE);
		if (scale != null) {
			scale.setBaseValue(previousHitboxScale);
			player.refreshDimensions();
		}
		previousHitboxScale = null;
	}
}
