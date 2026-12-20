package de.noahtheis13.shaderzen.client;

import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.noahtheis13.shaderzen.client.mixin.AutoCritServerMixin;
import java.lang.reflect.Method;
import java.util.Arrays;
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
		System.out.println("AutoCrit server mixin smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
