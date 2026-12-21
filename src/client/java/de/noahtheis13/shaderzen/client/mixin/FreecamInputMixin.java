package de.noahtheis13.shaderzen.client.mixin;

import de.noahtheis13.shaderzen.client.FreecamState;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class FreecamInputMixin extends ClientInput {
	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void shaderzen$suppressPlayerMovement(CallbackInfo callback) {
		if (!FreecamState.suppressInput()) {
			return;
		}
		keyPresses = Input.EMPTY;
		moveVector = Vec2.ZERO;
		callback.cancel();
	}
}
