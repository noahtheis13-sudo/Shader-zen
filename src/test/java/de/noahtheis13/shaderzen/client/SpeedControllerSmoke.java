package de.noahtheis13.shaderzen.client;

import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Abilities;

public final class SpeedControllerSmoke {
	private SpeedControllerSmoke() {
	}

	public static void main(String[] args) {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		AttributeInstance movement = new AttributeInstance(Attributes.MOVEMENT_SPEED, instance -> {
		});
		movement.setBaseValue(0.1);
		Abilities abilities = new Abilities();
		abilities.setWalkingSpeed(0.1F);
		abilities.setFlyingSpeed(0.05F);
		NativeCheatState.SpeedSnapshot snapshot = new NativeCheatState.SpeedSnapshot(0.1F, 0.05F);

		CheatController.applySpeed(movement, abilities, snapshot, 2.5F);
		requireNear(movement.getBaseValue(), 0.25, "Scale movement attribute");
		requireNear(abilities.getFlyingSpeed(), 0.125, "Scale flying speed");
		requireNear(abilities.getWalkingSpeed(), 0.1, "Leave legacy walking speed unchanged");

		CheatController.applySpeed(movement, abilities, snapshot, 10.0F);
		requireNear(movement.getBaseValue(), 1.0, "Apply maximum movement multiplier");
		requireNear(abilities.getFlyingSpeed(), 0.5, "Apply maximum flying multiplier");

		CheatController.restoreSpeed(movement, abilities, snapshot);
		requireNear(movement.getBaseValue(), 0.1, "Restore movement attribute");
		requireNear(abilities.getFlyingSpeed(), 0.05, "Restore flying speed");
		requireNear(abilities.getWalkingSpeed(), 0.1, "Preserve legacy walking speed on restore");
		System.out.println("Speed controller smoke test passed.");
	}

	private static void requireNear(double actual, double expected, String message) {
		if (Math.abs(actual - expected) > 0.000001) {
			throw new AssertionError(message + ": expected " + expected + ", got " + actual);
		}
	}
}
