package de.noahtheis13.shaderzen.client.mixin;

import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import de.noahtheis13.shaderzen.client.NoFogState;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class NoFogMixin {
	@Shadow
	@Final
	private GpuBuffer emptyBuffer;

	@Inject(method = "getBuffer", at = @At("HEAD"), cancellable = true)
	private void shaderzen$disableFog(FogRenderer.FogMode mode, CallbackInfoReturnable<GpuBufferSlice> callback) {
		if (NoFogState.enabled()) {
			callback.setReturnValue(emptyBuffer.slice(0, FogRenderer.FOG_UBO_SIZE));
		}
	}
}
