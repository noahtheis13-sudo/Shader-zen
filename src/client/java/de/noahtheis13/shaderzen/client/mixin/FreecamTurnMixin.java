package de.noahtheis13.shaderzen.client.mixin;

import de.noahtheis13.shaderzen.client.FreecamState;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class FreecamTurnMixin {
	@Inject(method = "turn", at = @At("HEAD"), cancellable = true)
	private void shaderzen$turnFreecam(double yawDelta, double pitchDelta, CallbackInfo callback) {
		if ((Object) this instanceof LocalPlayer player && FreecamState.turn(player, yawDelta, pitchDelta)) {
			callback.cancel();
		}
	}
}
