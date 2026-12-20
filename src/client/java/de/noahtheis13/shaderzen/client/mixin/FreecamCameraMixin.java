package de.noahtheis13.shaderzen.client.mixin;

import de.noahtheis13.shaderzen.client.FreecamState;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class FreecamCameraMixin {
	@Shadow
	private boolean detached;

	@Shadow
	protected abstract void setRotation(float yaw, float pitch);

	@Shadow
	protected abstract void setPosition(Vec3 position);

	@Inject(method = "alignWithEntity", at = @At("TAIL"))
	private void shaderzen$applyFreecam(float partialTicks, CallbackInfo callback) {
		if (!FreecamState.isActive()) {
			return;
		}
		setRotation(FreecamState.cameraYaw(partialTicks), FreecamState.cameraPitch(partialTicks));
		setPosition(FreecamState.cameraPosition(partialTicks));
		detached = FreecamState.showPlayer();
	}
}
