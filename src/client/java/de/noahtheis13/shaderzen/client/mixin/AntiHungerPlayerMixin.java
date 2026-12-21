package de.noahtheis13.shaderzen.client.mixin;

import de.noahtheis13.shaderzen.client.AntiHungerState;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class AntiHungerPlayerMixin {
	@Inject(method = "causeFoodExhaustion", at = @At("HEAD"), cancellable = true)
	private void shaderzen$preventExhaustion(float amount, CallbackInfo callback) {
		if (AntiHungerState.shouldPreventHunger((Player) (Object) this)) {
			callback.cancel();
		}
	}
}
