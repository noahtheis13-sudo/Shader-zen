package de.noahtheis13.shaderzen.client.mixin;

import de.noahtheis13.shaderzen.client.fakelag.FakeLagState;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class FakeLagPacketMixin {
	@Inject(method = "send", at = @At("HEAD"), cancellable = true)
	private void shaderzen$fakeLag(Packet<?> packet, CallbackInfo callback) {
		if (FakeLagState.shouldDelay(packet, FakeLagState.gameTime())) {
			callback.cancel();
		}
	}
}
