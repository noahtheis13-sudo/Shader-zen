package de.noahtheis13.shaderzen.client.mixin;

import de.noahtheis13.shaderzen.client.AutoCritState;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class AutoCritServerMixin {
	@Shadow
	public ServerPlayer player;

	@Inject(method = "handleAttack", at = @At("HEAD"))
	private void shaderzen$beginAutoCrit(ServerboundAttackPacket packet, CallbackInfo callback) {
		AutoCritState.beginServerAttack(player);
	}

	@Inject(method = "handleAttack", at = @At("RETURN"))
	private void shaderzen$finishAutoCrit(ServerboundAttackPacket packet, CallbackInfo callback) {
		AutoCritState.finishServerAttack(player);
	}
}
