package de.noahtheis13.shaderzen.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.noahtheis13.shaderzen.client.AutoCritState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class AutoCritServerMixin {
	@WrapOperation(
			method = "handleAttack",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/server/level/ServerPlayer;attack(Lnet/minecraft/world/entity/Entity;)V"
			)
	)
	private void shaderzen$attackWithAutoCrit(ServerPlayer player, Entity target, Operation<Void> original) {
		AutoCritState.beginServerAttack(player);
		try {
			original.call(player, target);
		} finally {
			AutoCritState.finishServerAttack(player);
		}
	}
}
