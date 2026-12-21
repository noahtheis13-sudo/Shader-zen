package de.noahtheis13.shaderzen.client.mixin;

import de.noahtheis13.shaderzen.client.CombatAttackState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public abstract class CombatAttackMixin {
	@Inject(method = "attack", at = @At("HEAD"))
	private void shaderzen$beginCombatAttack(Player player, Entity target, CallbackInfo callback) {
		CombatAttackState.begin(Minecraft.getInstance(), player, target);
	}

	@Inject(method = "attack", at = @At("RETURN"))
	private void shaderzen$finishCombatAttack(Player player, Entity target, CallbackInfo callback) {
		CombatAttackState.finish(Minecraft.getInstance(), player);
	}
}
