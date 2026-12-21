package de.noahtheis13.shaderzen.client;

import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.noahtheis13.shaderzen.client.mixin.AutoCritServerMixin;
import de.noahtheis13.shaderzen.client.mixin.AutoCritVisualMixin;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import org.spongepowered.asm.mixin.injection.At;

public final class AutoCritServerMixinSmoke {
	private AutoCritServerMixinSmoke() {
	}

	public static void main(String[] args) {
		Method wrapper = Arrays.stream(AutoCritServerMixin.class.getDeclaredMethods())
				.filter(method -> method.isAnnotationPresent(WrapOperation.class))
				.findFirst()
				.orElseThrow(() -> new AssertionError("AutoCrit must wrap the validated server attack"));
		WrapOperation annotation = wrapper.getAnnotation(WrapOperation.class);
		require(Arrays.equals(annotation.method(), new String[] {"handleAttack"}),
				"AutoCrit must target handleAttack");
		require(annotation.at().length == 1, "AutoCrit must have one injection point");
		At at = annotation.at()[0];
		require(at.value().equals("INVOKE"), "AutoCrit must run at the attack invocation");
		require(at.target().equals(
				"Lnet/minecraft/server/level/ServerPlayer;attack(Lnet/minecraft/world/entity/Entity;)V"),
				"AutoCrit must wrap ServerPlayer.attack");
		verifyVisualMixins();
		System.out.println("AutoCrit mixin smoke test passed.");
	}

	private static void verifyVisualMixins() {
		List<WrapOperation> wrappers = Arrays.stream(AutoCritVisualMixin.class.getDeclaredMethods())
				.map(method -> method.getAnnotation(WrapOperation.class))
				.filter(annotation -> annotation != null)
				.toList();
		require(wrappers.size() == 2, "AutoCrit must filter only sound and particles");
		require(wrappers.stream().allMatch(annotation ->
				Arrays.equals(annotation.method(), new String[] {"attackVisualEffects"})
						&& annotation.at().length == 1
						&& annotation.at()[0].value().equals("INVOKE")),
				"AutoCrit visual filters must target attack visual effects");
		require(wrappers.stream().anyMatch(annotation -> annotation.at()[0].target().equals(
				"Lnet/minecraft/world/entity/player/Player;playServerSideSound(Lnet/minecraft/sounds/SoundEvent;)V")),
				"AutoCrit must filter its critical sound");
		require(wrappers.stream().anyMatch(annotation -> annotation.at()[0].target().equals(
				"Lnet/minecraft/world/entity/player/Player;crit(Lnet/minecraft/world/entity/Entity;)V")),
				"AutoCrit must filter its critical particles");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
