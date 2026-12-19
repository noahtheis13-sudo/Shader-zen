package de.noahtheis13.shaderzen.client;

import de.noahtheis13.shaderzen.client.fakelag.FakeLagState;
import de.noahtheis13.shaderzen.client.inventory.InventoryUtils;
import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.MaceItem;

public final class CombatAttackState {
	private static final long COMBAT_FLAGS = NativeCheatState.AUTO_CRIT_ENABLED
			| NativeCheatState.AUTO_BREACH_SWAP_ENABLED
			| NativeCheatState.AUTO_MACE_ENABLED
			| NativeCheatState.AUTO_STUN_SLAM_ENABLED;
	private static final double STUN_SLAM_RANGE = 3.35;

	private static Supplier<Long> flags = () -> 0L;
	private static ActiveAttack active;
	private static boolean inStunSlam;

	private CombatAttackState() {
	}

	public static void initialize(Supplier<Long> flagSupplier) {
		flags = flagSupplier;
	}

	public static void begin(Minecraft minecraft, Player player, Entity target) {
		if (inStunSlam) {
			return;
		}
		finish(minecraft, player);
		long currentFlags = flags.get();
		if (!minecraft.hasSingleplayerServer() || (currentFlags & COMBAT_FLAGS) == 0) {
			return;
		}
		ActiveAttack attack = new ActiveAttack();
		if (canStunSlam(minecraft, player, target, currentFlags)) {
			attack.stunSlam = true;
			attack.target = target;
			attack.previousSlot = player.getInventory().getSelectedSlot();
			attack.slotChanged = true;
			attack.maceSlot = InventoryUtils.findMace(player, false, true);
			int axeSlot = InventoryUtils.findAxe(player, true);
			if (axeSlot != attack.previousSlot) {
				player.getInventory().setSelectedSlot(axeSlot);
			}
			active = attack;
			return;
		}
		int maceSlot = -1;
		if ((currentFlags & NativeCheatState.AUTO_BREACH_SWAP_ENABLED) != 0) {
			maceSlot = InventoryUtils.findMace(player, true, true);
		} else if ((currentFlags & NativeCheatState.AUTO_MACE_ENABLED) != 0
				&& (player.fallDistance > 0.2 || player.getDeltaMovement().y() < -0.1)) {
			maceSlot = InventoryUtils.findMace(player, false, true);
		}
		if (maceSlot >= 0 && maceSlot != player.getInventory().getSelectedSlot()) {
			attack.previousSlot = player.getInventory().getSelectedSlot();
			attack.slotChanged = true;
			player.getInventory().setSelectedSlot(maceSlot);
		}
		if ((currentFlags & NativeCheatState.AUTO_CRIT_ENABLED) != 0 && minecraft.getConnection() != null) {
			attack.crit = true;
			attack.wasSprinting = player.isSprinting();
			FakeLagState.flush(minecraft.getConnection());
			Connection connection = minecraft.getConnection().getConnection();
			if (attack.wasSprinting) {
				connection.send(new ServerboundPlayerCommandPacket(
						player,
						ServerboundPlayerCommandPacket.Action.STOP_SPRINTING
				));
			}
			connection.send(new ServerboundMovePlayerPacket.Pos(
					player.getX(),
					player.getY() + 0.11,
					player.getZ(),
					false,
					false
			));
			connection.send(new ServerboundMovePlayerPacket.Pos(
					player.getX(),
					player.getY(),
					player.getZ(),
					false,
					false
			));
		}
		active = attack;
	}

	public static void finish(Minecraft minecraft, Player player) {
		if (inStunSlam) {
			return;
		}
		ActiveAttack attack = active;
		active = null;
		if (attack == null) {
			return;
		}
		if (attack.stunSlam) {
			finishStunSlam(minecraft, player, attack);
			return;
		}
		if (attack.slotChanged) {
			player.getInventory().setSelectedSlot(attack.previousSlot);
			if (minecraft.getConnection() != null) {
				minecraft.getConnection().getConnection().send(
						new ServerboundSetCarriedItemPacket(attack.previousSlot)
				);
			}
		}
		if (attack.crit && attack.wasSprinting && minecraft.getConnection() != null) {
			minecraft.getConnection().getConnection().send(new ServerboundPlayerCommandPacket(
					player,
					ServerboundPlayerCommandPacket.Action.START_SPRINTING
			));
		}
	}

	private static boolean canStunSlam(Minecraft minecraft, Player player, Entity target, long currentFlags) {
		return (currentFlags & NativeCheatState.AUTO_STUN_SLAM_ENABLED) != 0
				&& target instanceof LivingEntity living
				&& living.isAlive()
				&& living.isBlocking()
				&& MaceItem.canSmashAttack(player)
				&& minecraft.getConnection() != null
				&& player.distanceToSqr(target) <= STUN_SLAM_RANGE * STUN_SLAM_RANGE
				&& player.isWithinAttackRange(player.getMainHandItem(), target.getBoundingBox(), STUN_SLAM_RANGE)
				&& InventoryUtils.findAxe(player, true) >= 0
				&& InventoryUtils.findMace(player, false, true) >= 0;
	}

	private static void finishStunSlam(Minecraft minecraft, Player player, ActiveAttack attack) {
		try {
			if (attack.target instanceof LivingEntity target
					&& target.isAlive()
					&& MaceItem.canSmashAttack(player)
					&& player.distanceToSqr(target) <= STUN_SLAM_RANGE * STUN_SLAM_RANGE
					&& attack.maceSlot >= 0) {
				player.getInventory().setSelectedSlot(attack.maceSlot);
				inStunSlam = true;
				try {
					minecraft.gameMode.attack(player, target);
				} finally {
					inStunSlam = false;
				}
			}
		} finally {
			inStunSlam = false;
			player.getInventory().setSelectedSlot(attack.previousSlot);
			if (minecraft.getConnection() != null) {
				minecraft.getConnection().getConnection().send(
						new ServerboundSetCarriedItemPacket(attack.previousSlot)
				);
			}
		}
	}

	private static final class ActiveAttack {
		private int previousSlot;
		private boolean slotChanged;
		private boolean crit;
		private boolean wasSprinting;
		private boolean stunSlam;
		private Entity target;
		private int maceSlot = -1;
	}
}
